import { expect, test, type Page } from "@playwright/test";
import { login, PASSWORD, registerAndActivateSupplier, unique } from "./supplier-helpers.ts";

// UC-25 theo design/ui/UC-25-ngan-hang-mon.md mục 7. Mỗi kịch bản đăng ký một nhà cung cấp mới (không cần xác minh).

async function newSupplier(page: Page) {
  const email = await registerAndActivateSupplier(page, `Bếp Ngân Hàng Món ${unique()}`);
  await login(page, email, PASSWORD);
  await expect(page).toHaveURL(/\/supplier$/);
  await page.goto("/supplier/dishes");
  // Chờ trang tải xong: goto tiếp khi refresh token đang chạy sẽ bị đá về trang đăng nhập.
  await expect(page.getByRole("heading", { name: "Ngân hàng món" })).toBeVisible();
}

async function addDish(page: Page, name: string, category?: string) {
  await page.getByRole("button", { name: "Thêm món" }).click();
  const dialog = page.getByRole("dialog");
  await expect(dialog.getByText("Mã món được cấp khi lưu.")).toBeVisible();
  await dialog.getByLabel("Tên món").fill(name);
  if (category) await dialog.getByRole("checkbox", { name: category, exact: true }).click();
  await dialog.getByRole("button", { name: "Lưu" }).click();
  return dialog;
}

test("nhà cung cấp mới thấy tám nhóm mặc định, thêm nhóm trùng tên ra câu 3e.2.1", async ({ page }) => {
  await newSupplier(page);
  await page.goto("/supplier/dishes?tab=categories");
  await expect(page.getByRole("main").getByRole("listitem")).toHaveCount(8);
  await expect(page.getByText("Món mặn", { exact: true })).toBeVisible();
  await page.getByRole("button", { name: "Thêm nhóm món" }).click();
  await page.getByLabel("Tên", { exact: true }).fill("Món khác");
  await page.getByRole("button", { name: "Lưu" }).click();
  await expect(page.getByText("Đã thêm nhóm món Món khác.")).toBeVisible();
  await page.getByRole("button", { name: "Thêm nhóm món" }).click();
  await page.getByLabel("Tên", { exact: true }).fill("MÓN KHÁC");
  await page.getByRole("button", { name: "Lưu" }).click();
  await expect(page.getByText("Tên nhóm món đã tồn tại.")).toBeVisible();
});

test("thêm món có nhóm Món mặn, mã do hệ thống cấp theo thứ tự, lọc theo nhóm", async ({ page }) => {
  await newSupplier(page);
  await expect(page.getByText("Chưa có món nào. Bấm Thêm món để bắt đầu.")).toBeVisible();
  await addDish(page, "Gà kho gừng", "Món mặn");
  await expect(page.getByText("Đã thêm món Gà kho gừng (M00001).")).toBeVisible();
  await expect(page.getByText("Gà kho gừng", { exact: true })).toBeVisible();

  await page.getByRole("combobox", { name: "Nhóm món" }).click();
  await page.getByRole("option", { name: "Món chay" }).click();
  await expect(page.getByText("Không có món phù hợp với bộ lọc.")).toBeVisible();
  await page.getByRole("combobox", { name: "Nhóm món" }).click();
  await page.getByRole("option", { name: "Món mặn" }).click();
  await expect(page.getByText("Gà kho gừng", { exact: true })).toBeVisible();

  // Món thứ hai nhận số kế tiếp; khi sửa, mã hiện chỉ đọc.
  await addDish(page, "Cá kho tộ", "Món mặn");
  await expect(page.getByText("Đã thêm món Cá kho tộ (M00002).")).toBeVisible();
  await page.getByRole("button", { name: "Sửa món Cá kho tộ" }).click();
  await expect(page.getByRole("dialog").getByLabel("Mã món")).toHaveValue("M00002");
  await expect(page.getByRole("dialog").getByLabel("Mã món")).toHaveAttribute("readonly", "");
});

test("ngừng sử dụng rồi dùng lại, rồi xóa món", async ({ page }) => {
  await newSupplier(page);
  await addDish(page, "Canh chua", "Canh");
  await expect(page.getByText("Đã thêm món Canh chua (M00001).")).toBeVisible();
  await page.getByRole("button", { name: "Ngừng sử dụng món Canh chua" }).click();
  await expect(page.getByText("Đã ngừng sử dụng món Canh chua.")).toBeVisible();
  await page.getByRole("button", { name: "Dùng lại món Canh chua" }).click();
  await expect(page.getByText("Đã dùng lại món Canh chua.")).toBeVisible();
  await page.getByRole("button", { name: "Xóa món Canh chua" }).click();
  await expect(page.getByText("Xóa món Canh chua (M00001)? Thao tác này không hoàn tác được.")).toBeVisible();
  await page.getByRole("dialog").getByRole("button", { name: "Xóa", exact: true }).click();
  await expect(page.getByText("Đã xóa món Canh chua (M00001).")).toBeVisible();
});

test("ngừng dùng một nhóm thì nhóm không còn trong hộp thoại thêm món", async ({ page }) => {
  await newSupplier(page);
  await page.goto("/supplier/dishes?tab=categories");
  await page.getByRole("button", { name: "Ngừng dùng nhóm món Tráng miệng" }).click();
  await expect(page.getByText("Đã ngừng dùng nhóm món Tráng miệng.")).toBeVisible();
  await page.getByRole("tab", { name: "Món", exact: true }).click();
  await page.getByRole("button", { name: "Thêm món" }).click();
  await expect(page.getByRole("checkbox", { name: "Tráng miệng", exact: true })).toHaveCount(0);
  await expect(page.getByRole("checkbox", { name: "Món mặn" })).toBeVisible();
});

test("mã món không đè ô tên món", async ({ page, isMobile }) => {
  test.skip(isMobile, "Chỉ kiểm bố cục lưới thẻ ở máy tính");
  await newSupplier(page);
  await addDish(page, "Món mã dài", "Món mặn");
  await expect(page.getByText("Đã thêm món Món mã dài (M00001).")).toBeVisible();
  const code = await page.getByText("M00001", { exact: true }).boundingBox();
  const name = await page.getByText("Món mã dài", { exact: true }).boundingBox();
  // Thẻ món (he-thong-giao-dien.md mục 9): mã nằm trên ảnh, tên ở dưới; hai ô không giao nhau.
  const apart = code!.y + code!.height <= name!.y || code!.x + code!.width <= name!.x;
  expect(apart).toBe(true);
  // Ba nút thao tác nằm một hàng.
  const edit = await page.getByRole("button", { name: "Sửa món Món mã dài" }).boundingBox();
  const del = await page.getByRole("button", { name: "Xóa món Món mã dài" }).boundingBox();
  expect(Math.abs(edit!.y - del!.y)).toBeLessThan(4);
});
