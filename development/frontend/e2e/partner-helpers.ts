import { expect, type APIRequestContext, type Page } from "@playwright/test";
import { admin } from "./accounts.ts";
import { pickLocation } from "./address.ts";
import { latestActivationToken } from "./db.ts";
import { ensureMealType, login, PASSWORD, registerAndActivateSupplier, unique } from "./supplier-helpers.ts";

// Dùng chung cho kịch bản đợt 4 (UC-12, UC-13, UC-14, UC-04): tạo doanh nghiệp, nhà cung cấp công khai, đăng nhập theo vai trò.

export { PASSWORD, unique };

/** Mở trang rồi chờ tiêu đề: sau goto, trang phải tải xong trước khi thao tác tiếp để phiên không mất vì refresh token xoay vòng. */
export async function open(page: Page, path: string, heading: string | RegExp) {
  await page.goto(path);
  await expect(page.getByRole("heading", { name: heading }).first()).toBeVisible();
}

/** Điện thoại: bộ lọc gập sau nút "Bộ lọc"; máy tính luôn hiện. */
export async function openFilters(page: Page) {
  const toggle = page.getByRole("button", { name: "Bộ lọc", exact: true });
  if ((await toggle.isVisible()) && (await toggle.getAttribute("aria-expanded")) !== "true") await toggle.click();
}

export async function loginAs(page: Page, email: string, password: string, home: RegExp) {
  await login(page, email, password);
  await expect(page).toHaveURL(home);
  await expect(page.getByRole("button", { name: "Đăng xuất" })).toBeVisible();
}

/** Đăng ký rồi kích hoạt một doanh nghiệp mới (ở Phường Tân Thuận); trả về email Admin (mật khẩu PASSWORD). */
export async function registerAndActivateCompany(page: Page, legalName = `Công ty E2E ${unique()}`, email = `e2e+${unique()}@example.test`) {
  await page.goto("/register/company");
  await page.getByLabel("Tên pháp lý").fill(legalName);
  await page.getByLabel("Mã số thuế").fill(`09${unique().slice(-8)}`);
  await page.getByLabel("Số nhà và đường").fill("12 Tân Thuận Đông");
  await pickLocation(page);
  await page.getByLabel("Quy mô nhân sự").fill("80");
  await page.getByLabel("Họ tên").fill("Nguyễn Thị Lan");
  await page.getByLabel("Email").fill(email);
  await page.getByLabel("Số điện thoại").fill("0909 123 456");
  await page.getByLabel("Mật khẩu").fill(PASSWORD);
  await page.getByRole("button", { name: "Đăng ký" }).click();
  await page.getByRole("status").waitFor();
  await page.goto(`/activate?token=${latestActivationToken(email)}`);
  await page.waitForURL(/\/login$/);
  return email;
}

export async function logout(page: Page) {
  await page.getByRole("button", { name: "Đăng xuất" }).click();
  await expect(page).toHaveURL(/\/login$/);
}

/** Gửi lời mời qua API (không qua giao diện) bằng tài khoản Admin doanh nghiệp. */
export async function sendInvitationApi(request: APIRequestContext, companyEmail: string, supplierId: number) {
  const res = await request.post("/api/company/invitations", {
    headers: bearer(await token(request, companyEmail, PASSWORD)),
    data: { supplierId, contactName: "Nguyễn Thị Lan", contactPhone: "0909123456", contactEmail: companyEmail, requestSampleMenu: false, requestPriceList: false },
  });
  expect(res.ok()).toBeTruthy();
}

async function token(request: APIRequestContext, email: string, password: string) {
  const res = await request.post("/api/account/auth/login", { data: { email, password } });
  return ((await res.json()) as { accessToken: string }).accessToken;
}

/** Mã nhà cung cấp theo tên hiển thị, đọc qua API tìm kiếm công khai. */
export async function supplierIdByName(request: APIRequestContext, displayName: string) {
  const res = await request.get("/api/public/suppliers", { params: { q: displayName, wardId: "" } });
  const body = (await res.json()) as { items: { id: number; displayName: string }[] };
  return body.items.find((i) => i.displayName === displayName)!.id;
}

const bearer = (t: string) => ({ Authorization: `Bearer ${t}` });

/**
 * Nhà cung cấp đã xác minh và đủ hồ sơ để hiện trên trang tìm kiếm (BR-12.1): khu vực giao Phường Tân Thuận,
 * năng lực 50 đến 500, một ca. Trả về email (mật khẩu PASSWORD). displayName nên duy nhất của lần chạy.
 */
export async function createPublicSupplier(page: Page, request: APIRequestContext, displayName: string, email?: string) {
  await ensureMealType(request, admin.email, admin.password);
  const legalName = `${displayName} TNHH`;
  email = await registerAndActivateSupplier(page, legalName, email);

  const adminToken = await token(request, admin.email, admin.password);
  const queue = (await (await request.get("/api/admin/supplier-verifications", { headers: bearer(adminToken) })).json()) as
    { supplierId: number; submissionId: number; legalName: string }[];
  const item = queue.find((q) => q.legalName === legalName);
  if (!item) throw new Error(`Không thấy ${legalName} trong hàng chờ xác minh`);
  const verified = await request.post(`/api/admin/supplier-verifications/${item.supplierId}/submissions/${item.submissionId}/verify`, { headers: bearer(adminToken) });
  expect(verified.ok()).toBeTruthy();

  const provinces = (await (await request.get("/api/public/provinces")).json()) as { id: number; name: string }[];
  const hcm = provinces.find((p) => p.name === "Thành phố Hồ Chí Minh")!;
  const wards = (await (await request.get(`/api/public/wards?provinceId=${hcm.id}`)).json()) as { id: number; name: string }[];
  const ward = wards.find((w) => w.name === "Phường Tân Thuận")!;
  const mealTypes = (await (await request.get("/api/public/meal-types")).json()) as { id: number }[];

  const supplierToken = await token(request, email, PASSWORD);
  const saved = await request.put("/api/supplier/profile", {
    headers: bearer(supplierToken),
    data: {
      displayName, minCapacity: 50, maxCapacity: 500, servesSavory: true, servesVegetarian: true,
      deliveryWardIds: [ward.id], mealTypeIds: [mealTypes[0].id],
      kitchen: { name: "Bếp chính", address: "12 Tân Thuận Đông", wardId: ward.id },
    },
  });
  expect(saved.ok(), await saved.text()).toBeTruthy();
  return email;
}

/** Admin doanh nghiệp gửi lời mời tới nhà cung cấp qua giao diện hồ sơ; trả về sau khi toast thành công hiện. */
export async function sendInvitation(page: Page, supplierName: string) {
  await open(page, "/company/suppliers", "Tìm nhà cung cấp");
  await openFilters(page);
  await page.getByLabel("Tên hoặc nhu cầu").fill(supplierName);
  await page.getByRole("button", { name: "Tìm", exact: true }).click();
  await page.getByRole("link", { name: new RegExp(supplierName) }).click();
  await expect(page.getByRole("heading", { name: supplierName }).first()).toBeVisible();
  await page.getByRole("button", { name: "Gửi lời mời hợp tác" }).click();
  await page.getByRole("dialog").getByRole("button", { name: "Gửi", exact: true }).click();
  await expect(page.getByText(`Đã gửi lời mời hợp tác tới ${supplierName}.`)).toBeVisible();
}
