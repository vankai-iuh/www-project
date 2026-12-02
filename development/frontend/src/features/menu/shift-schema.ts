import { z } from "zod";
import { formatDate, formatMoney } from "@/lib/format";

// Câu thông báo trùng với đặc tả UC-26, UC-27 và backend (design/ui/dot-6-ca-an-thuc-don.md mục 9).
export const SHIFT_MSG = {
  order: "Giờ mở đặt món phải trước giờ đóng, và giờ đóng phải trước giờ giao.",
  editNote: "Các tuần đã khởi tạo không đổi cho tới khi bạn dùng Cập nhật cấu hình mới nhất.",
  allUsed: "Tất cả các gói đã có thực đơn phục vụ trong ca này.",
  noDay: "Vui lòng chọn ít nhất một ngày áp dụng.",
  name: "Vui lòng nhập tên thực đơn phục vụ.",
};

export const WEEKDAYS = ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"] as const;
export type Weekday = (typeof WEEKDAYS)[number];
export const WEEKDAY_NAME: Record<string, string> = {
  MON: "Thứ Hai", TUE: "Thứ Ba", WED: "Thứ Tư", THU: "Thứ Năm", FRI: "Thứ Sáu", SAT: "Thứ Bảy", SUN: "Chủ Nhật",
};

/** Giá hiện hành hoặc "Gói có hiệu lực từ <ngày>" (BR-27.7). */
export function priceLabel(p: { currentPrice: number | null; effectiveFrom: string | null }) {
  if (p.effectiveFrom) return `Gói có hiệu lực từ ${formatDate(p.effectiveFrom)}`;
  return p.currentPrice == null ? "Gói không còn trong bảng giá" : formatMoney(p.currentPrice);
}

/** "14:00:00" (backend) thành "14:00" cho ô giờ. */
export const hhmm = (t: string | null | undefined) => (t ?? "").slice(0, 5);

const minutes = (offset: string, t: string) => Number(offset) * 1440 + Number(t.slice(0, 2)) * 60 + Number(t.slice(3, 5));

/** BR-26.10: giờ mẫu muộn hơn hoặc bằng giờ giao là của ngày hôm trước (vd Trưa mở 14:00, giao 11:15). */
export function inferOffset(time: string, delivery: string): "-1" | "0" {
  return hhmm(time) >= hhmm(delivery) ? "-1" : "0";
}

/** "14:00 ngày hôm trước" hoặc "09:00". */
export function describeTime(offset: number, time: string) {
  return offset === -1 ? `${hhmm(time)} ngày hôm trước` : hhmm(time);
}

/** Ngày trong tuần theo thứ tự, nối bằng dấu phẩy; liền nhau từ ba ngày thì viết "Thứ Hai đến Thứ Bảy". */
export function describeWeekdays(days: string[]) {
  const idx = WEEKDAYS.filter((d) => days.includes(d)).map((d) => WEEKDAYS.indexOf(d));
  if (idx.length === 0) return "";
  const contiguous = idx.every((v, i) => i === 0 || v === idx[i - 1] + 1);
  if (contiguous && idx.length >= 3) return `${WEEKDAY_NAME[WEEKDAYS[idx[0]]]} đến ${WEEKDAY_NAME[WEEKDAYS[idx[idx.length - 1]]]}`;
  return idx.map((i) => WEEKDAY_NAME[WEEKDAYS[i]]).join(", ");
}

const time = (message: string) => z.string().regex(/^\d{2}:\d{2}$/, message);

export const shiftSchema = z.object({
  mealTypeId: z.string().min(1, "Vui lòng chọn loại bữa."),
  openDayOffset: z.enum(["-1", "0"]),
  openTime: time("Vui lòng nhập giờ mở đặt món."),
  closeDayOffset: z.enum(["-1", "0"]),
  closeTime: time("Vui lòng nhập giờ đóng đặt món."),
  deliveryTime: time("Vui lòng nhập giờ giao dự kiến."),
}).superRefine((v, ctx) => {
  if (!/^\d{2}:\d{2}$/.test(v.openTime) || !/^\d{2}:\d{2}$/.test(v.closeTime) || !/^\d{2}:\d{2}$/.test(v.deliveryTime)) return;
  const open = minutes(v.openDayOffset, v.openTime);
  const close = minutes(v.closeDayOffset, v.closeTime);
  if (open >= close || close >= minutes("0", v.deliveryTime)) ctx.addIssue({ code: "custom", path: ["closeTime"], message: SHIFT_MSG.order });
});
export type ShiftFormValues = z.infer<typeof shiftSchema>;

/**
 * UC-27 bước 3 đến 5. defaults: khóa "i<id cơ cấu món>" (tránh RHF hiểu số là chỉ số mảng), giá trị id món hoặc rỗng.
 * Dòng chưa chạm tới có giá trị undefined (gói vừa chọn, ô món mặc định chưa có giá trị ban đầu) nên phải nhận undefined,
 * nếu không bước kiểm báo lỗi ở ô không hiện thông báo và nút Lưu như không hoạt động.
 */
export const servingMenuSchema = z.object({
  packageCode: z.string().min(1, "Vui lòng chọn gói."),
  name: z.string().trim().min(1, SHIFT_MSG.name).max(100, "Tên thực đơn phục vụ tối đa 100 ký tự."),
  weekdays: z.array(z.string()).min(1, SHIFT_MSG.noDay),
  defaults: z.record(z.string(), z.string().optional()),
});
export type ServingMenuFormValues = z.infer<typeof servingMenuSchema>;

export const toServingMenuRequest = (v: ServingMenuFormValues) => ({
  packageCode: v.packageCode, name: v.name.trim(), weekdays: WEEKDAYS.filter((d) => v.weekdays.includes(d)),
  defaults: Object.entries(v.defaults).filter(([, dish]) => !!dish)
    .map(([k, dish]) => ({ structureItemId: Number(k.slice(1)), dishId: Number(dish) })),
});

export const toShiftRequest = (v: ShiftFormValues) => ({
  mealTypeId: Number(v.mealTypeId), openDayOffset: Number(v.openDayOffset), openTime: v.openTime,
  closeDayOffset: Number(v.closeDayOffset), closeTime: v.closeTime, deliveryTime: v.deliveryTime,
});
