import { z } from "zod";
import { digitsOnly } from "@/lib/validation";
import type { ContractDetail, ContractRequest } from "./api/contracts";

// Câu thông báo trùng với design/ui/dot-5-bang-gia-hop-dong.md mục 5, 6 và backend.
export const MSG = {
  invalid: "Vui lòng kiểm tra lại các trường được đánh dấu.",
  cancelReason: "Vui lòng nhập lý do hủy.",
  rejectReason: "Vui lòng nhập lý do từ chối.",
  stale: "Trạng thái đã thay đổi, vui lòng tải lại.",
  priceClause: "Đơn giá áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ.",
  payOnDelivery: "Thanh toán khi nhận hàng.",
  startHint: "Nên đặt ngày bắt đầu sớm hơn ngày phục vụ đầu tiên khoảng một tuần để kịp thiết lập thực đơn.",
};

export const WEEKDAYS = ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"] as const;
export type Weekday = (typeof WEEKDAYS)[number];
export const WEEKDAY_LABEL: Record<Weekday, string> = { MON: "T2", TUE: "T3", WED: "T4", THU: "T5", FRI: "T6", SAT: "T7", SUN: "CN" };
export const BILLING_CYCLES = { DAY: "Ngày", WEEK: "Tuần", MONTH: "Tháng", QUARTER: "Quý" } as const;
export type BillingCycle = keyof typeof BILLING_CYCLES;

const text = (required: string, max = 255) => z.string().trim().min(1, required).max(max, `Tối đa ${max} ký tự.`);
const int = (min: number, max: number, message: string) =>
  z.string().trim().refine((v) => /^\d+$/.test(v) && Number(v) >= min && Number(v) <= max, message);

const scope = z.object({
  mealTypeId: z.string().min(1, "Vui lòng chọn loại bữa."),
  weekdays: z.array(z.enum(WEEKDAYS)).min(1, "Vui lòng chọn ít nhất một ngày phục vụ."),
  expectedMin: int(1, 100_000, "Số suất dự kiến từ 1 đến 100.000."),
  expectedMax: int(1, 100_000, "Số suất dự kiến từ 1 đến 100.000."),
});

export const contractSchema = z.object({
  representativeA: text("Vui lòng nhập người đại diện."),
  representativeATitle: text("Vui lòng nhập chức vụ."),
  representativeB: text("Vui lòng nhập người đại diện."),
  representativeBTitle: text("Vui lòng nhập chức vụ."),
  servingTarget: text("Vui lòng nhập đối tượng phục vụ."),
  scopes: z.array(scope).min(1, "Vui lòng thêm ít nhất một dòng phạm vi phục vụ."),
  delivery: z.object({
    pointName: text("Vui lòng nhập tên điểm nhận."),
    street: text("Vui lòng nhập số nhà, đường."),
    province: z.string().min(1, "Vui lòng chọn Tỉnh/Thành phố."),
    wardId: z.string().min(1, "Vui lòng chọn Phường/Xã."),
    receiverName: text("Vui lòng nhập người nhận hàng."),
    receiverPhone: z.string().refine((v) => digitsOnly(v) !== "", "Vui lòng nhập số điện thoại.")
      .refine((v) => digitsOnly(v) === "" || /^0\d{9}$/.test(digitsOnly(v)), "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0."),
    note: z.string().max(1000, "Tối đa 1000 ký tự."),
  }),
  startDate: z.string().min(1, "Vui lòng nhập ngày bắt đầu."),
  endDate: z.string().min(1, "Vui lòng nhập ngày kết thúc."),
  billingCycle: z.enum(["DAY", "WEEK", "MONTH", "QUARTER"]),
  paymentDueDays: z.string(),
  noticeDays: int(1, 365, "Số ngày báo trước từ 1 đến 365."),
  partBText: text("Vui lòng nhập Phần B.", 50_000),
}).superRefine((v, ctx) => {
  const add = (path: (string | number)[], message: string) => ctx.addIssue({ code: "custom", path, message });
  const seen = new Set<string>();
  v.scopes.forEach((s, i) => {
    if (s.mealTypeId && seen.has(s.mealTypeId)) add(["scopes", i, "mealTypeId"], "Mỗi loại bữa chỉ có một dòng.");
    seen.add(s.mealTypeId);
    if (/^\d+$/.test(s.expectedMin) && /^\d+$/.test(s.expectedMax) && Number(s.expectedMin) > Number(s.expectedMax)) {
      add(["scopes", i, "expectedMax"], "Số suất tối đa phải không nhỏ hơn số suất tối thiểu.");
    }
  });
  if (v.startDate && v.endDate && v.endDate <= v.startDate) add(["endDate"], "Ngày kết thúc phải sau ngày bắt đầu.");
  if (v.billingCycle !== "DAY" && !/^\d+$/.test(v.paymentDueDays.trim())) add(["paymentDueDays"], "Hạn thanh toán từ 1 đến 90 ngày.");
  else if (v.billingCycle !== "DAY" && (Number(v.paymentDueDays) < 1 || Number(v.paymentDueDays) > 90)) add(["paymentDueDays"], "Hạn thanh toán từ 1 đến 90 ngày.");
});

export type ContractFormValues = z.input<typeof contractSchema>;

export const emptyScope = (): ContractFormValues["scopes"][number] => ({ mealTypeId: "", weekdays: [], expectedMin: "", expectedMax: "" });

export function toFormValues(d: ContractDetail): ContractFormValues {
  return {
    representativeA: d.partyA.representative ?? "", representativeATitle: d.partyA.representativeTitle ?? "",
    representativeB: d.partyB.representative ?? "", representativeBTitle: d.partyB.representativeTitle ?? "",
    servingTarget: d.servingTarget ?? "",
    scopes: d.scopes.map((s) => ({ mealTypeId: String(s.mealTypeId), weekdays: s.weekdays, expectedMin: String(s.expectedMin), expectedMax: String(s.expectedMax) })),
    delivery: {
      pointName: d.delivery.pointName ?? "", street: d.delivery.street ?? "", province: d.delivery.provinceId ? String(d.delivery.provinceId) : "",
      wardId: d.delivery.wardId ? String(d.delivery.wardId) : "", receiverName: d.delivery.receiverName ?? "",
      receiverPhone: d.delivery.receiverPhone ?? "", note: d.delivery.note ?? "",
    },
    startDate: d.startDate ?? "", endDate: d.endDate ?? "", billingCycle: d.billingCycle ?? "MONTH",
    paymentDueDays: d.paymentDueDays === null || d.paymentDueDays === undefined ? "" : String(d.paymentDueDays),
    noticeDays: d.noticeDays === null || d.noticeDays === undefined ? "" : String(d.noticeDays),
    partBText: d.partBText ?? "",
  };
}

/** Chu kỳ Ngày thì không gửi hạn thanh toán (backend lưu rỗng); số điện thoại gửi dạng 10 chữ số. */
export function toRequest(v: ContractFormValues): ContractRequest {
  return {
    representativeA: v.representativeA.trim(), representativeATitle: v.representativeATitle.trim(),
    representativeB: v.representativeB.trim(), representativeBTitle: v.representativeBTitle.trim(),
    servingTarget: v.servingTarget.trim(),
    scopes: v.scopes.map((s) => ({ mealTypeId: Number(s.mealTypeId), weekdays: WEEKDAYS.filter((w) => s.weekdays.includes(w)), expectedMin: Number(s.expectedMin), expectedMax: Number(s.expectedMax) })),
    delivery: {
      pointName: v.delivery.pointName.trim(), street: v.delivery.street.trim(), wardId: Number(v.delivery.wardId),
      receiverName: v.delivery.receiverName.trim(), receiverPhone: digitsOnly(v.delivery.receiverPhone), note: v.delivery.note.trim(),
    },
    startDate: v.startDate, endDate: v.endDate, billingCycle: v.billingCycle,
    paymentDueDays: v.billingCycle === "DAY" ? null : Number(v.paymentDueDays), noticeDays: Number(v.noticeDays), partBText: v.partBText,
  };
}

/** Nhãn ngày phục vụ của một dòng phạm vi: "T2, T3, T4". */
export const weekdaysLabel = (days: Weekday[]) => WEEKDAYS.filter((w) => days.includes(w)).map((w) => WEEKDAY_LABEL[w]).join(", ");
