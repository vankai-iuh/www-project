import type { Page } from "@playwright/test";

/**
 * Chọn Tỉnh/Thành phố rồi Phường/Xã (dùng chung cho kịch bản đăng ký). Chọn mục bằng bàn phím: danh sách Phường/Xã
 * dài, ở cỡ điện thoại mục cần chọn có thể nằm dưới nút cuộn của Select, nên bấm chuột bị nút cuộn chặn.
 */
export async function pickLocation(page: Page, province = "Thành phố Hồ Chí Minh", ward = "Phường Tân Thuận") {
  for (const [label, name] of [["Tỉnh/Thành phố", province], ["Phường/Xã", ward]]) {
    await page.getByRole("combobox", { name: label }).click();
    const option = page.getByRole("option", { name, exact: true });
    await option.focus();
    await option.press("Enter");
  }
}
