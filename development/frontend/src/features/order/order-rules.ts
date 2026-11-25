import type { OrderStatus, PortionLine } from "./api/orders";

export const STATUS_LABEL: Record<OrderStatus, string> = {
  CLOSED: "Đã chốt", DELIVERING: "Đang giao", DELIVERED: "Đã giao", COMPLETED: "Hoàn thành",
};
export const STATUS_BADGE = { CLOSED: "pending", DELIVERING: "info", DELIVERED: "warning", COMPLETED: "success" } as const;

// Cùng câu với backend (DeliveryService).
export const DELIVERED_QTY = "Số giao không được lớn hơn số suất của đơn; giao thiếu thì ghi lý do.";   // UC-37 6.1
export const ACCEPTED_QTY = "Số suất thực nhận không được lớn hơn số suất đã giao.";                 // UC-38 4.1
export const REASON = "Vui lòng ghi lý do chênh lệch.";                                             // UC-38 4.2
export const AWAITING_PAYMENT = "Chờ doanh nghiệp thanh toán trước khi bàn giao";                   // BR-37.7

const valid = (n: number) => Number.isInteger(n) && n >= 0;

/** BR-37.2, Q-81: số giao không vượt số suất; giảm thì phải có lý do. Trả câu lỗi hoặc null. */
export function checkDelivered(lines: { max: number; qty: number }[], note: string): string | null {
  if (lines.some((l) => !valid(l.qty) || l.qty > l.max)) return DELIVERED_QTY;
  if (lines.some((l) => l.qty < l.max) && !note.trim()) return DELIVERED_QTY;
  return null;
}

/** BR-38.3: số nhận không vượt số giao; nhỏ hơn thì phải có lý do. */
export function checkReceived(lines: { max: number; qty: number }[], note: string): string | null {
  if (lines.some((l) => !valid(l.qty) || l.qty > l.max)) return ACCEPTED_QTY;
  if (lines.some((l) => l.qty < l.max) && !note.trim()) return REASON;
  return null;
}

/** Luồng 3a của UC-37 (BR-37.5): nút "Đánh dấu hoàn thành" bật khi đã tới mốc 2 giờ sau giờ giao thực tế. */
export function canComplete(completeAfter: string | null, now: Date): boolean {
  return completeAfter !== null && now.getTime() >= new Date(completeAfter).getTime();
}

/** Số giao mặc định của dòng: đã ghi thì dùng, đơn còn đang giao (luồng 1a của UC-38) thì bằng số suất. */
export const deliveredOrOrdered = (p: PortionLine) => p.deliveredQty ?? p.orderedQty;

/** Tổng tiền theo số đang nhập (BR-38.4: số nhận nhân đơn giá đã lưu). */
export function orderValue(portions: PortionLine[], qty: (p: PortionLine) => number) {
  return portions.reduce((sum, p) => sum + p.unitPrice * qty(p), 0);
}
