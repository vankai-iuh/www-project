import { expect, test } from "@playwright/test";
import { createPublicSupplier, loginAs, open, openFilters, PASSWORD, registerAndActivateCompany, unique } from "./partner-helpers.ts";

// UC-12 theo design/ui/dot-4-hop-tac-nhan-vien.md mục 7. Tên nhà cung cấp duy nhất của lần chạy nên không phụ thuộc dữ liệu khác.

test("khách tìm theo tên, mở hồ sơ, bấm mời thì thấy câu 6b.2", async ({ page, request }) => {
  const name = `Bếp Tìm Kiếm ${unique()}`;
  await createPublicSupplier(page, request, name);

  await open(page, "/suppliers", "Tìm nhà cung cấp");
  await openFilters(page);
  await page.getByLabel("Tên nhà cung cấp").fill(name);
  await page.getByRole("button", { name: "Tìm", exact: true }).click();
  const card = page.getByRole("link", { name: new RegExp(name) });
  await expect(card).toContainText("Đã xác minh");
  await expect(card).toContainText("50 đến 500 suất");
  await expect(card).toContainText("Chưa có giá tham khảo");
  await card.click();

  await expect(page.getByRole("heading", { name: name }).first()).toBeVisible();
  await expect(page.getByText("Giá tham khảo. Giá chính thức theo bảng giá hai bên xác nhận.").first()).toBeVisible();
  await page.getByRole("button", { name: "Gửi lời mời hợp tác" }).click();
  await expect(page.getByText("Vui lòng đăng nhập hoặc đăng ký tài khoản doanh nghiệp để gửi lời mời.")).toBeVisible();
  await expect(page.getByRole("link", { name: "Đăng nhập" }).last()).toBeVisible();
  await expect(page.getByRole("link", { name: "Đăng ký doanh nghiệp" })).toBeVisible();
});

test("tìm không khớp thì hiện câu 4.1; hồ sơ không tồn tại hiện câu 6.1", async ({ page }) => {
  await open(page, "/suppliers", "Tìm nhà cung cấp");
  await openFilters(page);
  await page.getByLabel("Tên nhà cung cấp").fill(`khong-co-${unique()}`);
  await page.getByRole("button", { name: "Tìm", exact: true }).click();
  await expect(page.getByText("Không tìm thấy nhà cung cấp phù hợp. Hãy thử nới rộng bộ lọc.")).toBeVisible();

  await page.goto("/suppliers/999999999");
  await expect(page.getByText("Nhà cung cấp hiện không công khai.")).toBeVisible();
  await expect(page.getByRole("link", { name: "Quay lại tìm kiếm" }).first()).toBeVisible();
});

test("Admin doanh nghiệp thấy khu vực mặc định, tìm theo tên không dấu, /suppliers chuyển sang /company/suppliers", async ({ page, request }) => {
  const unaccented = unique();
  const name = `Bếp Không Dấu ${unaccented}`;
  await createPublicSupplier(page, request, name);
  const email = await registerAndActivateCompany(page);
  await loginAs(page, email, PASSWORD, /\/company$/);

  await open(page, "/suppliers", "Tìm nhà cung cấp");
  await expect(page).toHaveURL(/\/company\/suppliers$/);
  await openFilters(page);
  await expect(page.getByRole("combobox", { name: "Tỉnh/Thành phố" })).toHaveText("Thành phố Hồ Chí Minh");
  await expect(page.getByRole("combobox", { name: "Phường/Xã" })).toHaveText("Phường Tân Thuận");

  await openFilters(page);
  await page.getByLabel("Tên nhà cung cấp").fill(`bep khong dau ${unaccented}`);
  await page.getByRole("button", { name: "Tìm", exact: true }).click();
  await expect(page.getByRole("link", { name: new RegExp(name) })).toBeVisible();

  await openFilters(page);
  // Xóa khu vực thì tìm mọi khu vực (gửi wardId rỗng).
  await page.getByRole("button", { name: "Xóa khu vực" }).click();
  await page.getByRole("button", { name: "Tìm", exact: true }).click();
  await expect(page.getByRole("link", { name: new RegExp(name) })).toBeVisible();
});
