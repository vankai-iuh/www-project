import type { ReactNode } from "react";
import { Link } from "react-router";
import { cn } from "@/lib/utils";

/** Khối nội dung có tiêu đề và liên kết "Xem tất cả" ở góc phải, dùng trên các trang tổng quan. */
export function Panel({ title, to, linkLabel = "Xem tất cả", children, className }: {
  title: string; to?: string; linkLabel?: string; children: ReactNode; className?: string;
}) {
  return (
    <section className={cn("min-w-0 space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-5", className)}>
      <div className="flex items-center justify-between gap-3">
        <h2 className="text-[1.0625rem] font-semibold">{title}</h2>
        {to && <Link to={to} className="text-[0.875rem] font-medium text-brand-primary underline-offset-4 hover:underline">{linkLabel}</Link>}
      </div>
      {children}
    </section>
  );
}

/** Một dòng việc cần làm: chấm màu, nội dung, liên kết hành động. */
export function TodoItem({ tone = "warning", children, to, action }: {
  tone?: "warning" | "info" | "success"; children: ReactNode; to?: string; action?: string;
}) {
  const dot = { warning: "bg-status-warning", info: "bg-status-info", success: "bg-status-success" }[tone];
  return (
    <li className="flex items-start gap-3 py-2.5 text-[0.9375rem]">
      <span className={cn("mt-2 size-2 shrink-0 rounded-full", dot)} aria-hidden="true" />
      <div className="min-w-0 flex-1">{children}</div>
      {to && action && <Link to={to} className="shrink-0 text-[0.875rem] font-medium text-brand-primary underline-offset-4 hover:underline">{action}</Link>}
    </li>
  );
}
