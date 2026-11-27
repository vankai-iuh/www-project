import { expect, test, type Page } from "@playwright/test";
import { admin } from "./accounts.ts";

// Cổng thông tin cho khách và màn hình quản trị nội dung (design/ui/cong-thong-tin-khach.md mục 3 đến 5, 10).

async function noOverflow(page: Page) {
  expect(await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)).toBeLessThanOrEqual(0);
}

/** Điện thoại: liên kết điều hướng nằm trong menu trượt. */
async function goVia(page: Page, isMobile: boolean, name: string) {
  if (isMobile) await page.getByRole("button", { name: "Mở menu" }).click();
  await page.getByRole("navigation", { name: "Điều hướng chính" }).getByRole("link", { name, exact: true }).click();
}

test("khách mở trang chủ, đi tới hai trang giới thiệu, tìm nhanh sang trang tìm kiếm", async ({ page, isMobile }) => {
  await page.goto("/");
  await expect(page.getByRole("heading", { level: 1 })).toBeVisible();
  await expect(page.getByRole("heading", { name: "Cách nền tảng vận hành" })).toBeVisible();
  await expect(page.getByRole("heading", { name: "Câu hỏi thường gặp" })).toBeVisible();
  await page.getByText("Giá trên hồ sơ nhà cung cấp có phải giá chính thức không?").click();
  await expect(page.getByText(/giá chính thức theo bảng giá hai bên xác nhận/)).toBeVisible();
  await noOverflow(page);

  await goVia(page, isMobile, "Doanh nghiệp");
  await expect(page).toHaveURL(/\/for-companies$/);
  await expect(page.getByRole("heading", { name: "Dành cho doanh nghiệp", level: 1 })).toBeVisible();
  await expect(page.getByRole("heading", { name: "Các bước của doanh nghiệp" })).toBeVisible();
  await noOverflow(page);

  await goVia(page, isMobile, "Nhà cung cấp");
  await expect(page.getByRole("heading", { name: "Dành cho nhà cung cấp", level: 1 })).toBeVisible();
  await page.getByRole("main").getByRole("link", { name: "Đăng ký nhà cung cấp" }).first().click();
  await expect(page).toHaveURL(/\/register\/supplier$/);

  await page.goto("/");
  const quick = page.getByRole("form", { name: "Tìm nhanh nhà cung cấp" });
  await quick.getByLabel("Tên nhà cung cấp").fill("Phúc Lộc");
  await quick.getByRole("button", { name: "Tìm" }).click();
  await expect(page).toHaveURL(/\/suppliers\?q=Ph%C3%BAc\+L%E1%BB%99c$/);
  await expect(page.getByRole("heading", { name: "Tìm nhà cung cấp" })).toBeVisible();
  await expect(page.getByLabel("Tên nhà cung cấp")).toHaveValue("Phúc Lộc");
});

test("quản trị sửa tiêu đề trang chủ, khách thấy ngay; trả lại nội dung cũ", async ({ page, browser }) => {
  test.setTimeout(90_000);
  await page.goto("/login");
  await page.getByLabel("Email").fill(admin.email);
  await page.getByLabel("Mật khẩu").fill(admin.password);
  await page.getByRole("button", { name: "Đăng nhập" }).click();
  await expect(page).toHaveURL(/\/admin$/);

  await page.goto("/admin/portal-content");
  await expect(page.getByRole("heading", { name: "Trang giới thiệu" })).toBeVisible();
  const title = page.getByLabel("Tiêu đề", { exact: true });
  const original = await title.inputValue();
  const changed = `Suất ăn doanh nghiệp E2E ${Date.now()}`;
  await noOverflow(page);

  await title.fill("");
  await page.getByRole("button", { name: "Lưu" }).click();
  await expect(page.getByText("Vui lòng nhập nội dung.")).toBeVisible();

  await title.fill(changed);
  await page.getByRole("button", { name: "Lưu" }).click();
  await expect(page.getByText("Đã lưu nội dung trang giới thiệu.")).toBeVisible();

  const guest = await browser.newPage();
  await guest.goto("/");
  await expect(guest.getByRole("heading", { name: changed, level: 1 })).toBeVisible();
  await guest.close();

  await page.getByLabel("Tiêu đề", { exact: true }).fill(original);
  await page.getByRole("button", { name: "Lưu" }).click();
  await expect(page.getByText("Đã lưu nội dung trang giới thiệu.").last()).toBeVisible();
});
