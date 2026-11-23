import { expect, test, type APIRequestContext, type Page } from "@playwright/test";
import {
  createPublicSupplier, loginAs, logout, open, PASSWORD, registerAndActivateCompany, sendInvitation, sendInvitationApi,
  supplierIdByName, unique,
} from "./partner-helpers.ts";

// UC-13, UC-14 theo design/ui/dot-4-hop-tac-nhan-vien.md mục 7. Mỗi kịch bản tạo một cặp doanh nghiệp, nhà cung cấp mới.

async function pair(page: Page, request: APIRequestContext) {
  const supplierName = `Bếp Mời ${unique()}`;
  const companyName = `Công ty Mời ${unique()}`;
  const supplierEmail = await createPublicSupplier(page, request, supplierName);
  const companyEmail = await registerAndActivateCompany(page, companyName);
  return { supplierName, companyName, supplierEmail, companyEmail };
}

test("gửi lời mời; nhà cung cấp mở (Đã xem), từ chối thiếu lý do rồi có lý do", async ({ page, request }) => {
  const p = await pair(page, request);
  await loginAs(page, p.companyEmail, PASSWORD, /\/company$/);
  await sendInvitation(page, p.supplierName);
  await expect(page.getByText("Đã gửi lời mời", { exact: true })).toBeVisible();
  await expect(page.getByRole("link", { name: "Xem lời mời" })).toBeVisible();

  await logout(page);
  await loginAs(page, p.supplierEmail, PASSWORD, /\/supplier$/);
  await expect(page.getByText("Lời mời mới").first()).toBeVisible();
  await open(page, "/supplier/invitations", "Lời mời hợp tác");
  const row = page.getByRole("link", { name: new RegExp(p.companyName) });
  await expect(row).toContainText("Mới");
  await row.click();
  await expect(page.getByRole("heading", { name: p.companyName })).toBeVisible();
  await expect(page.getByRole("link", { name: "0909123456" })).toHaveAttribute("href", "tel:0909123456");

  await open(page, "/supplier/invitations", "Lời mời hợp tác");
  await expect(page.getByRole("link", { name: new RegExp(p.companyName) })).toContainText("Đã xem");
  await page.getByRole("link", { name: new RegExp(p.companyName) }).click();

  await page.getByRole("button", { name: "Từ chối" }).click();
  await page.getByRole("dialog").getByRole("button", { name: "Từ chối" }).click();
  await expect(page.getByText("Vui lòng nhập lý do từ chối.")).toBeVisible();
  await page.getByLabel("Lý do từ chối").fill("Chưa mở rộng khu vực này.");
  await page.getByRole("dialog").getByRole("button", { name: "Từ chối" }).click();
  await expect(page.getByText("Đã từ chối lời mời.")).toBeVisible();
  await expect(page.getByText("Chưa mở rộng khu vực này.")).toBeVisible();

  await logout(page);
  await loginAs(page, p.companyEmail, PASSWORD, /\/company$/);
  await open(page, "/company/invitations", "Lời mời đã gửi");
  await expect(page.getByText("Đã từ chối", { exact: true })).toBeVisible();
  await expect(page.getByText("Lý do từ chối: Chưa mở rộng khu vực này.")).toBeVisible();
});

test("nút mời trên trang đã mở trước khi lời mời tồn tại: bấm thấy câu 2.1 kèm Xem lời mời", async ({ page, request }) => {
  const p = await pair(page, request);
  await loginAs(page, p.companyEmail, PASSWORD, /\/company$/);
  const id = await supplierIdByName(request, p.supplierName);
  await open(page, `/company/suppliers/${id}`, p.supplierName);
  await sendInvitationApi(request, p.companyEmail, id);
  await page.getByRole("button", { name: "Gửi lời mời hợp tác" }).click();
  await expect(page.getByText("Đã có lời mời đang chờ giữa hai bên.")).toBeVisible();
  await expect(page.getByRole("link", { name: "Xem lời mời" })).toBeVisible();
});

test("doanh nghiệp hủy lời mời đang chờ, nhà cung cấp thấy lời mời đã hủy", async ({ page, request }) => {
  const p = await pair(page, request);
  await loginAs(page, p.companyEmail, PASSWORD, /\/company$/);
  await sendInvitation(page, p.supplierName);

  await open(page, "/company/invitations", "Lời mời đã gửi");
  await page.getByRole("button", { name: "Hủy", exact: true }).click();
  await expect(page.getByText(`Hủy lời mời gửi tới ${p.supplierName}?`)).toBeVisible();
  await page.getByRole("button", { name: "Hủy lời mời" }).click();
  await expect(page.getByText("Đã hủy lời mời.")).toBeVisible();
  await expect(page.getByText("Đã hủy", { exact: true })).toBeVisible();

  await logout(page);
  await loginAs(page, p.supplierEmail, PASSWORD, /\/supplier$/);
  await open(page, "/supplier/invitations", "Lời mời hợp tác");
  await page.getByRole("link", { name: new RegExp(p.companyName) }).click();
  await expect(page.getByText("Lời mời đã bị hủy.")).toBeVisible();
  await expect(page.getByRole("button", { name: "Chấp nhận" })).toHaveCount(0);
});

test("nhà cung cấp chấp nhận, hồ sơ phía doanh nghiệp hiện Đang hợp tác", async ({ page, request }) => {
  const p = await pair(page, request);
  await loginAs(page, p.companyEmail, PASSWORD, /\/company$/);
  await sendInvitation(page, p.supplierName);
  await logout(page);

  await loginAs(page, p.supplierEmail, PASSWORD, /\/supplier$/);
  await open(page, "/supplier/invitations", "Lời mời hợp tác");
  await page.getByRole("link", { name: new RegExp(p.companyName) }).click();
  await page.getByRole("button", { name: "Chấp nhận" }).click();
  await expect(page.getByText(`Chấp nhận lời mời của ${p.companyName}? Hai bên sẽ có quan hệ hợp tác để báo giá và lập hợp đồng.`)).toBeVisible();
  await page.getByRole("dialog").getByRole("button", { name: "Chấp nhận" }).click();
  await expect(page.getByText(`Đã chấp nhận lời mời của ${p.companyName}.`)).toBeVisible();
  await expect(page.getByText("Hai bên đã có quan hệ hợp tác.")).toBeVisible();
  await expect(page.getByRole("link", { name: "Gửi bảng giá" })).toHaveAttribute("href", /\/supplier\/customers\/\d+$/);

  await logout(page);
  await loginAs(page, p.companyEmail, PASSWORD, /\/company$/);
  const id = await supplierIdByName(request, p.supplierName);
  await open(page, `/company/suppliers/${id}`, p.supplierName);
  await expect(page.getByText("Đang hợp tác")).toBeVisible();
  await expect(page.getByRole("button", { name: "Gửi lời mời hợp tác" })).toHaveCount(0);
});
