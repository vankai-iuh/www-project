import { useState } from "react";
import { ErrorBox } from "@/components/error-box";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Skeleton } from "@/components/ui/skeleton";
import { Table, TableBody, TableCell, TableFooter, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { formatDate, formatMoney, todayIso } from "@/lib/format";
import { useLedger, type Side } from "../api/statements";

const card = "rounded-2xl bg-card p-4 shadow-card md:p-5";

/** Sổ đối soát (UC-22 luồng 5a; thiết kế đợt 8 mục 7.1): chọn hợp đồng và khoảng ngày, mặc định tháng hiện tại. */
export function LedgerView({ side, contracts }: { side: Side; contracts: { id: number; label: string }[] }) {
  const today = todayIso();
  const [contractId, setContractId] = useState(contracts[0] ? String(contracts[0].id) : "");
  const [from, setFrom] = useState(`${today.slice(0, 7)}-01`);
  const [to, setTo] = useState(today);
  const { data, isPending, error, refetch } = useLedger(side, contractId ? Number(contractId) : undefined, from, to);
  if (contracts.length === 0) return <p className={`${card} text-[0.9375rem]`}>Chưa có hợp đồng nào.</p>;
  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-end gap-3">
        <div className="space-y-1.5">
          <Label htmlFor="ledger-contract">Hợp đồng</Label>
          <Select value={contractId} onValueChange={setContractId}>
            <SelectTrigger id="ledger-contract" className="w-72 max-w-full"><SelectValue /></SelectTrigger>
            <SelectContent>{contracts.map((c) => <SelectItem key={c.id} value={String(c.id)}>{c.label}</SelectItem>)}</SelectContent>
          </Select>
        </div>
        <div className="space-y-1.5">
          <Label htmlFor="ledger-from">Từ ngày</Label>
          <Input id="ledger-from" type="date" className="w-fit" value={from} onChange={(e) => setFrom(e.target.value)} />
        </div>
        <div className="space-y-1.5">
          <Label htmlFor="ledger-to">Đến ngày</Label>
          <Input id="ledger-to" type="date" className="w-fit" value={to} onChange={(e) => setTo(e.target.value)} />
        </div>
      </div>
      {isPending && <Skeleton className="h-32 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && data.days.length === 0 && <p className={`${card} text-[0.9375rem]`}>Không có đơn hay lần thu nào trong khoảng ngày này.</p>}
      {data && data.days.length > 0 && (
        <section className={card} aria-label="Sổ đối soát">
          <div className="overflow-x-auto">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Ngày</TableHead><TableHead className="text-right">Số đặt</TableHead>
                  <TableHead className="text-right">Số giao</TableHead><TableHead className="text-right">Số nhận</TableHead>
                  <TableHead className="text-right">Giá trị</TableHead><TableHead className="text-right">Đã thu</TableHead>
                  <TableHead className="text-right">Còn nợ</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {data.days.map((d) => (
                  <TableRow key={d.serviceDate}>
                    <TableCell>{formatDate(d.serviceDate)}</TableCell>
                    <TableCell className="text-right">{d.orderedQty}</TableCell>
                    <TableCell className="text-right">{d.deliveredQty}</TableCell>
                    <TableCell className="text-right">{d.acceptedQty}</TableCell>
                    <TableCell className="text-right">{formatMoney(d.amount)}</TableCell>
                    <TableCell className="text-right">{formatMoney(d.received)}</TableCell>
                    <TableCell className="text-right">{formatMoney(d.outstanding)}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
              <TableFooter>
                <TableRow>
                  <TableCell>Cộng</TableCell>
                  <TableCell className="text-right">{data.totals.orderedQty}</TableCell>
                  <TableCell className="text-right">{data.totals.deliveredQty}</TableCell>
                  <TableCell className="text-right">{data.totals.acceptedQty}</TableCell>
                  <TableCell className="text-right">{formatMoney(data.totals.amount)}</TableCell>
                  <TableCell className="text-right">{formatMoney(data.totals.received)}</TableCell>
                  <TableCell className="text-right">{formatMoney(data.totals.outstanding)}</TableCell>
                </TableRow>
              </TableFooter>
            </Table>
          </div>
        </section>
      )}
    </div>
  );
}
