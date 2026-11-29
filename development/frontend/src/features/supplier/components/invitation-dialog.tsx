import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { Controller, useForm } from "react-hook-form";
import { toast } from "sonner";
import { TextInput } from "@/components/text-input";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldError, FieldGroup, FieldLabel } from "@/components/ui/field";
import { Textarea } from "@/components/ui/textarea";
import { ApiError } from "@/lib/api/client";
import { useSendInvitation, type InvitationPrefill } from "../api/invitations";
import { CONTACT_REQUIRED, invitationSchema, type InvitationInput, type InvitationValues } from "../invitation-schema";

function Info({ label, children }: { label: string; children: React.ReactNode }) {
  return (
    <div>
      <dt className="text-[0.8125rem] text-muted-foreground">{label}</dt>
      <dd className="text-[0.9375rem]">{children}</dd>
    </div>
  );
}

/** Hộp thoại gửi lời mời hợp tác (UC-13 bước 3, 4; design/ui/dot-4-hop-tac-nhan-vien.md mục 3). Gắn khi mở, bỏ khi đóng. */
export function InvitationDialog({ prefill, onClose }: { prefill: InvitationPrefill; onClose: () => void }) {
  const send = useSendInvitation();
  const [problem, setProblem] = useState<string>();
  const form = useForm<InvitationInput, unknown, InvitationValues>({
    resolver: zodResolver(invitationSchema),
    defaultValues: {
      contactName: prefill.contact.name, contactPhone: prefill.contact.phone, contactEmail: prefill.contact.email,
      requestSampleMenu: false, requestPriceList: false, message: "",
    },
  });
  const errors = form.formState.errors;
  const contactInvalid = !!(errors.contactName || errors.contactPhone || errors.contactEmail);

  const submit = form.handleSubmit(async (v) => {
    setProblem(undefined);
    try {
      await send.mutateAsync({ supplierId: prefill.supplier.id, ...v, message: v.message.trim() || undefined });
      toast.success(`Đã gửi lời mời hợp tác tới ${prefill.supplier.displayName}.`);
      onClose();
    } catch (e) {
      const err = e instanceof ApiError ? e : new ApiError(undefined);
      Object.entries(err.errors).forEach(([k, message]) => form.setError(k as keyof InvitationInput, { message }, { shouldFocus: true }));
      if (Object.keys(err.errors).length === 0) setProblem(err.message);
    }
  });

  return (
    <Dialog open onOpenChange={(o) => !o && onClose()}>
      <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-xl">
        <DialogHeader>
          <DialogTitle>Gửi lời mời hợp tác tới {prefill.supplier.displayName}</DialogTitle>
          <DialogDescription className="sr-only">Kiểm tra thông tin người liên hệ rồi gửi lời mời.</DialogDescription>
        </DialogHeader>
        <form onSubmit={submit} noValidate className="space-y-4">
          {contactInvalid && <p role="alert" className="text-[0.9375rem] text-destructive">{CONTACT_REQUIRED}</p>}
          {problem && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{problem}</p>}
          <section aria-label="Doanh nghiệp" className="space-y-2">
            <h3 className="text-[0.9375rem] font-semibold">Doanh nghiệp</h3>
            <dl className="grid grid-cols-1 gap-2 md:grid-cols-2">
              <Info label="Tên pháp lý">{prefill.company.legalName}</Info>
              <Info label="Mã số thuế">{prefill.company.taxCode}</Info>
              <div className="md:col-span-2"><Info label="Địa chỉ">{prefill.company.address}</Info></div>
            </dl>
          </section>
          <fieldset className="space-y-2">
            <legend className="text-[0.9375rem] font-semibold">Người liên hệ</legend>
            <FieldGroup className="grid grid-cols-1 gap-4 md:grid-cols-2">
              <TextInput control={form.control} name="contactName" label="Họ tên" props={{ autoComplete: "name" }} />
              <TextInput control={form.control} name="contactPhone" label="Số điện thoại" props={{ type: "tel", inputMode: "tel", autoComplete: "tel" }} />
              <div className="md:col-span-2">
                <TextInput control={form.control} name="contactEmail" label="Email" props={{ type: "email", autoComplete: "email" }} />
              </div>
            </FieldGroup>
          </fieldset>
          <fieldset className="space-y-2">
            <legend className="text-[0.9375rem] font-semibold">Yêu cầu kèm theo</legend>
            {(["requestSampleMenu", "requestPriceList"] as const).map((name) => (
              <Controller key={name} name={name} control={form.control} render={({ field }) => (
                <label className="flex items-center gap-2 text-[0.9375rem]">
                  <Checkbox checked={field.value} onCheckedChange={(v) => field.onChange(v === true)} />
                  {name === "requestSampleMenu" ? "Gửi thực đơn mẫu" : "Gửi bảng giá"}
                </label>
              )} />
            ))}
          </fieldset>
          <Controller name="message" control={form.control} render={({ field, fieldState }) => (
            <Field data-invalid={fieldState.invalid}>
              <FieldLabel htmlFor="message">Lời nhắn</FieldLabel>
              <Textarea id="message" aria-invalid={fieldState.invalid} {...field} />
              {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
            </Field>
          )} />
          <DialogFooter>
            <Button type="button" variant="outline" onClick={onClose}>Hủy</Button>
            <Button type="submit" disabled={send.isPending}>{send.isPending ? "Đang gửi…" : "Gửi"}</Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
