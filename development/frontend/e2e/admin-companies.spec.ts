import { expect, test, type Page } from "@playwright/test";
import { admin } from "./accounts.ts";
import { loginAs, logout, PASSWORD, registerAndActivateCompany, unique } from "./partner-helpers.ts";
import { login } from "./supplier-helpers.ts";

// UC-42 theo design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md mục 5, 7 (lượt 9c). Doanh nghiệp mới đăng ký nên không có hợp đồng;
// chạy ở cả hai project nên kèm kiểm không tràn ngang và ảnh chụp (T9-74).

async function noOverflow(page: Page) {
  expect(await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)).toBeLessThanOrEqual(0);
}

async function openCompany(page: Page, legalName: string) {
  await loginAs(page, admin.email, admin.password, /\/admin$/);
  await page.goto("/admin/companies");
  await expect(page.getByRole("heading", { name: "Doanh nghiệp", exact: true })).toBeVisible();
  await page.getByLabel("Tên hoặc mã số thuế").fill(legalName.toLowerCase());
  await page.getByRole("button", { name: "Tìm" }).click();
  await expect(page).toHaveURL(/\?q=/);
  await expect(page.getByRole("link", { name: legalName })).toHaveCount(1);
}

test("T9-50 T9-51 T9-54 T9-55 T9-74 quản trị tìm, khóa rồi mở khóa doanh nghiệp; Admin doanh nghiệp bị chặn đăng nhập khi khóa", async ({ page }, info) => {
  test.setTimeout(180_000);
  const legalName = `Công ty Khóa Thử ${unique()}`;
  const email = await registerAndActivateCompany(page, legalName);
  const shot = (name: string) => page.screenshot({ path: `test-results/shots/${info.project.name}-${name}.png`, fullPage: true });

  await openCompany(page, legalName);
  await noOverflow(page);
  await shot("admin-companies");
  await page.getByRole("link", { name: legalName }).click();
  await expect(page.getByRole("heading", { name: legalName })).toBeVisible();
  await expect(page.getByText("Không có hợp đồng chưa kết thúc.")).toBeVisible();
  await expect(page.getByText(email)).toBeVisible();
  await noOverflow(page);
  await shot("admin-company-detail");

  await page.getByRole("button", { name: "Khóa doanh nghiệp" }).click();
  const dialog = page.getByRole("dialog");
  await dialog.getByRole("button", { name: "Khóa doanh nghiệp" }).click();
  await expect(dialog.getByText("Vui lòng nhập lý do khóa.")).toBeVisible();
  await dialog.getByLabel("Lý do").fill("Đăng ký giả mạo, trùng mã số thuế với doanh nghiệp đã xác minh");
  await shot("admin-company-lock-dialog");
  await dialog.getByRole("button", { name: "Khóa doanh nghiệp" }).click();
  await expect(page.getByText(`Đã khóa doanh nghiệp ${legalName}.`)).toBeVisible();
  await expect(page.getByText("Đã khóa", { exact: true })).toBeVisible();
  await expect(page.getByText("Lý do: Đăng ký giả mạo, trùng mã số thuế với doanh nghiệp đã xác minh")).toBeVisible();
  await expect(page.getByRole("button", { name: "Mở khóa" })).toBeVisible();

  await logout(page);
  await login(page, email, PASSWORD);
  await expect(page.getByText("Tài khoản của tổ chức đã bị khóa. Vui lòng liên hệ quản trị nền tảng.")).toBeVisible();

  await page.goto("/login");
  await openCompany(page, legalName);
  await page.getByRole("link", { name: legalName }).click();
  await page.getByRole("button", { name: "Mở khóa" }).click();
  await page.getByRole("dialog").getByLabel("Lý do").fill("Đã xác minh lại quyền sở hữu mã số thuế");
  await page.getByRole("dialog").getByRole("button", { name: "Mở khóa" }).click();
  await expect(page.getByText(`Đã mở khóa doanh nghiệp ${legalName}.`)).toBeVisible();
  await expect(page.getByText("Đang hoạt động", { exact: true }).first()).toBeVisible();

  await logout(page);
  await loginAs(page, email, PASSWORD, /\/company$/);
});
