import { expect, test, type Page } from "@playwright/test";
import { closeShiftNow, setBillingCycle } from "./db.ts";
import { bearer, confirmedContract, publishedWeek } from "./menu-helpers.ts";
import { loginAs, logout, PASSWORD } from "./partner-helpers.ts";

// UC-37, UC-38 theo design/ui/dot-7-dat-mon-giao-nhan.md mục 9.4 (lượt 7c). Đơn dựng như employee-menu.spec.ts rồi đưa giờ
// đóng về quá khứ; tác vụ chốt đơn của backend quét mỗi phút nên chờ tối đa khoảng hai phút.

const ZONE = "Asia/Ho_Chi_Minh";
const plus = (day: string, n: number) => { const d = new Date(`${day}T00:00:00Z`); d.setUTCDate(d.getUTCDate() + n); return d.toISOString().slice(0, 10); };

async function noOverflow(page: Page) {
  expect(await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)).toBeLessThanOrEqual(0);
}

test("T7-50 T7-51 T7-53 T7-56 T7-57 T7-59 T7-61 T8-22 xuất giao, đã giao, xác nhận nhận hàng, chờ thanh toán", async ({ page, request }) => {
  test.setTimeout(400_000);
  const today = new Date().toLocaleDateString("sv-SE", { timeZone: ZONE });
  const tomorrow = plus(today, 1);
  const { supplierEmail, companyEmail, contractId, sup, displayName } = await confirmedContract(page, request, "Bếp Giao Nhận", {
    effectiveDate: today, startDate: today, endDate: plus(today, 60), weekdays: ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"],
  });
  const meal = await publishedWeek(request, sup, contractId, tomorrow);
  const com = await bearer(request, companyEmail);
  const menu = await (await request.get(`/api/employee/menu?from=${tomorrow}`, { headers: com })).json();
  const shift = menu.days.find((d: { date: string }) => d.date === tomorrow).shifts[0];
  expect((await request.post("/api/employee/bookings", { headers: com,
    data: { shiftDayId: shift.shiftDayId, servingMenuId: shift.menus[0].servingMenuId, portionName: "Phần mặn", dishIds: [] } })).ok()).toBeTruthy();
  setBillingCycle(contractId, "DAY");
  closeShiftNow(shift.shiftDayId);
  await expect.poll(async () => (await (await request.get(`/api/supplier/orders?date=${tomorrow}`, { headers: sup })).json()).orders.length,
    { timeout: 150_000, intervals: [5_000] }).toBe(1);

  await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
  await test.step("T7-50 danh sách phiếu giao nhận của ngày", async () => {
    await page.goto(`/supplier/orders?date=${tomorrow}`);
    await expect(page.getByRole("heading", { name: "Phiếu giao nhận" })).toBeVisible();
    const card = page.getByRole("link", { name: new RegExp(`${meal}.*Đã chốt`) });
    await expect(card).toContainText("1 suất");
    await noOverflow(page);
    await card.click();
  });
  await test.step("T7-51 xuất giao", async () => {
    await page.getByRole("button", { name: "Xuất giao" }).click();
    await expect(page.getByText(/^Đã xuất giao đơn .+\.$/)).toBeVisible();
    await expect(page.getByText("Đang giao", { exact: true })).toBeVisible();
  });
  await test.step("T7-53 đã giao với số giao mặc định", async () => {
    await expect(page.getByLabel(/^Số giao /)).toHaveValue("1");
    await page.getByRole("button", { name: "Đã giao" }).click();
    await expect(page.getByText(/^Đã ghi giao đơn .+ lúc \d\d:\d\d\.$/)).toBeVisible();
  });
  await test.step("T7-56 chưa đủ 2 giờ: nút Đánh dấu hoàn thành tắt", async () => {
    await expect(page.getByText(/^Chỉ được đánh dấu hoàn thành sau \d\d:\d\d$/)).toBeVisible();
    await expect(page.getByRole("button", { name: "Đánh dấu hoàn thành" })).toBeDisabled();
    await noOverflow(page);
  });
  await logout(page);

  await loginAs(page, companyEmail, PASSWORD, /\/company$/);
  await test.step("T7-57 T7-59 xác nhận nhận hàng có chênh lệch", async () => {
    await page.goto(`/company/orders?date=${tomorrow}`);
    const card = page.getByRole("link", { name: new RegExp(displayName) });
    await expect(card.getByText("Chờ nhận hàng")).toBeVisible();
    await card.click();
    const qty = page.getByLabel(/^Số thực nhận /);
    await qty.fill("2");
    await page.getByRole("button", { name: "Xác nhận nhận hàng" }).click();
    await expect(page.getByRole("alert")).toHaveText("Số suất thực nhận không được lớn hơn số suất đã giao.");
    await qty.fill("0");
    await page.getByRole("button", { name: "Xác nhận nhận hàng" }).click();
    await expect(page.getByRole("alert")).toHaveText("Vui lòng ghi lý do chênh lệch.");
    await page.getByLabel("Lý do chênh lệch").fill("1 suất bị đổ vỡ");
    // Đợt 8: bảng kê 0đ coi như đã thu đủ, nên nhận đủ 1 suất để còn bước chờ thanh toán (T7-61, T8-22).
    await qty.fill("1");
    await page.getByRole("button", { name: "Xác nhận nhận hàng" }).click();
    await expect(page.getByText(/^Đã xác nhận nhận 1 suất của đơn .+\.$/)).toBeVisible();
    await expect(page.getByText("Hoàn thành", { exact: true })).toBeVisible();
  });
  await test.step("T7-61 chu kỳ Ngày: chờ thanh toán", async () => {
    await expect(page.getByText(/^Chờ doanh nghiệp thanh toán trước khi bàn giao\. Số tiền cần thanh toán: 35\.000đ$/)).toBeVisible();
    await noOverflow(page);
  });
  await test.step("T8-22 chu kỳ Ngày tự lập bảng kê khi đơn hoàn thành", async () => {
    const back = page.url();
    await page.getByRole("link", { name: "Xem bảng kê" }).click();
    await expect(page.getByRole("heading", { name: /^Bảng kê BK-\d{4}-\d{5}$/ })).toBeVisible();
    await expect(page.getByText("Chờ thanh toán", { exact: true })).toBeVisible();
    await page.goto(back);
  });
  await logout(page);
  await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
  await page.goto(`/supplier/orders?date=${tomorrow}`);
  await page.getByRole("link", { name: new RegExp(meal) }).click();
  await expect(page.getByText("Chờ doanh nghiệp thanh toán trước khi bàn giao", { exact: true })).toBeVisible();
  await expect(page.getByText("1 suất bị đổ vỡ")).toBeVisible();
});
