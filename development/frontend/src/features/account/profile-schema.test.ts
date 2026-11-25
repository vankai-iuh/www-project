import { describe, expect, it } from "vitest";
import { changePasswordSchema, PASSWORD_WEAK, PROFILE_INVALID, profileSchema, resetPasswordSchema } from "./profile-schema";

const first = (r: { success: boolean; error?: { issues: { message: string }[] } }) => (r.success ? null : r.error!.issues[0].message);

describe("profile schema", () => {
  it("T9-03 họ tên trống, số điện thoại sai định dạng; số có dấu cách, dấu chấm thì hợp lệ", () => {
    expect(first(profileSchema.safeParse({ fullName: " ", phone: "0901234567" }))).toBe(PROFILE_INVALID);
    expect(first(profileSchema.safeParse({ fullName: "Lan", phone: "12345" }))).toBe(PROFILE_INVALID);
    expect(profileSchema.parse({ fullName: "Lan", phone: "0901.234 567" }).phone).toBe("0901234567");
    expect(first(profileSchema.safeParse({ fullName: "Lan", phone: "" }))).toBeNull();
  });

  it("T9-07 mật khẩu mới yếu, nhập lại không khớp", () => {
    expect(first(changePasswordSchema.safeParse({ currentPassword: "a", newPassword: "MatKhau@456", confirmPassword: "khac" })))
      .toBe(PASSWORD_WEAK);
    expect(first(changePasswordSchema.safeParse({ currentPassword: "a", newPassword: "ngan1", confirmPassword: "ngan1" }))).not.toBeNull();
    expect(first(resetPasswordSchema.safeParse({ newPassword: "MatKhau@456", confirmPassword: "MatKhau@456" }))).toBeNull();
  });
});
