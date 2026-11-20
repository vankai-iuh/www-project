import { expect, test, type Page } from "@playwright/test";
import { admin } from "./accounts.ts";
import { login, PASSWORD, registerAndActivateSupplier, unique } from "./supplier-helpers.ts";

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
  for (const path of ["/admin", "/admin/supplier-verifications", "/admin/companies", "/account"]) {
    await page.goto(path);
    await expect(page.getByRole("button", { name: "Đăng xuất" })).toBeInViewport();
    await expectNoHorizontalOverflow(page);
  }
});

test("chi tiết xác minh nhà cung cấp không tràn ngang, hai nút bấm được", async ({ page }) => {
  const legalName = `Bếp Responsive ${unique()}`;
  await registerAndActivateSupplier(page, legalName);
  await login(page, admin.email, admin.password);
  await expect(page).toHaveURL(/\/admin$/);
  await page.goto("/admin/supplier-verifications");
  await page.getByRole("link", { name: new RegExp(legalName) }).click();
  await expect(page.getByRole("heading", { name: legalName })).toBeVisible();
  const verify = page.getByRole("button", { name: "Xác minh", exact: true });
  await verify.scrollIntoViewIfNeeded(); // điện thoại: hai nút ở cuối trang
  await expect(verify).toBeInViewport();
  await expect(page.getByRole("button", { name: "Từ chối" })).toBeEnabled();
  await expectNoHorizontalOverflow(page);
});

test("trang hồ sơ nhà cung cấp không tràn ngang, nút Lưu bấm được", async ({ page }) => {
  const email = await registerAndActivateSupplier(page, `Bếp Hồ Sơ Responsive ${unique()}`);
  await login(page, email, PASSWORD);
  await expect(page).toHaveURL(/\/supplier$/);
  for (const path of ["/supplier", "/supplier/profile", "/supplier/profile/legal", "/supplier/dishes", "/supplier/dishes?tab=categories", "/supplier/dishes?tab=structure-items", "/supplier/packages", "/supplier/packages/new"]) {
    await page.goto(path);
    await expect(page.getByRole("button", { name: "Đăng xuất" })).toBeInViewport();
    await expectNoHorizontalOverflow(page);
  }
  await page.goto("/supplier/profile");
  const save = page.getByRole("button", { name: "Lưu", exact: true });
  await save.scrollIntoViewIfNeeded();
  await expect(save).toBeInViewport();
});
