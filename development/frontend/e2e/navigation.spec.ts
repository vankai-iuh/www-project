import { expect, test } from "@playwright/test";
import { admin } from "./accounts.ts";

// Khung điều hướng (design/ui/khung-dieu-huong.md): điện thoại có thanh tab dưới cùng, máy tính có hàng tab trên.

test.beforeEach(async ({ page }) => {
  await page.goto("/login");
  await page.getByLabel("Email").fill(admin.email);
  await page.getByLabel("Mật khẩu").fill(admin.password);
  await page.getByRole("button", { name: "Đăng nhập" }).click();
  await expect(page).toHaveURL(/\/admin$/);
});

test("menu quản trị đúng chỗ theo cỡ màn hình và chuyển trang được", async ({ page, isMobile }) => {
  const menu = page.getByRole("navigation", { name: isMobile ? "Thanh tab" : "Menu" });
  const other = page.getByRole("navigation", { name: isMobile ? "Menu" : "Thanh tab" });
  await expect(menu).toBeVisible();
  await expect(other).toBeHidden();
  await expect(menu.getByRole("link")).toHaveCount(4);
  await expect(menu.getByRole("link", { name: "Thêm" })).toHaveCount(0);

  await menu.getByRole("link", { name: "Doanh nghiệp" }).click();
  await expect(page).toHaveURL(/\/admin\/companies$/);
  await expect(page.getByRole("heading", { name: "Doanh nghiệp", exact: true })).toBeVisible();

  await menu.getByRole("link", { name: "Tài khoản" }).click();
  await expect(page).toHaveURL(/\/account$/);
  await expect(page.getByRole("heading", { name: "Tài khoản" })).toBeVisible();
});

test("thanh tab không che nội dung cuối trang trên điện thoại", async ({ page, isMobile }) => {
  test.skip(!isMobile, "chỉ có trên điện thoại");
  await page.evaluate(() => window.scrollTo(0, document.body.scrollHeight));
  // Phần tử cuối của nội dung trang (dữ liệu thật thay đổi, nên không dựa vào một tên cố định).
  const lastLink = page.locator("main").locator("p, a, li").last();
  const tabBar = page.getByRole("navigation", { name: "Thanh tab" });
  const [linkBox, barBox] = [await lastLink.boundingBox(), await tabBar.boundingBox()];
  expect(linkBox!.y + linkBox!.height).toBeLessThanOrEqual(barBox!.y);
});

test("vai trò khác không vào được trang quản trị của vai trò khác", async ({ page }) => {
  await page.goto("/company");
  await expect(page).toHaveURL(/\/admin$/);
});
