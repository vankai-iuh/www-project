import { describe, expect, test } from "vitest";
import type { ContractDetail, Termination } from "./api/contracts";
import { addDays, terminationState, validateTermination } from "./termination-rules";

const TODAY = "2027-03-01";
const END = "2027-10-11";

describe("validateTermination (UC-21 4.1 đến 4.3)", () => {
  test("T9-22 thiếu lý do, lý do quá 1000 ký tự", () => {
    expect(validateTermination("AGREEMENT", " ", "2027-03-31", TODAY, END, 30).reason).toBe("Vui lòng nhập lý do chấm dứt.");
    expect(validateTermination("CANCEL", "", "", TODAY, END, 30).reason).toBe("Vui lòng nhập lý do hủy.");
    expect(validateTermination("AGREEMENT", "x".repeat(1001), "2027-03-31", TODAY, END, 30).reason).toBe("Lý do tối đa 1000 ký tự.");
  });

  test("T9-23 ngày chấm dứt là hôm nay, bằng hoặc sau ngày kết thúc, bỏ trống", () => {
    const range = "Ngày chấm dứt phải từ ngày mai trở đi và trước ngày kết thúc hợp đồng (11/10/2027).";
    for (const d of [TODAY, END, "2027-12-01", ""]) {
      expect(validateTermination("AGREEMENT", "Lý do", d, TODAY, END, 30).terminationDate).toBe(range);
    }
    expect(validateTermination("AGREEMENT", "Lý do", "2027-03-02", TODAY, END, 30)).toEqual({});
  });

  test("T9-21 đơn phương sớm hơn ngày báo trước; thỏa thuận không xét", () => {
    expect(validateTermination("UNILATERAL", "Lý do", "2027-03-30", TODAY, END, 30).terminationDate)
      .toBe("Hợp đồng quy định báo trước 30 ngày. Ngày chấm dứt sớm nhất là 31/03/2027.");
    expect(validateTermination("UNILATERAL", "Lý do", "2027-03-31", TODAY, END, 30)).toEqual({});
    expect(validateTermination("AGREEMENT", "Lý do", "2027-03-02", TODAY, END, 30)).toEqual({});
    expect(validateTermination("CANCEL", "Lý do", "", TODAY, END, 30)).toEqual({});
  });

  test("addDays qua tháng", () => expect(addDays("2027-01-31", 1)).toBe("2027-02-01"));
});

const req = (t: Partial<Termination>): Termination => ({
  id: 1, kind: "AGREEMENT", side: "SUPPLIER", reason: "r", terminationDate: "2027-03-31", status: "OPEN",
  responseReason: null, createdAt: "2027-03-01T02:00:00Z", respondedAt: null, ...t,
});
const detail = (d: Partial<ContractDetail>) => ({ status: "ACTIVE", terminationDate: null, terminationRequests: [], ...d }) as ContractDetail;

describe("terminationState", () => {
  test("ACTIVE không có đề xuất: chấm dứt; CONFIRMED: hủy; đề xuất đang chờ thì không gửi thêm", () => {
    expect(terminationState(detail({}), "COMPANY", TODAY).request).toBe("TERMINATE");
    expect(terminationState(detail({ status: "CONFIRMED" }), "COMPANY", TODAY).request).toBe("CANCEL");
    const s = terminationState(detail({ terminationRequests: [req({})] }), "COMPANY", TODAY);
    expect(s.request).toBeNull();
    expect(s.open?.id).toBe(1);
  });

  test("thông báo đơn phương của mình rút được trước ngày chấm dứt, bên kia và đúng ngày thì không", () => {
    const d = detail({ status: "TERMINATING", terminationDate: "2027-03-31",
      terminationRequests: [req({ kind: "UNILATERAL", side: "COMPANY", status: "ACCEPTED" })] });
    expect(terminationState(d, "COMPANY", TODAY).notice?.id).toBe(1);
    expect(terminationState(d, "SUPPLIER", TODAY).notice).toBeUndefined();
    expect(terminationState(d, "COMPANY", "2027-03-31").notice).toBeUndefined();
    expect(terminationState(d, "COMPANY", TODAY).request).toBeNull();
  });
});
