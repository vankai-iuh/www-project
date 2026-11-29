import type { StatementRow } from "@/features/payment/api/statements";
import { formatDate } from "@/lib/format";

/** Tính toán dùng chung của trang tổng quan doanh nghiệp và nhà cung cấp (he-thong-giao-dien.md mục 9). */

const weekday = new Intl.DateTimeFormat("vi-VN", { weekday: "long", timeZone: "Asia/Ho_Chi_Minh" });

/** "Thứ Bảy, 28/11/2026". */
export function todayLabel() {
  const w = weekday.format(new Date());
  return `${w.charAt(0).toUpperCase()}${w.slice(1)}, ${formatDate(new Date())}`;
}

export const openStatements = (rows: StatementRow[] | undefined) =>
  (rows ?? []).filter((s) => s.status === "UNPAID" || s.status === "PARTIALLY_PAID");

export const sumRemaining = (rows: StatementRow[]) => rows.reduce((t, s) => t + s.remainingAmount, 0);
