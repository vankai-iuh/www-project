import { Link, useSearchParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Badge } from "@/components/ui/badge";
import { Label } from "@/components/ui/label";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate, formatMoney } from "@/lib/format";
import { usePendingStatements, useStatements, type Side, type StatementRow } from "../api/statements";
import { periodLabel, STATUS_BADGE, STATUS_LABEL } from "../payment-rules";
import { PeriodRow } from "./create-statement";

const card = "block rounded-2xl bg-card p-4 shadow-card md:p-5";
const ALL = "ALL";

/** Danh sách bảng kê (UC-22 bước 5; thiết kế đợt 8 mục 4.1); nhà cung cấp có thêm khung kỳ chờ lập (mục 3.5). */
export function StatementList({ side }: { side: Side }) {
  const [params, setParams] = useSearchParams();
  const status = params.get("status") ?? "";
  const { data, isPending, error, refetch } = useStatements(side, status);
  const options = [
    [ALL, "Tất cả"], ...(side === "supplier" ? [["DRAFT", "Nháp"]] : []),
    ["OPEN", "Chưa thanh toán đủ"], ["OVERDUE", "Quá hạn"], ["PAID", "Đã thanh toán"],
  ];
  return (
    <div className="space-y-4">
      {side === "supplier" && <PendingBox />}
      <div className="flex flex-wrap items-center gap-3">
        <Label htmlFor="statement-status">Trạng thái</Label>
        <Select value={status || ALL} onValueChange={(v) => setParams(v === ALL ? {} : { status: v }, { replace: true })}>
          <SelectTrigger id="statement-status" className="w-56"><SelectValue /></SelectTrigger>
          <SelectContent>{options.map(([v, l]) => <SelectItem key={v} value={v}>{l}</SelectItem>)}</SelectContent>
        </Select>
      </div>
      {isPending && <Skeleton className="h-32 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && data.length === 0 && <p className={`${card} text-[0.9375rem]`}>Chưa có bảng kê nào.</p>}
      {data && data.length > 0 && (
        <section aria-label="Bảng kê" className="space-y-3">
          {data.map((s) => <StatementCard key={s.id} side={side} s={s} />)}
        </section>
      )}
    </div>
  );
}

export function StatusBadges({ s }: { s: StatementRow }) {
  return (
    <span className="flex flex-wrap gap-2">
      {s.overdue && <Badge variant="danger">Quá hạn</Badge>}
      <Badge variant={STATUS_BADGE[s.status]}>{STATUS_LABEL[s.status]}</Badge>
    </span>
  );
}

function StatementCard({ side, s }: { side: Side; s: StatementRow }) {
  const paid = s.totalAmount > 0 ? Math.min(100, Math.round((s.paidAmount / s.totalAmount) * 100)) : 0;
  return (
    <Link to={`/${side}/statements/${s.id}`} className={`${card} space-y-3 transition-shadow hover:shadow-lift`}>
      <div className="flex flex-wrap items-start justify-between gap-2">
        <div className="min-w-0">
          <p className="font-semibold">{s.statementNo ?? "Bảng kê nháp"} · {s.partnerName}</p>
          <p className="text-[0.875rem] text-muted-foreground">Hợp đồng {s.contractNo}. Kỳ {periodLabel(s.periodStart, s.periodEnd)}</p>
        </div>
        <StatusBadges s={s} />
      </div>
      <div className="space-y-1.5">
        <div className="h-2 overflow-hidden rounded-full bg-muted" aria-hidden="true">
          <div className={`h-full rounded-full ${s.overdue ? "bg-status-warning" : "bg-brand-primary"}`} style={{ width: `${paid}%` }} />
        </div>
        <p className="flex flex-wrap justify-between gap-x-4 gap-y-1 text-[0.9375rem]">
          <span>Tổng {formatMoney(s.totalAmount)}. Còn phải thu <span className="font-semibold">{formatMoney(s.remainingAmount)}</span>.</span>
          <span className={s.overdue ? "font-medium text-status-warning" : "text-muted-foreground"}>Hạn {formatDate(s.dueDate)}</span>
        </p>
      </div>
    </Link>
  );
}

function PendingBox() {
  const { data } = usePendingStatements();
  if (!data || (data.periods.length === 0 && data.drafts.length === 0)) return null;
  return (
    <section aria-label="Kỳ chờ lập bảng kê" className={`${card} space-y-3`}>
      <h2 className="text-[1.125rem] font-semibold">Kỳ chờ lập bảng kê</h2>
      {data.periods.length > 0 && (
        <ul className="space-y-3">
          {data.periods.map((p) => (
            <PeriodRow key={`${p.contractId}-${p.periodStart}`} title={`${p.partnerName}, hợp đồng ${p.contractNo}`} {...p} />
          ))}
        </ul>
      )}
      {data.drafts.map((d) => (
        <Link key={d.id} to={`/supplier/statements/${d.id}`} className="block text-[0.9375rem] text-primary hover:underline">
          Bảng kê nháp chưa gửi: {d.partnerName}, kỳ {periodLabel(d.periodStart, d.periodEnd)}
        </Link>
      ))}
    </section>
  );
}
