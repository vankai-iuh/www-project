import { useState } from "react";
import { Link } from "react-router";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { FilePicker } from "@/components/file-picker";
import { ReasonDialog } from "@/components/reason-dialog";
import { Button } from "@/components/ui/button";
import { ApiError } from "@/lib/api/client";
import { formatDate, formatDateTime, todayIso } from "@/lib/format";
import { openFile } from "@/lib/open-file";
import { FILE_ERROR, validFile } from "@/lib/validation";
import {
  contractFile, useActivateContract, useConfirmContract, useRejectContract, useWithdrawContract,
  type ContractDetail, type ContractFile, type ContractResult,
} from "../api/contracts";
import type { Side } from "../api/price-lists";
import { MSG } from "../contract-schema";
import { ContractBody, Info } from "./contract-body";
import { ContractBadge } from "./status-badge";
import { TerminationPanel } from "./termination-panel";

/** BR-19.4: khung thực đơn và thực đơn tuần thiết lập được từ khi doanh nghiệp xác nhận (đợt 6). */
const SETUP_OPEN: string[] = ["CONFIRMED", "ACTIVE", "TERMINATING"];

/**
 * Xem hợp đồng chỉ đọc. Nhà cung cấp (từ SENT): "Tải PDF đã gửi", "Thu hồi". Doanh nghiệp: "Tải PDF", bản scan, "Xác nhận hợp đồng",
 * "Từ chối", "Chuyển hiệu lực" (design/ui/dot-5-bang-gia-hop-dong.md mục 5.3, 6).
 */
export function ContractView({ side, detail: d }: { side: Side; detail: ContractDetail }) {
  const withdraw = useWithdrawContract(d.id);
  const confirm = useConfirmContract(d.id);
  const reject = useRejectContract(d.id);
  const activate = useActivateContract(d.id);
  const [dialog, setDialog] = useState<"withdraw" | "confirm" | "reject" | "activate">();
  const [scan, setScan] = useState<File | null>(null);
  const [scanError, setScanError] = useState<string>();
  const supplier = side === "supplier";
  const back = supplier ? `/supplier/customers/${d.partnershipId}?tab=contracts` : `/company/partners/${d.partnershipId}?tab=contracts`;

  // 409 (trạng thái đã đổi): toast lỗi, hook đã tải lại chi tiết; lỗi khác ném tiếp để hộp thoại hiện câu lỗi.
  const run = async (call: () => Promise<ContractResult>) => {
    try {
      toast.success((await call()).message);
    } catch (e) {
      if (e instanceof ApiError && e.status === 409) toast.error(e.message); else throw e;
    }
  };
  const download = (kind: ContractFile, name: string) =>
    void openFile(contractFile(side, d.id, kind), name).catch((e: Error) => toast.error(e.message));
  const pick = (f: File | null) => { setScan(f); setScanError(f && !validFile(f) ? FILE_ERROR : undefined); };
  const doConfirm = async () => {
    try {
      toast.success((await confirm.mutateAsync(scan)).message);
    } catch (e) {
      if (e instanceof ApiError && e.status === 400) { setScanError(e.message); return; }
      if (e instanceof ApiError && e.status === 409) { toast.error(e.message); return; }
      throw e;
    }
  };
  const today = todayIso();
  const canActivate = !supplier && d.status === "CONFIRMED" && !!d.startDate && d.startDate <= today;
  const sent = d.status === "SENT";

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-3">
        <Link to={back} className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Quay về đối tác</Link>
        <ContractBadge status={d.status} editing={!supplier} />
      </div>
      {d.status === "REJECTED" && <p role="status" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">Doanh nghiệp đã từ chối: {d.rejectReason}</p>}
      {d.status === "TERMINATING" && d.terminationDate && (
        <p role="status" className="rounded-lg bg-status-warning-bg px-3.5 py-3 text-[0.9375rem]">Hợp đồng sẽ chấm dứt sau ngày {formatDate(d.terminationDate)}.</p>
      )}
      {d.status === "CANCELLED" && <p role="status" className="rounded-lg bg-muted px-3.5 py-3 text-[0.9375rem]">Lý do hủy: {d.cancelReason}</p>}
      {d.confirmedAt && (
        <dl className="grid grid-cols-1 gap-3 rounded-2xl bg-card p-4 shadow-card md:grid-cols-2 md:p-5">
          <Info label="Người xác nhận">{d.confirmedByName}</Info>
          <Info label="Xác nhận lúc">{formatDateTime(d.confirmedAt)}</Info>
        </dl>
      )}
      <ContractBody d={d} />
      <TerminationPanel side={side} detail={d} />

      {!supplier && sent && (
        <FilePicker id="scan" label="Bản scan đã ký (không bắt buộc)" value={scan} onChange={pick} error={scanError ? { message: scanError } : undefined} />
      )}
      <div className="flex flex-wrap justify-end gap-2">
        {d.hasSentPdf && <Button type="button" variant="outline" onClick={() => download("sent-pdf", `${d.contractNo}.pdf`)}>{supplier ? "Tải PDF đã gửi" : "Tải PDF"}</Button>}
        {d.hasScan && <Button type="button" variant="outline" onClick={() => download("scan", d.scanFileName ?? "ban-scan")}>Tải bản scan</Button>}
        {supplier && sent && <Button type="button" variant="outline" onClick={() => setDialog("withdraw")}>Thu hồi</Button>}
        {supplier && SETUP_OPEN.includes(d.status) && (
          <>
            <Button asChild variant="outline"><Link to={`/supplier/contracts/${d.id}/setup`}>Khung thực đơn</Link></Button>
            <Button asChild variant="outline"><Link to={`/supplier/weekly-menus?contractId=${d.id}`}>Thực đơn tuần</Link></Button>
          </>
        )}
        {!supplier && sent && (
          <>
            <Button type="button" variant="outline" onClick={() => setDialog("reject")}>Từ chối</Button>
            <Button type="button" disabled={!!scanError} onClick={() => setDialog("confirm")}>Xác nhận hợp đồng</Button>
          </>
        )}
        {canActivate && <Button type="button" onClick={() => setDialog("activate")}>Chuyển hiệu lực</Button>}
      </div>

      {dialog === "withdraw" && (
        <ConfirmDialog
          title="Thu hồi hợp đồng" confirmLabel="Thu hồi" onClose={() => setDialog(undefined)} onConfirm={() => run(() => withdraw.mutateAsync())}
          description={`Thu hồi hợp đồng ${d.contractNo}? File PDF đã gửi không còn giá trị và doanh nghiệp sẽ được thông báo.`}
        />
      )}
      {dialog === "confirm" && (
        <ConfirmDialog
          title="Xác nhận hợp đồng" confirmLabel="Xác nhận" onClose={() => setDialog(undefined)} onConfirm={doConfirm}
          description={`Xác nhận hợp đồng ${d.contractNo}? Hợp đồng có hiệu lực từ ${d.startDate ? formatDate(d.startDate) : ""}.`}
        />
      )}
      {dialog === "activate" && (
        <ConfirmDialog
          title="Chuyển hiệu lực" confirmLabel="Chuyển hiệu lực" onClose={() => setDialog(undefined)} onConfirm={() => run(() => activate.mutateAsync())}
          description={`Chuyển hợp đồng ${d.contractNo} sang hiệu lực?`}
        />
      )}
      {dialog === "reject" && (
        <ReasonDialog
          title="Từ chối hợp đồng" label="Lý do từ chối" requiredMessage={MSG.rejectReason} submitLabel="Từ chối" onClose={() => setDialog(undefined)}
          onSubmit={(reason) => run(() => reject.mutateAsync(reason))}
        />
      )}
    </div>
  );
}
