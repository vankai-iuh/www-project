import { formatDate } from "@/lib/format";
import type { ContractDetail, PartySide, Termination, TerminationKind } from "./api/contracts";

/** Câu thông báo của UC-21 (đúng chữ đặc tả, design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md mục 2). */
export const TERMINATION_MSG = {
  reason: "Vui lòng nhập lý do chấm dứt.",
  cancelReason: "Vui lòng nhập lý do hủy.",
  tooLong: "Lý do tối đa 1000 ký tự.",
  range: (end: string) => `Ngày chấm dứt phải từ ngày mai trở đi và trước ngày kết thúc hợp đồng (${formatDate(end)}).`,
  notice: (days: number, earliest: string) => `Hợp đồng quy định báo trước ${days} ngày. Ngày chấm dứt sớm nhất là ${formatDate(earliest)}.`,
};

/** Ngày ISO cộng n ngày (tính theo UTC để không lệch múi giờ). */
export function addDays(iso: string, n: number) {
  const d = new Date(`${iso}T00:00:00Z`);
  d.setUTCDate(d.getUTCDate() + n);
  return d.toISOString().slice(0, 10);
}

/** Kiểm tra trước khi gửi, cùng thứ tự với máy chủ (4.1, 4.2, 4.3); trả lỗi theo trường. */
export function validateTermination(kind: TerminationKind, reason: string, date: string, today: string, endDate: string, noticeDays: number) {
  const errors: { reason?: string; terminationDate?: string } = {};
  const text = reason.trim();
  if (!text) errors.reason = kind === "CANCEL" ? TERMINATION_MSG.cancelReason : TERMINATION_MSG.reason;
  else if (text.length > 1000) errors.reason = TERMINATION_MSG.tooLong;
  if (kind === "CANCEL") return errors;
  if (!date || date <= today || date >= endDate) errors.terminationDate = TERMINATION_MSG.range(endDate);
  else if (kind === "UNILATERAL" && date < addDays(today, noticeDays)) errors.terminationDate = TERMINATION_MSG.notice(noticeDays, addDays(today, noticeDays));
  return errors;
}

/**
 * Bên đang xem (mine) làm được gì: open là đề xuất đang chờ; request là loại yêu cầu gửi được (chấm dứt khi ACTIVE, hủy khi
 * CONFIRMED, không có khi đã có đề xuất hoặc đã TERMINATING); notice là thông báo đơn phương của chính mình còn rút được.
 */
export function terminationState(d: ContractDetail, mine: PartySide, today: string) {
  const open = d.terminationRequests.find((t) => t.status === "OPEN");
  const request: "TERMINATE" | "CANCEL" | null = open ? null : d.status === "ACTIVE" ? "TERMINATE" : d.status === "CONFIRMED" ? "CANCEL" : null;
  const notice: Termination | undefined = d.status === "TERMINATING" && !!d.terminationDate && today < d.terminationDate
    ? d.terminationRequests.find((t) => t.kind === "UNILATERAL" && t.status === "ACCEPTED" && t.side === mine && t.terminationDate === d.terminationDate)
    : undefined;
  return { open, request, notice };
}

export const KIND_LABEL: Record<TerminationKind, string> = {
  AGREEMENT: "Đề xuất chấm dứt theo thỏa thuận",
  UNILATERAL: "Thông báo chấm dứt đơn phương",
  CANCEL: "Đề xuất hủy hợp đồng",
};

export function statusLabel(t: Termination) {
  if (t.status === "OPEN") return "Đang chờ";
  if (t.status === "ACCEPTED") return t.kind === "UNILATERAL" ? "Có hiệu lực" : "Đã xác nhận";
  return t.status === "REJECTED" ? "Bị từ chối" : "Đã rút";
}

export const SIDE_LABEL: Record<PartySide, string> = { COMPANY: "Doanh nghiệp", SUPPLIER: "Nhà cung cấp" };
