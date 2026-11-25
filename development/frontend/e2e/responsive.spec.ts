import { expect, test, type Page } from "@playwright/test";
import { admin } from "./accounts.ts";
import { logout, open, openFilters, registerAndActivateCompany } from "./partner-helpers.ts";
import { login, PASSWORD, registerAndActivateSupplier, unique } from "./supplier-helpers.ts";

// Responsive: chạy ở cả hai project (desktop 1280 x 800, mobile 375 x 812). Không trang nào tràn ngang.

async function expectNoHorizontalOverflow(page: Page) {
  const overflow = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);
  expect(overflow).toBeLessThanOrEqual(0);
}

test("trang công khai không tràn ngang", async ({ page }) => {
  for (const path of ["/login", "/register", "/register/company", "/register/supplier", "/meal-types", "/forgot-password", "/suppliers", "/set-password?token=x"]) {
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

test("trang doanh nghiệp đợt 4 không tràn ngang; bộ lọc tìm nhà cung cấp mở được", async ({ page }) => {
  const email = await registerAndActivateCompany(page);
  await login(page, email, PASSWORD);
  await expect(page).toHaveURL(/\/company$/);
  for (const path of ["/company", "/company/suppliers", "/company/invitations", "/company/employees"]) {
    await page.goto(path);
    await expect(page.getByRole("heading").first()).toBeVisible();
    await expect(page.getByRole("button", { name: "Đăng xuất" })).toBeInViewport();
    await expectNoHorizontalOverflow(page);
  }
  await open(page, "/company/suppliers", "Tìm nhà cung cấp");
  await openFilters(page); // điện thoại: bộ lọc gập
  const search = page.getByRole("button", { name: "Tìm", exact: true });
  await search.scrollIntoViewIfNeeded(); // bộ lọc dài, nút ở cuối
  await expect(search).toBeInViewport();
});

test("trang nhà cung cấp đợt 4 không tràn ngang", async ({ page }) => {
  const email = await registerAndActivateSupplier(page, `Bếp Lời Mời Responsive ${unique()}`);
  await login(page, email, PASSWORD);
  await expect(page).toHaveURL(/\/supplier$/);
  for (const path of ["/supplier", "/supplier/invitations"]) {
    await page.goto(path);
    await expect(page.getByRole("heading").first()).toBeVisible();
    await expectNoHorizontalOverflow(page);
  }
});

test("trang bảng giá đợt 5 không tràn ngang", async ({ page }) => {
  const supplier = await registerAndActivateSupplier(page, `Bếp Bảng Giá Responsive ${unique()}`);
  await login(page, supplier, PASSWORD);
  await expect(page).toHaveURL(/\/supplier$/);
  for (const path of ["/supplier", "/supplier/template-prices", "/supplier/customers", "/supplier/contracts", "/supplier/contracts?tab=price-lists"]) {
    await page.goto(path);
    await expect(page.getByRole("heading").first()).toBeVisible();
    await expectNoHorizontalOverflow(page);
  }
  await logout(page);
  const company = await registerAndActivateCompany(page);
  await login(page, company, PASSWORD);
  await expect(page).toHaveURL(/\/company$/);
  for (const path of ["/company", "/company/partners", "/company/contracts", "/company/contracts?tab=price-lists"]) {
    await page.goto(path);
    await expect(page.getByRole("heading").first()).toBeVisible();
    await expectNoHorizontalOverflow(page);
  }
});
