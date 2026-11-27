import { expect, test, type Page } from "@playwright/test";
import { admin } from "./accounts.ts";
import { pickLocation } from "./address.ts";
import { latestActivationToken } from "./db.ts";

// UC-01 theo design/ui/UC-01-dang-ky-doanh-nghiep.md mục 2. Mỗi lần chạy tạo mã số thuế, email mới.
const unique = () => `${Date.now()}${Math.floor(Math.random() * 1000)}`;
const newTaxCode = () => `09${unique().slice(-8)}`;
const PASSWORD = "MatKhau123";

async function fillCompanyForm(page: Page, taxCode: string, email: string) {
  await page.getByLabel("Tên pháp lý").fill("Công ty TNHH Kiểm thử E2E");
  await page.getByLabel("Mã số thuế").fill(`${taxCode.slice(0, 4)} ${taxCode.slice(4)}`);
  await page.getByLabel("Số nhà và đường").fill("12 Tân Thuận Đông");
  await pickLocation(page);
  await page.getByLabel("Quy mô nhân sự").fill("80");
  await page.getByLabel("Họ tên").fill("Nguyễn Thị Lan");
  await page.getByLabel("Email").fill(email);
  await page.getByLabel("Số điện thoại").fill("0909 123 456");
  await page.getByLabel("Mật khẩu").fill(PASSWORD);
  await page.getByRole("button", { name: "Đăng ký" }).click();
}

test("đăng ký, kích hoạt bằng link trong email, đăng nhập vào trang doanh nghiệp", async ({ page }) => {
  const email = `e2e+${unique()}@example.test`;
  await page.goto("/login");
  await page.getByRole("main").getByRole("link", { name: "Đăng ký" }).click();
  await page.getByRole("link", { name: /Dành cho công ty/ }).click();
  await expect(page).toHaveURL(/\/register\/company$/);

  await fillCompanyForm(page, newTaxCode(), email);
  await expect(page.getByRole("status")).toHaveText("Vui lòng kiểm tra email để kích hoạt tài khoản.");
  // Email vừa gửi nên nút đếm ngược 60 giây trước khi cho gửi lại.
  await expect(page.getByRole("button", { name: /Gửi lại email kích hoạt \(\d+ giây\)/ })).toBeDisabled();

  await page.goto(`/activate?token=${latestActivationToken(email)}`);
  await expect(page).toHaveURL(/\/login$/);
  await expect(page.getByRole("status")).toHaveText("Kích hoạt tài khoản thành công.");

  await page.getByLabel("Email").fill(email);
  await page.getByLabel("Mật khẩu").fill(PASSWORD);
  await page.getByRole("button", { name: "Đăng nhập" }).click();
  await expect(page).toHaveURL(/\/company$/);
});

test("mã số thuế đang chờ kích hoạt: câu 4.4 có email đã che; gửi lại trong vòng 60 giây bị chặn và nút đếm ngược", async ({ page }) => {
  const taxCode = newTaxCode();
  await page.goto("/register/company");
  await fillCompanyForm(page, taxCode, `e2e+${unique()}@example.test`);
  await expect(page.getByRole("status")).toBeVisible();

  await page.goto("/register/company");
  await fillCompanyForm(page, taxCode, `e2e+${unique()}@example.test`);
  const alert = page.getByRole("alert");
  await expect(alert).toContainText(/Mã số thuế đang chờ kích hoạt\. Link kích hoạt đã gửi tới e\*\*\*@example\.test\./);
  await alert.getByRole("button", { name: "Gửi lại link" }).click();
  await expect(page.getByText(/Vui lòng đợi \d+ giây rồi gửi lại\./)).toBeVisible();
  await expect(alert.getByRole("button", { name: /Gửi lại link \(\d+ giây\)/ })).toBeDisabled();
});

test("email đã có tài khoản: câu 4.3 dưới ô Email", async ({ page }) => {
  await page.goto("/register/company");
  await fillCompanyForm(page, newTaxCode(), admin.email);
  await expect(page.getByText("Email đã được sử dụng.")).toBeVisible();
  await expect(page.getByLabel("Email")).toHaveAttribute("aria-invalid", "true");
});

test("link sai hoặc đã dùng: câu 7.1", async ({ page }) => {
  await page.goto("/activate?token=khong-hop-le");
  await expect(page.getByRole("alert")).toHaveText("Link kích hoạt không còn hiệu lực.");
  await expect(page.getByRole("button", { name: "Gửi lại email kích hoạt" })).toHaveCount(0);
});
