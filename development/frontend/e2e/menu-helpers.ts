import { expect, type APIRequestContext, type Page } from "@playwright/test";
import { createPublicSupplier, PASSWORD, registerAndActivateCompany, sendInvitationApi, supplierIdByName, unique } from "./partner-helpers.ts";

// Dùng chung cho kịch bản đợt 6 (UC-26, UC-27, UC-29): dựng qua API một hợp đồng đã được doanh nghiệp xác nhận.

export const bearer = async (request: APIRequestContext, email: string) => {
  const res = await request.post("/api/account/auth/login", { data: { email, password: PASSWORD } });
  return { Authorization: `Bearer ${((await res.json()) as { accessToken: string }).accessToken}` };
};

const ok = async (res: Promise<{ ok(): boolean; text(): Promise<string>; json(): Promise<unknown> }>) => {
  const r = await res;
  expect(r.ok(), await r.text()).toBeTruthy();
  return r.json() as Promise<any>; // eslint-disable-line @typescript-eslint/no-explicit-any
};

/**
 * Nhà cung cấp có gói G00001 (Phần mặn: Món mặn chính gồm "Món mặn G00001"), món M00001 thuộc Món mặn; bảng giá phiên bản 1 hiệu lực
 * 15/01/2030 đã xác nhận; hợp đồng từ 01/02/2030 đến 31/12/2030, Thứ Hai và Thứ Ba, doanh nghiệp đã xác nhận (CONFIRMED).
 */
const plus = (day: string, n: number) => {
  const d = new Date(`${day}T00:00:00Z`);
  d.setUTCDate(d.getUTCDate() + n);
  return d.toISOString().slice(0, 10);
};

/** Ca của mọi ngày trong tuần chứa ngày mai, đã điền món, đã công bố. */
export async function publishedWeek(request: APIRequestContext, sup: { Authorization: string }, contractId: number, tomorrow: string) {
  const setup = await ok(request.get(`/api/supplier/contracts/${contractId}/setup`, { headers: sup }));
  const mealType = setup.mealTypeOptions[0] as { id: number; name: string };
  const { shift } = await ok(request.post(`/api/supplier/contracts/${contractId}/shifts`, {
    headers: sup, data: { mealTypeId: mealType.id, openDayOffset: -1, openTime: "00:00", closeDayOffset: 0, closeTime: "23:00", deliveryTime: "23:30" },
  }));
  // Ngày đã tới giờ mở thì ô không sửa được (BR-29.6), nên món đi vào ô qua món mặc định lúc khởi tạo.
  const dish = ((await ok(request.get("/api/menu/dishes", { headers: sup }))) as { id: number }[])[0];
  const item = ((await ok(request.get("/api/menu/structure-items", { headers: sup }))) as { id: number; displayName: string }[])
    .find((i) => i.displayName === "Món mặn G00001")!;
  await ok(request.post(`/api/supplier/shifts/${shift.id}/serving-menus`, {
    headers: sup, data: { packageCode: "G00001", name: "Suất thường", weekdays: ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"],
      defaults: [{ structureItemId: item.id, dishId: dish.id }] },
  }));
  const monday = plus(tomorrow, -((new Date(`${tomorrow}T00:00:00Z`).getUTCDay() + 6) % 7));
  const { weeklyMenu } = await ok(request.post(`/api/supplier/contracts/${contractId}/weekly-menus`, { headers: sup, data: { weekStart: monday } }));
  await ok(request.post(`/api/supplier/weekly-menus/${weeklyMenu.id}/publish`, { headers: sup }));
  return mealType.name;
}

export type ContractTerms = { effectiveDate: string; startDate: string; endDate: string; weekdays: string[] };

const TERMS_2030: ContractTerms = { effectiveDate: "2030-01-15", startDate: "2030-02-01", endDate: "2030-12-31", weekdays: ["MON", "TUE"] };

/** opts: tên doanh nghiệp, email cố định của hai bên (dữ liệu demo); bỏ trống thì sinh mới mỗi lần chạy. */
export async function confirmedContract(page: Page, request: APIRequestContext, prefix: string, terms: ContractTerms = TERMS_2030,
  opts: { companyName?: string; supplierEmail?: string; companyEmail?: string } = {}) {
  const displayName = `${prefix} ${unique()}`;
  const supplierEmail = await createPublicSupplier(page, request, displayName, opts.supplierEmail);
  const companyEmail = await registerAndActivateCompany(page, opts.companyName, opts.companyEmail);
  await sendInvitationApi(request, companyEmail, await supplierIdByName(request, displayName));
  const sup = await bearer(request, supplierEmail);
  const invitations = await ok(request.get("/api/supplier/invitations", { headers: sup }));
  await ok(request.post(`/api/supplier/invitations/${invitations[0].id}/accept`, { headers: sup }));
  const partnershipId: number = (await ok(request.get("/api/supplier/partners", { headers: sup })))[0].partnershipId;

  const categories = (await ok(request.get("/api/menu/dish-categories", { headers: sup }))) as { id: number; name: string }[];
  const categoryId = categories.find((c) => c.name === "Món mặn")!.id;
  const item = await ok(request.post("/api/menu/structure-items", { headers: sup, data: { dishCategoryId: categoryId, displayName: "Món mặn G00001" } }));
  await ok(request.post("/api/menu/dishes", { headers: sup, data: { name: "Gà kho gừng", categoryIds: [categoryId] } }));
  await ok(request.post("/api/menu/packages", {
    headers: sup, data: { name: "Suất thường", portions: [{ name: "Phần mặn", groups: [{ dishCategoryId: categoryId, role: "MAIN", selectionQuantity: 1, structureItemIds: [item.id] }] }] },
  }));
  const templates = (await ok(request.get("/api/supplier/template-prices", { headers: sup }))) as { packageId: number }[];
  await ok(request.put("/api/supplier/template-prices", { headers: sup, data: { items: templates.map((t) => ({ packageId: t.packageId, samplePrice: 35000 })) } }));
  const draft = await ok(request.post(`/api/supplier/partners/${partnershipId}/price-lists`, { headers: sup }));
  const lines = (await ok(request.get(`/api/supplier/price-lists/${draft.id}`, { headers: sup }))).packages as { itemId: number }[];
  await ok(request.put(`/api/supplier/price-lists/${draft.id}`, {
    headers: sup, data: { proposedEffectiveDate: terms.effectiveDate, note: "", adjustmentReason: "", prices: lines.map((l) => ({ itemId: l.itemId, unitPrice: 35000 })) },
  }));
  await ok(request.post(`/api/supplier/price-lists/${draft.id}/send`, { headers: sup, data: { confirmDroppedPackages: false } }));
  const com = await bearer(request, companyEmail);
  await ok(request.post(`/api/company/price-lists/${draft.id}/confirm`, { headers: com }));

  const eligible = await ok(request.get(`/api/supplier/partners/${partnershipId}/contract-eligibility`, { headers: sup }));
  const { contract } = await ok(request.post(`/api/supplier/partners/${partnershipId}/contracts`, { headers: sup, data: { templateId: eligible.templates[0].id } }));
  await ok(request.put(`/api/supplier/contracts/${contract.id}`, {
    headers: sup, data: {
      representativeA: "Nguyễn Thị Lan", representativeATitle: "Giám đốc", representativeB: "Trần Văn Bếp", representativeBTitle: "Giám đốc", servingTarget: "Toàn bộ nhân viên",
      scopes: [{ mealTypeId: contract.supplierMealTypes[0].id, weekdays: terms.weekdays, expectedMin: 50, expectedMax: 100 }],
      delivery: { pointName: "Cổng chính", street: "12 Tân Thuận Đông", wardId: contract.delivery.wardId, receiverName: "Lê Thị Hoa", receiverPhone: "0909123456", note: "" },
      startDate: terms.startDate, endDate: terms.endDate, billingCycle: "MONTH", paymentDueDays: 10, noticeDays: 30, partBText: "Điều 1.",
    },
  }));
  await ok(request.post(`/api/supplier/contracts/${contract.id}/send`, { headers: sup }));
  await ok(request.post(`/api/company/contracts/${contract.id}/confirm`, { headers: com, multipart: { note: "" } }));
  return { supplierEmail, companyEmail, contractId: contract.id as number, sup, displayName };
}
