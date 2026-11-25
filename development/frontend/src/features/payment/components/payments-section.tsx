import { QRCodeSVG } from "qrcode.react";
import { useState } from "react";
import { toast } from "sonner";
import { ErrorBox } from "@/components/error-box";
import { ReasonDialog } from "@/components/reason-dialog";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate, formatDateTime, formatMoney, todayIso } from "@/lib/format";
import { usePaymentMethods } from "../api/payment-methods";
import {
  useCreatePayment, usePaymentInstruction, useRecordPayment, useSimulatePayment, useVoidPayment,
  type PaymentView, type Side, type StatementDetail,
} from "../api/statements";
import { checkRecord, METHOD_LABEL, methodLabel, NO_METHOD, PAYMENT_STATUS_BADGE, PAYMENT_STATUS_LABEL, QR_HINT, VOID_REASON } from "../payment-rules";

const card = "rounded-2xl bg-card p-4 shadow-card md:p-5";
const alertBox = "rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive";


/** Thanh toán và các lần thu của bảng kê đã gửi (UC-22 bước 7 đến 10, luồng 8a, 10a; thiết kế đợt 8 mục 5). */
export function PaymentsSection({ side, detail }: { side: Side; detail: StatementDetail }) {
  return (
    <>
      {side === "company" && detail.summary.status !== "PAID" && <PayBox detail={detail} />}
      <section className={`${card} space-y-3`} aria-label="Phiếu thanh toán">
        <h2 className="text-[1.125rem] font-semibold">Phiếu thanh toán</h2>
        {detail.payments.length === 0 && <p className="text-[0.9375rem] text-muted-foreground">Chưa có phiếu thanh toán nào.</p>}
        <ul className="space-y-3">
          {detail.payments.map((p) => <PaymentItem key={p.id} side={side} detail={detail} p={p} />)}
        </ul>
      </section>
    </>
  );
}

function Line({ label, value }: { label: string; value: string | null | undefined }) {
  if (!value) return null;
  return <p className="text-[0.9375rem]"><span className="text-muted-foreground">{label}: </span>{value}</p>;
}

function PaymentItem({ side, detail, p }: { side: Side; detail: StatementDetail; p: PaymentView }) {
  const [recording, setRecording] = useState(false);
  const [voiding, setVoiding] = useState(false);
  const voidPayment = useVoidPayment();
  return (
    <li className="space-y-1.5 border-b border-border pb-3 last:border-b-0 last:pb-0">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <span className="font-semibold">{p.code}</span>
        <span className="flex flex-wrap gap-2">
          {p.late && <Badge variant="danger">Trễ hạn</Badge>}
          {p.source === "SIMULATED" && <Badge variant="info">Mô phỏng</Badge>}
          <Badge variant={PAYMENT_STATUS_BADGE[p.status]}>{PAYMENT_STATUS_LABEL[p.status]}</Badge>
        </span>
      </div>
      <Line label="Tạo lúc" value={`${formatDateTime(p.createdAt)}${p.createdByName ? `, ${p.createdByName}` : ""}`} />
      <Line label="Phương thức trên phiếu" value={methodLabel(p.method)} />
      <Line label="Số tiền yêu cầu" value={formatMoney(p.requestedAmount)} />
      <Line label="Thực nhận" value={p.amount !== null ? formatMoney(p.amount) : null} />
      <Line label="Ngày nhận" value={p.paidDate && formatDate(p.paidDate)} />
      <Line label="Phương thức thực tế" value={p.receivedMethod && methodLabel(p.receivedMethod)} />
      <Line label="Mã giao dịch" value={p.transactionRef} />
      <Line label="Lý do hủy" value={p.voidReason} />
      {side === "supplier" && p.status === "PENDING" && (
        <Button type="button" size="sm" onClick={() => setRecording(true)}>Xác nhận đã thu</Button>
      )}
      {side === "supplier" && p.status === "RECORDED" && (
        <Button type="button" size="sm" variant="outline" onClick={() => setVoiding(true)}>Hủy lần thu</Button>
      )}
      {recording && <RecordDialog detail={detail} p={p} onClose={() => setRecording(false)} />}
      {voiding && (
        <ReasonDialog title={`Hủy lần thu ${p.code}`} label="Lý do hủy" requiredMessage={VOID_REASON} submitLabel="Hủy lần thu"
          onSubmit={async (reason) => toast.success((await voidPayment.mutateAsync({ id: p.id, reason })).message)}
          onClose={() => setVoiding(false)} />
      )}
    </li>
  );
}

/** Bước 9: số tiền thực nhận, ngày nhận, phương thức thực tế (kể cả đã ngưng dùng, thiết kế mục 9 đề xuất 9), mã giao dịch. */
function RecordDialog({ detail, p, onClose }: { detail: StatementDetail; p: PaymentView; onClose: () => void }) {
  const methods = usePaymentMethods();
  const record = useRecordPayment();
  const remaining = detail.summary.remainingAmount;
  const [amount, setAmount] = useState(String(Math.min(p.requestedAmount, remaining)));
  const [date, setDate] = useState(todayIso());
  const [methodId, setMethodId] = useState(String(p.method.id));
  const [ref, setRef] = useState("");
  const [problem, setProblem] = useState<string>();
  const chosen = methods.data?.find((m) => String(m.id) === methodId) ?? p.method;
  const submit = async () => {
    const invalid = checkRecord(Number(amount), remaining, chosen.type === "BANK_TRANSFER", ref, formatMoney(remaining));
    if (invalid) { setProblem(invalid); return; }
    setProblem(undefined);
    try {
      toast.success((await record.mutateAsync({ id: p.id, body: {
        amount: Number(amount), paidDate: date, methodId: Number(methodId), transactionRef: ref.trim() || undefined } })).message);
      onClose();
    } catch (e) {
      setProblem((e as Error).message);
    }
  };
  return (
    <Dialog open onOpenChange={(o) => !o && onClose()}>
      <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>Xác nhận đã thu {p.code}</DialogTitle>
          <DialogDescription>Ghi số tiền thực nhận sau khi kiểm tra tài khoản hoặc nhận tiền mặt.</DialogDescription>
        </DialogHeader>
        {problem && <p role="alert" className={alertBox}>{problem}</p>}
        <div className="space-y-4">
          <div className="space-y-1.5">
            <Label htmlFor="record-amount">Số tiền thực nhận</Label>
            <Input id="record-amount" type="number" inputMode="numeric" min={1} value={amount} onChange={(e) => setAmount(e.target.value)} />
          </div>
          <div className="space-y-1.5">
            <Label htmlFor="record-date">Ngày nhận</Label>
            <Input id="record-date" type="date" className="w-fit" max={todayIso()} value={date} onChange={(e) => setDate(e.target.value)} />
          </div>
          <div className="space-y-1.5">
            <Label htmlFor="record-method">Phương thức thực tế</Label>
            <Select value={methodId} onValueChange={setMethodId}>
              <SelectTrigger id="record-method" className="w-full"><SelectValue /></SelectTrigger>
              <SelectContent>
                {(methods.data ?? [p.method]).map((m) => <SelectItem key={m.id} value={String(m.id)}>{methodLabel(m)}</SelectItem>)}
              </SelectContent>
            </Select>
          </div>
          <div className="space-y-1.5">
            <Label htmlFor="record-ref">Mã giao dịch{chosen.type === "CASH" ? " (không bắt buộc)" : ""}</Label>
            <Input id="record-ref" maxLength={100} value={ref} onChange={(e) => setRef(e.target.value)} />
          </div>
        </div>
        <DialogFooter>
          <Button type="button" variant="outline" onClick={onClose}>Hủy</Button>
          <Button type="button" disabled={record.isPending} onClick={() => void submit()}>Xác nhận đã thu</Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

/** Bước 7, 8: chọn phương thức đang dùng của nhà cung cấp và tạo phiếu; đang có phiếu chờ thì mở lại thông tin. */
function PayBox({ detail }: { detail: StatementDetail }) {
  const create = useCreatePayment();
  const [methodId, setMethodId] = useState<string>(detail.activeMethods[0] ? String(detail.activeMethods[0].id) : "");
  const [open, setOpen] = useState<number>();
  const [problem, setProblem] = useState<string>();
  const pay = async () => {
    setProblem(undefined);
    try {
      const r = await create.mutateAsync({ statementId: detail.summary.id, methodId: Number(methodId) });
      toast.success(r.message);
      setOpen(r.payment.paymentId);
    } catch (e) {
      setProblem((e as Error).message);
    }
  };
  return (
    <section className={`${card} space-y-3`} aria-label="Thanh toán">
      <h2 className="text-[1.125rem] font-semibold">Thanh toán</h2>
      {problem && <p role="alert" className={alertBox}>{problem}</p>}
      {detail.pendingPaymentId ? (
        <Button type="button" onClick={() => setOpen(detail.pendingPaymentId!)}>Xem thông tin thanh toán</Button>
      ) : detail.activeMethods.length === 0 ? (
        <p className="text-[0.9375rem]">{NO_METHOD}</p>
      ) : (
        <>
          <fieldset className="space-y-2">
            <legend className="text-[0.9375rem] text-muted-foreground">Phương thức thanh toán</legend>
            {detail.activeMethods.map((m) => (
              <label key={m.id} className="flex items-center gap-2 text-[0.9375rem]">
                <input type="radio" name="pay-method" value={m.id} checked={methodId === String(m.id)}
                  onChange={() => setMethodId(String(m.id))} />
                {m.type === "CASH" ? METHOD_LABEL.CASH : `${METHOD_LABEL.BANK_TRANSFER} ${m.bank?.shortName}, tài khoản cuối ${m.accountNo?.slice(-4)}`}
              </label>
            ))}
          </fieldset>
          <Button type="button" disabled={create.isPending || !methodId} onClick={() => void pay()}>Thanh toán</Button>
        </>
      )}
      {open && <InstructionDialog id={open} onClose={() => setOpen(undefined)} />}
    </section>
  );
}

function Copy({ label, value }: { label: string; value: string | null }) {
  if (!value) return null;
  return (
    <div className="flex flex-wrap items-center justify-between gap-2 text-[0.9375rem]">
      <span><span className="text-muted-foreground">{label}: </span><span className="break-all font-semibold">{value}</span></span>
      <Button type="button" size="sm" variant="outline" aria-label={`Sao chép ${label.toLowerCase()}`}
        onClick={() => void navigator.clipboard?.writeText(value).then(() => toast.success("Đã sao chép."))}>Sao chép</Button>
    </div>
  );
}

/** Hộp thoại thanh toán (BR-22.14): Chuyển khoản có mã VietQR vẽ tại trình duyệt; chế độ demo có nút mô phỏng (BR-22.17). */
function InstructionDialog({ id, onClose }: { id: number; onClose: () => void }) {
  const { data, isPending, error, refetch } = usePaymentInstruction(id);
  const simulate = useSimulatePayment();
  const [problem, setProblem] = useState<string>();
  const run = async () => {
    setProblem(undefined);
    try {
      toast.success((await simulate.mutateAsync(id)).message);
      onClose();
    } catch (e) {
      setProblem((e as Error).message);
    }
  };
  return (
    <Dialog open onOpenChange={(o) => !o && onClose()}>
      <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-md">
        <DialogHeader>
          <DialogTitle>{data ? `Phiếu thanh toán ${data.code}` : "Phiếu thanh toán"}</DialogTitle>
          <DialogDescription>{data?.methodType === "BANK_TRANSFER" ? QR_HINT : "Trả tiền mặt cho nhà cung cấp theo số tiền và mã phiếu."}</DialogDescription>
        </DialogHeader>
        {isPending && <Skeleton className="h-64 rounded-2xl" aria-busy="true" />}
        {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
        {problem && <p role="alert" className={alertBox}>{problem}</p>}
        {data && (
          <div className="space-y-3">
            {data.qrPayload && (
              <div className="flex justify-center rounded-xl bg-white p-3">
                <QRCodeSVG value={data.qrPayload} size={224} level="M" role="img" aria-label="Mã VietQR" />
              </div>
            )}
            <Copy label="Ngân hàng" value={data.bankShortName} />
            <Copy label="Số tài khoản" value={data.accountNo} />
            <Copy label="Chủ tài khoản" value={data.accountHolder} />
            <Copy label="Số tiền" value={formatMoney(data.amount)} />
            <Copy label="Nội dung chuyển khoản" value={data.transferContent} />
            {data.methodType === "CASH" && <Copy label="Mã phiếu" value={data.code} />}
          </div>
        )}
        <DialogFooter>
          <Button type="button" variant="outline" onClick={onClose}>Đóng</Button>
          {data?.simulationEnabled && (
            <Button type="button" disabled={simulate.isPending} onClick={() => void run()}>Xác nhận đã thanh toán</Button>
          )}
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
