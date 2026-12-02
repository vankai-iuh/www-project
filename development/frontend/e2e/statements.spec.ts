import { expect, test, type Page } from "@playwright/test";
import { closeShiftNow, completeOrderOn } from "./db.ts";
import { bearer, confirmedContract, publishedWeek } from "./menu-helpers.ts";
import { loginAs, logout, PASSWORD } from "./partner-helpers.ts";

// UC-22 lượt 8a theo design/ui/dot-8-bang-ke-thanh-toan.md mục 10.1, 10.2, 10.5. Đơn dựng như delivery.spec.ts (chờ tác vụ
// chốt đơn quét mỗi phút) rồi đưa về tháng trước ở trạng thái hoàn thành để có kỳ đã kết thúc.

const ZONE = "Asia/Ho_Chi_Minh";
const plus = (day: string, n: number) => { const d = new Date(`${day}T00:00:00Z`); d.setUTCDate(d.getUTCDate() + n); return d.toISOString().slice(0, 10); };

async function noOverflow(page: Page) {
  expect(await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)).toBeLessThanOrEqual(0);
}

test("T8-02 T8-12 T8-13 T8-14 T8-17 T8-24 T8-25 T8-30 T8-38 T8-43 T8-45 T8-53 lập, gửi, thanh toán, xác nhận, hủy, mô phỏng, sổ đối soát", async ({ page, request }, info) => {
  // T8-73: ảnh các trang mới ở hai cỡ màn hình để người kiểm tra xem lại
  const shot = (name: string) => page.screenshot({ path: `test-results/shots/${info.project.name}-${name}.png`, fullPage: true });
  test.setTimeout(400_000);
  const today = new Date().toLocaleDateString("sv-SE", { timeZone: ZONE });
  const tomorrow = plus(today, 1);
  const lastMonth = `${plus(`${today.slice(0, 7)}-01`, -1).slice(0, 7)}-05`;
  const { supplierEmail, companyEmail, contractId, sup, displayName } = await confirmedContract(page, request, "Bếp Bảng Kê", {
    effectiveDate: today, startDate: today, endDate: plus(today, 60), weekdays: ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"],
  });
  await publishedWeek(request, sup, contractId, tomorrow);
  const com = await bearer(request, companyEmail);
  const menu = await (await request.get(`/api/employee/menu?from=${tomorrow}`, { headers: com })).json();
  const shift = menu.days.find((d: { date: string }) => d.date === tomorrow).shifts[0];
  expect((await request.post("/api/employee/bookings", { headers: com,
    data: { shiftDayId: shift.shiftDayId, servingMenuId: shift.menus[0].servingMenuId, portionName: "Phần mặn", dishIds: [] } })).ok()).toBeTruthy();
  closeShiftNow(shift.shiftDayId);
  let orderId = 0;
  await expect.poll(async () => {
    const list = (await (await request.get(`/api/supplier/orders?date=${tomorrow}`, { headers: sup })).json()).orders;
    orderId = list[0]?.id ?? 0;
    return list.length;
  }, { timeout: 150_000, intervals: [5_000] }).toBe(1);
  const orderCode = (await (await request.get(`/api/supplier/orders/${orderId}`, { headers: sup })).json()).orderCode as string;
  completeOrderOn(orderId, lastMonth, `${lastMonth.slice(0, 7)}-01`);

  await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
  await test.step("T8-02 thêm phương thức Chuyển khoản", async () => {
    await page.goto("/supplier/payment-methods");
    await page.getByRole("button", { name: "Thêm phương thức" }).click();
    await page.getByLabel("Ngân hàng").click();
    await page.getByRole("option", { name: /^Vietcombank · / }).click();
    await page.getByLabel("Số tài khoản").fill("0123456789");
    await page.getByLabel("Chủ tài khoản").fill("Công ty Bếp Bảng Kê");
    await page.getByRole("button", { name: "Lưu", exact: true }).click();
    await expect(page.getByText("Đã lưu phương thức thanh toán.")).toBeVisible();
    await expect(page.getByText("Vietcombank · 0123456789")).toBeVisible();
    await expect(page.getByText(/Chủ tài khoản CONG TY BEP BANG KE/)).toBeVisible();
    await noOverflow(page);
    await shot("payment-methods");
  });
  await test.step("T8-24 T8-12 kỳ chờ lập, lập bảng kê nháp", async () => {
    await page.goto("/supplier/statements");
    const box = page.getByRole("region", { name: "Kỳ chờ lập bảng kê" });
    await expect(box).toContainText("1 đơn, 35.000đ");
    await noOverflow(page);
    await shot("supplier-statements");
    await box.getByRole("button", { name: "Lập bảng kê" }).click();
    await expect(page).toHaveURL(/\/supplier\/statements\/\d+$/);
    await expect(page.getByRole("heading", { name: "Bảng kê nháp" })).toBeVisible();
    await expect(page.getByText("Doanh nghiệp chưa thấy bảng kê này cho tới khi bạn gửi.")).toBeVisible();
    await expect(page.getByRole("link", { name: orderCode })).toBeVisible();
    await noOverflow(page);
    await shot("supplier-draft");
  });
  await test.step("T8-14 hạn trước ngày lập; T8-13 gửi bảng kê", async () => {
    const due = page.getByLabel("Hạn thanh toán");
    const suggested = await due.inputValue();
    await due.fill(plus(today, -1));
    await page.getByRole("button", { name: "Lưu", exact: true }).click();
    await expect(page.getByRole("alert")).toHaveText("Hạn thanh toán không được trước ngày lập bảng kê.");
    await due.fill(suggested);
    await page.getByRole("button", { name: "Gửi bảng kê" }).click();
    await expect(page.getByText(/^Đã gửi bảng kê BK-\d{4}-\d{5} cho doanh nghiệp\.$/)).toBeVisible();
    await expect(page.getByRole("heading", { name: /^Bảng kê BK-\d{4}-\d{5}$/ })).toBeVisible();
    await expect(page.getByText("Chờ thanh toán", { exact: true })).toBeVisible();
    await expect(page.getByLabel("Hạn thanh toán")).toHaveCount(0);
  });
  await test.step("T8-17 không còn kỳ cần lập", async () => {
    await page.goto(`/supplier/contracts/${contractId}`);
    await page.getByRole("button", { name: "Lập bảng kê" }).click();
    await expect(page.getByRole("dialog").getByText("Không có kỳ thanh toán nào cần lập bảng kê.")).toBeVisible();
    await page.keyboard.press("Escape");
    await expect(page.getByRole("dialog")).toHaveCount(0);
  });
  await logout(page);

  await loginAs(page, companyEmail, PASSWORD, /\/company$/);
  await test.step("T8-25 doanh nghiệp xem danh sách và chi tiết", async () => {
    await page.goto("/company/statements");
    const card = page.getByRole("link", { name: new RegExp(`BK-\\d{4}-\\d{5} · ${displayName}`) });
    await expect(card).toContainText("Còn phải thu 35.000đ");
    await noOverflow(page);
    await card.click();
    await expect(page.getByRole("link", { name: orderCode })).toBeVisible();
    await expect(page.getByText("Tổng tiền")).toBeVisible();
    await noOverflow(page);
    await shot("company-statement");
  });
  let statementUrl = "";
  await test.step("T8-30 doanh nghiệp tạo phiếu Chuyển khoản, hộp thoại có mã VietQR", async () => {
    statementUrl = page.url();
    await page.getByRole("button", { name: "Thanh toán", exact: true }).click();
    await expect(page.getByText(/^Đã tạo phiếu thanh toán PM-\d{4}-\d{5}\.$/)).toBeVisible();
    const dialog = page.getByRole("dialog");
    await expect(dialog.getByRole("img", { name: "Mã VietQR" })).toBeVisible();
    await expect(dialog.getByText(/^PM-\d{4}-\d{5} HD\d+$/)).toBeVisible();
    await expect(dialog.getByText("0123456789")).toBeVisible();
    await noOverflow(page);
    await shot("company-payment-dialog");
    await dialog.getByRole("button", { name: "Đóng" }).first().click();
    await expect(page.getByRole("button", { name: "Xem thông tin thanh toán" })).toBeVisible();
  });
  await logout(page);

  await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
  await test.step("T8-38 nhà cung cấp xác nhận đã thu", async () => {
    await page.goto(statementUrl.replace("/company/", "/supplier/"));
    await page.getByRole("button", { name: "Xác nhận đã thu" }).click();
    const dialog = page.getByRole("dialog");
    await dialog.getByRole("button", { name: "Xác nhận đã thu" }).click();
    await expect(dialog.getByRole("alert")).toHaveText("Vui lòng nhập mã giao dịch.");
    await dialog.getByLabel(/^Mã giao dịch/).fill("FT26001");
    await dialog.getByRole("button", { name: "Xác nhận đã thu" }).click();
    await expect(page.getByText(/^Đã ghi nhận 35\.000đ cho bảng kê BK-\d{4}-\d{5}\.$/)).toBeVisible();
    await expect(page.getByText("Đã thanh toán", { exact: true })).toBeVisible();
    await noOverflow(page);
    await shot("supplier-paid");
  });
  await test.step("T8-43 hủy lần thu", async () => {
    await page.getByRole("button", { name: "Hủy lần thu" }).click();
    const dialog = page.getByRole("dialog");
    await dialog.getByRole("button", { name: "Hủy lần thu" }).click();
    await expect(dialog.getByText("Vui lòng nhập lý do hủy lần thu.")).toBeVisible();
    await dialog.getByLabel("Lý do hủy").fill("Ghi nhầm số tiền");
    await dialog.getByRole("button", { name: "Hủy lần thu" }).click();
    await expect(page.getByText(/^Đã hủy lần thu 35\.000đ ngày \d\d\/\d\d\/\d{4}\.$/)).toBeVisible();
    await expect(page.getByText("Chờ thanh toán", { exact: true })).toBeVisible();
    await expect(page.getByText("Ghi nhầm số tiền")).toBeVisible();
  });
  await test.step("T8-53 sổ đối soát", async () => {
    await page.goto("/supplier/statements?tab=ledger");
    await page.getByLabel("Từ ngày").fill(`${lastMonth.slice(0, 7)}-01`);
    const table = page.getByRole("region", { name: "Sổ đối soát" });
    await expect(table.getByRole("row").nth(1)).toContainText("35.000đ");
    await expect(table.getByRole("row", { name: /^Cộng/ })).toContainText("35.000đ");
    await noOverflow(page);
    await shot("supplier-ledger");
  });
  await logout(page);

  await loginAs(page, companyEmail, PASSWORD, /\/company$/);
  await test.step("T8-45 chế độ demo: xác nhận đã thanh toán", async () => {
    await page.goto(statementUrl);
    await page.getByRole("button", { name: "Thanh toán", exact: true }).click();
    const dialog = page.getByRole("dialog");
    await dialog.getByRole("button", { name: "Xác nhận đã thanh toán" }).click();
    await expect(page.getByText("Đã ghi nhận thanh toán mô phỏng.")).toBeVisible();
    await expect(page.getByText("Đã thanh toán", { exact: true })).toBeVisible();
    await expect(page.getByText("Mô phỏng", { exact: true })).toBeVisible();
  });
});
