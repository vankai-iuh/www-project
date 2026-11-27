import { expect, test, type Page } from "@playwright/test";
import { latestSetPasswordToken } from "./db.ts";
import { loginAs, logout, open, PASSWORD, registerAndActivateCompany, unique } from "./partner-helpers.ts";

// UC-04 theo design/ui/dot-4-hop-tac-nhan-vien.md mục 7. Một doanh nghiệp mới cho cả chuỗi bước (chạy tuần tự).
test.describe.configure({ mode: "serial" });

const NAME = "Trần Văn Nam";
const CODE = `NV${unique().slice(-6)}`;
const employeeEmail = `e2e+nv${unique()}@example.test`;
let adminEmail = "";

const rowMenu = (page: Page) => page.getByRole("button", { name: `Thao tác của ${NAME}` });
const pickItem = async (page: Page, item: string) => {
  await rowMenu(page).click();
  await page.getByRole("menuitem", { name: item }).click();
};

test("thêm nhân viên; thêm lại cùng mã hiện câu 4.1 và giữ dữ liệu", async ({ page }) => {
  adminEmail = await registerAndActivateCompany(page);
  await loginAs(page, adminEmail, PASSWORD, /\/company$/);
  // Ô nhắc mã tạm ADMIN-01 và ô lời mời trên trang tổng quan.
  await expect(page.getByText("Cập nhật mã nhân viên tạm")).toBeVisible();
  await expect(page.getByText("Lời mời đang chờ")).toBeVisible();

  await open(page, "/company/employees", "Nhân viên");
  await page.getByRole("button", { name: "Thêm nhân viên" }).click();
  const dialog = page.getByRole("dialog");
  await dialog.getByRole("button", { name: "Lưu" }).click();
  await expect(dialog.getByText("Vui lòng nhập mã nhân viên.")).toBeVisible();
  await dialog.getByLabel("Mã NV").fill(CODE);
  await dialog.getByLabel("Họ tên").fill(NAME);
  await dialog.getByLabel("Phòng ban").fill("Kế toán");
  await dialog.getByLabel("Email").fill(employeeEmail);
  await dialog.getByLabel("Số điện thoại").fill("0912 345 678");
  await dialog.getByRole("button", { name: "Lưu" }).click();
  await expect(page.getByText(`Đã thêm nhân viên ${NAME} (${CODE}).`)).toBeVisible();
  await expect(page.getByText("Chờ đặt mật khẩu").filter({ visible: true }).first()).toBeVisible();

  await page.getByRole("button", { name: "Thêm nhân viên" }).click();
  await dialog.getByLabel("Mã NV").fill(CODE);
  await dialog.getByLabel("Họ tên").fill("Người Khác");
  await dialog.getByLabel("Phòng ban").fill("Kế toán");
  await dialog.getByLabel("Email").fill(`e2e+khac${unique()}@example.test`);
  await dialog.getByLabel("Số điện thoại").fill("0912345679");
  await dialog.getByRole("button", { name: "Lưu" }).click();
  await expect(dialog.getByText("Mã NV đã tồn tại trong doanh nghiệp hoặc email đã được sử dụng.")).toBeVisible();
  await expect(dialog.getByLabel("Họ tên")).toHaveValue("Người Khác");
});

test("đặt mật khẩu bằng token trong email rồi đăng nhập; link dùng lại bị từ chối", async ({ page }) => {
  const token = latestSetPasswordToken(employeeEmail);
  await open(page, `/set-password?token=${token}`, "Đặt mật khẩu");
  await page.getByLabel("Mật khẩu mới").fill(PASSWORD);
  await page.getByLabel("Nhập lại mật khẩu").fill("KhacMatKhau1");
  await page.getByRole("button", { name: "Đặt mật khẩu" }).click();
  await expect(page.getByText("Mật khẩu nhập lại không khớp.")).toBeVisible();
  await page.getByLabel("Nhập lại mật khẩu").fill(PASSWORD);
  await page.getByRole("button", { name: "Đặt mật khẩu" }).click();
  await expect(page.getByText("Đã đặt mật khẩu. Bạn có thể đăng nhập.")).toBeVisible();
  await page.getByRole("main").getByRole("link", { name: "Đăng nhập" }).click();
  await loginAs(page, employeeEmail, PASSWORD, /\/employee\/menu$/);
  await logout(page);

  await open(page, `/set-password?token=${token}`, "Đặt mật khẩu");
  await page.getByLabel("Mật khẩu mới").fill(PASSWORD);
  await page.getByLabel("Nhập lại mật khẩu").fill(PASSWORD);
  await page.getByRole("button", { name: "Đặt mật khẩu" }).click();
  await expect(page.getByText("Link đặt mật khẩu không hợp lệ hoặc đã hết hạn. Vui lòng liên hệ Admin doanh nghiệp để được gửi lại.")).toBeVisible();
});

test("nâng quyền, vô hiệu hóa (đăng nhập bị chặn), kích hoạt lại; dòng của chính mình không có hạ quyền", async ({ page }) => {
  await loginAs(page, adminEmail, PASSWORD, /\/company$/);
  await open(page, "/company/employees", "Nhân viên");

  await pickItem(page, "Nâng lên Admin");
  await page.getByRole("dialog").getByRole("button", { name: "Xác nhận" }).click();
  await expect(page.getByText(`Đã cập nhật quyền của ${NAME}.`)).toBeVisible();

  await pickItem(page, "Vô hiệu hóa");
  await expect(page.getByText(`Vô hiệu hóa tài khoản ${NAME} (${CODE})? Nhân viên sẽ bị đăng xuất, các lượt đặt chưa chốt bị hủy, lịch sử đặt món được giữ.`)).toBeVisible();
  await page.getByRole("dialog").getByRole("button", { name: "Vô hiệu hóa" }).click();
  await expect(page.getByText(`Đã vô hiệu hóa tài khoản ${NAME}.`)).toBeVisible();
  await expect(page.getByText("Đã vô hiệu hóa", { exact: true }).filter({ visible: true }).first()).toBeVisible();

  await logout(page);
  await page.getByLabel("Email").fill(employeeEmail);
  await page.getByLabel("Mật khẩu").fill(PASSWORD);
  await page.getByRole("button", { name: "Đăng nhập" }).click();
  await expect(page.getByRole("alert")).toBeVisible();
  await expect(page).toHaveURL(/\/login$/);

  await loginAs(page, adminEmail, PASSWORD, /\/company$/);
  await open(page, "/company/employees", "Nhân viên");
  await pickItem(page, "Kích hoạt lại");
  await page.getByRole("dialog").getByRole("button", { name: "Kích hoạt lại" }).click();
  await expect(page.getByText(`Đã kích hoạt lại tài khoản ${NAME} (${CODE}).`)).toBeVisible();

  // Admin đầu tiên (chính mình): có Sửa nhưng không có Vô hiệu hóa, Hạ quyền Admin (đề xuất 10).
  await page.getByRole("button", { name: /^Thao tác của Nguyễn Thị Lan/ }).click();
  await expect(page.getByRole("menuitem", { name: "Sửa" })).toBeVisible();
  await expect(page.getByRole("menuitem", { name: "Vô hiệu hóa" })).toHaveCount(0);
  await expect(page.getByRole("menuitem", { name: "Hạ quyền Admin" })).toHaveCount(0);
});
