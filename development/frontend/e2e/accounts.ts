// Tài khoản quản trị tạo lúc backend khởi động (app.admin.* trong application-local.yaml).
// Máy nào đổi mật khẩu thì đặt E2E_ADMIN_EMAIL, E2E_ADMIN_PASSWORD khi chạy.
export const admin = {
  email: process.env.E2E_ADMIN_EMAIL ?? "admin@ecatering.local",
  password: process.env.E2E_ADMIN_PASSWORD ?? "change-me-admin-password",
};
