import { expect, test, type APIRequestContext, type Page } from "@playwright/test";
import { bearer, confirmedContract } from "./menu-helpers.ts";
import { loginAs, PASSWORD, registerAndActivateCompany } from "./partner-helpers.ts";

// UC-32 theo design/ui/dot-7-dat-mon-giao-nhan.md mục 9.2 (lượt 7b). Hợp đồng bắt đầu hôm nay, ca mở từ 00:00 ngày hôm trước
// tới 23:00 ngày phục vụ nên ca của ngày mai luôn đang mở; công bố tuần thì ca mở ngay (BR-29.5).

const ZONE = "Asia/Ho_Chi_Minh";
const WEEKDAYS = ["Chủ Nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy"];
const iso = (d: Date) => d.toISOString().slice(0, 10);
const plus = (day: string, n: number) => { const d = new Date(`${day}T00:00:00Z`); d.setUTCDate(d.getUTCDate() + n); return iso(d); };
const ddmmyyyy = (day: string) => day.split("-").reverse().join("/");
const dialog = (page: Page) => page.getByRole("dialog");

async function ok(res: Promise<{ ok(): boolean; text(): Promise<string>; json(): Promise<unknown> }>) {
  const r = await res;
  expect(r.ok(), await r.text()).toBeTruthy();
  return r.json() as Promise<any>; // eslint-disable-line @typescript-eslint/no-explicit-any
}

/** Ca của mọi ngày trong tuần chứa ngày mai, đã điền món, đã công bố. */
async function publishedWeek(request: APIRequestContext, sup: { Authorization: string }, contractId: number, tomorrow: string) {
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

test("T7-20 T7-23 T7-29 T7-30 T7-26 xem thực đơn, đặt, đổi, hủy, đặt trùng loại bữa", async ({ page, request }) => {
  test.setTimeout(300_000);
  const today = new Date().toLocaleDateString("sv-SE", { timeZone: ZONE });
  const tomorrow = plus(today, 1);
  const { companyEmail, contractId, sup, displayName } = await confirmedContract(page, request, "Bếp Đặt Món", {
    effectiveDate: today, startDate: today, endDate: plus(today, 60), weekdays: ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"],
  });
  const meal = await publishedWeek(request, sup, contractId, tomorrow);
  const label = `${WEEKDAYS[new Date(`${tomorrow}T00:00:00Z`).getUTCDay()]}, ${ddmmyyyy(tomorrow)}`;

  await loginAs(page, companyEmail, PASSWORD, /\/company$/);
  await page.goto("/employee/menu");
  await expect(page.getByRole("heading", { name: "Thực đơn", exact: true })).toBeVisible();
  await page.getByRole("tab", { name: new RegExp(ddmmyyyy(tomorrow).slice(0, 5)) }).click();
  const card = page.getByRole("region", { name: `Ca ${meal} ${displayName}` });

  await test.step("T7-20 ca đang mở, giao tại, không có giá", async () => {
    await expect(card.getByText("Đang mở, đặt trước 23:00")).toBeVisible();
    await expect(card.getByText(/^Giao tại: Cổng chính, 12 Tân Thuận Đông/)).toBeVisible();
    await expect(card.getByText("Chưa đặt món.")).toBeVisible();
    await expect(page.getByText(/35\.000/)).toHaveCount(0);
    // T7-73: không tràn ngang ở cả hai cỡ màn hình (spec chạy ở project desktop và mobile).
    expect(await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)).toBeLessThanOrEqual(0);
  });

  await test.step("T7-23 đặt món", async () => {
    await card.getByRole("button", { name: "Chọn món" }).click();
    await expect(dialog(page).getByRole("button", { name: "Suất thường" })).toHaveAttribute("aria-pressed", "true");
    await expect(dialog(page).getByText("Đi kèm")).toBeVisible();
    await dialog(page).getByRole("button", { name: "Đặt món" }).click();
    await expect(page.getByText(`Đã đặt Suất thường, Phần mặn, Gà kho gừng cho bữa ${meal} ${label}.`)).toBeVisible();
    await expect(card.getByText("Đã đặt Suất thường, Phần mặn: Gà kho gừng")).toBeVisible();
  });

  await test.step("T7-29 đổi lựa chọn", async () => {
    await card.getByRole("button", { name: "Đổi hoặc hủy" }).click();
    await dialog(page).getByRole("button", { name: "Lưu" }).click();
    await expect(page.getByText("Đã lưu lựa chọn.")).toBeVisible();
  });

  await test.step("T7-30 hủy đặt món", async () => {
    await card.getByRole("button", { name: "Đổi hoặc hủy" }).click();
    await dialog(page).getByRole("button", { name: "Hủy đặt món" }).click();
    await page.getByRole("dialog", { name: "Hủy đặt món" }).getByRole("button", { name: "Hủy đặt món" }).click();
    await expect(page.getByText(`Đã hủy đặt món bữa ${meal} ${ddmmyyyy(tomorrow)}.`)).toBeVisible();
    await expect(card.getByText("Chưa đặt món.")).toBeVisible();
  });

  await test.step("T7-26 T7-30 đặt lại ở nơi khác rồi đặt trên trang đang mở: báo đã có suất", async () => {
    await card.getByRole("button", { name: "Chọn món" }).click();
    const com = await bearer(request, companyEmail);
    const menu = await ok(request.get(`/api/employee/menu?from=${tomorrow}`, { headers: com }));
    const shift = menu.days[0].shifts[0];
    await ok(request.post("/api/employee/bookings", {
      headers: com, data: { shiftDayId: shift.shiftDayId, servingMenuId: shift.menus[0].servingMenuId, portionName: "Phần mặn", dishIds: [] },
    }));
    await dialog(page).getByRole("button", { name: "Đặt món" }).click();
    await expect(dialog(page).getByRole("alert")).toHaveText(`Bạn đã có suất bữa ${meal} ngày ${ddmmyyyy(tomorrow)} của ${displayName}.`);
  });
});

test("T7-21 doanh nghiệp chưa có ca nào: không có ca đang mở hoặc sắp mở", async ({ page }) => {
  const email = await registerAndActivateCompany(page);
  await loginAs(page, email, PASSWORD, /\/company$/);
  await page.goto("/employee/menu");
  await expect(page.getByText("Không có ca nào đang mở hoặc sắp mở.")).toBeVisible();
});
