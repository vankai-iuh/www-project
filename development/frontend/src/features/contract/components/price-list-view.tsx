import { useState } from "react";
import { Link } from "react-router";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { ReasonDialog } from "@/components/reason-dialog";
import { Button } from "@/components/ui/button";
import { ApiError } from "@/lib/api/client";
import { formatDate, formatDateTime, todayIso } from "@/lib/format";
import {
  useActivatePriceList, useConfirmPriceList, useRejectPriceList, useWithdrawPriceList,
  type ActionResult, type PriceListDetail, type Side,
} from "../api/price-lists";
import { dong, MSG, portionLines, versionLabel } from "../price-list-schema";
import { PriceListDiffBlock } from "./price-list-diff";
import { PriceListBadge } from "./status-badge";

const card = "space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-5";
const Row = ({ label, children }: { label: string; children: React.ReactNode }) => (
  <div><dt className="text-[0.8125rem] text-muted-foreground">{label}</dt><dd className="text-[0.9375rem]">{children}</dd></div>
);

/**
 * Xem phiên bản chỉ đọc kèm khối so sánh; phía nhà cung cấp có "Thu hồi", phía doanh nghiệp có "Xác nhận", "Từ chối", "Áp dụng bảng giá"
 * (design/ui/dot-5-bang-gia-hop-dong.md mục 4.4, 4.6).
 */
export function PriceListView({ side, detail: d }: { side: Side; detail: PriceListDetail }) {
  const withdraw = useWithdrawPriceList(d.id);
  const confirm = useConfirmPriceList(d.id);
  const reject = useRejectPriceList(d.id);
  const activate = useActivatePriceList(d.id);
  const [dialog, setDialog] = useState<"withdraw" | "confirm" | "reject" | "activate">();
  const no = d.versionNo;
  const back = side === "supplier" ? `/supplier/customers/${d.partnershipId}` : `/company/partners/${d.partnershipId}`;

  // 409 (trạng thái đã đổi): toast lỗi, hook đã tải lại chi tiết; lỗi khác ném tiếp để hộp thoại hiện câu lỗi.
  const run = async (call: () => Promise<ActionResult>) => {
    try {
      toast.success((await call()).message);
    } catch (e) {
      if (e instanceof ApiError && e.status === 409) toast.error(e.message); else throw e;
    }
  };
  const canActivate = d.status === "CONFIRMED" && !!d.effectiveDate && d.effectiveDate <= todayIso();

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-3">
        <Link to={back} className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Quay về đối tác</Link>
        {side === "supplier" && <span className="text-[0.9375rem] font-semibold">{versionLabel(no)}</span>}
        <PriceListBadge status={d.status} />
      </div>
      {d.status === "REJECTED" && <p role="status" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">Lý do từ chối: {d.rejectReason}</p>}

      <section aria-label="Thông tin chung" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Thông tin chung</h2>
        <dl className="grid grid-cols-1 gap-3 md:grid-cols-2">
          <Row label="Ngày áp dụng đề xuất">{d.proposedEffectiveDate ? formatDate(d.proposedEffectiveDate) : "Chưa có"}</Row>
          {d.effectiveDate && <Row label="Ngày hiệu lực">{formatDate(d.effectiveDate)}</Row>}
          {d.sentAt && <Row label="Gửi lúc">{formatDateTime(d.sentAt)}</Row>}
          {d.respondedAt && <Row label="Phản hồi lúc">{formatDateTime(d.respondedAt)}</Row>}
          {d.confirmedByName && <Row label="Người xác nhận">{d.confirmedByName}</Row>}
          <div className="md:col-span-2"><Row label="Ghi chú">{d.note || "Không có."}</Row></div>
          {d.adjustmentReason && <div className="md:col-span-2"><Row label="Lý do điều chỉnh">{d.adjustmentReason}</Row></div>}
        </dl>
      </section>

      <section aria-label="Các gói" className="space-y-3">
        <h2 className="text-[1.0625rem] font-semibold">Các gói</h2>
        {d.packages.map((p) => (
          <div key={p.itemId} role="group" aria-label={`Gói ${p.code}`} className="grid grid-cols-1 gap-2 rounded-2xl bg-card p-4 shadow-card md:grid-cols-[1fr_auto]">
            <div className="space-y-1">
              <p className="font-semibold"><span className="text-muted-foreground">{p.code}</span> {p.name}</p>
              <div className="space-y-0.5 text-[0.9375rem]">{portionLines(p.portions).map((l) => <p key={l}>{l}</p>)}</div>
            </div>
            <p className="font-semibold md:text-right">{dong(p.unitPrice)}</p>
          </div>
        ))}
      </section>

      <PriceListDiffBlock diff={d.diff} />

      <div className="flex flex-wrap justify-end gap-2">
        {side === "supplier" && d.status === "PENDING" && <Button type="button" variant="outline" onClick={() => setDialog("withdraw")}>Thu hồi</Button>}
        {side === "company" && d.status === "PENDING" && (
          <>
            <Button type="button" variant="outline" onClick={() => setDialog("reject")}>Từ chối</Button>
            <Button type="button" onClick={() => setDialog("confirm")}>Xác nhận</Button>
          </>
        )}
        {side === "company" && canActivate && <Button type="button" onClick={() => setDialog("activate")}>Áp dụng bảng giá</Button>}
      </div>

      {dialog === "withdraw" && (
        <ConfirmDialog
          title="Thu hồi bảng giá" description={`Thu hồi phiên bản ${no} về nháp? Doanh nghiệp sẽ được thông báo.`} confirmLabel="Thu hồi"
          onClose={() => setDialog(undefined)} onConfirm={() => run(() => withdraw.mutateAsync())}
        />
      )}
      {dialog === "confirm" && (
        <ConfirmDialog
          title="Xác nhận bảng giá" confirmLabel="Xác nhận" onClose={() => setDialog(undefined)} onConfirm={() => run(() => confirm.mutateAsync())}
          description={`Xác nhận bảng giá phiên bản ${no}? Đơn giá và cơ cấu suất của các gói sẽ áp dụng từ ngày hiệu lực.`}
        />
      )}
      {dialog === "activate" && (
        <ConfirmDialog
          title="Áp dụng bảng giá" confirmLabel="Áp dụng" onClose={() => setDialog(undefined)} onConfirm={() => run(() => activate.mutateAsync())}
          description={`Chuyển bảng giá phiên bản ${no} sang đang áp dụng? Phiên bản đang áp dụng trước đó chuyển sang đã thay thế.`}
        />
      )}
      {dialog === "reject" && (
        <ReasonDialog
          title="Từ chối bảng giá" label="Lý do từ chối" requiredMessage={MSG.rejectReason} submitLabel="Từ chối" onClose={() => setDialog(undefined)}
          onSubmit={(reason) => run(() => reject.mutateAsync(reason))}
        />
      )}
    </div>
  );
}
