import { expect, test, type APIRequestContext, type Page } from "@playwright/test";
import { latestAttachmentName } from "./db.ts";
import {
  createPublicSupplier, loginAs, logout, open, PASSWORD, registerAndActivateCompany, sendInvitationApi, supplierIdByName, unique,
} from "./partner-helpers.ts";

// UC-18, UC-19 theo design/ui/dot-5-bang-gia-hop-dong.md mục 7 (lượt 5b). Một chuỗi liền vì mỗi bước dựa vào bước trước.

const bearer = async (request: APIRequestContext, email: string) => {
  const res = await request.post("/api/account/auth/login", { data: { email, password: PASSWORD } });
  return { Authorization: `Bearer ${((await res.json()) as { accessToken: string }).accessToken}` };
};
const dialog = (page: Page) => page.getByRole("dialog");
const region = (page: Page, name: string) => page.getByRole("region", { name, exact: true });
const pdf = { name: "scan.pdf", mimeType: "application/pdf", buffer: Buffer.from("%PDF-1.4\n1 0 obj\n<<>>\nendobj\ntrailer\n<<>>\n%%EOF\n") };

/** Hai bên hợp tác (lời mời được chấp nhận qua API); trả mã quan hệ hợp tác. */
async function partner(request: APIRequestContext, supplierEmail: string, companyEmail: string, displayName: string) {
  await sendInvitationApi(request, companyEmail, await supplierIdByName(request, displayName));
  const sup = await bearer(request, supplierEmail);
  const invitations = (await (await request.get("/api/supplier/invitations", { headers: sup })).json()) as { id: number }[];
  expect((await request.post(`/api/supplier/invitations/${invitations[0].id}/accept`, { headers: sup })).ok()).toBeTruthy();
  return ((await (await request.get("/api/supplier/partners", { headers: sup })).json()) as { partnershipId: number }[])[0].partnershipId;
}

/** Một gói G01 có giá mẫu, phiên bản bảng giá 1 được gửi rồi doanh nghiệp xác nhận (hiệu lực 2030-01-15). */
async function confirmedPriceList(request: APIRequestContext, supplierEmail: string, companyEmail: string, partnershipId: number) {
  const sup = await bearer(request, supplierEmail);
  const categories = (await (await request.get("/api/menu/dish-categories", { headers: sup })).json()) as { id: number; name: string }[];
  const categoryId = categories.find((c) => c.name === "Món mặn")!.id;
  const item = await request.post("/api/menu/structure-items", { headers: sup, data: { dishCategoryId: categoryId, displayName: "Món mặn G01" } });
  const { id } = (await item.json()) as { id: number };
  const created = await request.post("/api/menu/packages", {
    headers: sup, data: { code: "G01", name: "Suất thường", portions: [{ name: "Phần mặn", groups: [{ dishCategoryId: categoryId, role: "MAIN", selectionQuantity: 1, structureItemIds: [id] }] }] },
  });
  expect(created.ok(), await created.text()).toBeTruthy();
  const templates = (await (await request.get("/api/supplier/template-prices", { headers: sup })).json()) as { packageId: number }[];
  expect((await request.put("/api/supplier/template-prices", { headers: sup, data: { items: templates.map((t) => ({ packageId: t.packageId, samplePrice: 35000 })) } })).ok()).toBeTruthy();
  const draft = (await (await request.post(`/api/supplier/partners/${partnershipId}/price-lists`, { headers: sup })).json()) as { id: number; packages: { itemId: number }[] };
  const saved = await request.put(`/api/supplier/price-lists/${draft.id}`, {
    headers: sup, data: { proposedEffectiveDate: "2030-01-15", note: "", adjustmentReason: "", prices: draft.packages.map((p) => ({ itemId: p.itemId, unitPrice: 35000 })) },
  });
  expect(saved.ok(), await saved.text()).toBeTruthy();
  expect((await request.post(`/api/supplier/price-lists/${draft.id}/send`, { headers: sup, data: { confirmDroppedPackages: false } })).ok()).toBeTruthy();
  const com = await bearer(request, companyEmail);
  expect((await request.post(`/api/company/price-lists/${draft.id}/confirm`, { headers: com })).ok()).toBeTruthy();
}

async function fillContract(page: Page) {
  await region(page, "Bên A").getByLabel("Người đại diện").fill("Nguyễn Thị Lan");
  await region(page, "Bên A").getByLabel("Chức vụ").fill("Giám đốc");
  await region(page, "Bên B").getByLabel("Người đại diện").fill("Trần Văn Bếp");
  await region(page, "Bên B").getByLabel("Chức vụ").fill("Giám đốc");
  await page.getByLabel("Đối tượng phục vụ").fill("Toàn bộ nhân viên khối văn phòng");
  await page.getByRole("button", { name: "Thêm dòng" }).click();
  await page.getByRole("combobox", { name: "Loại bữa" }).click();
  await page.getByRole("option").first().click();
  await page.getByLabel("T2 dòng 1").check();
  await page.getByLabel("T3 dòng 1").check();
  await page.getByLabel("Số suất dự kiến tối thiểu").fill("50");
  await page.getByLabel("Số suất dự kiến tối đa").fill("100");
  await page.getByLabel("Tên điểm nhận").fill("Cổng chính");
  await page.getByLabel("Người nhận hàng").fill("Lê Thị Hoa");
  await page.getByLabel("Số điện thoại").fill("0909 123 456");
  await page.getByLabel("Ngày bắt đầu").fill("2030-02-01");
  await page.getByLabel("Ngày kết thúc").fill("2030-12-31");
  await page.getByLabel("Hạn thanh toán (ngày sau khi kỳ kết thúc)").fill("10");
  await page.getByLabel("Số ngày báo trước khi chấm dứt").fill("30");
}

test("hợp đồng: tạo, lưu, PDF, gửi, thu hồi, từ chối, sửa gửi lại, xác nhận kèm bản scan", async ({ page, request }) => {
  test.setTimeout(300_000);
  const displayName = `Bếp Hợp Đồng ${unique()}`;
  const supplierEmail = await createPublicSupplier(page, request, displayName);
  const companyEmail = await registerAndActivateCompany(page);
  const partnershipId = await partner(request, supplierEmail, companyEmail, displayName);
  const partnerUrl = `/supplier/customers/${partnershipId}?tab=contracts`;
  let contractUrl = "";

  await test.step("chưa có bảng giá xác nhận thì không tạo được hợp đồng", async () => {
    await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
    await open(page, partnerUrl, /Công ty E2E/);
    await page.getByRole("button", { name: "Tạo hợp đồng" }).click();
    await expect(page.getByText("Cần có quan hệ hợp tác đang hoạt động và bảng giá đã được doanh nghiệp xác nhận trước khi tạo hợp đồng.")).toBeVisible();
    await confirmedPriceList(request, supplierEmail, companyEmail, partnershipId);
  });

  await test.step("tạo hợp đồng, lưu thiếu trường, lưu đủ", async () => {
    await open(page, partnerUrl, /Công ty E2E/);
    await page.getByRole("button", { name: "Tạo hợp đồng" }).click();
    await dialog(page).getByRole("button", { name: "Tạo", exact: true }).click();
    await expect(page.getByText(/Đã tạo hợp đồng HĐ-\d{4}-\d{4}\./)).toBeVisible();
    await expect(page).toHaveURL(/\/supplier\/contracts\/\d+$/);
    contractUrl = new URL(page.url()).pathname;
    await page.getByRole("button", { name: "Lưu", exact: true }).click();
    await expect(page.getByText("Vui lòng kiểm tra lại các trường được đánh dấu.")).toBeVisible();
    await fillContract(page);
    await page.getByRole("button", { name: "Lưu", exact: true }).click();
    await expect(page.getByText("Đã lưu hợp đồng.")).toBeVisible();
    await expect(page.getByText("Vui lòng kiểm tra lại các trường được đánh dấu.")).toBeHidden();
  });

  await test.step("xuất PDF trả application/pdf", async () => {
    const [response] = await Promise.all([
      page.waitForResponse((r) => /\/api\/supplier\/contracts\/\d+\/pdf$/.test(r.url())),
      page.getByRole("button", { name: "Xuất PDF" }).click(),
    ]);
    expect(response.headers()["content-type"]).toContain("application/pdf");
  });

  await test.step("gửi email, rồi tạo lần hai bị chặn", async () => {
    await page.getByRole("button", { name: "Gửi email" }).click();
    await expect(dialog(page).getByText(/Gửi hợp đồng HĐ-\d{4}-\d{4} kèm file PDF tới Admin của/)).toBeVisible();
    await dialog(page).getByRole("button", { name: "Gửi", exact: true }).click();
    await expect(page.getByText(/Đã gửi hợp đồng HĐ-\d{4}-\d{4}\./)).toBeVisible();
    expect(latestAttachmentName(companyEmail)).toMatch(/\.pdf$/);
    await open(page, partnerUrl, /Công ty E2E/);
    await page.getByRole("button", { name: "Tạo hợp đồng" }).click();
    await expect(page.getByText("Đã có hợp đồng đang soạn hoặc chờ xác nhận với doanh nghiệp này.")).toBeVisible();
  });

  await test.step("thu hồi về nháp rồi gửi lại", async () => {
    await page.goto(contractUrl);
    await page.getByRole("button", { name: "Thu hồi" }).click();
    await dialog(page).getByRole("button", { name: "Thu hồi" }).click();
    await expect(page.getByText(/Đã thu hồi hợp đồng HĐ-\d{4}-\d{4} về nháp\./)).toBeVisible();
    await page.getByRole("button", { name: "Gửi email" }).click();
    await dialog(page).getByRole("button", { name: "Gửi", exact: true }).click();
    await expect(page.getByText(/Đã gửi hợp đồng/)).toBeVisible();
    await logout(page);
  });

  await test.step("doanh nghiệp từ chối thiếu lý do rồi có lý do", async () => {
    await loginAs(page, companyEmail, PASSWORD, /\/company$/);
    await expect(page.getByText("Hợp đồng chờ xác nhận")).toBeVisible();
    await open(page, "/company/contracts?status=SENT", "Hợp đồng và bảng giá");
    await page.getByRole("link", { name: /^HĐ-/ }).click();
    await page.getByRole("button", { name: "Từ chối" }).click();
    await dialog(page).getByRole("button", { name: "Từ chối" }).click();
    await expect(dialog(page).getByText("Vui lòng nhập lý do từ chối.")).toBeVisible();
    await dialog(page).getByLabel("Lý do từ chối").fill("Sai địa chỉ giao");
    await dialog(page).getByRole("button", { name: "Từ chối" }).click();
    await expect(page.getByText(/Đã từ chối hợp đồng HĐ-/)).toBeVisible();
    await logout(page);
  });

  await test.step("nhà cung cấp thấy lý do, sửa và gửi lại", async () => {
    await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
    await open(page, contractUrl, /Hợp đồng HĐ-/);
    await expect(page.getByText("Doanh nghiệp đã từ chối: Sai địa chỉ giao")).toBeVisible();
    await page.getByLabel("Tên điểm nhận").fill("Cổng phụ");
    await page.getByRole("button", { name: "Gửi email" }).click();
    await dialog(page).getByRole("button", { name: "Gửi", exact: true }).click();
    await expect(page.getByText(/Đã gửi hợp đồng/)).toBeVisible();
    await logout(page);
  });

  await test.step("doanh nghiệp xác nhận kèm bản scan, hợp đồng chờ hiệu lực", async () => {
    await loginAs(page, companyEmail, PASSWORD, /\/company$/);
    await open(page, "/company/contracts", "Hợp đồng và bảng giá");
    await page.getByRole("link", { name: /^HĐ-/ }).click();
    await page.locator("#scan").setInputFiles(pdf);
    await page.getByRole("button", { name: "Xác nhận hợp đồng" }).click();
    await expect(dialog(page).getByText(/Hợp đồng có hiệu lực từ 01\/02\/2030\./)).toBeVisible();
    await dialog(page).getByRole("button", { name: "Xác nhận", exact: true }).click();
    await expect(page.getByText(/đã được xác nhận, hiệu lực từ 01\/02\/2030\./)).toBeVisible();
    await expect(page.getByText("Đã xác nhận, chờ hiệu lực")).toBeVisible();
    await expect(page.getByRole("button", { name: "Tải bản scan" })).toBeVisible();
  });
});
