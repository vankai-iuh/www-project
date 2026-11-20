import { expect, test, type Page } from "@playwright/test";
import { pickLocation } from "./address.ts";
import { latestActivationToken } from "./db.ts";

// UC-02 theo design/ui/UC-02-dang-ky-nha-cung-cap.md mục 6. Mỗi lần chạy tạo mã số thuế, email mới.
const unique = () => `${Date.now()}${Math.floor(Math.random() * 1000)}`;
const newTaxCode = () => `08${unique().slice(-8)}`;
const PASSWORD = "MatKhau123";
const pdf = { name: "gpkd.pdf", mimeType: "application/pdf", buffer: Buffer.from("%PDF-1.4\n1 0 obj\n<<>>\nendobj\ntrailer\n<<>>\n%%EOF\n") };
// Ô file có role button trong Chromium, nên lấy nút gửi theo tên đúng hoàn toàn.
const submitButton = (page: Page) => page.getByRole("button", { name: "Đăng ký", exact: true });

async function fillSupplierForm(page: Page, taxCode: string, email: string) {
  await page.getByLabel("Tên pháp lý").fill("Công ty TNHH Bếp Kiểm Thử E2E");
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

test("đăng ký, kích hoạt, trang đăng nhập hiện câu chờ xác minh, đăng nhập vào trang nhà cung cấp", async ({ page }) => {
  const email = `e2e+${unique()}@example.test`;
  await page.goto("/register");
  await page.getByRole("link", { name: /Nhà cung cấp/ }).click();
  await expect(page).toHaveURL(/\/register\/supplier$/);

  await fillSupplierForm(page, newTaxCode(), email);
  await expect(page.getByRole("status")).toHaveText("Vui lòng kiểm tra email để kích hoạt tài khoản.");

  await page.goto(`/activate?token=${latestActivationToken(email)}`);
  await expect(page).toHaveURL(/\/login$/);
  await expect(page.getByRole("status")).toHaveText(
    "Tài khoản đang chờ xác minh. Bạn có thể chuẩn bị hồ sơ, ngân hàng món và gói suất trong lúc chờ.",
  );

  await page.getByLabel("Email").fill(email);
  await page.getByLabel("Mật khẩu").fill(PASSWORD);
  await page.getByRole("button", { name: "Đăng nhập" }).click();
  await expect(page).toHaveURL(/\/supplier$/);
});

test("mã số thuế đang chờ kích hoạt: câu 4.6 có nút gửi lại link", async ({ page }) => {
  const taxCode = newTaxCode();
  await page.goto("/register/supplier");
  await fillSupplierForm(page, taxCode, `e2e+${unique()}@example.test`);
  await expect(page.getByRole("status")).toBeVisible();

  await page.goto("/register/supplier");
  await fillSupplierForm(page, taxCode, `e2e+${unique()}@example.test`);
  const alert = page.getByRole("alert");
  await expect(alert).toContainText(/Mã số thuế đang chờ kích hoạt\. Link kích hoạt đã gửi tới e\*\*\*@example\.test\./);
  await alert.getByRole("button", { name: "Gửi lại link" }).click();
  await expect(page.getByText("Đã gửi lại email kích hoạt.")).toBeVisible();
});

test("mã số thuế đã đăng ký cho doanh nghiệp vẫn đăng ký được nhà cung cấp", async ({ page }) => {
  const taxCode = newTaxCode();
  await page.goto("/register/company");
  await page.getByLabel("Tên pháp lý").fill("Công ty TNHH Hai Vai");
  await page.getByLabel("Mã số thuế").fill(taxCode);
  await page.getByLabel("Số nhà và đường").fill("12 Tân Thuận Đông");
  await pickLocation(page);
  await page.getByLabel("Quy mô nhân sự").fill("80");
  await page.getByLabel("Họ tên").fill("Nguyễn Thị Lan");
  await page.getByLabel("Email").fill(`e2e+${unique()}@example.test`);
  await page.getByLabel("Số điện thoại").fill("0909 123 456");
  await page.getByLabel("Mật khẩu").fill(PASSWORD);
  await submitButton(page).click();
  await expect(page.getByRole("status")).toBeVisible();

  await page.goto("/register/supplier");
  await fillSupplierForm(page, taxCode, `e2e+${unique()}@example.test`);
  await expect(page.getByRole("status")).toHaveText("Vui lòng kiểm tra email để kích hoạt tài khoản.");
});

test("thiếu giấy đăng ký kinh doanh và file sai loại báo lỗi ngay", async ({ page }) => {
  await page.goto("/register/supplier");
  await submitButton(page).click();
  await expect(page.getByText("Vui lòng đính kèm giấy chứng nhận đăng ký kinh doanh.")).toBeVisible();
  await page.locator("#businessLicense").setInputFiles({ name: "x.exe", mimeType: "application/octet-stream", buffer: Buffer.from("x") });
  await expect(page.getByText("Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB.")).toBeVisible();
});
