import { expect, test, type Page } from "@playwright/test";
import { admin } from "./accounts.ts";

// UC-03 theo design/ui/UC-03-dang-nhap.md mục 2.

async function fillLogin(page: Page, email: string, password: string) {
  await page.getByLabel("Email").fill(email);
  await page.getByLabel("Mật khẩu").fill(password);
  await page.getByRole("button", { name: "Đăng nhập" }).click();
}

test("chưa đăng nhập mở trang quản trị thì về trang đăng nhập", async ({ page }) => {
  await page.goto("/admin");
  await expect(page).toHaveURL(/\/login$/);
  await expect(page.getByRole("button", { name: "Đăng nhập" })).toBeVisible();
});

test("bỏ trống thì báo ngay tại trình duyệt", async ({ page }) => {
  await page.goto("/login");
  await page.getByRole("button", { name: "Đăng nhập" }).click();
  await expect(page.getByText("Vui lòng nhập email.")).toBeVisible();
  await expect(page.getByText("Vui lòng nhập mật khẩu.")).toBeVisible();
});

test("sai mật khẩu, rồi đăng nhập đúng, tải lại vẫn giữ phiên, đăng xuất", async ({ page }) => {
  await page.goto("/login");
  await fillLogin(page, admin.email, "sai-mat-khau");
  await expect(page.getByRole("alert")).toHaveText("Email hoặc mật khẩu không đúng.");

  await fillLogin(page, admin.email, admin.password);
  await expect(page).toHaveURL(/\/admin$/);
  await expect(page.getByRole("heading", { name: "Trang quản trị" })).toBeVisible();

  await page.reload();
  await expect(page).toHaveURL(/\/admin$/);
  await expect(page.getByRole("heading", { name: "Trang quản trị" })).toBeVisible();

  await page.getByRole("button", { name: "Đăng xuất" }).click();
  await expect(page).toHaveURL(/\/login$/);
  await expect(page.getByRole("status")).toHaveText("Bạn đã đăng xuất.");

  await page.goto("/admin");
  await expect(page).toHaveURL(/\/login$/);
});

test("liên kết Quên mật khẩu chuyển sang trang của UC-41", async ({ page }) => {
  await page.goto("/login");
  await page.getByRole("link", { name: "Quên mật khẩu" }).click();
  await expect(page).toHaveURL(/\/forgot-password$/);
});
