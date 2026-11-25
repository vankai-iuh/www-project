import { describe, expect, it } from "vitest";
import type { ContractDetail } from "./api/contracts";
import { contractSchema, emptyScope, toFormValues, toRequest, weekdaysLabel, type ContractFormValues } from "./contract-schema";

const valid = (): ContractFormValues => ({
  representativeA: "Nguyễn Văn A", representativeATitle: "Giám đốc", representativeB: "Trần Văn B", representativeBTitle: "Giám đốc",
  servingTarget: "Toàn bộ nhân viên khối văn phòng",
  scopes: [{ mealTypeId: "1", weekdays: ["WED", "MON"], expectedMin: "50", expectedMax: "100" }],
  delivery: { pointName: "Cổng chính", street: "12 Tân Thuận Đông", province: "79", wardId: "1", receiverName: "Lê Thị C", receiverPhone: "0909 123 456", note: "" },
  startDate: "2030-02-01", endDate: "2030-12-31", billingCycle: "MONTH", paymentDueDays: "10", noticeDays: "30", partBText: "Điều 1.",
});
const messages = (v: ContractFormValues) => {
  const r = contractSchema.safeParse(v);
  return r.success ? [] : r.error.issues.map((i) => `${i.path.join(".")}: ${i.message}`);
};

describe("contractSchema", () => {
  it("nhận biểu mẫu đủ trường", () => expect(messages(valid())).toEqual([]));

  it("chặn phạm vi sai: trống, trùng loại bữa, không ngày, tối thiểu lớn hơn tối đa", () => {
    expect(messages({ ...valid(), scopes: [] })).toEqual(["scopes: Vui lòng thêm ít nhất một dòng phạm vi phục vụ."]);
    const s = valid().scopes[0];
    expect(messages({ ...valid(), scopes: [s, { ...s }] })).toEqual(["scopes.1.mealTypeId: Mỗi loại bữa chỉ có một dòng."]);
    expect(messages({ ...valid(), scopes: [{ ...emptyScope(), mealTypeId: "1", expectedMin: "1", expectedMax: "1" }] })).toEqual(["scopes.0.weekdays: Vui lòng chọn ít nhất một ngày phục vụ."]);
    expect(messages({ ...valid(), scopes: [{ ...s, expectedMin: "200" }] })).toEqual(["scopes.0.expectedMax: Số suất tối đa phải không nhỏ hơn số suất tối thiểu."]);
    expect(messages({ ...valid(), scopes: [{ ...s, expectedMax: "100001" }] })).toEqual(["scopes.0.expectedMax: Số suất dự kiến từ 1 đến 100.000."]);
  });

  it("ngày kết thúc phải sau ngày bắt đầu", () => {
    expect(messages({ ...valid(), endDate: "2030-02-01" })).toEqual(["endDate: Ngày kết thúc phải sau ngày bắt đầu."]);
  });

  it("hạn thanh toán bắt buộc 1 đến 90 khi chu kỳ khác Ngày, bỏ qua khi chu kỳ Ngày", () => {
    expect(messages({ ...valid(), paymentDueDays: "" })).toEqual(["paymentDueDays: Hạn thanh toán từ 1 đến 90 ngày."]);
    expect(messages({ ...valid(), paymentDueDays: "91" })).toEqual(["paymentDueDays: Hạn thanh toán từ 1 đến 90 ngày."]);
    expect(messages({ ...valid(), billingCycle: "DAY", paymentDueDays: "" })).toEqual([]);
  });

  it("số điện thoại theo Q-90 và báo trước 1 đến 365", () => {
    const v = valid();
    expect(messages({ ...v, delivery: { ...v.delivery, receiverPhone: "12345" } })).toEqual(["delivery.receiverPhone: Số điện thoại gồm 10 chữ số, bắt đầu bằng 0."]);
    expect(messages({ ...v, noticeDays: "366" })).toEqual(["noticeDays: Số ngày báo trước từ 1 đến 365."]);
  });
});

describe("toRequest", () => {
  it("chuẩn hóa số, điện thoại, thứ tự ngày; chu kỳ Ngày bỏ hạn thanh toán", () => {
    const r = toRequest(valid());
    expect(r.scopes[0]).toEqual({ mealTypeId: 1, weekdays: ["MON", "WED"], expectedMin: 50, expectedMax: 100 });
    expect(r.delivery.receiverPhone).toBe("0909123456");
    expect(r.paymentDueDays).toBe(10);
    expect(toRequest({ ...valid(), billingCycle: "DAY" }).paymentDueDays).toBeNull();
  });
});

describe("toFormValues", () => {
  it("hợp đồng mới tạo (nhiều trường trống) thành ô trống, chu kỳ mặc định Tháng", () => {
    const d = {
      partyA: { representative: null, representativeTitle: null }, partyB: { representative: "B", representativeTitle: "GĐ" },
      servingTarget: null, scopes: [], delivery: { pointName: "Cty", street: "1 A", wardId: 5, provinceId: 79, receiverName: null, receiverPhone: null, note: null },
      startDate: null, endDate: null, billingCycle: null, paymentDueDays: null, noticeDays: null, partBText: "Điều 1.",
    } as unknown as ContractDetail;
    const v = toFormValues(d);
    expect(v).toMatchObject({ representativeA: "", representativeB: "B", startDate: "", billingCycle: "MONTH", noticeDays: "" });
    expect(v.delivery).toMatchObject({ province: "79", wardId: "5", receiverPhone: "" });
  });
});

it("weekdaysLabel sắp theo thứ tự tuần", () => expect(weekdaysLabel(["SUN", "MON", "WED"])).toBe("T2, T4, CN"));
