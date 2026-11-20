import { CaretRightIcon } from "@phosphor-icons/react";
import { Link } from "react-router";
import { Badge } from "@/components/ui/badge";
import { formatDateTime } from "@/lib/format";
import type { CompanyLockEvent } from "../api/admin-dashboard";

/** Khóa, mở khóa doanh nghiệp gần đây trên trang tổng quan quản trị (UC-42, BR-42.8). */
export function LockHistory({ items }: { items: CompanyLockEvent[] }) {
  if (items.length === 0) {
    return <p className="px-4 py-5 text-[0.9375rem] text-muted-foreground">Chưa có doanh nghiệp nào bị khóa hoặc mở khóa.</p>;
  }
  return (
    <ul>
      {items.map((e) => (
        <li key={`${e.companyId}-${e.occurredAt}`} className="relative [&+li]:before:absolute [&+li]:before:top-0 [&+li]:before:right-0 [&+li]:before:left-4 [&+li]:before:border-t [&+li]:before:border-border">
          <Link to={`/admin/companies/${e.companyId}`} className="flex min-h-14 items-center gap-3 px-4 py-2.5 hover:bg-muted">
            <div className="min-w-0 flex-1">
              <p className="truncate font-semibold">{e.companyName}</p>
              <p className="text-[0.8125rem] leading-[1.125rem] text-muted-foreground">
                {formatDateTime(e.occurredAt)} · {e.reason}
              </p>
            </div>
            <Badge variant={e.newStatus === "DISABLED" ? "danger" : "success"}>
              {e.newStatus === "DISABLED" ? "Khóa" : "Mở khóa"}
            </Badge>
            <CaretRightIcon className="size-4 shrink-0 text-muted-foreground" aria-hidden="true" />
          </Link>
        </li>
      ))}
    </ul>
  );
}
