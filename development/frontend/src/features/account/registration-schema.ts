import type { FieldValues, Path, UseFormReturn } from "react-hook-form";
import { z } from "zod";
import { ApiError } from "@/lib/api/client";

/** Phần dùng chung (không phải component) của biểu mẫu đăng ký UC-01, UC-02. */

/** Bỏ khoảng trắng, dấu chấm, dấu gạch trước khi kiểm, như backend (BR-01.1, Q-90). */
const digitsOnly = (s: string) => s.replace(/[\s.-]/g, "");

// Câu thông báo trùng với @NotBlank, @Pattern của các request đăng ký ở backend.
export const baseShape = {
  legalName: z.string().trim().min(1, "Vui lòng nhập tên pháp lý."),
  taxCode: z.string().transform(digitsOnly).pipe(
    z.string().min(1, "Vui lòng nhập mã số thuế.")
      .regex(/^\d{10}(\d{3})?$/, "Mã số thuế gồm 10 chữ số, hoặc 10 chữ số kèm 3 chữ số chi nhánh."),
  ),
  address: z.string().trim().min(1, "Vui lòng nhập số nhà và đường."),
  province: z.string().min(1, "Vui lòng chọn Tỉnh/Thành phố."),
  wardId: z.string().min(1, "Vui lòng chọn Phường/Xã."),
  contactName: z.string().trim().min(1, "Vui lòng nhập họ tên người liên hệ."),
  email: z.string().trim().min(1, "Vui lòng nhập email.").pipe(z.email("Email không đúng định dạng.")),
  phone: z.string().transform(digitsOnly).pipe(
    z.string().min(1, "Vui lòng nhập số điện thoại.").regex(/^0\d{9}$/, "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0."),
  ),
  password: z.string().min(1, "Vui lòng nhập mật khẩu.").regex(/^(?=.*\p{L})(?=.*\d).{8,72}$/u, "Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số."),
};

export const BASE_EMPTY = {
  legalName: "", taxCode: "", address: "", province: "", wardId: "", contactName: "", email: "", phone: "", password: "",
};

/** Lỗi trả về từ backend sau khi gửi: câu chung và, ở ngoại lệ đang chờ kích hoạt, id bản đăng ký để gửi lại link. */
export type SubmitProblem = { message: string; registrationId?: number };

export const GENERAL_ERROR = "Vui lòng kiểm tra lại các trường được đánh dấu.";

/**
 * Xử lý ApiError sau khi gửi: lỗi theo trường tô đỏ đúng ô; "Email đã được sử dụng." hiện dưới ô Email;
 * câu khác trả về để hiện dưới biểu mẫu (null nếu đã gắn vào ô).
 */
export function applySubmitError<T extends FieldValues>(e: unknown, form: UseFormReturn<T>): SubmitProblem | null {
  const err = e instanceof ApiError ? e : new ApiError(undefined);
  Object.entries(err.errors).forEach(([name, message]) => form.setError(name as Path<T>, { message }, { shouldFocus: true }));
  if (Object.keys(err.errors).length > 0) return null; // câu chung 4.1 đã hiện ở dòng lỗi chung của biểu mẫu
  if (err.message === "Email đã được sử dụng.") {
    form.setError("email" as Path<T>, { message: err.message }, { shouldFocus: true });
    return null;
  }
  const registrationId = err.properties.registrationId;
  return { message: err.message, registrationId: typeof registrationId === "number" ? registrationId : undefined };
}
