import { expect, test, type Page } from "@playwright/test";
import { confirmedContract } from "./menu-helpers.ts";
import { loginAs, PASSWORD } from "./partner-helpers.ts";

// UC-29 theo design/ui/dot-6-ca-an-thuc-don.md mục 9.3 (lượt 6b). Một chuỗi liền vì mỗi bước dựa vào bước trước.

const dialog = (page: Page) => page.getByRole("dialog");

test("thực đơn tuần: khởi tạo, điền món, công bố thiếu món, công bố đủ, cập nhật cấu hình", async ({ page, request }) => {
  test.setTimeout(300_000);
  const { supplierEmail, contractId, sup } = await confirmedContract(page, request, "Bếp Tuần");
  const setup = await (await request.get(`/api/supplier/contracts/${contractId}/setup`, { headers: sup })).json();
  const shift = await request.post(`/api/supplier/contracts/${contractId}/shifts`, {
    headers: sup, data: { mealTypeId: setup.mealTypeOptions[0].id, openDayOffset: -1, openTime: "14:00", closeDayOffset: 0, closeTime: "09:00", deliveryTime: "11:15" },
  });
  expect(shift.ok(), await shift.text()).toBeTruthy();
  const shiftId = ((await shift.json()) as { shift: { id: number } }).shift.id;

  await loginAs(page, supplierEmail, PASSWORD, /\/supplier$/);
  await page.goto(`/supplier/weekly-menus?contractId=${contractId}`);
  await expect(page.getByRole("heading", { name: "Thực đơn tuần", exact: true })).toBeVisible();
  await page.getByLabel("Chọn một ngày trong tuần").fill("2030-02-06");
  await expect(page.getByText("Tuần 6/2030 (04/02/2030 đến 10/02/2030)")).toBeVisible();

  await test.step("T6-23 chưa có thực đơn phục vụ thì chưa khởi tạo được", async () => {
    await page.getByRole("button", { name: "Khởi tạo thực đơn tuần" }).click();
    await expect(page.getByText("Chưa có khung thực đơn. Vui lòng thiết lập ca và thực đơn phục vụ trước.")).toBeVisible();
  });

  await test.step("T6-20 khởi tạo, lưới có ô trống", async () => {
    const menu = await request.post(`/api/supplier/shifts/${shiftId}/serving-menus`, { headers: sup, data: { packageCode: "G00001", name: "Suất thường", weekdays: ["MON", "TUE"], defaults: [] } });
    expect(menu.ok(), await menu.text()).toBeTruthy();
    await page.getByRole("button", { name: "Khởi tạo thực đơn tuần" }).click();
    await expect(page).toHaveURL(/\/supplier\/weekly-menus\/\d+$/);
    await expect(page.getByText("Còn 2 ô chưa có món")).toBeVisible();
    await expect(page.getByRole("region", { name: /^Ca .* 04\/02\/2030$/ })).toBeVisible();
  });

  await test.step("T6-29 công bố còn ô trống", async () => {
    await page.getByRole("button", { name: "Công bố" }).click();
    await dialog(page).getByRole("button", { name: "Công bố" }).click();
    await expect(page.getByRole("alert").filter({ hasText: "Còn 2 ô chưa có món." })).toBeVisible();
  });

  await test.step("T6-27 điền món từng ngày", async () => {
    await page.getByRole("combobox", { name: "Món mặn G00001" }).click();
    await page.getByRole("option", { name: "M00001 Gà kho gừng" }).click();
    await expect(page.getByText("Còn 1 ô chưa có món")).toBeVisible();
    await page.getByRole("button", { name: /Thứ Ba/ }).click();
    await page.getByRole("combobox", { name: "Món mặn G00001" }).click();
    await page.getByRole("option", { name: "M00001 Gà kho gừng" }).click();
    await expect(page.getByText("Mọi ô đã có món")).toBeVisible();
  });

  await test.step("T6-30 công bố đủ ô", async () => {
    await page.getByRole("button", { name: "Công bố" }).click();
    await dialog(page).getByRole("button", { name: "Công bố" }).click();
    await expect(page.getByText("Đã công bố thực đơn tuần 6/2030.").first()).toBeVisible();
    await expect(page.getByText("Đã công bố", { exact: true }).first()).toBeVisible();
    await expect(page.getByRole("button", { name: "Công bố" })).toHaveCount(0);
  });

  await test.step("T6-33 cập nhật cấu hình khi đã khớp", async () => {
    await page.getByRole("button", { name: "Cập nhật cấu hình mới nhất" }).click();
    await expect(dialog(page).getByText("Thực đơn tuần đã khớp cấu hình mới nhất.")).toBeVisible();
    await dialog(page).getByRole("button", { name: "Đóng" }).first().click();
  });

  await test.step("T6-25 tuần đã khởi tạo thì mở lại", async () => {
    await page.getByRole("link", { name: /^Hợp đồng HĐ-/ }).click();
    await page.getByLabel("Chọn một ngày trong tuần").fill("2030-02-05");
    await page.getByRole("link", { name: "Mở thực đơn tuần" }).click();
    await expect(page.getByText("Mọi ô đã có món")).toBeVisible();
  });
});
