import { useState } from "react";
import { Link } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate } from "@/lib/format";
import { useReceivedInvitations, type StatusFilter } from "../api/invitations";
import { InvitationBadge, StatusFilterSelect } from "./invitation-parts";

/** Lời mời nhận được của nhà cung cấp (UC-14 bước 1, 2). */
export function ReceivedInvitationList() {
  const [filter, setFilter] = useState<StatusFilter>("ALL");
  const { data, isPending, error, refetch } = useReceivedInvitations(filter);
  return (
    <div className="space-y-4">
      <StatusFilterSelect value={filter} onChange={setFilter} />
      {isPending && <Skeleton className="h-24 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data?.length === 0 && <p className="rounded-2xl bg-card p-5 text-[0.9375rem] shadow-card">Chưa có lời mời nào.</p>}
      {data && data.length > 0 && (
        <ul className="space-y-3">
          {data.map((i) => (
            <li key={i.id}>
              <Link
                to={`/supplier/invitations/${i.id}`}
                className="flex items-center gap-3 rounded-2xl bg-card p-4 shadow-card outline-none transition-colors hover:bg-muted focus-visible:ring-2 focus-visible:ring-ring"
              >
                <div className="min-w-0 flex-1">
                  <p className={i.status === "SENT" ? "font-bold" : "font-semibold"}>{i.companyName}</p>
                  <p className="text-[0.8125rem] text-muted-foreground">Gửi ngày {formatDate(i.createdAt)}</p>
                </div>
                <InvitationBadge status={i.status} supplierSide />
              </Link>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
