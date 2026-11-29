import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { Controller, useForm } from "react-hook-form";
import { Link } from "react-router";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { ErrorBox } from "@/components/error-box";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldError, FieldLabel } from "@/components/ui/field";
import { Skeleton } from "@/components/ui/skeleton";
import { Textarea } from "@/components/ui/textarea";
import { ApiError } from "@/lib/api/client";
import { formatDate } from "@/lib/format";
import { useAcceptInvitation, useDeclineInvitation, useInvitationDetail } from "../api/invitations";
import { declineSchema } from "../invitation-schema";
import { InvitationBadge } from "./invitation-parts";

function Row({ label, children }: { label: string; children: React.ReactNode }) {
  return (
    <div>
      <dt className="text-[0.8125rem] text-muted-foreground">{label}</dt>
      <dd className="text-[0.9375rem]">{children}</dd>
    </div>
  );
}

const card = "space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-5";

function DeclineDialog({ onSubmit, onClose }: { onSubmit: (reason: string) => Promise<unknown>; onClose: () => void }) {
  const form = useForm<{ reason: string }>({ resolver: zodResolver(declineSchema), defaultValues: { reason: "" } });
  const [problem, setProblem] = useState<string>();
  const submit = form.handleSubmit(async (v) => {
    setProblem(undefined);
    try {
      await onSubmit(v.reason.trim());
      onClose();
    } catch (e) {
      const err = e instanceof ApiError ? e : new ApiError(undefined);
      if (err.errors.reason) form.setError("reason", { message: err.errors.reason });
      else setProblem(err.message);
    }
  });
  return (
    <Dialog open onOpenChange={(o) => !o && onClose()}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Từ chối lời mời</DialogTitle>
          <DialogDescription className="sr-only">Nhập lý do từ chối lời mời hợp tác.</DialogDescription>
        </DialogHeader>
        <form onSubmit={submit} noValidate className="space-y-4">
          {problem && <ErrorBox message={problem} />}
          <Controller name="reason" control={form.control} render={({ field, fieldState }) => (
            <Field data-invalid={fieldState.invalid}>
              <FieldLabel htmlFor="reason">Lý do từ chối</FieldLabel>
              <Textarea id="reason" aria-invalid={fieldState.invalid} {...field} />
              {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
            </Field>
          )} />
          <DialogFooter>
            <Button type="button" variant="outline" onClick={onClose}>Hủy</Button>
            <Button type="submit" disabled={form.formState.isSubmitting}>Từ chối</Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}

/** Chi tiết lời mời và phản hồi (UC-14 bước 3 đến 6, luồng 5a; design/ui/dot-4-hop-tac-nhan-vien.md mục 4). */
export function InvitationDetailView({ id }: { id: number }) {
  const { data: d, isPending, error, refetch } = useInvitationDetail(id);
  const accept = useAcceptInvitation(id);
  const decline = useDeclineInvitation(id);
  const [dialog, setDialog] = useState<"accept" | "decline">();
  const [problem, setProblem] = useState<string>();

  if (isPending) return <Skeleton className="h-64 rounded-2xl" aria-busy="true" />;
  if (error) return <ErrorBox message={error.message} onRetry={() => void refetch()} />;

  const companyName = d.company.legalName;
  const open = d.status === "SENT" || d.status === "VIEWED";
  // 409 do doanh nghiệp vừa hủy (câu 6.1): hiện câu của backend, chi tiết đã được tải lại.
  const fail = (e: unknown) => { setProblem((e as Error).message); setDialog(undefined); };

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-3">
        <Link to="/supplier/invitations" className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Quay lại danh sách</Link>
        <InvitationBadge status={d.status} />
      </div>
      {problem && <ErrorBox message={problem} />}
      {d.status === "CANCELLED" && <p role="status" className="rounded-lg bg-muted px-3.5 py-3 text-[0.9375rem]">Lời mời đã bị hủy.</p>}
      {d.status === "ACCEPTED" && (
        <div className={card}>
          <p role="status" className="text-[0.9375rem] font-semibold">Hai bên đã có quan hệ hợp tác.</p>
          <Button asChild><Link to={`/supplier/customers/${d.partnershipId}`}>Gửi bảng giá</Link></Button>
        </div>
      )}

      <section aria-label="Doanh nghiệp" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">{companyName}</h2>
        <dl className="grid grid-cols-1 gap-3 md:grid-cols-2">
          <Row label="Mã số thuế">{d.company.taxCode}</Row>
          <Row label="Quy mô nhân sự">{d.company.workforceSize} người</Row>
          <div className="md:col-span-2"><Row label="Địa chỉ">{d.company.address}</Row></div>
        </dl>
      </section>

      <section aria-label="Người liên hệ" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Người liên hệ</h2>
        <dl className="grid grid-cols-1 gap-3 md:grid-cols-3">
          <Row label="Họ tên">{d.contact.name}</Row>
          <Row label="Số điện thoại"><a href={`tel:${d.contact.phone}`} className="text-status-info underline-offset-4 hover:underline">{d.contact.phone}</a></Row>
          <Row label="Email"><a href={`mailto:${d.contact.email}`} className="text-status-info underline-offset-4 hover:underline">{d.contact.email}</a></Row>
        </dl>
      </section>

      <section aria-label="Nội dung lời mời" className={card}>
        <h2 className="text-[1.0625rem] font-semibold">Nội dung lời mời</h2>
        <div className="flex flex-wrap gap-2">
          {d.requestSampleMenu && <Badge variant="info">Gửi thực đơn mẫu</Badge>}
          {d.requestPriceList && <Badge variant="info">Gửi bảng giá</Badge>}
          {!d.requestSampleMenu && !d.requestPriceList && <p className="text-[0.9375rem] text-muted-foreground">Không có yêu cầu kèm theo.</p>}
        </div>
        <dl className="grid gap-3">
          <Row label="Lời nhắn">{d.message || "Không có lời nhắn."}</Row>
          <Row label="Ngày gửi">{formatDate(d.createdAt)}</Row>
          {d.respondedAt && <Row label="Ngày phản hồi">{formatDate(d.respondedAt)}</Row>}
          {d.status === "DECLINED" && <Row label="Lý do từ chối">{d.declineReason}</Row>}
        </dl>
      </section>

      {open && (
        <div className="flex gap-3">
          <Button type="button" onClick={() => setDialog("accept")}>Chấp nhận</Button>
          <Button type="button" variant="outline" onClick={() => setDialog("decline")}>Từ chối</Button>
        </div>
      )}
      {dialog === "accept" && (
        <ConfirmDialog
          title="Chấp nhận lời mời"
          description={`Chấp nhận lời mời của ${companyName}? Hai bên sẽ có quan hệ hợp tác để báo giá và lập hợp đồng.`}
          confirmLabel="Chấp nhận"
          onClose={() => setDialog(undefined)}
          onConfirm={async () => {
            try { await accept.mutateAsync(); toast.success(`Đã chấp nhận lời mời của ${companyName}.`); } catch (e) { fail(e); }
          }}
        />
      )}
      {dialog === "decline" && (
        <DeclineDialog
          onClose={() => setDialog(undefined)}
          onSubmit={async (reason) => {
            try { await decline.mutateAsync(reason); toast.success("Đã từ chối lời mời."); } catch (e) {
              // 400 (lý do) để biểu mẫu tự hiện; 409 thì đóng hộp và hiện câu trên trang.
              if (e instanceof ApiError && e.status === 409) fail(e); else throw e;
            }
          }}
        />
      )}
    </div>
  );
}
