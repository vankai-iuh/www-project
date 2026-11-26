import { expect, test, type Page } from "@playwright/test";
import { bearer, confirmedContract } from "./menu-helpers.ts";
import { loginAs, logout, PASSWORD } from "./partner-helpers.ts";

// UC-21 theo design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md mục 7 (lượt 9b). Hợp đồng dựng qua API như các kịch bản đợt 6, 7;
// chạy ở cả hai project nên kèm kiểm không tràn ngang và ảnh chụp (T9-74).

const ZONE = "Asia/Ho_Chi_Minh";
const plus = (day: string, n: number) => { const d = new Date(`${day}T00:00:00Z`); d.setUTCDate(d.getUTCDate() + n); return d.toISOString().slice(0, 10); };
const vn = (iso: string) => iso.split("-").reverse().join("/");
const today = () => new Date().toLocaleDateString("sv-SE", { timeZone: ZONE });

async function noOverflow(page: Page) {
  expect(await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth)).toBeLessThanOrEqual(0);
}

test("T9-20 T9-21 T9-31 T9-74 doanh nghiệp gửi thông báo đơn phương, thấy cảnh báo, rút lại thông báo", async ({ page, request }, info) => {
  test.setTimeout(240_000);
  const t = today();
  const { companyEmail, contractId } = await confirmedContract(page, request, "Bếp Chấm Dứt", {
    effectiveDate: t, startDate: t, endDate: plus(t, 200), weekdays: ["MON", "TUE"],
  });
  const shot = (name: string) => page.screenshot({ path: `test-results/shots/${info.project.name}-${name}.png`, fullPage: true });
  await loginAs(page, companyEmail, PASSWORD, /\/company$/);
  await page.goto(`/company/contracts/${contractId}`);
  await expect(page.getByRole("heading", { name: "Chấm dứt hợp đồng" })).toBeVisible();
  await page.getByRole("button", { name: "Chấm dứt hợp đồng" }).click();
  const dialog = page.getByRole("dialog");
  await expect(dialog).toContainText(`Ngày chấm dứt sớm nhất nếu đơn phương: ${vn(plus(t, 30))}.`);
  await dialog.getByLabel(/Đơn phương/).check();
  await dialog.getByLabel("Ngày chấm dứt (ngày phục vụ cuối)").fill(plus(t, 10));
  await dialog.getByLabel("Lý do").fill("Chuyển văn phòng tới phường ngoài khu vực giao");
  await shot("termination-dialog");
  await dialog.getByRole("button", { name: "Gửi thông báo" }).click();
  await expect(dialog.getByText(`Hợp đồng quy định báo trước 30 ngày. Ngày chấm dứt sớm nhất là ${vn(plus(t, 30))}.`)).toBeVisible();
  await dialog.getByLabel("Ngày chấm dứt (ngày phục vụ cuối)").fill(plus(t, 40));
  await dialog.getByRole("button", { name: "Gửi thông báo" }).click();
  await expect(page.getByText(new RegExp(`^Hợp đồng .+ sẽ chấm dứt sau ngày ${vn(plus(t, 40))}\\.$`)).first()).toBeVisible();
  await expect(page.getByRole("status").filter({ hasText: `Hợp đồng sẽ chấm dứt sau ngày ${vn(plus(t, 40))}.` })).toBeVisible();
  await expect(page.getByText("Sắp chấm dứt", { exact: true }).first()).toBeVisible();
  await noOverflow(page);
  await shot("contract-terminating");

  await page.getByRole("button", { name: "Rút lại thông báo" }).click();
  await page.getByRole("dialog").getByRole("button", { name: "Rút lại thông báo" }).click();
  await expect(page.getByText(/^Đã rút lại thông báo chấm dứt\. Hợp đồng .+ tiếp tục hiệu lực\.$/)).toBeVisible();
  await expect(page.getByText("Thông báo chấm dứt đơn phương: Đã rút")).toBeVisible();
});

test("T9-25 T9-26 T9-28 đề xuất thỏa thuận: bên kia từ chối có lý do, đề xuất lại thì bên kia xác nhận", async ({ page, request }) => {
  test.setTimeout(240_000);
  const t = today();
  const { supplierEmail, companyEmail, contractId, sup } = await confirmedContract(page, request, "Bếp Thỏa Thuận", {
    effectiveDate: t, startDate: t, endDate: plus(t, 200), weekdays: ["MON", "TUE"],
  });
  await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
  await page.goto(`/supplier/contracts/${contractId}`);
  await page.getByRole("button", { name: "Chấm dứt hợp đồng" }).click();
  const dialog = page.getByRole("dialog");
  await dialog.getByRole("button", { name: "Gửi đề xuất" }).click();
  await expect(dialog.getByText("Vui lòng nhập lý do chấm dứt.")).toBeVisible();
  await dialog.getByLabel("Ngày chấm dứt (ngày phục vụ cuối)").fill(plus(t, 5));
  await dialog.getByLabel("Lý do").fill("Chuyển bếp sang quận khác");
  await dialog.getByRole("button", { name: "Gửi đề xuất" }).click();
  await expect(page.getByText(/^Đã gửi đề xuất chấm dứt hợp đồng .+\.$/)).toBeVisible();
  await expect(page.getByRole("button", { name: "Rút đề xuất" })).toBeVisible();
  await logout(page);

  await loginAs(page, companyEmail, PASSWORD, /\/company$/);
  await page.goto(`/company/contracts/${contractId}`);
  await expect(page.getByText("Đề xuất đang chờ: Đề xuất chấm dứt theo thỏa thuận")).toBeVisible();
  await page.getByRole("button", { name: "Từ chối" }).click();
  await page.getByRole("dialog").getByLabel("Lý do từ chối").fill("Cần thêm thời gian tìm nhà cung cấp khác");
  await page.getByRole("dialog").getByRole("button", { name: "Từ chối" }).click();
  await expect(page.getByText("Đã từ chối đề xuất.")).toBeVisible();
  await expect(page.getByText("Lý do từ chối: Cần thêm thời gian tìm nhà cung cấp khác")).toBeVisible();

  const res = await request.post(`/api/supplier/contracts/${contractId}/termination-requests`, {
    headers: sup, data: { kind: "AGREEMENT", reason: "Đề xuất lại", terminationDate: plus(t, 60) },
  });
  expect(res.ok()).toBeTruthy();
  await page.reload();
  await page.getByRole("button", { name: "Xác nhận", exact: true }).click();
  await page.getByRole("dialog").getByRole("button", { name: "Xác nhận", exact: true }).click();
  await expect(page.getByText(new RegExp(`^Hợp đồng .+ sẽ chấm dứt sau ngày ${vn(plus(t, 60))}\\.$`)).first()).toBeVisible();
  await expect(page.getByText("Sắp chấm dứt", { exact: true }).first()).toBeVisible();
  expect((await (await request.get(`/api/company/contracts/${contractId}`, { headers: await bearer(request, companyEmail) })).json()).status)
    .toBe("TERMINATING");
});

test("T9-38 T9-42 hủy hợp đồng chờ hiệu lực theo thỏa thuận rồi kết thúc quan hệ hợp tác", async ({ page, request }) => {
  test.setTimeout(240_000);
  const t = today();
  const { supplierEmail, companyEmail, contractId, sup, displayName } = await confirmedContract(page, request, "Bếp Hủy", {
    effectiveDate: t, startDate: plus(t, 30), endDate: plus(t, 200), weekdays: ["MON", "TUE"],
  });
  await loginAs(page, companyEmail, PASSWORD, /\/company$/);
  await page.goto(`/company/contracts/${contractId}`);
  await page.getByRole("button", { name: "Đề xuất hủy hợp đồng" }).click();
  await page.getByRole("dialog").getByLabel("Lý do hủy").fill("Ghi nhầm địa chỉ giao là tầng 6 thay vì tầng 8");
  await page.getByRole("dialog").getByRole("button", { name: "Gửi đề xuất" }).click();
  await expect(page.getByText(/^Đã gửi đề xuất hủy hợp đồng .+\.$/)).toBeVisible();
  await logout(page);

  await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
  await page.goto(`/supplier/contracts/${contractId}`);
  await page.getByRole("button", { name: "Xác nhận hủy" }).click();
  await page.getByRole("dialog").getByRole("button", { name: "Xác nhận hủy" }).click();
  await expect(page.getByText(/^Đã hủy hợp đồng .+\.$/)).toBeVisible();
  await expect(page.getByText("Lý do hủy: Ghi nhầm địa chỉ giao là tầng 6 thay vì tầng 8")).toBeVisible();

  const partnershipId: number = (await (await request.get("/api/supplier/partners", { headers: sup })).json())[0].partnershipId;
  await logout(page);
  await loginAs(page, companyEmail, PASSWORD, /\/company$/);
  await page.goto(`/company/partners/${partnershipId}`);
  await page.getByRole("button", { name: "Kết thúc quan hệ hợp tác" }).click();
  await page.getByRole("dialog").getByRole("button", { name: "Kết thúc" }).click();
  await expect(page.getByText(`Đã kết thúc quan hệ hợp tác với ${displayName}.`)).toBeVisible();
  await expect(page).toHaveURL(/\/company\/partners$/);
  await page.goto(`/company/partners/${partnershipId}`);
  await expect(page.getByText("Đã kết thúc", { exact: true })).toBeVisible();
  await noOverflow(page);
});
