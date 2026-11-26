import { describe, expect, it } from "vitest";
import { ACCOUNT_FORMAT, checkDue, checkRecord, REF_REQUIRED, DUE_BEFORE_CREATED, DUE_BEFORE_SENT, DUE_REQUIRED, methodSchema, MISSING } from "./payment-rules";

const issue = (v: Record<string, string>) => {
  const r = methodSchema.safeParse({ type: "BANK_TRANSFER", bankId: "1", accountNo: "0123456789", accountHolder: "A", ...v });
  return r.success ? null : r.error.issues[0].message;
};

describe("payment rules", () => {
  it("T8-03 Chuyển khoản thiếu ngân hàng, số tài khoản hoặc chủ tài khoản; số tài khoản sai dạng", () => {
    expect(issue({})).toBeNull();
    expect(issue({ bankId: "" })).toBe(MISSING);
    expect(issue({ accountNo: " " })).toBe(MISSING);
    expect(issue({ accountHolder: "" })).toBe(MISSING);
    expect(issue({ accountNo: "12ab" })).toBe(ACCOUNT_FORMAT);
    expect(issue({ type: "CASH", bankId: "", accountNo: "", accountHolder: "" })).toBeNull();
  });

  it("T8-40 số tiền bằng 0, âm, lẻ, vượt số còn phải thu; Chuyển khoản thiếu mã giao dịch", () => {
    const msg = "Số tiền ghi nhận không hợp lệ. Số còn phải thu là 70.000đ.";
    expect(checkRecord(0, 70000, false, "", "70.000đ")).toBe(msg);
    expect(checkRecord(-1, 70000, false, "", "70.000đ")).toBe(msg);
    expect(checkRecord(1.5, 70000, false, "", "70.000đ")).toBe(msg);
    expect(checkRecord(70001, 70000, false, "", "70.000đ")).toBe(msg);
    expect(checkRecord(70000, 70000, true, " ", "70.000đ")).toBe(REF_REQUIRED);
    expect(checkRecord(70000, 70000, true, "FT1", "70.000đ")).toBeNull();
    expect(checkRecord(30000, 70000, false, "", "70.000đ")).toBeNull();
  });

  it("T8-14 hạn nháp: trống, trước ngày lập; T8-15 khi gửi trước hôm nay", () => {
    expect(checkDue("", "2027-02-02", "2027-02-02", false)).toBe(DUE_REQUIRED);
    expect(checkDue("2027-02-01", "2027-02-02", "2027-02-02", false)).toBe(DUE_BEFORE_CREATED);
    expect(checkDue("2027-02-10", "2027-02-02", "2027-02-12", false)).toBeNull();
    expect(checkDue("2027-02-10", "2027-02-02", "2027-02-12", true)).toBe(DUE_BEFORE_SENT);
    expect(checkDue("2027-02-12", "2027-02-02", "2027-02-12", true)).toBeNull();
  });
});
