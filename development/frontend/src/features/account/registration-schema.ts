import type { FieldValues, Path, UseFormReturn } from "react-hook-form";
import { z } from "zod";
import { ApiError } from "@/lib/api/client";
import { emailField, legalNameField, passwordField, phoneField, taxCodeField } from "@/lib/validation";

/** Phần dùng chung (không phải component) của biểu mẫu đăng ký UC-01, UC-02. */

// Câu thông báo trùng với @NotBlank, @Pattern của các request đăng ký ở backend.
export const baseShape = {
  legalName: legalNameField,
  taxCode: taxCodeField,
  address: z.string().trim().min(1, "Vui lòng nhập số nhà và đường."),
  province: z.string().min(1, "Vui lòng chọn Tỉnh/Thành phố."),
  wardId: z.string().min(1, "Vui lòng chọn Phường/Xã."),
  contactName: z.string().trim().min(1, "Vui lòng nhập họ tên người liên hệ."),
  email: emailField(),
  phone: phoneField(),
  password: passwordField,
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
