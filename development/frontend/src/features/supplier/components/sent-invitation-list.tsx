import { useState } from "react";
import { Link } from "react-router";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { ErrorBox } from "@/components/error-box";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate } from "@/lib/format";
import { useCancelInvitation, useSentInvitations, type SentInvitation, type StatusFilter } from "../api/invitations";
import { InvitationBadge, StatusFilterSelect } from "./invitation-parts";

/** Lời mời đã gửi của doanh nghiệp (UC-13 luồng 1a, kết quả UC-14). highlight: id dòng được làm nổi (từ ?highlight=). */
export function SentInvitationList({ highlight }: { highlight?: number }) {
  const [filter, setFilter] = useState<StatusFilter>("ALL");
  const [cancelling, setCancelling] = useState<SentInvitation>();
  const { data, isPending, error, refetch } = useSentInvitations(filter);
  const cancel = useCancelInvitation();

  return (
    <div className="space-y-4">
      <StatusFilterSelect value={filter} onChange={setFilter} />
      {isPending && <Skeleton className="h-24 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data?.length === 0 && (
        <div className="rounded-2xl bg-card p-5 text-[0.9375rem] shadow-card">
          <p>Chưa gửi lời mời nào.</p>
          <Link to="/company/suppliers" className="text-status-info underline-offset-4 hover:underline">Tìm nhà cung cấp</Link>
        </div>
      )}
      {data && data.length > 0 && (
        <ul className="space-y-3">
          {data.map((i) => (
            <li
              key={i.id}
              aria-current={i.id === highlight ? "true" : undefined}
              className={`flex flex-col gap-3 rounded-2xl bg-card p-4 shadow-card sm:flex-row sm:items-center ${i.id === highlight ? "ring-2 ring-ring" : ""}`}
            >
              <div className="min-w-0 flex-1 space-y-1">
                <Link to={`/company/suppliers/${i.supplierId}`} className="block break-words font-semibold underline-offset-4 hover:underline">{i.supplierName}</Link>
                <p className="text-[0.8125rem] text-muted-foreground">Gửi ngày {formatDate(i.createdAt)}</p>
                {i.status === "DECLINED" && i.declineReason && <p className="text-[0.9375rem]">Lý do từ chối: {i.declineReason}</p>}
              </div>
              <div className="flex flex-wrap items-center gap-2 sm:shrink-0">
                <InvitationBadge status={i.status} />
                {(i.status === "SENT" || i.status === "VIEWED") && <Button type="button" variant="outline" onClick={() => setCancelling(i)}>Hủy</Button>}
              </div>
            </li>
          ))}
        </ul>
      )}
      {cancelling && (
        <ConfirmDialog
          title="Hủy lời mời"
          description={`Hủy lời mời gửi tới ${cancelling.supplierName}?`}
          confirmLabel="Hủy lời mời"
          onClose={() => setCancelling(undefined)}
          onConfirm={async () => { await cancel.mutateAsync(cancelling.id); toast.success("Đã hủy lời mời."); }}
        />
      )}
    </div>
  );
}
