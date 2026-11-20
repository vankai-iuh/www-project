import { z } from "zod";

/** Bỏ khoảng trắng, dấu chấm, dấu gạch trước khi kiểm, như backend (BR-01.1, Q-90). */
export const digitsOnly = (s: string) => s.replace(/[\s.-]/g, "");

// Câu thông báo trùng với @NotBlank, @Pattern của backend; dùng ở đăng ký (UC-01, UC-02) và gửi xác minh lại (UC-11).
export const legalNameField = z.string().trim().min(1, "Vui lòng nhập tên pháp lý.");
export const taxCodeField = z.string().transform(digitsOnly).pipe(
  z.string().min(1, "Vui lòng nhập mã số thuế.")
    .regex(/^\d{10}(\d{3})?$/, "Mã số thuế gồm 10 chữ số, hoặc 10 chữ số kèm 3 chữ số chi nhánh."),
);

export const FILE_ERROR = "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB.";
const MAX_BYTES = 5 * 1024 * 1024;
export const validFile = (f: File) => /\.(pdf|jpe?g|png)$/i.test(f.name) && f.size <= MAX_BYTES;

// Dùng chung ở đăng ký, lời mời hợp tác (UC-13), nhân viên (UC-04); câu thiếu giá trị đổi được theo từng biểu mẫu.
export const phoneField = (required = "Vui lòng nhập số điện thoại.") => z.string().transform(digitsOnly).pipe(
  z.string().min(1, required).regex(/^0\d{9}$/, "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0."),
);
export const emailField = (required = "Vui lòng nhập email.") =>
  z.string().trim().min(1, required).pipe(z.email("Email không đúng định dạng."));
export const passwordField = z.string().min(1, "Vui lòng nhập mật khẩu.")
  .regex(/^(?=.*\p{L})(?=.*\d).{8,72}$/u, "Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số.");
