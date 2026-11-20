import { CaretRightIcon } from "@phosphor-icons/react";
import { Link } from "react-router";
import { Badge } from "@/components/ui/badge";
import { formatDate } from "@/lib/format";
import type { PendingVerification } from "../api/admin-dashboard";

/** Hàng chờ xác minh trên trang tổng quan quản trị (UC-06, BR-06.5). */
export function VerificationQueue({ items, emptyText = "Không có hồ sơ nào chờ xác minh." }: { items: PendingVerification[]; emptyText?: string }) {
  if (items.length === 0) {
    return <p className="px-4 py-5 text-[0.9375rem] text-muted-foreground">{emptyText}</p>;
  }
  return (
    <ul>
      {items.map((v) => (
        <li key={v.supplierId} className="relative [&+li]:before:absolute [&+li]:before:top-0 [&+li]:before:right-0 [&+li]:before:left-4 [&+li]:before:border-t [&+li]:before:border-border">
          <Link to={`/admin/supplier-verifications/${v.supplierId}`} className="flex min-h-14 items-center gap-3 px-4 py-2.5 hover:bg-muted">
            <div className="min-w-0 flex-1">
              <p className="truncate font-semibold">{v.legalName}</p>
              <p className="text-[0.8125rem] leading-[1.125rem] text-muted-foreground">
                MST {v.taxCode} · gửi ngày {formatDate(v.submittedAt)}
              </p>
            </div>
            <Badge variant={v.status === "RESUBMITTED" ? "pending" : "info"}>
              {v.status === "RESUBMITTED" ? "Gửi lại" : "Gửi lần đầu"}
            </Badge>
            <CaretRightIcon className="size-4 shrink-0 text-muted-foreground" aria-hidden="true" />
          </Link>
        </li>
      ))}
    </ul>
  );
}
