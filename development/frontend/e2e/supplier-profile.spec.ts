import { expect, test, type Page } from "@playwright/test";
import { admin } from "./accounts.ts";
import { ensureMealType, login, PASSWORD, registerAndActivateSupplier, unique } from "./supplier-helpers.ts";

// UC-11 theo design/ui/UC-11-ho-so-nha-cung-cap.md mục 7. Mỗi kịch bản đăng ký một nhà cung cấp mới.

test.beforeAll(async ({ request }) => {
  await ensureMealType(request, admin.email, admin.password);
});
async function newSupplier(page: Page, legalName: string) {
  const email = await registerAndActivateSupplier(page, legalName);
  await login(page, email, PASSWORD);
  await expect(page).toHaveURL(/\/supplier$/);
}

test("hồ sơ mới thấy bốn mục còn thiếu; điền đủ, lưu thì hết mục thiếu; xem trước hiện tên hiển thị", async ({ page }) => {
  await newSupplier(page, `Bếp Hồ Sơ ${unique()}`);
  await page.goto("/supplier/profile");
  await expect(page.getByRole("status")).toContainText("Còn thiếu: Tên hiển thị, Khu vực giao, Năng lực, Ca phục vụ.");

  // Lưu khi chưa đủ: câu 6.1 và câu riêng từng ô.
  await page.getByRole("button", { name: "Lưu", exact: true }).click();
  await expect(page.getByText("Vui lòng nhập đủ các thông tin bắt buộc của thẻ kết quả.")).toBeVisible();

  const displayName = `Bếp Kiểm Thử ${unique()}`;
  await page.getByLabel("Tên hiển thị").fill(displayName);
  await page.getByLabel("Năng lực tối thiểu").fill("50");
  await page.getByLabel("Năng lực tối đa").fill("500");

  // Khu vực giao: chọn tỉnh bằng bàn phím trên ô chọn gốc, rồi đánh dấu một phường theo tên.
  await page.getByRole("button", { name: "Chọn khu vực giao" }).click();
  const dialog = page.getByRole("dialog");
  await dialog.getByRole("combobox").selectOption("Thành phố Hồ Chí Minh");
  await dialog.getByRole("checkbox", { name: "Phường Tân Thuận", exact: true }).click();
  await dialog.getByRole("button", { name: "Xong", exact: true }).click();
  await expect(page.getByRole("list", { name: "Khu vực giao đã chọn" })).toContainText("Phường Tân Thuận");

  // Ca phục vụ: bật ca đầu tiên trong danh mục.
  await page.getByRole("button", { name: /^(Sáng|Trưa|Chiều|Tối)/ }).first().click();

  await page.getByRole("button", { name: "Xem trước" }).click();
  await expect(page.getByRole("dialog").getByText(displayName)).toBeVisible();
  await page.keyboard.press("Escape");

  await page.getByRole("button", { name: "Lưu", exact: true }).click();
  await expect(page.getByText("Đã cập nhật hồ sơ công khai.")).toBeVisible();
  await expect(page.getByText(/Còn thiếu:/)).toHaveCount(0);
});

test("tải giấy chứng nhận an toàn thực phẩm: ngày hết hạn không sau ngày cấp báo lỗi, đủ thì lưu", async ({ page }) => {
  await newSupplier(page, `Bếp Giấy ${unique()}`);
  await page.goto("/supplier/profile");
  await page.getByRole("button", { name: "Tải giấy chứng nhận" }).click();
  const dialog = page.getByRole("dialog");
  const pdf = { name: "attp.pdf", mimeType: "application/pdf", buffer: Buffer.from("%PDF-1.4\n%%EOF\n") };
  await dialog.locator("#file").setInputFiles(pdf);
  await dialog.getByLabel("Ngày cấp").fill("2026-06-01");
  await dialog.getByLabel("Ngày hết hạn").fill("2026-05-01");
  await dialog.getByRole("button", { name: "Lưu giấy chứng nhận" }).click();
  await expect(dialog.getByText("Ngày hết hạn phải sau ngày cấp.")).toBeVisible();
  await dialog.getByLabel("Ngày hết hạn").fill("2099-06-01");
  await dialog.getByRole("button", { name: "Lưu giấy chứng nhận" }).click();
  await expect(page.getByText("Đã cập nhật giấy chứng nhận an toàn thực phẩm.")).toBeVisible();
  await expect(page.getByText("Có chứng nhận ATTP")).toBeVisible();
});

test("quản trị từ chối, nhà cung cấp gửi xác minh lại và thấy trạng thái chờ xét", async ({ page }) => {
  const legalName = `Bếp Gửi Lại ${unique()}`;
  const email = await registerAndActivateSupplier(page, legalName);

  await login(page, admin.email, admin.password);
  await expect(page).toHaveURL(/\/admin$/);
  await page.goto("/admin/supplier-verifications");
  await page.getByRole("link", { name: new RegExp(legalName) }).click();
  await page.getByRole("button", { name: "Từ chối" }).click();
  await page.getByLabel("Lý do").fill("Thiếu trang 2 của giấy đăng ký kinh doanh.");
  await page.getByRole("button", { name: "Gửi yêu cầu bổ sung" }).click();
  await expect(page.getByText("Đã gửi yêu cầu bổ sung.")).toBeVisible();
  await page.getByRole("button", { name: "Đăng xuất" }).click();

  await login(page, email, PASSWORD);
  await expect(page).toHaveURL(/\/supplier$/);
  await expect(page.getByText("Cần bổ sung")).toBeVisible();
  await page.getByRole("link", { name: "Bổ sung thông tin pháp lý" }).click();
  await expect(page).toHaveURL(/\/supplier\/profile\/legal$/);
  await expect(page.getByText("Thiếu trang 2 của giấy đăng ký kinh doanh.")).toBeVisible();
  await page.getByRole("button", { name: "Gửi xác minh lại" }).click();
  await expect(page.getByText("Đã gửi lại hồ sơ xác minh.")).toBeVisible();
  await expect(page).toHaveURL(/\/supplier\/profile$/);
  await expect(page.getByText("Hồ sơ đang chờ quản trị nền tảng xác minh.")).toBeVisible();

  // Sau khi gửi lại, trang pháp lý chỉ đọc.
  await page.goto("/supplier/profile/legal");
  await expect(page.getByText("Muốn đổi tên pháp lý hoặc mã số thuế, vui lòng liên hệ quản trị nền tảng.")).toBeVisible();
});

// PNG 1x1 hợp lệ nhỏ nhất.
const PNG = Buffer.from("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==", "base64");

test("tải ảnh đại diện hiện ảnh; thêm rồi xóa một ảnh thực đơn mẫu", async ({ page }) => {
  await newSupplier(page, `Bếp Ảnh ${unique()}`);
  await page.goto("/supplier/profile");

  await page.getByLabel("Đổi ảnh").setInputFiles({ name: "logo.png", mimeType: "image/png", buffer: PNG });
  await expect(page.getByText("Đã cập nhật ảnh đại diện.")).toBeVisible();
  await expect(page.getByRole("img", { name: "Ảnh đại diện" })).toHaveAttribute("src", /^blob:/);

  await page.getByLabel("Thêm ảnh").setInputFiles({ name: "mon.png", mimeType: "image/png", buffer: PNG });
  const photo = page.getByRole("img", { name: "mon.png" });
  await expect(photo).toHaveAttribute("src", /^blob:/);
  await page.getByRole("button", { name: "Xóa ảnh mon.png" }).click();
  await expect(photo).toHaveCount(0);
});
