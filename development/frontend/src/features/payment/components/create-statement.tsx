import { useState } from "react";
import { useNavigate } from "react-router";
import { toast } from "sonner";
import { ErrorBox } from "@/components/error-box";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Skeleton } from "@/components/ui/skeleton";
import { formatMoney } from "@/lib/format";
import { useBillablePeriods, useCreateStatement } from "../api/statements";
import { NO_PERIOD, periodLabel } from "../payment-rules";

/** Một kỳ chờ lập kèm nút "Lập bảng kê": lập nháp rồi mở trang chi tiết (UC-22 bước 1, 2). */
export function PeriodRow({ contractId, periodStart, periodEnd, orderCount, totalAmount, title }: {
  contractId: number; periodStart: string; periodEnd: string; orderCount: number; totalAmount: number; title?: string;
}) {
  const create = useCreateStatement();
  const navigate = useNavigate();
  const [problem, setProblem] = useState<string>();
  const run = async () => {
    setProblem(undefined);
    try {
      const r = await create.mutateAsync({ contractId, periodStart });
      toast.success(r.message);
      void navigate(`/supplier/statements/${r.statement.summary.id}`);
    } catch (e) {
      setProblem((e as Error).message);
    }
  };
  return (
    <li className="space-y-2 border-b border-border pb-3 last:border-b-0 last:pb-0">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="text-[0.9375rem]">
          {title && <p className="font-semibold">{title}</p>}
          <p>Kỳ {periodLabel(periodStart, periodEnd)}</p>
          <p className="text-muted-foreground">{orderCount} đơn, {formatMoney(totalAmount)}</p>
        </div>
        <Button type="button" size="sm" disabled={create.isPending} onClick={() => void run()}>Lập bảng kê</Button>
      </div>
      {problem && <p role="alert" className="text-[0.9375rem] text-destructive">{problem}</p>}
    </li>
  );
}

/** Nút "Lập bảng kê" trên trang hợp đồng: hộp thoại liệt kê kỳ đã kết thúc còn đơn (thiết kế mục 3.2). */
export function CreateStatementButton({ contractId }: { contractId: number }) {
  const [open, setOpen] = useState(false);
  return (
    <>
      <Button type="button" variant="outline" onClick={() => setOpen(true)}>Lập bảng kê</Button>
      {open && <PeriodsDialog contractId={contractId} onClose={() => setOpen(false)} />}
    </>
  );
}

function PeriodsDialog({ contractId, onClose }: { contractId: number; onClose: () => void }) {
  const { data, isPending, error, refetch } = useBillablePeriods(contractId);
  return (
    <Dialog open onOpenChange={(o) => !o && onClose()}>
      <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>Lập bảng kê</DialogTitle>
          <DialogDescription>Chọn kỳ đã kết thúc. Bảng kê lập ra ở dạng nháp; bạn kiểm tra hạn thanh toán rồi gửi.</DialogDescription>
        </DialogHeader>
        {isPending && <Skeleton className="h-24 rounded-2xl" aria-busy="true" />}
        {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
        {data && data.length === 0 && <p className="text-[0.9375rem]">{NO_PERIOD}</p>}
        {data && data.length > 0 && (
          <ul className="space-y-3">{data.map((p) => <PeriodRow key={p.periodStart} contractId={contractId} {...p} />)}</ul>
        )}
      </DialogContent>
    </Dialog>
  );
}
