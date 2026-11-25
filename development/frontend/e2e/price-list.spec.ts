import { expect, test, type APIRequestContext, type Page } from "@playwright/test";
import { createPublicSupplier, loginAs, logout, open, PASSWORD, registerAndActivateCompany, sendInvitation, supplierIdByName, unique } from "./partner-helpers.ts";

// UC-16, UC-17 theo design/ui/dot-5-bang-gia-hop-dong.md mục 7 (lượt 5a). Một chuỗi liền vì mỗi bước dựa vào bước trước.

const bearer = async (request: APIRequestContext, email: string) => {
  const res = await request.post("/api/account/auth/login", { data: { email, password: PASSWORD } });
  return { Authorization: `Bearer ${((await res.json()) as { accessToken: string }).accessToken}` };
};

/** Hai gói G00001, G00002 (mỗi gói một phần, một nhóm Món chính, một cơ cấu món) tạo qua API gói suất mẫu. */
async function createPackages(request: APIRequestContext, email: string) {
  const headers = await bearer(request, email);
  const categories = (await (await request.get("/api/menu/dish-categories", { headers })).json()) as { id: number; name: string }[];
  const categoryId = categories.find((c) => c.name === "Món mặn")!.id;
  for (const [code, name] of [["G00001", "Suất thường"], ["G00002", "Suất đặc biệt"]]) {
    const item = await request.post("/api/menu/structure-items", { headers, data: { dishCategoryId: categoryId, displayName: `Món mặn ${code}` } });
    const { id } = (await item.json()) as { id: number };
    const created = await request.post("/api/menu/packages", {
      headers, data: { name, portions: [{ name: "Phần mặn", groups: [{ dishCategoryId: categoryId, role: "MAIN", selectionQuantity: 1, structureItemIds: [id] }] }] },
    });
    expect(created.ok(), await created.text()).toBeTruthy();
  }
}

const dialog = (page: Page) => page.getByRole("dialog");
const price = (page: Page, code: string) => page.getByLabel(`Giá mẫu ${code} (đ/suất)`);
const unitPrice = (page: Page, code: string) => page.getByLabel(`Đơn giá ${code} (đ/suất)`);

test("bảng giá: bảng giá mẫu, phiên bản, từ chối, thu hồi, xác nhận, so sánh", async ({ page, request }) => {
  test.setTimeout(240_000);
  const displayName = `Bếp Bảng Giá ${unique()}`;
  const supplierEmail = await createPublicSupplier(page, request, displayName);
  const companyEmail = await registerAndActivateCompany(page);
  await createPackages(request, supplierEmail);

  await test.step("nhà cung cấp lập bảng giá mẫu, giá 0 bị chặn, hồ sơ công khai hiện khoảng giá", async () => {
    await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
    await open(page, "/supplier/template-prices", "Bảng giá mẫu");
    await page.getByLabel("Đưa gói G00001 vào bảng giá mẫu").check();
    await price(page, "G00001").fill("0");
    await page.getByRole("button", { name: "Lưu", exact: true }).click();
    await expect(page.getByText("Giá mẫu phải lớn hơn 0.")).toBeVisible();
    await price(page, "G00001").fill("35000");
    await expect(price(page, "G00001")).toHaveValue("35.000");
    await page.getByRole("button", { name: "Lưu", exact: true }).click();
    await expect(page.getByText("Đã lưu bảng giá mẫu.")).toBeVisible();
    await page.goto(`/suppliers/${await supplierIdByName(request, displayName)}`);
    await expect(page.getByText(/35\.000/).first()).toBeVisible();
    await page.goto("/supplier"); // trang công khai dùng bố cục khách, không có nút Đăng xuất
    await logout(page);
  });

  await test.step("hai bên có quan hệ hợp tác", async () => {
    await loginAs(page, companyEmail, PASSWORD, /\/company$/);
    await sendInvitation(page, displayName);
    await logout(page);
    await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
    await open(page, "/supplier/invitations", "Lời mời hợp tác");
    await page.getByRole("link", { name: /Công ty E2E/ }).first().click();
    await page.getByRole("button", { name: "Chấp nhận" }).click();
    await dialog(page).getByRole("button", { name: "Chấp nhận" }).click();
    await page.getByRole("link", { name: "Gửi bảng giá" }).click();
    await expect(page).toHaveURL(/\/supplier\/customers\/\d+$/);
  });

  await test.step("tạo phiên bản 1, sửa giá, sửa cơ cấu một gói, gửi", async () => {
    await page.getByRole("button", { name: "Tạo phiên bản mới" }).click();
    await expect(page).toHaveURL(/\/supplier\/price-lists\/\d+$/);
    await page.getByLabel("Ngày áp dụng đề xuất").fill("2030-01-15");
    await unitPrice(page, "G00001").fill("36000");
    await page.getByRole("button", { name: "Lưu nháp" }).click();
    await expect(page.getByText("Đã lưu nháp.")).toBeVisible();
    await page.getByRole("link", { name: "Sửa cơ cấu gói G00001" }).click();
    await expect(page.getByLabel("Mã gói")).toHaveAttribute("readonly", "");
    await page.getByLabel("Tên gói").fill("Suất thường mới");
    await page.getByRole("button", { name: "Lưu", exact: true }).click();
    await expect(page.getByText("Đã lưu cơ cấu gói G00001.")).toBeVisible();
    await page.getByRole("button", { name: "Gửi", exact: true }).click();
    await expect(page.getByText(/Đã gửi bảng giá phiên bản 1 cho/)).toBeVisible();
    await logout(page);
  });

  await test.step("doanh nghiệp từ chối thiếu lý do rồi có lý do", async () => {
    await loginAs(page, companyEmail, PASSWORD, /\/company$/);
    await open(page, "/company/contracts?tab=price-lists", "Hợp đồng và bảng giá");
    await page.getByRole("link", { name: "Phiên bản 1" }).click();
    await page.getByRole("button", { name: "Từ chối" }).click();
    await dialog(page).getByRole("button", { name: "Từ chối" }).click();
    await expect(dialog(page).getByText("Vui lòng nhập lý do từ chối.")).toBeVisible();
    await dialog(page).getByLabel("Lý do từ chối").fill("Giá cao");
    await dialog(page).getByRole("button", { name: "Từ chối" }).click();
    await expect(page.getByText("Đã từ chối bảng giá phiên bản 1.")).toBeVisible();
    await logout(page);
  });

  await test.step("nhà cung cấp tạo phiên bản mới, thiếu lý do điều chỉnh bị chặn, thu hồi rồi gửi lại", async () => {
    await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
    await open(page, "/supplier/customers", "Đối tác");
    await page.getByRole("link", { name: /Công ty E2E/ }).click();
    await page.getByRole("button", { name: "Tạo phiên bản mới" }).click();
    await expect(page.getByText("Doanh nghiệp đã từ chối phiên bản trước: Giá cao")).toBeVisible();
    await page.getByLabel("Ngày áp dụng đề xuất").fill("2030-01-15");
    await page.getByRole("button", { name: "Gửi", exact: true }).click();
    await expect(page.getByLabel("Lý do điều chỉnh")).toHaveAttribute("aria-invalid", "true");
    await page.getByLabel("Lý do điều chỉnh").fill("Giảm giá theo phản hồi");
    await unitPrice(page, "G00001").fill("33000");
    await page.getByRole("button", { name: "Gửi", exact: true }).click();
    await expect(page.getByText(/Đã gửi bảng giá phiên bản 2 cho/)).toBeVisible();
    await page.getByRole("button", { name: "Thu hồi" }).click();
    await dialog(page).getByRole("button", { name: "Thu hồi" }).click();
    await expect(page.getByText("Đã thu hồi phiên bản 2 về nháp.")).toBeVisible();
    await page.getByRole("button", { name: "Gửi", exact: true }).click();
    await expect(page.getByText(/Đã gửi bảng giá phiên bản 2 cho/)).toBeVisible();
    await logout(page);
  });

  await test.step("doanh nghiệp xác nhận và thấy ngày hiệu lực", async () => {
    await loginAs(page, companyEmail, PASSWORD, /\/company$/);
    await expect(page.getByText("Bảng giá chờ xác nhận")).toBeVisible();
    await open(page, "/company/contracts?tab=price-lists", "Hợp đồng và bảng giá");
    await page.getByRole("link", { name: "Phiên bản 2" }).click();
    await page.getByRole("button", { name: "Xác nhận", exact: true }).click();
    await dialog(page).getByRole("button", { name: "Xác nhận", exact: true }).click();
    await expect(page.getByText(/Bảng giá phiên bản 2 có hiệu lực từ/)).toBeVisible();
    await expect(page.getByText("Ngày hiệu lực")).toBeVisible();
    await logout(page);
  });

  await test.step("khối so sánh hiện đổi giá ở phiên bản mới", async () => {
    await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
    await open(page, "/supplier/customers", "Đối tác");
    await page.getByRole("link", { name: /Công ty E2E/ }).click();
    await page.getByRole("button", { name: "Tạo phiên bản mới" }).click();
    await unitPrice(page, "G00001").fill("34000");
    await page.getByRole("button", { name: "Lưu nháp" }).click();
    await expect(page.getByText("Đã lưu nháp.")).toBeVisible();
    await page.reload();
    await expect(page.getByText("Phiên bản này chỉ đổi giá.")).toBeVisible();
    await expect(page.getByText("Giá: 33.000 đ thành 34.000 đ")).toBeVisible();
  });
});
