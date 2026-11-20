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
