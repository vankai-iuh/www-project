import { expect, test, type Page } from "@playwright/test";
import { admin } from "./accounts.ts";
import { createPublicSupplier, loginAs, logout, open, openFilters, registerAndActivateCompany, sendInvitationApi, supplierIdByName } from "./partner-helpers.ts";
import { login, PASSWORD, registerAndActivateSupplier, unique } from "./supplier-helpers.ts";
import { confirmedContract } from "./menu-helpers.ts";

// Responsive: chạy ở cả hai project (desktop 1280 x 800, mobile 375 x 812). Không trang nào tràn ngang.

async function expectNoHorizontalOverflow(page: Page) {
  const overflow = await page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);
  expect(overflow).toBeLessThanOrEqual(0);
}

test("trang công khai không tràn ngang", async ({ page }) => {
  for (const path of ["/login", "/register", "/register/company", "/register/supplier", "/", "/for-companies", "/for-suppliers", "/forgot-password", "/suppliers", "/set-password?token=x"]) {
    await page.goto(path);
    // Không dùng waitForLoadState("networkidle"): Vite dev giữ kết nối HMR nên mạng không bao giờ rảnh.
    await expect(page.getByRole("heading").first()).toBeVisible();
    await expectNoHorizontalOverflow(page);
  }
});

test("trang sau đăng nhập không tràn ngang, nút Đăng xuất bấm được", async ({ page }) => {
  await page.goto("/login");
  await page.getByLabel("Email").fill(admin.email);
  await page.getByLabel("Mật khẩu").fill(admin.password);
  await page.getByRole("button", { name: "Đăng nhập" }).click();
  await expect(page).toHaveURL(/\/admin$/); // chờ đăng nhập xong trước khi chuyển trang
  for (const path of ["/admin", "/admin/suppliers", "/admin/supplier-verifications", "/admin/companies", "/account"]) {
    await page.goto(path);
    await expect(page.getByRole("button", { name: "Đăng xuất" })).toBeInViewport();
    await expectNoHorizontalOverflow(page);
  }
});

test("chi tiết xác minh nhà cung cấp không tràn ngang, hai nút bấm được", async ({ page }) => {
  const legalName = `Bếp Responsive ${unique()}`;
  await registerAndActivateSupplier(page, legalName);
  await login(page, admin.email, admin.password);
  await expect(page).toHaveURL(/\/admin$/);
  await page.goto("/admin/supplier-verifications");
  await page.getByRole("link", { name: new RegExp(legalName) }).click();
  await expect(page.getByRole("heading", { name: legalName })).toBeVisible();
  const verify = page.getByRole("button", { name: "Xác minh", exact: true });
  await verify.scrollIntoViewIfNeeded(); // điện thoại: hai nút ở cuối trang
  await expect(verify).toBeInViewport();
  await expect(page.getByRole("button", { name: "Từ chối" })).toBeEnabled();
  await expectNoHorizontalOverflow(page);
});

test("trang hồ sơ nhà cung cấp không tràn ngang, nút Lưu bấm được", async ({ page }) => {
  const email = await registerAndActivateSupplier(page, `Bếp Hồ Sơ Responsive ${unique()}`);
  await login(page, email, PASSWORD);
  await expect(page).toHaveURL(/\/supplier$/);
  for (const path of ["/supplier", "/supplier/profile", "/supplier/profile/legal", "/supplier/dishes", "/supplier/dishes?tab=categories", "/supplier/dishes?tab=structure-items", "/supplier/packages", "/supplier/packages/new", "/supplier/orders", "/supplier/statements", "/supplier/payment-methods"]) {
    await page.goto(path);
    await expect(page.getByRole("button", { name: "Đăng xuất" })).toBeInViewport();
    await expectNoHorizontalOverflow(page);
  }
  await page.goto("/supplier/profile");
  const save = page.getByRole("button", { name: "Lưu", exact: true });
  await save.scrollIntoViewIfNeeded();
  await expect(save).toBeInViewport();
});

test("trang doanh nghiệp đợt 4 không tràn ngang; bộ lọc tìm nhà cung cấp mở được", async ({ page }) => {
  const email = await registerAndActivateCompany(page);
  await login(page, email, PASSWORD);
  await expect(page).toHaveURL(/\/company$/);
  for (const path of ["/company", "/company/suppliers", "/company/invitations", "/company/employees", "/employee/menu", "/company/orders", "/company/statements"]) {
    await page.goto(path);
    await expect(page.getByRole("heading").first()).toBeVisible();
    await expect(page.getByRole("button", { name: "Đăng xuất" })).toBeInViewport();
    await expectNoHorizontalOverflow(page);
  }
  await open(page, "/company/suppliers", "Tìm nhà cung cấp");
  await openFilters(page); // điện thoại: bộ lọc gập
  const search = page.getByRole("button", { name: "Tìm", exact: true });
  await search.scrollIntoViewIfNeeded(); // bộ lọc dài, nút ở cuối
  await expect(search).toBeInViewport();
});

test("trang nhà cung cấp đợt 4 không tràn ngang", async ({ page }) => {
  const email = await registerAndActivateSupplier(page, `Bếp Lời Mời Responsive ${unique()}`);
  await login(page, email, PASSWORD);
  await expect(page).toHaveURL(/\/supplier$/);
  for (const path of ["/supplier", "/supplier/invitations"]) {
    await page.goto(path);
    await expect(page.getByRole("heading").first()).toBeVisible();
    await expectNoHorizontalOverflow(page);
  }
});

test("trang bảng giá đợt 5 không tràn ngang", async ({ page, request }) => {
  test.setTimeout(240_000);
  const displayName = `Bếp Bảng Giá Responsive ${unique()}`;
  const supplierEmail = await createPublicSupplier(page, request, displayName);
  const companyEmail = await registerAndActivateCompany(page);

  // Dựng dữ liệu qua API: lời mời được chấp nhận, hai gói, một phiên bản bảng giá đã gửi (PENDING).
  const login = async (email: string) => {
    const res = await request.post("/api/account/auth/login", { data: { email, password: PASSWORD } });
    return { Authorization: `Bearer ${((await res.json()) as { accessToken: string }).accessToken}` };
  };
  await sendInvitationApi(request, companyEmail, await supplierIdByName(request, displayName));
  const sup = await login(supplierEmail);
  const invitations = (await (await request.get("/api/supplier/invitations", { headers: sup })).json()) as { id: number }[];
  expect((await request.post(`/api/supplier/invitations/${invitations[0].id}/accept`, { headers: sup })).ok()).toBeTruthy();
  const categories = (await (await request.get("/api/menu/dish-categories", { headers: sup })).json()) as { id: number; name: string }[];
  const categoryId = categories.find((c) => c.name === "Món mặn")!.id;
  for (const [code, name] of [["G00001", "Suất thường"], ["G00002", "Suất đặc biệt"]]) {
    const item = await request.post("/api/menu/structure-items", { headers: sup, data: { dishCategoryId: categoryId, displayName: `Món mặn ${code}` } });
    const { id } = (await item.json()) as { id: number };
    const created = await request.post("/api/menu/packages", {
      headers: sup, data: { name, portions: [{ name: "Phần mặn", groups: [{ dishCategoryId: categoryId, role: "MAIN", selectionQuantity: 1, structureItemIds: [id] }] }] },
    });
    expect(created.ok(), await created.text()).toBeTruthy();
  }
  // Phiên bản đầu chép từ bảng giá mẫu (BR-16.12), nên lập bảng giá mẫu trước.
  const templates = (await (await request.get("/api/supplier/template-prices", { headers: sup })).json()) as { packageId: number }[];
  const tp = await request.put("/api/supplier/template-prices", { headers: sup, data: { items: templates.map((t) => ({ packageId: t.packageId, samplePrice: 35000 })) } });
  expect(tp.ok(), await tp.text()).toBeTruthy();
  const partners = (await (await request.get("/api/supplier/partners", { headers: sup })).json()) as { partnershipId: number }[];
  const partnershipId = partners[0].partnershipId;
  const draft = await request.post(`/api/supplier/partners/${partnershipId}/price-lists`, { headers: sup });
  expect(draft.ok(), await draft.text()).toBeTruthy();
  const created = (await draft.json()) as { id: number };
  const lines = ((await (await request.get(`/api/supplier/price-lists/${created.id}`, { headers: sup })).json()) as { packages: { itemId: number }[] }).packages;
  expect(lines.length).toBe(2);
  const saved = await request.put(`/api/supplier/price-lists/${created.id}`, {
    headers: sup, data: { proposedEffectiveDate: "2030-01-15", note: "", adjustmentReason: "", prices: lines.map((l) => ({ itemId: l.itemId, unitPrice: 35000 })) },
  });
  expect(saved.ok(), await saved.text()).toBeTruthy();
  const sent = await request.post(`/api/supplier/price-lists/${created.id}/send`, { headers: sup, data: { confirmDroppedPackages: false } });
  expect(sent.ok(), await sent.text()).toBeTruthy();

  // Lượt 5b: doanh nghiệp xác nhận bảng giá, nhà cung cấp tạo hợp đồng (còn nháp để xem trang soạn).
  const com = await login(companyEmail);
  expect((await request.post(`/api/company/price-lists/${created.id}/confirm`, { headers: com })).ok()).toBeTruthy();
  const eligible = await request.get(`/api/supplier/partners/${partnershipId}/contract-eligibility`, { headers: sup });
  const { templates: contractTemplates } = (await eligible.json()) as { templates: { id: number }[] };
  const made = await request.post(`/api/supplier/partners/${partnershipId}/contracts`, { headers: sup, data: { templateId: contractTemplates[0].id } });
  expect(made.ok(), await made.text()).toBeTruthy();
  const contract = ((await made.json()) as { contract: { id: number; supplierMealTypes: { id: number }[]; delivery: { wardId: number } } }).contract;

  const visit = async (paths: string[]) => {
    for (const path of paths) {
      await page.goto(path);
      await expect(page.getByRole("heading").first()).toBeVisible();
      await expectNoHorizontalOverflow(page);
    }
  };
  await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
  await visit([
    "/supplier", "/supplier/template-prices", "/supplier/customers", "/supplier/contracts", "/supplier/contracts?tab=price-lists",
    `/supplier/customers/${partnershipId}`, `/supplier/price-lists/${created.id}`, `/supplier/price-lists/${created.id}/packages/${lines[0].itemId}`,
    `/supplier/customers/${partnershipId}?tab=contracts`, `/supplier/contracts/${contract.id}`,
  ]);
  // Lưu đủ và gửi qua API để xem trang hợp đồng ở trạng thái chờ xác nhận.
  const body = {
    representativeA: "Nguyễn Thị Lan", representativeATitle: "Giám đốc", representativeB: "Trần Văn Bếp", representativeBTitle: "Giám đốc", servingTarget: "Toàn bộ nhân viên",
    scopes: [{ mealTypeId: contract.supplierMealTypes[0].id, weekdays: ["MON", "TUE"], expectedMin: 50, expectedMax: 100 }],
    delivery: { pointName: "Cổng chính", street: "12 Tân Thuận Đông", wardId: contract.delivery.wardId, receiverName: "Lê Thị Hoa", receiverPhone: "0909123456", note: "" },
    startDate: "2030-02-01", endDate: "2030-12-31", billingCycle: "MONTH", paymentDueDays: 10, noticeDays: 30, partBText: "Điều 1.",
  };
  expect((await request.put(`/api/supplier/contracts/${contract.id}`, { headers: sup, data: body })).ok()).toBeTruthy();
  expect((await request.post(`/api/supplier/contracts/${contract.id}/send`, { headers: sup })).ok()).toBeTruthy();
  await visit([`/supplier/contracts/${contract.id}`, "/supplier/contracts?status=SENT"]);
  await logout(page);
  await loginAs(page, companyEmail, PASSWORD, /\/company$/);
  await visit(["/company", "/company/partners", "/company/contracts", "/company/contracts?tab=price-lists", `/company/partners/${partnershipId}`, `/company/price-lists/${created.id}`, `/company/partners/${partnershipId}?tab=contracts`, `/company/contracts/${contract.id}`, "/company/contracts?status=SENT"]);
});

test("T6-42 trang khung thực đơn và thực đơn tuần đợt 6 không tràn ngang", async ({ page, request }) => {
  test.setTimeout(300_000);
  const { supplierEmail, contractId, sup } = await confirmedContract(page, request, "Bếp Khung Responsive");
  const shift = await request.post(`/api/supplier/contracts/${contractId}/shifts`, {
    headers: sup, data: { mealTypeId: (await (await request.get(`/api/supplier/contracts/${contractId}/setup`, { headers: sup })).json()).mealTypeOptions[0].id,
      openDayOffset: -1, openTime: "14:00", closeDayOffset: 0, closeTime: "09:00", deliveryTime: "11:15" },
  });
  expect(shift.ok(), await shift.text()).toBeTruthy();
  const shiftId = ((await shift.json()) as { shift: { id: number } }).shift.id;
  const menu = await request.post(`/api/supplier/shifts/${shiftId}/serving-menus`, { headers: sup, data: { packageCode: "G00001", name: "Suất thường", weekdays: ["MON"], defaults: [] } });
  expect(menu.ok(), await menu.text()).toBeTruthy();
  const menuId = ((await menu.json()) as { servingMenu: { id: number } }).servingMenu.id;
  const week = await request.post(`/api/supplier/contracts/${contractId}/weekly-menus`, { headers: sup, data: { weekStart: "2030-02-04" } });
  expect(week.ok(), await week.text()).toBeTruthy();
  const weekId = ((await week.json()) as { weeklyMenu: { id: number } }).weeklyMenu.id;
  await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
  for (const path of [`/supplier/contracts/${contractId}/setup`, `/supplier/shifts/${shiftId}/serving-menus/new`, `/supplier/serving-menus/${menuId}`,
    `/supplier/weekly-menus?contractId=${contractId}`, `/supplier/weekly-menus/${weekId}`]) {
    await page.goto(path);
    await expect(page.getByRole("heading").first()).toBeVisible();
    await expectNoHorizontalOverflow(page);
  }
});
