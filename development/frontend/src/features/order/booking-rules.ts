import { formatDateTime } from "@/lib/format";
import type { BookingView, MenuGroup, MenuPortion, MenuShift } from "./api/bookings";

const time = new Intl.DateTimeFormat("vi-VN", { hour: "2-digit", minute: "2-digit", hour12: false, timeZone: "Asia/Ho_Chi_Minh" });

/** UC-32 ngoại lệ 6.3, cùng câu với backend (BookingService.CHOICE). */
export const choiceMessage = (n: number, group: string, portion: string) =>
  `Vui lòng chọn ít nhất 1 và tối đa ${n} món ở nhóm ${group} của ${portion}.`;

export const NO_SHIFT = "Không có ca nào đang mở hoặc sắp mở.";

/** "Chọn 1 trong 2" hoặc "Chọn từ 1 tới 2 trong 3" (thiết kế đợt 7 mục 3.1). */
export function choiceLabel(g: MenuGroup) {
  return g.choose === 1 ? `Chọn 1 trong ${g.dishes.length}` : `Chọn từ 1 tới ${g.choose} trong ${g.dishes.length}`;
}

/** BR-32.5: mỗi nhóm có lựa chọn từ 1 tới n món; trả câu lỗi của nhóm đầu tiên sai, không sai thì null. */
export function checkSelection(portion: MenuPortion, picked: number[]): string | null {
  for (const g of portion.groups) {
    if (g.fixed) continue;
    const count = g.dishes.filter((d) => picked.includes(d.id)).length;
    if (count < 1 || count > g.choose) return choiceMessage(g.choose, g.categoryName, portion.name);
  }
  return null;
}

/** Bấm một món: nhóm chọn 1 thì thay món đã chọn, nhóm chọn nhiều thì bật tắt. */
export function toggleDish(group: MenuGroup, picked: number[], dishId: number): number[] {
  const inGroup = new Set(group.dishes.map((d) => d.id));
  if (picked.includes(dishId)) return picked.filter((id) => id !== dishId);
  return group.choose === 1 ? [...picked.filter((id) => !inGroup.has(id)), dishId] : [...picked, dishId];
}

/** Món người dùng đã chọn ở các nhóm có lựa chọn của lượt đặt hiện có (bỏ món đi kèm). */
export function pickedOf(booking: BookingView | null, portion: MenuPortion | undefined): number[] {
  if (!booking || !portion) return [];
  const selectable = new Set(portion.groups.filter((g) => !g.fixed).flatMap((g) => g.dishes.map((d) => d.id)));
  return booking.dishes.map((d) => d.id).filter((id) => selectable.has(id));
}

/** Nhãn tình trạng ca (mục 1). */
export function stateLabel(s: MenuShift) {
  if (s.state === "OPEN") return `Đang mở, đặt trước ${time.format(new Date(s.closeAt))}`;
  if (s.state === "NOT_OPEN") return `Chưa mở. Mở lúc ${formatDateTime(s.openAt)}`;
  return "Đã đóng";
}

/** "Đã đặt Suất thường, Phần mặn: Cá basa sốt cà, Canh bí đỏ". */
export function bookingSummary(b: BookingView) {
  return `Đã đặt ${b.packageName}, ${b.portionName}: ${b.dishes.map((d) => d.name).join(", ")}`;
}

/** Cộng ngày cho chuỗi yyyy-MM-dd. */
export function addDays(iso: string, days: number) {
  const d = new Date(`${iso}T00:00:00Z`);
  d.setUTCDate(d.getUTCDate() + days);
  return d.toISOString().slice(0, 10);
}
