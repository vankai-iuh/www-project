import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { ErrorBox } from "@/components/error-box";
import { LeaveGuard } from "@/components/leave-guard";
import { Button } from "@/components/ui/button";
import { Field, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { ApiError } from "@/lib/api/client";
import { todayIso } from "@/lib/format";
import { useAddPackage, useRemovePackage, useSavePriceList, useSendPriceList, type PriceListDetail } from "../api/price-lists";
import { formatPrice, parsePrice, portionLines, reformatPrice, validateBeforeSend } from "../price-list-schema";
import { AddPackageDialog } from "./add-package-dialog";
import { PriceListDiffBlock } from "./price-list-diff";
import { PriceListBadge } from "./status-badge";

type Dropped = { code: string; servingMenuName: string }[];

const FieldError = ({ children }: { children?: string }) => children ? <p role="alert" className="text-[0.8125rem] text-destructive">{children}</p> : null;

/** Soạn phiên bản `DRAFT` (design/ui/dot-5-bang-gia-hop-dong.md mục 4.2). Trang cha gắn key theo id và trạng thái. */
export function PriceListEditor({ detail }: { detail: PriceListDetail }) {
  const id = detail.id;
  const save = useSavePriceList(id);
  const send = useSendPriceList(id);
  const add = useAddPackage(id);
  const remove = useRemovePackage(id);
  const [date, setDate] = useState(detail.proposedEffectiveDate ?? "");
  const [note, setNote] = useState(detail.note ?? "");
  const [reason, setReason] = useState(detail.adjustmentReason ?? "");
  const [edits, setEdits] = useState<Record<number, string>>({}); // chỉ các ô giá đã sửa, khóa theo itemId
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [banner, setBanner] = useState<string>();
  const [dialog, setDialog] = useState<"add" | { drop: number } | { dropped: Dropped }>();
  const [leaveTo, setLeaveTo] = useState<string>(); // đã lưu nháp xong, đang chuyển sang trang sửa cơ cấu
  const navigate = useNavigate();
  useEffect(() => { if (leaveTo) void navigate(leaveTo); }, [leaveTo, navigate]);

  const priceOf = (itemId: number, unitPrice: number | null) => edits[itemId] ?? formatPrice(unitPrice);
  const dirty = date !== (detail.proposedEffectiveDate ?? "") || note !== (detail.note ?? "") || reason !== (detail.adjustmentReason ?? "")
    || detail.packages.some((p) => edits[p.itemId] !== undefined && parsePrice(edits[p.itemId]) !== p.unitPrice);
  const body = () => ({
    proposedEffectiveDate: date || null, note, adjustmentReason: reason,
    prices: detail.packages.map((p) => ({ itemId: p.itemId, unitPrice: parsePrice(priceOf(p.itemId, p.unitPrice)) })),
  });

  const busy = save.isPending || send.isPending || add.isPending || remove.isPending;

  const fail = (e: unknown) => {
    const err = e instanceof ApiError ? e : new ApiError(undefined);
    const droppedPackages = err.properties.droppedPackages as Dropped | undefined;
    if (err.status === 409 && droppedPackages) return setDialog({ dropped: droppedPackages });
    setErrors(err.errors);
    setBanner(err.message);
  };
  const saveDraft = async () => {
    setErrors({}); setBanner(undefined);
    try {
      await save.mutateAsync(body());
      setEdits({});
      toast.success("Đã lưu nháp.");
    } catch (e) { fail(e); }
  };
  const submit = async (confirmDropped: boolean) => {
    setErrors({}); setBanner(undefined);
    const b = body();
    if (!confirmDropped) {
      // Kiểm trước như backend để báo mọi lỗi một lần, không gửi yêu cầu khi đã biết chắc bị từ chối.
      const found = validateBeforeSend({ ...b, requiresReason: detail.requiresReason }, todayIso());
      if (Object.keys(found.errors).length > 0) { setErrors(found.errors); setBanner(found.banner); return; }
    }
    try {
      await save.mutateAsync(b);
      setEdits({});
      const r = await send.mutateAsync(confirmDropped);
      toast.success(r.message);
    } catch (e) {
      // Từ hộp thoại "Vẫn gửi": ném tiếp để hộp thoại giữ mở và hiện câu lỗi, không đóng như đã gửi được.
      if (confirmDropped) { if (e instanceof ApiError) setErrors(e.errors); throw e; }
      fail(e);
    }
  };
  /** Còn thay đổi chưa lưu thì lưu nháp trước rồi mới sang trang sửa cơ cấu, để không mất giá vừa nhập. */
  const editStructure = async (e: React.MouseEvent, to: string) => {
    if (!dirty) return;
    e.preventDefault();
    if (busy) return;
    setErrors({}); setBanner(undefined);
    try {
      await save.mutateAsync(body());
      setLeaveTo(to);
    } catch (x) { fail(x); }
  };

  return (
    <div className="space-y-4">
      <LeaveGuard dirty={dirty && !leaveTo} />
      <div className="flex flex-wrap items-center gap-3">
        <Link to={`/supplier/customers/${detail.partnershipId}`} className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Quay về đối tác</Link>
        {detail.versionNo !== null && <span className="text-[0.9375rem] font-semibold">Phiên bản {detail.versionNo}</span>}
        <PriceListBadge status="DRAFT" />
      </div>
      {detail.previousRejectReason && (
        <p role="status" className="rounded-lg bg-muted px-3.5 py-3 text-[0.9375rem]">Doanh nghiệp đã từ chối phiên bản trước: {detail.previousRejectReason}</p>
      )}
      {banner && <ErrorBox message={banner} />}

      <section aria-label="Thông tin chung" className="space-y-4 rounded-2xl bg-card p-4 shadow-card md:p-5">
        <h2 className="text-[1.0625rem] font-semibold">Thông tin chung</h2>
        <Field>
          <FieldLabel htmlFor="proposed-date">Ngày áp dụng đề xuất</FieldLabel>
          <Input id="proposed-date" type="date" min={todayIso()} className="md:w-56" aria-invalid={!!errors.proposedEffectiveDate} value={date} onChange={(e) => setDate(e.target.value)} />
          <FieldError>{errors.proposedEffectiveDate}</FieldError>
        </Field>
        <Field>
          <FieldLabel htmlFor="note">Ghi chú</FieldLabel>
          <Textarea id="note" maxLength={2000} placeholder="Giá đã gồm vận chuyển trong khu vực, chưa gồm VAT" value={note} onChange={(e) => setNote(e.target.value)} />
          <FieldError>{errors.note}</FieldError>
        </Field>
        <Field>
          <FieldLabel htmlFor="adjustment-reason">Lý do điều chỉnh{detail.requiresReason && <span aria-hidden="true"> *</span>}</FieldLabel>
          <Textarea id="adjustment-reason" maxLength={2000} aria-invalid={!!errors.adjustmentReason} value={reason} onChange={(e) => setReason(e.target.value)} />
          <FieldError>{errors.adjustmentReason}</FieldError>
        </Field>
      </section>

      <section aria-label="Các gói" className="space-y-3">
        <div className="flex items-center justify-between gap-3">
          <h2 className="text-[1.0625rem] font-semibold">Các gói</h2>
          <Button type="button" variant="outline" disabled={busy} onClick={() => setDialog("add")}>Thêm gói</Button>
        </div>
        <FieldError>{errors.packages}</FieldError>
        {detail.packages.map((p) => {
          const err = errors[`packages.${p.itemId}`];
          return (
            <div key={p.itemId} role="group" aria-label={`Gói ${p.code}`} className={`space-y-3 rounded-2xl bg-card p-4 shadow-card ${err ? "ring-2 ring-destructive" : ""}`}>
              <div className="grid grid-cols-1 gap-3 md:grid-cols-[1fr_12rem] md:items-start">
                <div className="min-w-0 space-y-1">
                  <p className="font-semibold"><span className="text-muted-foreground">{p.code}</span> {p.name}</p>
                  <div className="space-y-0.5 text-[0.9375rem]">{portionLines(p.portions).map((l) => <p key={l}>{l}</p>)}</div>
                </div>
                <Field>
                  <FieldLabel htmlFor={`price-${p.itemId}`}>Đơn giá (đ/suất)</FieldLabel>
                  <Input
                    id={`price-${p.itemId}`} inputMode="numeric" maxLength={10} aria-label={`Đơn giá ${p.code} (đ/suất)`} aria-invalid={!!err}
                    value={priceOf(p.itemId, p.unitPrice)} onChange={(e) => setEdits((s) => ({ ...s, [p.itemId]: reformatPrice(e.target.value) }))}
                  />
                </Field>
              </div>
              <FieldError>{err}</FieldError>
              <div className="flex flex-wrap gap-2">
                <Button asChild size="sm" variant="outline">
                  <Link
                    to={`/supplier/price-lists/${id}/packages/${p.itemId}`} aria-label={`Sửa cơ cấu gói ${p.code}`}
                    onClick={(e) => void editStructure(e, `/supplier/price-lists/${id}/packages/${p.itemId}`)}
                  >Sửa cơ cấu</Link>
                </Button>
                <Button type="button" size="sm" variant="outline" disabled={busy} aria-label={`Bỏ gói ${p.code}`} onClick={() => setDialog({ drop: p.itemId })}>Bỏ gói</Button>
              </div>
            </div>
          );
        })}
      </section>

      <PriceListDiffBlock diff={detail.diff} />

      <div className="flex flex-wrap justify-end gap-2">
        <Button type="button" variant="outline" disabled={busy} onClick={() => void saveDraft()}>Lưu nháp</Button>
        <Button type="button" disabled={busy} onClick={() => void submit(false)}>Gửi</Button>
      </div>

      {dialog === "add" && (
        <AddPackageDialog existingCodes={detail.packages.map((p) => p.code)} onClose={() => setDialog(undefined)} onPick={(pid) => add.mutateAsync(pid).catch((e) => { fail(e); throw e; })} />
      )}
      {typeof dialog === "object" && "drop" in dialog && (
        <ConfirmDialog
          title="Bỏ gói" description={`Bỏ gói ${detail.packages.find((p) => p.itemId === dialog.drop)?.code} khỏi phiên bản này?`} confirmLabel="Bỏ gói"
          onClose={() => setDialog(undefined)} onConfirm={async () => { await remove.mutateAsync(dialog.drop); }}
        />
      )}
      {typeof dialog === "object" && "dropped" in dialog && (
        <ConfirmDialog
          title="Gói đang gắn với thực đơn phục vụ"
          description={dialog.dropped.map((d) => `Gói ${d.code} đang gắn với thực đơn phục vụ ${d.servingMenuName}. Từ ngày hiệu lực, thực đơn phục vụ này không còn xuất hiện trong thực đơn tuần.`).join(" ")}
          confirmLabel="Vẫn gửi" onClose={() => setDialog(undefined)} onConfirm={() => submit(true)}
        />
      )}
    </div>
  );
}
