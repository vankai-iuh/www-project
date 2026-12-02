import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { Controller, useForm, useWatch } from "react-hook-form";
import { Link } from "react-router";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { ErrorBox } from "@/components/error-box";
import { LeaveGuard } from "@/components/leave-guard";
import { ProvinceWardFields } from "@/components/province-ward-fields";
import { ReasonDialog } from "@/components/reason-dialog";
import { TextInput } from "@/components/text-input";
import { Button } from "@/components/ui/button";
import { Field, FieldError, FieldLabel } from "@/components/ui/field";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Textarea } from "@/components/ui/textarea";
import { ApiError } from "@/lib/api/client";
import { openFile } from "@/lib/open-file";
import { contractFile, useCancelContract, useSaveContract, useSendContract, type ContractDetail } from "../api/contracts";
import {
  BILLING_CYCLES, contractSchema, MSG, toFormValues, toRequest, type BillingCycle, type ContractFormValues,
} from "../contract-schema";
import { card, PartyInfo } from "./contract-body";
import { ContractScopeRows } from "./contract-scope-rows";
import { ContractBadge } from "./status-badge";

const SKIP = "contract-not-saved";

/** Soạn hợp đồng `DRAFT` hoặc `REJECTED` (design/ui/dot-5-bang-gia-hop-dong.md mục 5.2). Trang cha gắn key theo id. */
export function ContractEditor({ detail }: { detail: ContractDetail }) {
  const id = detail.id;
  const save = useSaveContract(id);
  const send = useSendContract(id);
  const cancel = useCancelContract(id);
  const form = useForm<ContractFormValues>({ resolver: zodResolver(contractSchema), defaultValues: toFormValues(detail) });
  const cycle = useWatch({ control: form.control, name: "billingCycle" });
  const [banner, setBanner] = useState<string>();
  const [warnings, setWarnings] = useState<string[]>([]);
  const [dialog, setDialog] = useState<"send" | "cancel">();

  /** Lỗi theo trường tô đúng ô (câu 6.2 trùng thời hạn backend trả trong errors.startDate); trả lỗi đã chuẩn hóa. */
  const markFields = (e: unknown) => {
    const err = e instanceof ApiError ? e : new ApiError(undefined);
    Object.entries(err.errors).forEach(([k, message]) => form.setError(k as never, { message }));
    return err;
  };
  const isStale = (err: ApiError) => err.status === 409 && err.message === MSG.stale;
  // 409 trạng thái đã đổi: toast, hook đã tải lại chi tiết. Câu lỗi đã nằm dưới một ô thì không lặp ở khung báo.
  const fail = (e: unknown) => {
    const err = markFields(e);
    if (isStale(err)) return void toast.error(err.message);
    if (!Object.values(err.errors).includes(err.message)) setBanner(err.message);
  };

  /** Kiểm đủ rồi lưu; trả hợp đồng đã lưu hoặc undefined khi có lỗi (lỗi đã hiện). */
  const persist = async () => {
    setBanner(undefined);
    setWarnings([]);
    let saved: ContractDetail | undefined;
    await form.handleSubmit(
      async (v) => {
        try {
          const r = await save.mutateAsync(toRequest(v));
          form.reset(toFormValues(r.contract));
          setWarnings(r.warnings ?? []);
          saved = r.contract;
        } catch (e) { fail(e); }
      },
      () => setBanner(MSG.invalid),
    )();
    return saved;
  };
  const saveClick = async () => { if (await persist()) toast.success("Đã lưu hợp đồng."); };
  const sendClick = async () => { if (await persist()) setDialog("send"); };
  // Tab xem trước mở ngay khi bấm (trước khi lưu xong) để trình duyệt không chặn cửa sổ bật lên; lưu lỗi thì openFile đóng tab.
  const previewClick = () => {
    openFile(async () => {
      if (!(await persist())) throw new Error(SKIP);
      return contractFile("supplier", id, "pdf")();
    }, `${detail.contractNo}.pdf`).catch((e: Error) => { if (e.message !== SKIP) toast.error(e.message); });
  };
  const busy = save.isPending || send.isPending;
  const area = (name: "delivery.note" | "partBText", label: string, props: React.ComponentProps<"textarea"> = {}) => (
    <Controller name={name} control={form.control} render={({ field, fieldState }) => (
      <Field data-invalid={fieldState.invalid}>
        <FieldLabel htmlFor={name}>{label}</FieldLabel>
        <Textarea id={name} aria-invalid={fieldState.invalid} {...props} {...field} />
        {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
      </Field>
    )} />
  );

  return (
    <div className="space-y-4">
      <LeaveGuard dirty={form.formState.isDirty} />
      <div className="flex flex-wrap items-center gap-3">
        <Link to={`/supplier/customers/${detail.partnershipId}?tab=contracts`} className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Quay về đối tác</Link>
        <ContractBadge status={detail.status} />
      </div>
      {detail.status === "REJECTED" && <p role="status" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">Doanh nghiệp đã từ chối: {detail.rejectReason}</p>}
      {banner && <ErrorBox message={banner} />}
      {warnings.length > 0 && (
        <div role="status" className="space-y-1 rounded-lg bg-status-warning-bg px-3.5 py-3 text-[0.9375rem]">{warnings.map((w) => <p key={w}>{w}</p>)}</div>
      )}

      <section aria-label="Bên A" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Bên A (doanh nghiệp)</h2>
        <PartyInfo party={detail.partyA} />
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
          <TextInput control={form.control} name="representativeA" label="Người đại diện" />
          <TextInput control={form.control} name="representativeATitle" label="Chức vụ" />
        </div>
      </section>
      <section aria-label="Bên B" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Bên B (nhà cung cấp)</h2>
        <PartyInfo party={detail.partyB} kitchen={detail.partyB.kitchen} />
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
          <TextInput control={form.control} name="representativeB" label="Người đại diện" />
          <TextInput control={form.control} name="representativeBTitle" label="Chức vụ" />
        </div>
      </section>

      <section aria-label="Phạm vi phục vụ" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Phạm vi phục vụ</h2>
        <TextInput control={form.control} name="servingTarget" label="Đối tượng phục vụ" props={{ placeholder: "Toàn bộ nhân viên khối văn phòng" }} />
        <ContractScopeRows form={form} mealTypes={detail.supplierMealTypes} />
      </section>

      <section aria-label="Địa chỉ giao hàng" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Địa chỉ giao hàng</h2>
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
          <TextInput control={form.control} name="delivery.pointName" label="Tên điểm nhận" />
          <TextInput control={form.control} name="delivery.street" label="Số nhà, đường" />
          <ProvinceWardFields form={form} provinceName="delivery.province" wardName="delivery.wardId" />
          <TextInput control={form.control} name="delivery.receiverName" label="Người nhận hàng" />
          <TextInput control={form.control} name="delivery.receiverPhone" label="Số điện thoại" props={{ type: "tel", inputMode: "tel" }} />
        </div>
        {area("delivery.note", "Ghi chú giao hàng", { maxLength: 1000 })}
      </section>

      <section aria-label="Thời hạn và thanh toán" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Thời hạn</h2>
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
          <TextInput control={form.control} name="startDate" label="Ngày bắt đầu" props={{ type: "date" }} />
          <TextInput control={form.control} name="endDate" label="Ngày kết thúc" props={{ type: "date" }} />
        </div>
        <p className="text-[0.8125rem] text-muted-foreground">{MSG.startHint}</p>
        <h2 className="pt-2 text-[1.0625rem] font-semibold">Thanh toán</h2>
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
          <Controller name="billingCycle" control={form.control} render={({ field }) => (
            <Field>
              <FieldLabel htmlFor="billingCycle">Chu kỳ thanh toán</FieldLabel>
              <Select value={field.value} onValueChange={(v) => field.onChange(v as BillingCycle)}>
                <SelectTrigger id="billingCycle" className="w-full"><SelectValue /></SelectTrigger>
                <SelectContent>{Object.entries(BILLING_CYCLES).map(([k, v]) => <SelectItem key={k} value={k}>{v}</SelectItem>)}</SelectContent>
              </Select>
            </Field>
          )} />
          {cycle === "DAY"
            ? <p className="self-end pb-2 text-[0.9375rem]">{MSG.payOnDelivery}</p>
            : <TextInput control={form.control} name="paymentDueDays" label="Hạn thanh toán (ngày sau khi kỳ kết thúc)" props={{ inputMode: "numeric" }} />}
          <TextInput control={form.control} name="noticeDays" label="Số ngày báo trước khi chấm dứt" props={{ inputMode: "numeric" }} />
        </div>
        <p className="text-[0.9375rem]">{detail.priceClause || MSG.priceClause}</p>
      </section>

      <section aria-label="Phần B" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Phần B: Điều khoản</h2>
        {area("partBText", "Nội dung Phần B", { className: "min-h-64", maxLength: 50_000 })}
      </section>

      <div className="flex flex-wrap justify-end gap-2">
        <Button type="button" variant="outline" disabled={busy} onClick={() => setDialog("cancel")}>Hủy hợp đồng</Button>
        <Button type="button" variant="outline" disabled={busy} onClick={() => void saveClick()}>Lưu</Button>
        <Button type="button" variant="outline" disabled={busy} onClick={previewClick}>Xuất PDF</Button>
        <Button type="button" disabled={busy} onClick={() => void sendClick()}>Gửi email</Button>
      </div>

      {dialog === "send" && (
        <ConfirmDialog
          title="Gửi hợp đồng" confirmLabel="Gửi" onClose={() => setDialog(undefined)}
          description={`Gửi hợp đồng ${detail.contractNo} kèm file PDF tới Admin của ${detail.partyA.legalName}?`}
          onConfirm={async () => {
            try {
              toast.success((await send.mutateAsync()).message);
            } catch (e) {
              // Gửi thất bại: hộp thoại giữ mở và hiện câu lỗi (ConfirmDialog), lỗi theo trường vẫn tô ô; chỉ 409 cũ thì đóng.
              const err = markFields(e);
              if (isStale(err)) return void toast.error(err.message);
              throw err;
            }
          }}
        />
      )}
      {dialog === "cancel" && (
        <ReasonDialog
          title="Hủy hợp đồng" label="Lý do hủy" requiredMessage={MSG.cancelReason} submitLabel="Hủy hợp đồng" onClose={() => setDialog(undefined)}
          onSubmit={async (reason) => toast.success((await cancel.mutateAsync(reason)).message)}
        />
      )}
    </div>
  );
}
