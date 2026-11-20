import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import { z } from "zod";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldError, FieldLabel } from "@/components/ui/field";
import { Textarea } from "@/components/ui/textarea";

// Câu trùng đặc tả (5a.2.1) và backend (RejectVerificationRequest).
const schema = z.object({
  reason: z.string().trim().min(1, "Vui lòng nhập lý do từ chối.").max(1000, "Lý do tối đa 1000 ký tự."),
});

type Values = z.infer<typeof schema>;

export function RejectDialog({
  open,
  onOpenChange,
  onSubmit,
  pending,
}: {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onSubmit: (reason: string) => Promise<unknown>;
  pending?: boolean;
}) {
  const form = useForm<Values>({ resolver: zodResolver(schema), defaultValues: { reason: "" } });
  return (
    <Dialog open={open} onOpenChange={(o) => { if (!o) form.reset(); onOpenChange(o); }}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Từ chối hồ sơ</DialogTitle>
        </DialogHeader>
        <form id="reject-form" onSubmit={form.handleSubmit(async (v) => {
            // Lỗi: giữ hộp và lý do đã nhập, thông báo lỗi do trang hiện.
            await onSubmit(v.reason).catch(() => undefined);
          })} noValidate>
          <Controller
            name="reason"
            control={form.control}
            render={({ field, fieldState }) => (
              <Field data-invalid={fieldState.invalid}>
                <FieldLabel htmlFor="reason">Lý do</FieldLabel>
                <Textarea id="reason" rows={4} aria-invalid={fieldState.invalid} {...field} />
                {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
              </Field>
            )}
          />
        </form>
        <DialogFooter>
          <Button type="submit" form="reject-form" disabled={pending}>Gửi yêu cầu bổ sung</Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
