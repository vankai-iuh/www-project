import { expect, test } from "@playwright/test";
import { admin } from "./accounts.ts";
import { login, registerAndActivateSupplier, unique } from "./supplier-helpers.ts";

// UC-06 theo design/ui/UC-06-xac-minh-nha-cung-cap.md mục 6. Tìm theo tên pháp lý duy nhất của lần chạy,
// nên không phụ thuộc thứ tự hay dữ liệu khác trong CSDL.
async function openFromList(page: import("@playwright/test").Page, legalName: string) {
  await login(page, admin.email, admin.password);
  await expect(page).toHaveURL(/\/admin$/);
  await page.goto("/admin/supplier-verifications");
  await page.getByRole("link", { name: new RegExp(legalName) }).click();
  await expect(page.getByRole("heading", { name: legalName })).toBeVisible();
}

test("từ chối có lý do: bỏ trống báo lỗi, gửi xong nhà cung cấp rời danh sách", async ({ page }) => {
  const legalName = `Bếp Từ Chối ${unique()}`;
  await registerAndActivateSupplier(page, legalName);
  await openFromList(page, legalName);

  await page.getByRole("button", { name: "Từ chối" }).click();
  await page.getByRole("button", { name: "Gửi yêu cầu bổ sung" }).click();
  await expect(page.getByText("Vui lòng nhập lý do từ chối.")).toBeVisible();
  await page.getByLabel("Lý do").fill("Thiếu trang 2 của giấy đăng ký kinh doanh.");
  await page.getByRole("button", { name: "Gửi yêu cầu bổ sung" }).click();

  await expect(page.getByText("Đã gửi yêu cầu bổ sung.")).toBeVisible();
  await expect(page).toHaveURL(/\/admin\/supplier-verifications$/);
  await expect(page.getByRole("link", { name: new RegExp(legalName) })).toHaveCount(0);
});

test("xác minh qua hộp xác nhận: nhà cung cấp rời danh sách", async ({ page }) => {
  const legalName = `Bếp Xác Minh ${unique()}`;
  await registerAndActivateSupplier(page, legalName);
  await openFromList(page, legalName);

  await page.getByRole("button", { name: "Xác minh", exact: true }).click();
  await expect(page.getByText(`Xác minh ${legalName}? Nhà cung cấp sẽ hiện trên trang tìm kiếm.`)).toBeVisible();
  await page.getByRole("dialog").getByRole("button", { name: "Xác minh", exact: true }).click();

  await expect(page.getByText("Đã xác minh nhà cung cấp.")).toBeVisible();
  await expect(page).toHaveURL(/\/admin\/supplier-verifications$/);
  await expect(page.getByRole("link", { name: new RegExp(legalName) })).toHaveCount(0);
});

// Chromium chạy ẩn không có trình xem PDF nên tải file thay vì hiện ở tab: kiểm tab mới được mở và file trả về là PDF
// (trên trình duyệt thật tab hiện PDF qua địa chỉ blob:, QA đã thử tay 20/11/2026).
test("Xem file mở tab mới và tải giấy chứng nhận dạng PDF", async ({ page }) => {
  const legalName = `Bếp Xem File ${unique()}`;
  await registerAndActivateSupplier(page, legalName);
  await openFromList(page, legalName);
  const popup = page.waitForEvent("popup");
  const file = page.waitForResponse((r) => r.url().includes("/business-license"));
  await page.getByRole("button", { name: "Xem file" }).first().click();
  await popup;
  const response = await file;
  expect(response.status()).toBe(200);
  expect(response.headers()["content-type"]).toContain("application/pdf");
});
