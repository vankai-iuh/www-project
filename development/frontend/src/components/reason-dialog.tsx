import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldError, FieldLabel } from "@/components/ui/field";
import { Textarea } from "@/components/ui/textarea";
import { ErrorBox } from "@/components/error-box";
import { ApiError } from "@/lib/api/client";

/**
 * Hộp thoại nhập lý do bắt buộc (từ chối, hủy). Trống thì hiện câu `requiredMessage`; onSubmit ném lỗi thì giữ hộp mở:
 * lỗi theo trường `reason` hiện dưới ô, lỗi khác hiện trong khung báo. Xong thì gọi onClose.
 */
export function ReasonDialog({ title, label, requiredMessage, submitLabel, maxLength = 1000, onSubmit, onClose }: {
  title: string; label: string; requiredMessage: string; submitLabel: string; maxLength?: number;
  onSubmit: (reason: string) => Promise<unknown>; onClose: () => void;
}) {
  const [reason, setReason] = useState("");
  const [error, setError] = useState<string>();
  const [problem, setProblem] = useState<string>();
  const [pending, setPending] = useState(false);
  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setProblem(undefined);
    const text = reason.trim();
    if (!text) return setError(requiredMessage);
    if (text.length > maxLength) return setError(`${label} tối đa ${maxLength} ký tự.`);
    setError(undefined);
    setPending(true);
    try {
      await onSubmit(text);
      onClose();
    } catch (x) {
      const err = x instanceof ApiError ? x : new ApiError(undefined);
      if (err.errors.reason) setError(err.errors.reason); else setProblem(err.message);
    } finally {
      setPending(false);
    }
  };
  return (
    <Dialog open onOpenChange={(o) => !o && !pending && onClose()}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>{title}</DialogTitle>
          <DialogDescription className="sr-only">{label}</DialogDescription>
        </DialogHeader>
        <form onSubmit={(e) => void submit(e)} noValidate className="space-y-4">
          {problem && <ErrorBox message={problem} />}
          <Field data-invalid={!!error}>
            <FieldLabel htmlFor="reason-dialog">{label}</FieldLabel>
            <Textarea id="reason-dialog" aria-invalid={!!error} value={reason} onChange={(e) => { setReason(e.target.value); setError(undefined); }} />
            {error && <FieldError errors={[{ message: error }]} />}
          </Field>
          <DialogFooter>
            <Button type="button" variant="outline" disabled={pending} onClick={onClose}>Hủy</Button>
            <Button type="submit" disabled={pending}>{submitLabel}</Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
