import { expect, test, type Page } from "@playwright/test";
import { addNotification, latestActivationToken } from "./db.ts";
import { loginAs, logout, registerAndActivateCompany } from "./partner-helpers.ts";
import { PASSWORD } from "./supplier-helpers.ts";

// UC-41 theo design/ui/dot-9-tai-khoan-thong-bao.md mục 7.

async function noOverflow(page: Page) {
  expect(await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)).toBeLessThanOrEqual(0);
}

test("T9-01 T9-02 T9-05 T9-06 T9-08 T9-09 T9-13 T9-14 T9-15 tài khoản cá nhân, đổi và đặt lại mật khẩu, chuông thông báo", async ({ page }, info) => {
  test.setTimeout(240_000);
  const shot = (name: string) => page.screenshot({ path: `test-results/shots/${info.project.name}-${name}.png`, fullPage: true });
  const email = await registerAndActivateCompany(page);
  const second = "MatKhauMoi456";
  const third = "DatLaiMoi789";
  await loginAs(page, email, PASSWORD, /\/company$/);

  await test.step("T9-01 T9-02 sửa họ tên, số điện thoại", async () => {
    await page.goto("/account");
    await expect(page.getByText(email)).toBeVisible();
    await page.getByLabel("Họ tên").fill("Lê Thị Thu");
    await page.getByLabel("Số điện thoại").fill("12345");
    await page.getByRole("button", { name: "Lưu", exact: true }).click();
    await expect(page.getByText("Vui lòng kiểm tra lại họ tên và số điện thoại.")).toBeVisible();
    await page.getByLabel("Số điện thoại").fill("0912 345 678");
    await page.getByRole("button", { name: "Lưu", exact: true }).click();
    await expect(page.getByText("Đã cập nhật thông tin cá nhân.")).toBeVisible();
    await noOverflow(page);
    await shot("account");
  });
  await test.step("T9-06 T9-05 đổi mật khẩu", async () => {
    await page.getByLabel("Mật khẩu hiện tại").fill("SaiMatKhau1");
    await page.getByLabel("Mật khẩu mới", { exact: true }).fill(second);
    await page.getByLabel("Nhập lại mật khẩu mới").fill(second);
    await page.getByRole("button", { name: "Đổi mật khẩu" }).click();
    await expect(page.getByRole("alert")).toHaveText("Mật khẩu hiện tại không đúng.");
    await page.getByLabel("Mật khẩu hiện tại").fill(PASSWORD);
    await page.getByRole("button", { name: "Đổi mật khẩu" }).click();
    await expect(page.getByText("Đã đổi mật khẩu.")).toBeVisible();
  });
  await test.step("T9-13 T9-14 T9-15 chuông thông báo", async () => {
    addNotification(email, "Bảng kê BK-2026-00001 của hợp đồng HĐ-2026-0001", "/company/statements");
    addNotification(email, "Đơn Trưa 26/11 đang được giao.", "/company/orders");
    await page.reload();
    const bell = page.getByRole("button", { name: "Thông báo, 2 chưa đọc" });
    await expect(bell).toBeVisible();
    await bell.click();
    await expect(page.getByRole("menuitem").first()).toContainText("Đơn Trưa 26/11 đang được giao.");
    await noOverflow(page);
    await shot("bell");
    await page.getByRole("menuitem", { name: /Đơn Trưa 26\/11/ }).click();
    await expect(page).toHaveURL(/\/company\/orders$/);
    await expect(page.getByRole("button", { name: "Thông báo, 1 chưa đọc" })).toBeVisible();
    await page.getByRole("button", { name: "Thông báo, 1 chưa đọc" }).click();
    await page.getByRole("button", { name: "Đánh dấu tất cả đã đọc" }).click();
    await page.keyboard.press("Escape");
    await expect(page.getByRole("button", { name: "Thông báo", exact: true })).toBeVisible();
  });
  await logout(page);

  await test.step("T9-08 T9-09 quên và đặt lại mật khẩu", async () => {
    await page.goto("/login");
    await page.getByRole("link", { name: "Quên mật khẩu" }).click();
    await expect(page.getByRole("heading", { name: "Quên mật khẩu" })).toBeVisible();
    await page.getByLabel("Email").fill(email);
    await noOverflow(page);
    await shot("forgot");
    await page.getByRole("button", { name: "Gửi hướng dẫn" }).click();
    await expect(page.getByText("Nếu email có tài khoản, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu.")).toBeVisible();
    await page.goto(`/reset-password?token=${latestActivationToken(email)}`);
    await page.getByLabel("Mật khẩu mới", { exact: true }).fill(third);
    await page.getByLabel("Nhập lại mật khẩu mới").fill(third);
    await noOverflow(page);
    await shot("reset");
    await page.getByRole("button", { name: "Đặt lại mật khẩu" }).click();
    await expect(page).toHaveURL(/\/login$/);
    await expect(page.getByText("Đặt lại mật khẩu thành công.")).toBeVisible();
    await loginAs(page, email, third, /\/company$/);
  });
});
