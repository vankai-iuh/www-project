import { describe, expect, it } from "vitest";
import { ACCOUNT_FORMAT, checkDue, DUE_BEFORE_CREATED, DUE_BEFORE_SENT, DUE_REQUIRED, methodSchema, MISSING } from "./payment-rules";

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

  it("T8-14 hạn nháp: trống, trước ngày lập; T8-15 khi gửi trước hôm nay", () => {
    expect(checkDue("", "2027-02-02", "2027-02-02", false)).toBe(DUE_REQUIRED);
    expect(checkDue("2027-02-01", "2027-02-02", "2027-02-02", false)).toBe(DUE_BEFORE_CREATED);
    expect(checkDue("2027-02-10", "2027-02-02", "2027-02-12", false)).toBeNull();
    expect(checkDue("2027-02-10", "2027-02-02", "2027-02-12", true)).toBe(DUE_BEFORE_SENT);
    expect(checkDue("2027-02-12", "2027-02-02", "2027-02-12", true)).toBeNull();
  });
});
