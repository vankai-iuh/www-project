import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { Controller, useForm, useWatch } from "react-hook-form";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { ErrorBox } from "@/components/error-box";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldError, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Skeleton } from "@/components/ui/skeleton";
import { ApiError } from "@/lib/api/client";
import {
  useBanks, useDeleteMethod, usePaymentMethods, useSaveMethod, useSetMethodActive, type PaymentMethod,
} from "../api/payment-methods";
import { METHOD_LABEL, methodSchema, type MethodFormValues } from "../payment-rules";

const card = "rounded-2xl bg-card p-4 shadow-card md:p-5";
const alertBox = "rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive";

/** Trang phương thức thanh toán (UC-22 luồng 5b, BR-22.12; design/ui/dot-8-bang-ke-thanh-toan.md mục 2.2). */
export function PaymentMethodsView() {
  const { data, isPending, error, refetch } = usePaymentMethods();
  const [editing, setEditing] = useState<PaymentMethod | "new">();
  const [removing, setRemoving] = useState<PaymentMethod>();
  const remove = useDeleteMethod();
  const setActive = useSetMethodActive();
  const toggle = async (m: PaymentMethod) => {
    try { toast.success((await setActive.mutateAsync({ id: m.id, active: m.status !== "ACTIVE" })).message); }
    catch (e) { toast.error((e as Error).message); }
  };
  return (
    <div className="space-y-4">
      <Button type="button" onClick={() => setEditing("new")}>Thêm phương thức</Button>
      {isPending && <Skeleton className="h-32 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && data.length === 0 && <p className={`${card} text-[0.9375rem]`}>Chưa có phương thức thanh toán nào.</p>}
      {data && data.length > 0 && (
        <ul className="space-y-3" aria-label="Phương thức thanh toán">
          {data.map((m) => (
            <li key={m.id} className={`${card} space-y-2`}>
              <div className="flex flex-wrap items-center justify-between gap-2">
                <span className="font-semibold">{m.type === "CASH" ? METHOD_LABEL.CASH : `${m.bank?.shortName} · ${m.accountNo}`}</span>
                <Badge variant={m.status === "ACTIVE" ? "success" : "pending"}>{m.status === "ACTIVE" ? "Đang dùng" : "Ngưng dùng"}</Badge>
              </div>
              {m.type === "BANK_TRANSFER" && (
                <p className="text-[0.9375rem] text-muted-foreground">{METHOD_LABEL.BANK_TRANSFER}. Chủ tài khoản {m.accountHolder}</p>
              )}
              {m.used && <p className="text-[0.9375rem] text-muted-foreground">Đã dùng cho lần thu</p>}
              <div className="flex flex-wrap gap-2">
                {!m.used && <Button type="button" variant="outline" size="sm" onClick={() => setEditing(m)}>Sửa</Button>}
                <Button type="button" variant="outline" size="sm" disabled={setActive.isPending} onClick={() => void toggle(m)}>
                  {m.status === "ACTIVE" ? "Ngưng dùng" : "Dùng lại"}
                </Button>
                {!m.used && <Button type="button" variant="outline" size="sm" onClick={() => setRemoving(m)}>Xóa</Button>}
              </div>
            </li>
          ))}
        </ul>
      )}
      {editing && <MethodDialog method={editing === "new" ? undefined : editing} onClose={() => setEditing(undefined)} />}
      {removing && (
        <ConfirmDialog title="Xóa phương thức thanh toán" confirmLabel="Xóa"
          description="Phương thức chưa dùng cho lần thu nào sẽ bị xóa khỏi danh sách."
          onConfirm={() => remove.mutateAsync(removing.id)} onClose={() => setRemoving(undefined)} />
      )}
    </div>
  );
}

function MethodDialog({ method, onClose }: { method?: PaymentMethod; onClose: () => void }) {
  const banks = useBanks();
  const save = useSaveMethod();
  const [problem, setProblem] = useState<string>();
  const form = useForm<MethodFormValues>({
    resolver: zodResolver(methodSchema),
    defaultValues: {
      type: method?.type ?? "BANK_TRANSFER", bankId: method?.bank ? String(method.bank.id) : "",
      accountNo: method?.accountNo ?? "", accountHolder: method?.accountHolder ?? "",
    },
  });
  const transfer = useWatch({ control: form.control, name: "type" }) === "BANK_TRANSFER";
  const submit = form.handleSubmit(async (v) => {
    setProblem(undefined);
    try {
      const body = v.type === "CASH" ? { type: v.type }
        : { type: v.type, bankId: Number(v.bankId), accountNo: v.accountNo.trim(), accountHolder: v.accountHolder.trim() };
      toast.success((await save.mutateAsync({ id: method?.id, body })).message);
      onClose();
    } catch (e) {
      setProblem((e instanceof ApiError ? e : new ApiError(undefined)).message);
    }
  });
  return (
    <Dialog open onOpenChange={(o) => !o && onClose()}>
      <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>{method ? "Sửa phương thức thanh toán" : "Thêm phương thức thanh toán"}</DialogTitle>
          <DialogDescription>Doanh nghiệp chọn một phương thức đang dùng khi thanh toán bảng kê.</DialogDescription>
        </DialogHeader>
        {problem && <p role="alert" className={alertBox}>{problem}</p>}
        <form onSubmit={submit} noValidate className="space-y-4">
          <Controller name="type" control={form.control} render={({ field }) => (
            <Field>
              <FieldLabel htmlFor="method-type">Loại</FieldLabel>
              <Select value={field.value} onValueChange={field.onChange}>
                <SelectTrigger id="method-type" className="w-full"><SelectValue /></SelectTrigger>
                <SelectContent>
                  <SelectItem value="BANK_TRANSFER">{METHOD_LABEL.BANK_TRANSFER}</SelectItem>
                  <SelectItem value="CASH">{METHOD_LABEL.CASH}</SelectItem>
                </SelectContent>
              </Select>
            </Field>
          )} />
          {transfer && (
            <>
              <Controller name="bankId" control={form.control} render={({ field }) => (
                <Field>
                  <FieldLabel htmlFor="method-bank">Ngân hàng</FieldLabel>
                  <Select value={field.value} onValueChange={field.onChange}>
                    <SelectTrigger id="method-bank" className="w-full"><SelectValue placeholder="Chọn ngân hàng" /></SelectTrigger>
                    <SelectContent>
                      {banks.data?.map((b) => <SelectItem key={b.id} value={String(b.id)}>{b.shortName} · {b.name}</SelectItem>)}
                    </SelectContent>
                  </Select>
                </Field>
              )} />
              <Controller name="accountNo" control={form.control} render={({ field, fieldState }) => (
                <Field data-invalid={fieldState.invalid}>
                  <FieldLabel htmlFor="method-account">Số tài khoản</FieldLabel>
                  <Input id="method-account" inputMode="numeric" maxLength={19} aria-invalid={fieldState.invalid} {...field} />
                  {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
                </Field>
              )} />
              <Controller name="accountHolder" control={form.control} render={({ field }) => (
                <Field>
                  <FieldLabel htmlFor="method-holder">Chủ tài khoản</FieldLabel>
                  <Input id="method-holder" maxLength={100} {...field} />
                </Field>
              )} />
            </>
          )}
          <DialogFooter>
            <Button type="button" variant="outline" onClick={onClose}>Hủy</Button>
            <Button type="submit" disabled={form.formState.isSubmitting}>{form.formState.isSubmitting ? "Đang lưu…" : "Lưu"}</Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
