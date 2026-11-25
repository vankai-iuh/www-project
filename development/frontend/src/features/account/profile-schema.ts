import { z } from "zod";
import { digitsOnly, passwordField } from "@/lib/validation";

// Cùng câu với backend (ProfileService).
export const PROFILE_INVALID = "Vui lòng kiểm tra lại họ tên và số điện thoại.";                 // UC-41 4.1
export const PASSWORD_WEAK = "Mật khẩu mới chưa đạt yêu cầu hoặc hai lần nhập không khớp.";       // UC-41 3a.2.2, 1a.4.2
export const RESET_INVALID = "Link đặt lại mật khẩu không còn hiệu lực. Vui lòng yêu cầu lại.";   // UC-41 1a.4.1

/** BR-41.2: họ tên bắt buộc; số điện thoại trống được, có thì 10 chữ số bắt đầu bằng 0 (Q-90), bỏ dấu cách, chấm, gạch. */
export const profileSchema = z.object({
  fullName: z.string().trim().min(1, PROFILE_INVALID).max(255, PROFILE_INVALID),
  phone: z.string().transform(digitsOnly).refine((s) => s === "" || /^0\d{9}$/.test(s), PROFILE_INVALID),
});
export type ProfileInput = z.input<typeof profileSchema>;

const newPassword = { newPassword: passwordField, confirmPassword: z.string() };
const matches = (v: { newPassword: string; confirmPassword: string }) => v.newPassword === v.confirmPassword;

/** Luồng 3a (BR-41.3, Q-89): mật khẩu hiện tại bắt buộc, mật khẩu mới theo quy tắc đăng ký, nhập lại khớp. */
export const changePasswordSchema = z.object({ currentPassword: z.string().min(1, "Vui lòng nhập mật khẩu hiện tại."), ...newPassword })
  .refine(matches, { path: ["confirmPassword"], message: PASSWORD_WEAK });

/** Luồng 1a.3. */
export const resetPasswordSchema = z.object(newPassword).refine(matches, { path: ["confirmPassword"], message: PASSWORD_WEAK });
