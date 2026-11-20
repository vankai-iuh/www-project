import { expect, test } from "vitest";
import { addEmployeeSchema, editEmployeeSchema, setPasswordSchema } from "./employee-schema";

const valid = { employeeCode: " NV001 ", fullName: "Nguyễn An", departmentName: "Kế toán", email: "an@example.test", phone: "0909 123 456" };
const messages = (r: { success: boolean; error?: { issues: { message: string }[] } }) => r.error?.issues.map((i) => i.message) ?? [];

test("thêm nhân viên: hợp lệ thì chuẩn hóa mã NV và số điện thoại", () => {
  const r = addEmployeeSchema.safeParse(valid);
  expect(r.success && r.data).toMatchObject({ employeeCode: "NV001", phone: "0909123456" });
});

test("thêm nhân viên: thiếu mã, họ tên, phòng ban, email hiện đúng câu của thiết kế", () => {
  const r = addEmployeeSchema.safeParse({ ...valid, employeeCode: " ", fullName: "", departmentName: "", email: "", phone: "" });
  expect(messages(r)).toEqual(expect.arrayContaining([
    "Vui lòng nhập mã nhân viên.", "Vui lòng nhập họ tên.", "Vui lòng nhập phòng ban.", "Vui lòng nhập email.", "Vui lòng nhập số điện thoại.",
  ]));
});

test("mã NV tối đa 30, phòng ban tối đa 100, số điện thoại và email sai định dạng", () => {
  const r = addEmployeeSchema.safeParse({ ...valid, employeeCode: "A".repeat(31), departmentName: "B".repeat(101), phone: "123", email: "x" });
  expect(messages(r)).toEqual(expect.arrayContaining([
    "Mã nhân viên tối đa 30 ký tự.", "Phòng ban tối đa 100 ký tự.", "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.", "Email không đúng định dạng.",
  ]));
});

test("sửa nhân viên: email không bị kiểm", () => {
  expect(editEmployeeSchema.safeParse({ ...valid, email: "" }).success).toBe(true);
});

test("đặt mật khẩu: quy tắc Q-89 và nhập lại khớp", () => {
  expect(messages(setPasswordSchema.safeParse({ password: "abc", confirm: "abc" }))).toContain("Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số.");
  expect(messages(setPasswordSchema.safeParse({ password: "MatKhau123", confirm: "MatKhau124" }))).toContain("Mật khẩu nhập lại không khớp.");
  expect(setPasswordSchema.safeParse({ password: "MatKhau123", confirm: "MatKhau123" }).success).toBe(true);
});
