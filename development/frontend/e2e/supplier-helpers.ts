import { type Page } from "@playwright/test";
import { pickLocation } from "./address.ts";
import { latestActivationToken } from "./db.ts";

// Dùng chung cho các kịch bản có tạo nhà cung cấp (UC-02, UC-06). Mỗi lần chạy tạo mã số thuế, email mới.
export const unique = () => `${Date.now()}${Math.floor(Math.random() * 1000)}`;
export const newTaxCode = () => `08${unique().slice(-8)}`;
export const PASSWORD = "MatKhau123";
const pdf = { name: "gpkd.pdf", mimeType: "application/pdf", buffer: Buffer.from("%PDF-1.4\n1 0 obj\n<<>>\nendobj\ntrailer\n<<>>\n%%EOF\n") };
// Ô file có role button trong Chromium, nên lấy nút gửi theo tên đúng hoàn toàn.
export const submitButton = (page: Page) => page.getByRole("button", { name: "Đăng ký", exact: true });

export async function fillSupplierForm(page: Page, taxCode: string, email: string, legalName = "Công ty TNHH Bếp Kiểm Thử E2E") {
  await page.getByLabel("Tên pháp lý").fill(legalName);
  await page.getByLabel("Mã số thuế").fill(taxCode);
  await page.getByLabel("Số nhà và đường").fill("12 Tân Thuận Đông");
  await pickLocation(page);
  await page.getByLabel("Họ tên").fill("Trần Văn Bếp");
  await page.getByLabel("Email").fill(email);
  await page.getByLabel("Số điện thoại").fill("0909 123 456");
  await page.getByLabel("Mật khẩu").fill(PASSWORD);
  await page.locator("#businessLicense").setInputFiles(pdf);
  await submitButton(page).click();
}

/** Đăng ký rồi kích hoạt một nhà cung cấp mới (trạng thái chờ xác minh), trả về tên pháp lý duy nhất. */
export async function registerAndActivateSupplier(page: Page, legalName: string) {
  const email = `e2e+${unique()}@example.test`;
  await page.goto("/register/supplier");
  await fillSupplierForm(page, newTaxCode(), email, legalName);
  await page.getByRole("status").waitFor();
  await page.goto(`/activate?token=${latestActivationToken(email)}`);
  await page.waitForURL(/\/login$/);
}

export async function login(page: Page, email: string, password: string) {
  await page.goto("/login");
  await page.getByLabel("Email").fill(email);
  await page.getByLabel("Mật khẩu").fill(password);
  await page.getByRole("button", { name: "Đăng nhập" }).click();
}
