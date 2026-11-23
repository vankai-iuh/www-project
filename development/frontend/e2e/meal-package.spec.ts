import { expect, test, type Page } from "@playwright/test";
import { login, PASSWORD, registerAndActivateSupplier, unique } from "./supplier-helpers.ts";

// UC-28 theo design/ui/UC-28-goi-suat-mau.md mục 7. Mỗi kịch bản đăng ký một nhà cung cấp mới (có sẵn tám nhóm món mặc định).

async function newSupplier(page: Page) {
  const email = await registerAndActivateSupplier(page, `Bếp Gói Suất ${unique()}`);
  await login(page, email, PASSWORD);
  await expect(page).toHaveURL(/\/supplier$/);
  await page.goto("/supplier/packages");
  await expect(page.getByRole("heading", { name: "Gói suất mẫu" })).toBeVisible();
}

const portion = (page: Page, i: number) => page.getByRole("region", { name: `Phần ${i}`, exact: true });
const group = (page: Page, i: number, j: number) => page.getByRole("group", { name: `Phần ${i}, nhóm ${j}` });

/** Chọn nhóm món cho nhóm j của phần i rồi thêm n cơ cấu món bằng luồng 8a (tên gợi ý). */
async function fillGroup(page: Page, i: number, j: number, category: string, newItems: number) {
  const g = group(page, i, j);
  await g.getByRole("combobox", { name: "Nhóm món" }).click();
  await page.getByRole("option", { name: category, exact: true }).click();
  for (let n = 0; n < newItems; n++) {
    await g.getByRole("button", { name: "Thêm cơ cấu món" }).click();
    await g.getByRole("button", { name: "Thêm", exact: true }).click();
    await expect(g.getByRole("checkbox", { checked: true })).toHaveCount(n + 1); // tên gợi ý theo số cơ cấu món đã có trong nhóm
  }
}

async function newPackageHeader(page: Page, code: string, name: string) {
  await page.goto("/supplier/packages/new");
  await page.getByLabel("Mã gói").fill(code);
  await page.getByLabel("Tên gói").fill(name);
}

/** Gói một phần một nhóm Món chính, đủ để lưu. */
async function simplePackage(page: Page, code: string, name: string, role?: "Món phụ") {
  await newPackageHeader(page, code, name);
  await portion(page, 1).getByLabel("Tên phần").fill("Phần chay");
  await fillGroup(page, 1, 1, "Món chay", 1);
  if (role) {
    await group(page, 1, 1).getByRole("combobox", { name: "Loại món" }).click();
    await page.getByRole("option", { name: role }).click();
  }
  await page.getByRole("button", { name: "Lưu", exact: true }).click();
}

test("tạo gói G01 hai phần với cơ cấu món thêm nội dòng, lưu và thấy cơ cấu tóm tắt", async ({ page }) => {
  await newSupplier(page);
  await expect(page.getByText("Chưa có gói suất mẫu nào. Bấm Thêm gói để bắt đầu.")).toBeVisible();
  await page.getByRole("link", { name: "Thêm gói" }).click();
  await expect(page).toHaveURL(/\/supplier\/packages\/new$/);
  await page.getByLabel("Mã gói").fill("g01");
  await page.getByLabel("Tên gói").fill("Suất thường");
  await portion(page, 1).getByLabel("Tên phần").fill("Phần mặn");
  await fillGroup(page, 1, 1, "Món mặn", 2);
  await expect(group(page, 1, 1).getByText("Chọn 1 trong 2")).toBeVisible();
  await portion(page, 1).getByRole("button", { name: "Thêm nhóm món" }).click();
  await fillGroup(page, 1, 2, "Cơm", 1);
  await portion(page, 1).getByRole("button", { name: "Thêm nhóm món" }).click();
  await fillGroup(page, 1, 3, "Canh", 1);
  await page.getByRole("button", { name: "Thêm phần" }).click();
  await portion(page, 2).getByLabel("Tên phần").fill("Phần chay");
  await fillGroup(page, 2, 1, "Món chay", 1);
  await expect(page.getByRole("region", { name: "Cơ cấu suất" })).toContainText("Chọn 1 trong 2");
  await page.getByRole("button", { name: "Lưu", exact: true }).click();
  await expect(page.getByText("Đã lưu gói Suất thường (G01).")).toBeVisible();
  await expect(page).toHaveURL(/\/supplier\/packages$/);
  await expect(page.getByText("Phần mặn: Món mặn (Chọn 1 trong 2), Cơm (Đi kèm), Canh (Đi kèm)")).toBeVisible();
  await expect(page.getByText("Phần chay: Món chay (Đi kèm)")).toBeVisible();
  await expect(page.getByText("Chưa có giá mẫu")).toBeVisible();

  // 12.4 mã trùng
  await simplePackage(page, "G01", "Gói trùng mã");
  await expect(page.getByText("Mã gói đã tồn tại.")).toBeVisible();
});

test("phần không có Món chính ra câu 12.1; sửa tên gói; ngừng dùng rồi dùng lại; xóa rồi tạo lại cùng mã ra câu 12.4", async ({ page }) => {
  await newSupplier(page);
  await simplePackage(page, "G02", "Suất phụ", "Món phụ");
  await expect(page.getByText("Mỗi phần cần đúng một nhóm Món chính.")).toBeVisible();
  await group(page, 1, 1).getByRole("combobox", { name: "Loại món" }).click();
  await page.getByRole("option", { name: "Món chính" }).click();
  await page.getByRole("button", { name: "Lưu", exact: true }).click();
  await expect(page.getByText("Đã lưu gói Suất phụ (G02).")).toBeVisible();

  await page.getByRole("link", { name: "Sửa gói Suất phụ" }).click();
  await page.getByLabel("Tên gói").fill("Suất chay");
  await page.getByRole("button", { name: "Lưu", exact: true }).click();
  await expect(page.getByText("Đã lưu gói Suất chay (G02).")).toBeVisible();

  await page.getByRole("button", { name: "Ngừng dùng gói Suất chay" }).click();
  await expect(page.getByText("Đã ngừng dùng gói Suất chay.")).toBeVisible();
  await page.getByRole("button", { name: "Dùng lại gói Suất chay" }).click();
  await expect(page.getByText("Đã dùng lại gói Suất chay.")).toBeVisible();

  await page.getByRole("button", { name: "Xóa gói Suất chay" }).click();
  await expect(page.getByText("Xóa gói Suất chay (G02)? Mã gói sẽ không dùng lại được.")).toBeVisible();
  await page.getByRole("dialog").getByRole("button", { name: "Xóa", exact: true }).click();
  await expect(page.getByText("Đã xóa gói Suất chay (G02).")).toBeVisible();

  await simplePackage(page, "G02", "Gói mới");
  await expect(page.getByText("Mã gói đã tồn tại.")).toBeVisible();
});

test("rời trình soạn khi có thay đổi chưa lưu thì hỏi xác nhận", async ({ page }) => {
  await newSupplier(page);
  await page.goto("/supplier/packages/new");
  await page.getByLabel("Tên gói").fill("Nháp");
  await page.getByRole("link", { name: "Ngân hàng món" }).click();
  await expect(page.getByText("Bạn có thay đổi chưa lưu. Rời trang?")).toBeVisible();
  await page.getByRole("button", { name: "Ở lại" }).click();
  await expect(page).toHaveURL(/\/supplier\/packages\/new$/);
  await page.getByRole("link", { name: "Ngân hàng món" }).click();
  await page.getByRole("button", { name: "Rời trang" }).click();
  await expect(page).toHaveURL(/\/supplier\/dishes$/);
});

test("thẻ Cơ cấu món: thêm, đổi tên, ngừng dùng rồi dùng lại; xóa mục đang dùng trong gói bị chặn, mục chưa dùng xóa được", async ({ page }) => {
  await newSupplier(page);
  await simplePackage(page, "G03", "Suất dùng cơ cấu");
  await expect(page.getByText("Đã lưu gói Suất dùng cơ cấu (G03).")).toBeVisible();
  await page.goto("/supplier/dishes?tab=structure-items");
  await expect(page.getByText("Món chay 1", { exact: true })).toBeVisible();

  await page.getByRole("button", { name: "Thêm cơ cấu món", exact: true }).click();
  const dialog = page.getByRole("dialog");
  await dialog.getByRole("combobox", { name: "Nhóm món" }).click();
  await page.getByRole("option", { name: "Canh", exact: true }).click();
  await expect(dialog.getByLabel("Tên hiển thị")).toHaveValue("Canh 1");
  await dialog.getByRole("button", { name: "Lưu" }).click();
  await expect(page.getByText("Đã thêm cơ cấu món Canh 1.")).toBeVisible();

  await page.getByRole("button", { name: "Đổi tên cơ cấu món Canh 1" }).click();
  await page.getByRole("dialog").getByLabel("Tên hiển thị").fill("Canh chua");
  await page.getByRole("dialog").getByRole("button", { name: "Lưu" }).click();
  await expect(page.getByText("Đã cập nhật cơ cấu món Canh chua.")).toBeVisible();

  await page.getByRole("button", { name: "Ngừng dùng cơ cấu món Canh chua" }).click();
  await expect(page.getByText("Đã ngừng dùng cơ cấu món Canh chua.")).toBeVisible();
  await page.getByRole("button", { name: "Dùng lại cơ cấu món Canh chua" }).click();
  await expect(page.getByText("Đã dùng lại cơ cấu món Canh chua.")).toBeVisible();

  await page.getByRole("button", { name: "Xóa cơ cấu món Món chay 1" }).click();
  await page.getByRole("dialog").getByRole("button", { name: "Xóa", exact: true }).click();
  await expect(page.getByText("Cơ cấu món đã được dùng trong gói suất nên không xóa được. Bạn có thể chọn Ngừng dùng.")).toBeVisible();
  await expect(page.getByRole("dialog").getByRole("button", { name: "Xóa", exact: true })).toBeDisabled();
  await page.getByRole("dialog").getByRole("button", { name: "Hủy" }).click();

  await page.getByRole("button", { name: "Xóa cơ cấu món Canh chua" }).click();
  await page.getByRole("dialog").getByRole("button", { name: "Xóa", exact: true }).click();
  await expect(page.getByText("Đã xóa cơ cấu món Canh chua.")).toBeVisible();
});
