import { useState } from "react";
import { Link } from "react-router";
import { toast } from "sonner";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Textarea } from "@/components/ui/textarea";
import { formatDate, formatDateTime, formatMoney, formatTime } from "@/lib/format";
import {
  useComplete, useDeliver, useDispatch, useOrderRegistrations, useReceive, type OrderDetail, type PortionLine, type Side,
} from "../api/orders";
import {
  AWAITING_PAYMENT, canComplete, checkDelivered, checkReceived, deliveredOrOrdered, orderValue, STATUS_BADGE, STATUS_LABEL,
} from "../order-rules";

const card = "rounded-2xl bg-card p-4 shadow-card md:p-5";
const alertBox = "rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive";

/** Phiếu giao nhận (UC-37 mục 5.2) và chi tiết đơn của doanh nghiệp (UC-38 mục 6), ưu tiên điện thoại (BR-37.6). */
export function OrderDetailView({ side, order }: { side: Side; order: OrderDetail }) {
  return (
    <div className="space-y-4">
      <OrderHeader side={side} order={order} />
      {side === "supplier" ? <SupplierActions key={order.status} order={order} /> : <CompanyActions key={order.status} order={order} />}
      {order.status === "COMPLETED" && <Completed side={side} order={order} />}
    </div>
  );
}

/** UC-38 luồng 2a, BR-38.7: nhân viên đã đặt trong một dòng suất; tải danh sách của đơn khi Admin mở lần đầu. */
function PortionRegistrations({ orderId, p }: { orderId: number; p: PortionLine }) {
  const { data, isPending, error } = useOrderRegistrations(orderId, true);
  const rows = data?.filter((r) => r.packageCode === p.packageCode && r.portionName === p.portionName);
  return (
    <div id={`dang-ky-${p.lineId}`} aria-label={`Nhân viên đặt ${p.packageName} · ${p.portionName}`} className="space-y-2">
      {isPending && <p className="text-[0.9375rem] text-muted-foreground">Đang tải…</p>}
      {error && <p role="alert" className={alertBox}>{error.message}</p>}
      {rows && rows.length === 0 && <p className="text-[0.9375rem]">Không có lượt đặt của nhân viên.</p>}
      {rows && rows.length > 0 && (
        <Table>
          <TableHeader>
            <TableRow><TableHead>Mã NV</TableHead><TableHead>Họ tên</TableHead><TableHead>Phòng ban</TableHead><TableHead>Món</TableHead></TableRow>
          </TableHeader>
          <TableBody>
            {rows.map((r) => (
              <TableRow key={r.employeeCode}>
                <TableCell>{r.employeeCode}</TableCell>
                <TableCell>{r.fullName}</TableCell>
                <TableCell>{r.departmentName}</TableCell>
                <TableCell className="whitespace-normal">{r.dishes.join(", ")}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      )}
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

function OrderHeader({ side, order: o }: { side: Side; order: OrderDetail }) {
  return (
    <section className={`${card} space-y-3`} aria-label="Thông tin đơn">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h2 className="text-[1.125rem] font-semibold">{o.mealTypeName} {formatDate(o.serviceDate)}</h2>
        <Badge variant={STATUS_BADGE[o.status]}>{STATUS_LABEL[o.status]}</Badge>
      </div>
      <dl className="space-y-1.5">
        <Row label={side === "supplier" ? "Doanh nghiệp" : "Nhà cung cấp"} value={side === "supplier" ? o.companyName : o.supplierName} />
        <Row label="Địa chỉ giao" value={o.deliveryAddress} />
        <Row label="Người nhận" value={[o.receiverName, o.receiverPhone].filter(Boolean).join(", ")} />
        <Row label="Ghi chú giao" value={o.deliveryInstruction} />
        <Row label="Giao dự kiến" value={o.expectedDeliveryAt && formatTime(o.expectedDeliveryAt)} />
        <Row label="Xuất giao" value={o.dispatchedAt && formatDateTime(o.dispatchedAt)} />
        <Row label="Giao thực tế" value={o.deliveredAt && `${formatDateTime(o.deliveredAt)}${o.deliveredTimeByCompany ? " (giờ giao do doanh nghiệp ghi)" : ""}`} />
        <Row label="Lý do giao thiếu" value={o.deliveryNote} />
        <Row label="Tổng số suất" value={`${o.totalPortions} suất`} />
      </dl>
    </section>
  );
}

/** Một dòng suất: gói, phần, số suất, số phần theo món, và ô nhập khi có. */
/** orderId có (doanh nghiệp) thì "<n> suất" và nút "Xem" mở danh sách nhân viên đặt của dòng (BR-38.7). */
function PortionBlock({ p, orderId, children }: { p: PortionLine; orderId?: number; children?: React.ReactNode }) {
  const [open, setOpen] = useState(false);
  const toggle = () => setOpen((o) => !o);
  return (
    <div className="space-y-2 border-b border-border pb-3 last:border-b-0 last:pb-0">
      <div className="flex flex-wrap items-baseline justify-between gap-2">
        <span className="font-semibold">{p.packageName} · {p.portionName}</span>
        <span className="text-[0.9375rem]">
          {orderId === undefined ? `${p.orderedQty} suất` : (
            <button type="button" className="text-primary underline-offset-4 hover:underline" aria-expanded={open}
              aria-controls={`dang-ky-${p.lineId}`} onClick={toggle}>
              {p.orderedQty} suất
            </button>
          )}
          {p.deliveredQty !== null && `, giao ${p.deliveredQty}`}
          {p.acceptedQty !== null && `, nhận ${p.acceptedQty}`}
        </span>
      </div>
      {p.dishes.length > 0 && (
        <ul className="space-y-0.5 text-[0.9375rem] text-muted-foreground">
          {p.dishes.map((d) => <li key={d.dishCode}>{d.dishName}: {d.qty} phần</li>)}
        </ul>
      )}
      {orderId !== undefined && (
        <Button type="button" variant="outline" size="sm" aria-expanded={open} aria-controls={`dang-ky-${p.lineId}`} onClick={toggle}>
          {open ? "Ẩn" : "Xem"}
        </Button>
      )}
      {orderId !== undefined && open && <PortionRegistrations orderId={orderId} p={p} />}
      {children}
    </div>
  );
}

/** Ô số theo dòng suất và ô lý do; dùng cho Đã giao (UC-37) và Xác nhận nhận hàng (UC-38). */
function useQuantities(portions: PortionLine[], initial: (p: PortionLine) => number) {
  const [qty, setQty] = useState<Record<number, string>>(() =>
    Object.fromEntries(portions.map((p) => [p.lineId, String(initial(p))])));
  const [note, setNote] = useState("");
  const value = (p: PortionLine) => (qty[p.lineId] === "" ? Number.NaN : Number(qty[p.lineId]));
  const input = (p: PortionLine, label: string) => (
    <div className="flex items-center gap-3">
      <Label htmlFor={`qty-${p.lineId}`} className="min-w-[7rem]">{label}</Label>
      <Input id={`qty-${p.lineId}`} type="number" inputMode="numeric" min={0} className="w-24"
        aria-label={`${label} ${p.packageName} ${p.portionName}`}
        value={qty[p.lineId]} onChange={(e) => setQty({ ...qty, [p.lineId]: e.target.value })} />
    </div>
  );
  return { value, note, setNote, input };
}

function SupplierActions({ order: o }: { order: OrderDetail }) {
  const dispatch = useDispatch();
  const deliver = useDeliver();
  const complete = useComplete();
  const q = useQuantities(o.portions, (p) => p.orderedQty);
  const [problem, setProblem] = useState<string>();
  const run = async (fn: () => Promise<{ message: string }>) => {
    setProblem(undefined);
    try { toast.success((await fn()).message); } catch (e) { setProblem((e as Error).message); }
  };
  const short = o.portions.some((p) => q.value(p) < p.orderedQty);
  const submitDeliver = () => {
    const invalid = checkDelivered(o.portions.map((p) => ({ max: p.orderedQty, qty: q.value(p) })), q.note);
    if (invalid) { setProblem(invalid); return; }
    void run(() => deliver.mutateAsync({ id: o.id, body: {
      lines: o.portions.map((p) => ({ lineId: p.lineId, deliveredQty: q.value(p) })), note: q.note } }));
  };
  const ready = canComplete(o.completeAfter, new Date());

  return (
    <section className={`${card} space-y-4`} aria-label="Số suất theo gói và phần">
      {problem && <p role="alert" className={alertBox}>{problem}</p>}
      {o.portions.map((p) => (
        <PortionBlock key={p.lineId} p={p}>{o.status === "DELIVERING" && q.input(p, "Số giao")}</PortionBlock>
      ))}
      {o.status === "CLOSED" && (
        <Button type="button" className="w-full md:w-auto" disabled={dispatch.isPending}
          onClick={() => void run(() => dispatch.mutateAsync(o.id))}>Xuất giao</Button>
      )}
      {o.status === "DELIVERING" && (
        <>
          {short && (
            <div className="space-y-1.5">
              <Label htmlFor="delivery-note">Lý do giao thiếu</Label>
              <Textarea id="delivery-note" maxLength={1000} value={q.note} onChange={(e) => q.setNote(e.target.value)} />
            </div>
          )}
          <Button type="button" className="w-full md:w-auto" disabled={deliver.isPending} onClick={submitDeliver}>Đã giao</Button>
        </>
      )}
      {o.status === "DELIVERED" && (
        <div className="space-y-2">
          {!ready && o.completeAfter && (
            <p className="text-[0.9375rem] text-muted-foreground">Chỉ được đánh dấu hoàn thành sau {formatTime(o.completeAfter)}</p>
          )}
          <Button type="button" variant="outline" className="w-full md:w-auto" disabled={!ready || complete.isPending}
            onClick={() => void run(() => complete.mutateAsync(o.id))}>Đánh dấu hoàn thành</Button>
        </div>
      )}
    </section>
  );
}

function CompanyActions({ order: o }: { order: OrderDetail }) {
  const receive = useReceive();
  const open = o.status === "DELIVERED" || o.status === "DELIVERING";
  const q = useQuantities(o.portions, deliveredOrOrdered);
  const [problem, setProblem] = useState<string>();
  if (!open) {
    return (
      <section className={`${card} space-y-4`} aria-label="Số suất theo gói và phần">
        {o.portions.map((p) => <PortionBlock key={p.lineId} p={p} orderId={o.id} />)}
      </section>
    );
  }
  const short = o.portions.some((p) => q.value(p) < deliveredOrOrdered(p));
  const submit = async () => {
    const invalid = checkReceived(o.portions.map((p) => ({ max: deliveredOrOrdered(p), qty: q.value(p) })), q.note);
    if (invalid) { setProblem(invalid); return; }
    setProblem(undefined);
    try {
      const r = await receive.mutateAsync({ id: o.id, body: {
        lines: o.portions.map((p) => ({ lineId: p.lineId, acceptedQty: q.value(p) })), note: q.note } });
      toast.success(r.message);
    } catch (e) {
      setProblem((e as Error).message);
    }
  };
  return (
    <section className={`${card} space-y-4`} aria-label="Số suất theo gói và phần">
      {o.status === "DELIVERING" && (
        <p className="rounded-lg bg-muted px-3.5 py-3 text-[0.9375rem]">
          Nhà cung cấp chưa bấm Đã giao; giờ giao sẽ ghi bằng thời điểm xác nhận.
        </p>
      )}
      {problem && <p role="alert" className={alertBox}>{problem}</p>}
      {o.portions.map((p) => <PortionBlock key={p.lineId} p={p} orderId={o.id}>{q.input(p, "Số thực nhận")}</PortionBlock>)}
      {short && (
        <div className="space-y-1.5">
          <Label htmlFor="receipt-note">Lý do chênh lệch</Label>
          <Textarea id="receipt-note" maxLength={1000} value={q.note} onChange={(e) => q.setNote(e.target.value)} />
        </div>
      )}
      <p className="text-[0.9375rem]">Giá trị đơn theo số thực nhận: {formatMoney(orderValue(o.portions, q.value))}</p>
      <Button type="button" className="w-full md:w-auto" disabled={receive.isPending} onClick={() => void submit()}>
        Xác nhận nhận hàng
      </Button>
    </section>
  );
}

/** Đơn COMPLETED: số nhận, lý do, người xác nhận, giá trị đơn; chu kỳ Ngày thì chờ thanh toán (BR-37.7, UC-38 5a.1). */
function Completed({ side, order: o }: { side: Side; order: OrderDetail }) {
  return (
    <section className={`${card} space-y-2`} aria-label="Hoàn thành">
      <dl className="space-y-1.5">
        <Row label="Hoàn thành lúc" value={o.completedAt && formatDateTime(o.completedAt)} />
        <Row label="Xác nhận" value={o.completedBy === "SUPPLIER" ? "Nhà cung cấp đánh dấu hoàn thành" : o.confirmedByName} />
        <Row label="Lý do chênh lệch" value={o.receiptNote} />
        <Row label="Giá trị đơn" value={o.totalAmount !== null ? formatMoney(o.totalAmount) : null} />
      </dl>
      {o.awaitingPayment && (
        <p className="rounded-lg bg-status-warning-bg px-3.5 py-3 text-[0.9375rem] font-semibold">
          {AWAITING_PAYMENT}
          {side === "company" && o.totalAmount !== null && `. Số tiền cần thanh toán: ${formatMoney(o.totalAmount)}`}
        </p>
      )}
      {o.statementId && (
        <Link to={`/${side}/statements/${o.statementId}`} className="text-[0.9375rem] text-primary hover:underline">Xem bảng kê</Link>
      )}
    </section>
  );
}
