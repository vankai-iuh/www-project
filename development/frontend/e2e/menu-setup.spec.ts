import { expect, test, type Page } from "@playwright/test";
import { confirmedContract } from "./menu-helpers.ts";
import { loginAs, PASSWORD } from "./partner-helpers.ts";

// UC-26, UC-27 theo design/ui/dot-6-ca-an-thuc-don.md mục 9.1, 9.2 (lượt 6a). Một chuỗi liền vì mỗi bước dựa vào bước trước.

const dialog = (page: Page) => page.getByRole("dialog");
const toast = (page: Page, text: string) => expect(page.getByText(text).first()).toBeVisible();

test("khung thực đơn: thêm, sửa, xóa ca; thêm, sửa, xóa thực đơn phục vụ", async ({ page, request }) => {
  test.setTimeout(300_000);
  const { supplierEmail, contractId } = await confirmedContract(page, request, "Bếp Khung");
  await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
  await page.goto(`/supplier/contracts/${contractId}`);
  await page.getByRole("link", { name: "Khung thực đơn" }).click();
  await expect(page.getByRole("heading", { name: "Khung thực đơn" })).toBeVisible();
  await expect(page.getByText("Hợp đồng chưa có ca nào. Bấm Thêm ca để bắt đầu.")).toBeVisible();

  await test.step("T6-05 T6-01 T6-04 thêm ca, giờ sai thứ tự bị chặn", async () => {
    await page.getByRole("button", { name: "Thêm ca" }).click();
    await dialog(page).getByRole("combobox", { name: "Loại bữa" }).click();
    await page.getByRole("option").first().click();
    // giờ mẫu của loại bữa thử nghiệm có thể khác Trưa: đặt rõ ngày mở, ngày đóng
    await dialog(page).getByRole("combobox", { name: "Ngày mở đặt món" }).click();
    await page.getByRole("option", { name: "Ngày hôm trước" }).click();
    await dialog(page).getByRole("combobox", { name: "Ngày đóng đặt món" }).click();
    await page.getByRole("option", { name: "Ngày phục vụ" }).click();
    await dialog(page).getByLabel("Giờ mở đặt món").fill("14:00");
    await dialog(page).getByLabel("Giờ đóng đặt món").fill("11:30");
    await dialog(page).getByLabel("Giờ giao dự kiến").fill("11:15");
    await dialog(page).getByRole("button", { name: "Lưu" }).click();
    await expect(dialog(page).getByText("Giờ mở đặt món phải trước giờ đóng, và giờ đóng phải trước giờ giao.")).toBeVisible();
    await dialog(page).getByLabel("Giờ đóng đặt món").fill("09:00");
    await dialog(page).getByRole("button", { name: "Lưu" }).click();
    await toast(page, "Ca chưa có thực đơn phục vụ nên chưa mở đặt món.");
    await expect(page.getByText("Mở 14:00 ngày hôm trước · Đóng 09:00 · Giao 11:15")).toBeVisible();
    // phạm vi chỉ có một loại bữa, đã có ca thì không còn nút Thêm ca (BR-26.2, 4.1)
    await expect(page.getByRole("button", { name: "Thêm ca" })).toHaveCount(0);
  });

  await test.step("T6-07 sửa giờ ca", async () => {
    await page.getByRole("button", { name: "Sửa giờ" }).click();
    await expect(dialog(page).getByText("Các tuần đã khởi tạo không đổi cho tới khi bạn dùng Cập nhật cấu hình mới nhất.")).toBeVisible();
    await dialog(page).getByLabel("Giờ giao dự kiến").fill("11:30");
    await dialog(page).getByRole("button", { name: "Lưu" }).click();
    await expect(page.getByText("Mở 14:00 ngày hôm trước · Đóng 09:00 · Giao 11:30")).toBeVisible();
  });

  await test.step("T6-13 thêm thực đơn phục vụ có món mặc định", async () => {
    await page.getByRole("link", { name: "Thêm thực đơn phục vụ" }).click();
    await page.getByRole("combobox", { name: "Gói" }).click();
    await page.getByRole("option", { name: /G00001 Suất thường · Gói có hiệu lực từ 15\/01\/2030/ }).click();
    await expect(page.getByLabel("Tên thực đơn phục vụ")).toHaveValue("Suất thường");
    await expect(page.getByLabel("Thứ Tư")).toBeDisabled();
    await page.getByRole("button", { name: "Lưu" }).click();
    await expect(page.getByText("Vui lòng chọn ít nhất một ngày áp dụng.")).toBeVisible();
    await page.getByLabel("Thứ Hai").check();
    await page.getByRole("combobox", { name: "Món mặn G00001" }).click();
    await page.getByRole("option", { name: "M00001 Gà kho gừng" }).click();
    await page.getByRole("button", { name: "Lưu" }).click();
    await toast(page, "Đã lưu thực đơn phục vụ Suất thường.");
    await expect(page.getByRole("heading", { name: "Khung thực đơn" })).toBeVisible();
    await expect(page.getByText("Ngày phục vụ của ca: Thứ Hai")).toBeVisible();
    await expect(page.getByText("Thứ Hai · Món mặc định 1/1")).toBeVisible();
  });

  await test.step("T6-12 mọi gói đã gắn trong ca", async () => {
    await page.getByRole("link", { name: "Thêm thực đơn phục vụ" }).click();
    await expect(page.getByText("Tất cả các gói đã có thực đơn phục vụ trong ca này.")).toBeVisible();
    await page.getByRole("button", { name: "Quay lại" }).click();
  });

  await test.step("T6-19 sửa rồi xóa thực đơn phục vụ", async () => {
    await page.getByRole("link", { name: /Suất thường/ }).click();
    await page.getByLabel("Tên thực đơn phục vụ").fill("Suất văn phòng");
    await page.getByLabel("Thứ Ba").check();
    await page.getByRole("button", { name: "Lưu" }).click();
    await expect(page.getByText("Ngày phục vụ của ca: Thứ Hai, Thứ Ba")).toBeVisible();
    await page.getByRole("link", { name: /Suất văn phòng/ }).click();
    await page.getByRole("button", { name: "Xóa" }).click();
    await dialog(page).getByRole("button", { name: "Xóa" }).click();
    await expect(page.getByText("Chưa có thực đơn phục vụ, ca chưa mở đặt món")).toBeVisible();
  });

  await test.step("T6-08 xóa ca", async () => {
    await page.getByRole("button", { name: "Xóa" }).click();
    await dialog(page).getByRole("button", { name: "Xóa" }).click();
    await expect(page.getByText("Hợp đồng chưa có ca nào. Bấm Thêm ca để bắt đầu.")).toBeVisible();
  });
});
