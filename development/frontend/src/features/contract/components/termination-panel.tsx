import { useState } from "react";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { ErrorBox } from "@/components/error-box";
import { ReasonDialog } from "@/components/reason-dialog";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldError, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { ApiError } from "@/lib/api/client";
import { formatDate, formatDateTime, todayIso } from "@/lib/format";
import { useRequestTermination, useTerminationAction, type ContractDetail, type ContractResult, type Termination } from "../api/contracts";
import type { Side } from "../api/price-lists";
import { KIND_LABEL, SIDE_LABEL, statusLabel, terminationState, validateTermination } from "../termination-rules";

const card = "space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-5";
const text = "text-[0.9375rem]";

/**
 * UC-21 trên trang chi tiết hợp đồng của hai bên (design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md mục 2): gửi yêu cầu chấm dứt
 * hoặc đề xuất hủy, xử lý đề xuất của bên kia, rút đề xuất hoặc thông báo của mình, lịch sử yêu cầu.
 */
export function TerminationPanel({ side, detail: d }: { side: Side; detail: ContractDetail }) {
  const mine = side === "company" ? "COMPANY" : "SUPPLIER";
  const { open, request, notice } = terminationState(d, mine, todayIso());
  const send = useRequestTermination(side, d.id);
  const act = useTerminationAction(side, d.id);
  const [dialog, setDialog] = useState<"terminate" | "cancel" | "accept" | "reject" | "withdraw" | "notice">();
  if (!open && !request && !notice && d.terminationRequests.length === 0) return null;

  // 409 (trạng thái đã đổi): toast lỗi và đóng hộp, hook đã tải lại chi tiết; lỗi khác ném tiếp để hộp thoại hiện câu lỗi.
  const run = async (call: () => Promise<ContractResult>) => {
    try {
      toast.success((await call()).message);
    } catch (e) {
      if (e instanceof ApiError && e.status === 409) toast.error(e.message); else throw e;
    }
  };
  const close = () => setDialog(undefined);
  const theirs = open && open.side !== mine;
  const cancel = open?.kind === "CANCEL";

  return (
    <section aria-labelledby="termination-heading" className={card}>
      <h2 id="termination-heading" className="text-[1.0625rem] font-semibold">Chấm dứt hợp đồng</h2>
      {open && (
        <div className="space-y-2 rounded-lg bg-status-warning-bg px-3.5 py-3">
          <p className={`${text} font-semibold`}>Đề xuất đang chờ: {KIND_LABEL[open.kind]}</p>
          <RequestInfo t={open} />
          <div className="flex flex-wrap justify-end gap-2">
            {theirs ? (
              <>
                <Button type="button" variant="outline" onClick={() => setDialog("reject")}>Từ chối</Button>
                <Button type="button" onClick={() => setDialog("accept")}>{cancel ? "Xác nhận hủy" : "Xác nhận"}</Button>
              </>
            ) : <Button type="button" variant="outline" onClick={() => setDialog("withdraw")}>Rút đề xuất</Button>}
          </div>
        </div>
      )}
      <div className="flex flex-wrap justify-end gap-2">
        {request === "TERMINATE" && <Button type="button" variant="outline" onClick={() => setDialog("terminate")}>Chấm dứt hợp đồng</Button>}
        {request === "CANCEL" && <Button type="button" variant="outline" onClick={() => setDialog("cancel")}>Đề xuất hủy hợp đồng</Button>}
        {notice && <Button type="button" variant="outline" onClick={() => setDialog("notice")}>Rút lại thông báo</Button>}
      </div>
      {d.terminationRequests.length > 0 && (
        <div className="space-y-2">
          <h3 className={`${text} font-semibold`}>Lịch sử yêu cầu chấm dứt</h3>
          <ul className="space-y-3">
            {d.terminationRequests.map((t) => (
              <li key={t.id} className="space-y-1 border-b border-border pb-3 last:border-b-0 last:pb-0">
                <p className={text}>{KIND_LABEL[t.kind]}: <span className="font-semibold">{statusLabel(t)}</span></p>
                <RequestInfo t={t} />
                {t.responseReason && <p className={`${text} break-words`}>Lý do từ chối: {t.responseReason}</p>}
              </li>
            ))}
          </ul>
        </div>
      )}

      {dialog === "terminate" && <TerminateDialog detail={d} onClose={close} onSubmit={(body) => send.mutateAsync(body)} />}
      {dialog === "cancel" && (
        <ReasonDialog title="Đề xuất hủy hợp đồng" label="Lý do hủy" requiredMessage="Vui lòng nhập lý do hủy." submitLabel="Gửi đề xuất"
          onClose={close} onSubmit={(reason) => run(() => send.mutateAsync({ kind: "CANCEL", reason }))} />
      )}
      {dialog === "accept" && open && (
        <ConfirmDialog title={cancel ? "Xác nhận hủy hợp đồng" : "Xác nhận chấm dứt hợp đồng"} confirmLabel={cancel ? "Xác nhận hủy" : "Xác nhận"}
          description={cancel ? `Hủy hợp đồng ${d.contractNo}? Khung và thực đơn tuần của hợp đồng không còn dùng, lượt đặt chưa chốt bị hủy.`
            : `Chấm dứt hợp đồng ${d.contractNo} sau ngày ${formatDate(open.terminationDate!)}?`}
          onClose={close} onConfirm={() => run(() => act.mutateAsync({ requestId: open.id, action: "accept" }))} />
      )}
      {dialog === "reject" && open && (
        <ReasonDialog title="Từ chối đề xuất" label="Lý do từ chối" requiredMessage="Vui lòng nhập lý do từ chối." submitLabel="Từ chối"
          onClose={close} onSubmit={(reason) => run(() => act.mutateAsync({ requestId: open.id, action: "reject", reason }))} />
      )}
      {dialog === "withdraw" && open && (
        <ConfirmDialog title="Rút đề xuất" confirmLabel="Rút đề xuất" description={`Rút ${KIND_LABEL[open.kind].toLowerCase()} hợp đồng ${d.contractNo}?`}
          onClose={close} onConfirm={() => run(() => act.mutateAsync({ requestId: open.id, action: "withdraw" }))} />
      )}
      {dialog === "notice" && notice && (
        <ConfirmDialog title="Rút lại thông báo chấm dứt" confirmLabel="Rút lại thông báo"
          description={`Rút lại thông báo chấm dứt hợp đồng ${d.contractNo}? Hợp đồng tiếp tục hiệu lực tới ${formatDate(d.endDate!)}.`}
          onClose={close} onConfirm={() => run(() => act.mutateAsync({ requestId: notice.id, action: "withdraw" }))} />
      )}
    </section>
  );
}

function RequestInfo({ t }: { t: Termination }) {
  return (
    <>
      <p className={text}>Bên gửi: {SIDE_LABEL[t.side]}, lúc {formatDateTime(t.createdAt)}</p>
      {t.terminationDate && <p className={text}>Ngày chấm dứt: {formatDate(t.terminationDate)}</p>}
      <p className={`${text} break-words`}>Lý do: {t.reason}</p>
    </>
  );
}

/** Bước 2, 3: chọn thỏa thuận hoặc đơn phương, ngày chấm dứt, lý do; lỗi theo trường hiện dưới ô (4.1 đến 4.3). */
function TerminateDialog({ detail: d, onClose, onSubmit }: {
  detail: ContractDetail; onClose: () => void;
  onSubmit: (body: { kind: "AGREEMENT" | "UNILATERAL"; reason: string; terminationDate: string }) => Promise<ContractResult>;
}) {
  const [kind, setKind] = useState<"AGREEMENT" | "UNILATERAL">("AGREEMENT");
  const [date, setDate] = useState("");
  const [reason, setReason] = useState("");
  const [errors, setErrors] = useState<{ reason?: string; terminationDate?: string }>({});
  const [problem, setProblem] = useState<string>();
  const [pending, setPending] = useState(false);
  const notice = d.noticeDays ?? 0;
  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setProblem(undefined);
    const found = validateTermination(kind, reason, date, todayIso(), d.endDate!, notice);
    setErrors(found);
    if (found.reason || found.terminationDate) return;
    setPending(true);
    try {
      toast.success((await onSubmit({ kind, reason: reason.trim(), terminationDate: date })).message);
      onClose();
    } catch (x) {
      const err = x instanceof ApiError ? x : new ApiError(undefined);
      if (err.errors.reason || err.errors.terminationDate) setErrors(err.errors);
      else if (err.status === 409) { toast.error(err.message); onClose(); } else setProblem(err.message);
    } finally {
      setPending(false);
    }
  };
  return (
    <Dialog open onOpenChange={(o) => !o && !pending && onClose()}>
      <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>Chấm dứt hợp đồng {d.contractNo}</DialogTitle>
          <DialogDescription>
            Hợp đồng quy định báo trước {notice} ngày.
            {d.earliestUnilateralDate && ` Ngày chấm dứt sớm nhất nếu đơn phương: ${formatDate(d.earliestUnilateralDate)}.`}
          </DialogDescription>
        </DialogHeader>
        <form onSubmit={(e) => void submit(e)} noValidate className="space-y-4">
          {problem && <ErrorBox message={problem} />}
          <fieldset className="space-y-2">
            <legend className={`${text} font-medium`}>Cách chấm dứt</legend>
            {([["AGREEMENT", "Thỏa thuận", "Bên kia xác nhận thì hợp đồng chấm dứt vào ngày đã chọn."],
              ["UNILATERAL", "Đơn phương", "Không cần bên kia đồng ý, nhưng phải báo trước đủ số ngày."]] as const).map(([value, label, hint]) => (
              <label key={value} className="flex min-h-11 cursor-pointer items-start gap-3 rounded-lg border border-border px-3 py-2.5">
                <input type="radio" name="termination-kind" value={value} checked={kind === value} onChange={() => setKind(value)} className="mt-1 size-4" />
                <span className={text}><span className="font-medium">{label}</span><br /><span className="text-muted-foreground">{hint}</span></span>
              </label>
            ))}
          </fieldset>
          <Field data-invalid={!!errors.terminationDate}>
            <FieldLabel htmlFor="termination-date">Ngày chấm dứt (ngày phục vụ cuối)</FieldLabel>
            <Input id="termination-date" type="date" aria-invalid={!!errors.terminationDate} value={date} onChange={(e) => setDate(e.target.value)} />
            {errors.terminationDate && <FieldError errors={[{ message: errors.terminationDate }]} />}
          </Field>
          <Field data-invalid={!!errors.reason}>
            <FieldLabel htmlFor="termination-reason">Lý do</FieldLabel>
            <Textarea id="termination-reason" aria-invalid={!!errors.reason} value={reason} onChange={(e) => setReason(e.target.value)} />
            {errors.reason && <FieldError errors={[{ message: errors.reason }]} />}
          </Field>
          <DialogFooter>
            <Button type="button" variant="outline" disabled={pending} onClick={onClose}>Quay lại</Button>
            <Button type="submit" disabled={pending}>{kind === "UNILATERAL" ? "Gửi thông báo" : "Gửi đề xuất"}</Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
