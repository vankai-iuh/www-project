import { useState } from "react";
import { Link } from "react-router";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { formatDate, formatDateTime, formatMoney, todayIso } from "@/lib/format";
import { useChangeDueDate, useSendStatement, type Side, type StatementDetail } from "../api/statements";
import { checkDue, DRAFT_NOTE, periodLabel } from "../payment-rules";
import { PaymentsSection } from "./payments-section";
import { StatusBadges } from "./statement-list";

const card = "rounded-2xl bg-card p-4 shadow-card md:p-5";
const alertBox = "rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive";

/** Chi tiết bảng kê (UC-22 bước 2 đến 6, luồng 3a; thiết kế đợt 8 mục 3.3, 4.2). */
export function StatementDetailView({ side, detail }: { side: Side; detail: StatementDetail }) {
  const s = detail.summary;
  return (
    <div className="space-y-4">
      <section className={`${card} space-y-3`} aria-label="Thông tin bảng kê">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h2 className="text-[1.125rem] font-semibold">{s.partnerName}</h2>
          <StatusBadges s={s} />
        </div>
        <dl className="space-y-1.5">
          <Row label="Hợp đồng" value={s.contractNo} />
          <Row label="Kỳ" value={periodLabel(s.periodStart, s.periodEnd)} />
          <Row label="Lập lúc" value={`${formatDateTime(detail.createdAt)}${detail.createdByName ? `, ${detail.createdByName}` : ", hệ thống"}`} />
          <Row label="Gửi lúc" value={detail.sentAt && `${formatDateTime(detail.sentAt)}${detail.sentByName ? `, ${detail.sentByName}` : ", hệ thống"}`} />
          <Row label="Hạn thanh toán" value={formatDate(s.dueDate)} />
        </dl>
      </section>
      <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
        <Amount label="Tổng tiền" value={s.totalAmount} />
        <Amount label="Đã thu" value={s.paidAmount} />
        <Amount label="Còn phải thu" value={s.remainingAmount} />
      </div>
      {side === "supplier" && s.status === "DRAFT" && <DraftActions key={s.dueDate} detail={detail} />}
      {s.status !== "DRAFT" && <PaymentsSection side={side} detail={detail} />}
      <section className={card} aria-label="Đơn trong bảng kê">
        <div className="overflow-x-auto">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Ngày</TableHead><TableHead>Đơn</TableHead><TableHead>Gói</TableHead>
                <TableHead className="text-right">Số suất</TableHead><TableHead className="text-right">Đơn giá</TableHead>
                <TableHead className="text-right">Giá trị</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {detail.lines.map((l) => (
                <TableRow key={`${l.orderId}-${l.packageCode}`}>
                  <TableCell>{formatDate(l.serviceDate)}</TableCell>
                  <TableCell><Link to={`/${side}/orders/${l.orderId}`} className="text-primary hover:underline">{l.orderCode}</Link> · {l.mealTypeName}</TableCell>
                  <TableCell>{l.packageName}</TableCell>
                  <TableCell className="text-right">{l.acceptedQty}</TableCell>
                  <TableCell className="text-right">{formatMoney(l.unitPrice)}</TableCell>
                  <TableCell className="text-right">{formatMoney(l.amount)}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </div>
      </section>
    </div>
  );
}

function Row({ label, value }: { label: string; value: string | null | undefined }) {
  if (!value) return null;
  return (
    <div className="grid grid-cols-[8.5rem_1fr] gap-2 text-[0.9375rem]">
      <dt className="text-muted-foreground">{label}</dt>
      <dd className="break-words">{value}</dd>
    </div>
  );
}

function Amount({ label, value }: { label: string; value: number }) {
  return (
    <div className={`${card} space-y-1`}>
      <p className="text-[0.9375rem] text-muted-foreground">{label}</p>
      <p className="text-[1.375rem] font-bold">{formatMoney(value)}</p>
    </div>
  );
}

/** Bảng kê nháp: sửa hạn (luồng 3a) và gửi (bước 3, 4). */
function DraftActions({ detail }: { detail: StatementDetail }) {
  const id = detail.summary.id;
  const [due, setDue] = useState(detail.summary.dueDate);
  const [problem, setProblem] = useState<string>();
  const save = useChangeDueDate();
  const send = useSendStatement();
  const run = async (sending: boolean) => {
    const invalid = checkDue(due, detail.dueDateMin, todayIso(), sending);
    if (invalid) { setProblem(invalid); return; }
    setProblem(undefined);
    try {
      toast.success((await (sending ? send : save).mutateAsync({ id, dueDate: due })).message);
    } catch (e) {
      setProblem((e as Error).message);
    }
  };
  return (
    <section className={`${card} space-y-3`} aria-label="Bảng kê nháp">
      <p className="rounded-lg bg-muted px-3.5 py-3 text-[0.9375rem]">{DRAFT_NOTE}</p>
      {problem && <p role="alert" className={alertBox}>{problem}</p>}
      <div className="flex flex-wrap items-end gap-3">
        <div className="space-y-1.5">
          <Label htmlFor="due-date">Hạn thanh toán</Label>
          <Input id="due-date" type="date" className="w-fit" value={due} min={detail.dueDateMin ?? undefined}
            max={detail.dueDateMax ?? undefined} onChange={(e) => setDue(e.target.value)} />
        </div>
        <Button type="button" variant="outline" disabled={save.isPending || send.isPending} onClick={() => void run(false)}>Lưu</Button>
        <Button type="button" disabled={save.isPending || send.isPending} onClick={() => void run(true)}>Gửi bảng kê</Button>
      </div>
    </section>
  );
}
