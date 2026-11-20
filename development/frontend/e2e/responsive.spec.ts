import { expect, test, type Page } from "@playwright/test";
import { admin } from "./accounts.ts";

// Responsive: chạy ở cả hai project (desktop 1280 x 800, mobile 375 x 812). Không trang nào tràn ngang.

async function expectNoHorizontalOverflow(page: Page) {
  const overflow = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);
  expect(overflow).toBeLessThanOrEqual(0);
}

test("trang công khai không tràn ngang", async ({ page }) => {
  for (const path of ["/login", "/register", "/register/company", "/register/supplier", "/meal-types", "/forgot-password"]) {
    await page.goto(path);
    // Không dùng waitForLoadState("networkidle"): Vite dev giữ kết nối HMR nên mạng không bao giờ rảnh.
    await expect(page.getByRole("heading").first()).toBeVisible();
    await expectNoHorizontalOverflow(page);
  }
});

test("trang sau đăng nhập không tràn ngang, nút Đăng xuất bấm được", async ({ page }) => {
  await page.goto("/login");
  await page.getByLabel("Email").fill(admin.email);
  await page.getByLabel("Mật khẩu").fill(admin.password);
  await page.getByRole("button", { name: "Đăng nhập" }).click();
  await expect(page).toHaveURL(/\/admin$/); // chờ đăng nhập xong trước khi chuyển trang
  for (const path of ["/admin", "/admin/companies", "/account"]) {
    await page.goto(path);
    await expect(page.getByRole("button", { name: "Đăng xuất" })).toBeInViewport();
    await expectNoHorizontalOverflow(page);
  }
});
