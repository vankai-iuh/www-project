import { expect, test } from "vitest";
import { CONTACT_REQUIRED, declineSchema, invitationSchema } from "./invitation-schema";

const valid = { contactName: "Lê Hoa", contactPhone: "0909 123 456", contactEmail: "hoa@example.test", requestSampleMenu: true, requestPriceList: false, message: "" };
const messages = (r: { error?: { issues: { message: string }[] } }) => r.error?.issues.map((i) => i.message) ?? [];

test("lời mời: thiếu người liên hệ thì cả ba ô báo câu 4.1", () => {
  const r = invitationSchema.safeParse({ ...valid, contactName: " ", contactPhone: "", contactEmail: "" });
  expect(messages(r).filter((m) => m === CONTACT_REQUIRED)).toHaveLength(3);
});

test("lời mời: sai định dạng dùng câu sẵn có; lời nhắn quá 1000 ký tự", () => {
  const r = invitationSchema.safeParse({ ...valid, contactPhone: "12", contactEmail: "abc", message: "x".repeat(1001) });
  expect(messages(r)).toEqual(expect.arrayContaining([
    "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.", "Email không đúng định dạng.", "Lời nhắn tối đa 1000 ký tự.",
  ]));
  expect(invitationSchema.safeParse(valid).success).toBe(true);
});

test("từ chối: lý do trống sau trim báo câu 5a.2.1", () => {
  expect(messages(declineSchema.safeParse({ reason: "  " }))).toEqual(["Vui lòng nhập lý do từ chối."]);
  expect(declineSchema.safeParse({ reason: "Chưa phù hợp" }).success).toBe(true);
});
