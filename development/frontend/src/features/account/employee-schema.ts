import { z } from "zod";
import { emailField, passwordField, phoneField } from "@/lib/validation";

const base = {
  employeeCode: z.string().trim().min(1, "Vui lòng nhập mã nhân viên.").max(30, "Mã nhân viên tối đa 30 ký tự."),
  fullName: z.string().trim().min(1, "Vui lòng nhập họ tên.").max(255, "Họ tên tối đa 255 ký tự."),
  departmentName: z.string().trim().min(1, "Vui lòng nhập phòng ban.").max(100, "Phòng ban tối đa 100 ký tự."),
  phone: phoneField(),
};

/** Thêm nhân viên (UC-04 bước 2): có email. */
export const addEmployeeSchema = z.object({ ...base, email: emailField() });
/** Sửa: email chỉ đọc, không kiểm và không gửi (Q-72). */
export const editEmployeeSchema = z.object({ ...base, email: z.string() });
export type EmployeeInput = z.input<typeof addEmployeeSchema>;

/** Đặt mật khẩu (UC-04 bước 5): quy tắc Q-89 như đăng ký, nhập lại phải khớp. */
export const setPasswordSchema = z.object({ password: passwordField, confirm: z.string().min(1, "Vui lòng nhập lại mật khẩu.") })
  .refine((v) => v.password === v.confirm, { path: ["confirm"], message: "Mật khẩu nhập lại không khớp." });

export const INVALID_LINK = "Link đặt mật khẩu không hợp lệ hoặc đã hết hạn. Vui lòng liên hệ Admin doanh nghiệp để được gửi lại.";
export const DUPLICATE_EMPLOYEE = "Mã NV đã tồn tại trong doanh nghiệp hoặc email đã được sử dụng.";

export const STATUS_LABEL = { PENDING_ACTIVATION: "Chờ đặt mật khẩu", ACTIVE: "Đang hoạt động", DISABLED: "Đã vô hiệu hóa" } as const;
export const ROLE_LABEL = { COMPANY_ADMIN: "Admin", EMPLOYEE: "Nhân viên" } as const;
