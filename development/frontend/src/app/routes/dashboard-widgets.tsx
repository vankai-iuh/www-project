import { ClockIcon, ForkKnifeIcon, type Icon } from "@phosphor-icons/react";
import { Link } from "react-router";
import { Badge } from "@/components/ui/badge";
import { Skeleton } from "@/components/ui/skeleton";
import type { OrderRow, Side } from "@/features/order/api/orders";
import { STATUS_BADGE, STATUS_LABEL } from "@/features/order/order-rules";
import type { StatementRow } from "@/features/payment/api/statements";
import { formatDate, formatMoney, formatTime } from "@/lib/format";

/** Phần dùng chung của trang tổng quan doanh nghiệp và nhà cung cấp (he-thong-giao-dien.md mục 9). */

/** Đơn của một ngày: mỗi dòng là ca, đối tác, số suất, giờ giao dự kiến, trạng thái; bấm vào mở chi tiết đơn. */
export function OrderRows({ side, orders, loading }: { side: Side; orders: OrderRow[] | undefined; loading: boolean }) {
  if (loading) return <Skeleton className="h-24 rounded-xl" aria-busy="true" />;
  if (!orders?.length) {
    return <p className="rounded-xl bg-muted/60 px-4 py-6 text-center text-[0.9375rem] text-muted-foreground">Hôm nay chưa có đơn nào.</p>;
  }
  return (
    <ul className="divide-y divide-border">
      {orders.map((o) => (
        <li key={o.id}>
          <Link to={`/${side}/orders/${o.id}`} className="-mx-2 flex items-center gap-3 rounded-xl px-2 py-3 hover:bg-muted/60">
            <span className="grid size-10 shrink-0 place-items-center rounded-xl bg-brand-tint text-brand-deep" aria-hidden="true">
              <ForkKnifeIcon weight="duotone" className="size-5" />
            </span>
            <span className="min-w-0 flex-1">
              <span className="block truncate text-[0.9375rem] font-semibold">
                {o.mealTypeName} · {side === "supplier" ? o.companyName : o.supplierName}
              </span>
              <span className="flex items-center gap-1 text-[0.8125rem] text-muted-foreground">
                <ClockIcon className="size-3.5" aria-hidden="true" />
                {o.expectedDeliveryAt ? `Giao lúc ${formatTime(o.expectedDeliveryAt)}` : o.orderCode}
              </span>
            </span>
            <span className="shrink-0 text-right">
              <span className="block text-[1.0625rem] leading-6 font-bold">{o.totalPortions}</span>
              <span className="block text-[0.75rem] text-muted-foreground">suất</span>
            </span>
            <Badge variant={STATUS_BADGE[o.status]} className="hidden shrink-0 sm:inline-flex">{STATUS_LABEL[o.status]}</Badge>
          </Link>
        </li>
      ))}
    </ul>
  );
}

/** Bảng kê còn nợ: số bảng kê, đối tác, hạn, số còn lại; quá hạn tô màu cảnh báo. */
export function StatementRows({ side, rows, limit = 4 }: { side: Side; rows: StatementRow[]; limit?: number }) {
  if (rows.length === 0) {
    return <p className="rounded-xl bg-muted/60 px-4 py-6 text-center text-[0.9375rem] text-muted-foreground">Không có bảng kê còn nợ.</p>;
  }
  return (
    <ul className="divide-y divide-border">
      {rows.slice(0, limit).map((s) => (
        <li key={s.id}>
          <Link to={`/${side}/statements/${s.id}`} className="-mx-2 flex items-center gap-3 rounded-xl px-2 py-3 hover:bg-muted/60">
            <span className="min-w-0 flex-1">
              <span className="block truncate text-[0.9375rem] font-semibold">{s.statementNo ?? "Bảng kê nháp"} · {s.partnerName}</span>
              <span className={`block text-[0.8125rem] ${s.overdue ? "font-medium text-status-warning" : "text-muted-foreground"}`}>
                {s.overdue ? "Quá hạn, " : ""}hạn {formatDate(s.dueDate)}
              </span>
            </span>
            <span className="shrink-0 text-right text-[0.9375rem] font-bold">{formatMoney(s.remainingAmount)}</span>
          </Link>
        </li>
      ))}
    </ul>
  );
}

/** Ô lối tắt tới một trang hay dùng. */
export function Shortcut({ to, icon: ShortcutIcon, label }: { to: string; icon: Icon; label: string }) {
  return (
    <Link to={to} className="flex items-center gap-2.5 rounded-xl border border-border px-3 py-3 text-[0.9375rem] font-medium hover:border-brand-primary/40 hover:bg-brand-tint/40">
      <ShortcutIcon weight="duotone" className="size-5 shrink-0 text-brand-primary" aria-hidden="true" />
      <span className="min-w-0">{label}</span>
    </Link>
  );
}
