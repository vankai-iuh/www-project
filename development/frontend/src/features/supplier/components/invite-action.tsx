import { useState } from "react";
import { Link } from "react-router";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { ApiError } from "@/lib/api/client";
import { usePrefillInvitation, type InvitationPrefill } from "../api/invitations";
import type { PublicSupplier } from "../api/search";
import { InvitationDialog } from "./invitation-dialog";

/**
 * Nút "Gửi lời mời hợp tác" trên hồ sơ (UC-12 bước 8). company: Admin doanh nghiệp (UC-13); không thì là khách,
 * bấm nút hiện câu 6b.2. Admin doanh nghiệp theo quan hệ: đang hợp tác, đã gửi lời mời, hoặc nút gửi.
 */
export function InviteAction({ supplier, company }: { supplier: PublicSupplier; company: boolean }) {
  const [guestOpen, setGuestOpen] = useState(false);
  const [prefill, setPrefill] = useState<InvitationPrefill>();
  const [problem, setProblem] = useState<{ message: string; invitationId?: number }>();
  const prefillCall = usePrefillInvitation();

  const open = async () => {
    setProblem(undefined);
    try {
      setPrefill(await prefillCall.mutateAsync(supplier.id));
    } catch (e) {
      const err = e instanceof ApiError ? e : new ApiError(undefined);
      const id = err.properties.invitationId;
      setProblem({ message: err.message, invitationId: typeof id === "number" ? id : undefined });
    }
  };

  if (company && supplier.relation === "PARTNER") return <div><Badge variant="success">Đang hợp tác</Badge></div>;
  if (company && supplier.relation === "PENDING_INVITATION") {
    return (
      <div className="flex flex-wrap items-center gap-3">
        <Badge variant="info">Đã gửi lời mời</Badge>
        <Link to={`/company/invitations?highlight=${supplier.pendingInvitationId}`} className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">
          Xem lời mời
        </Link>
      </div>
    );
  }
  return (
    <div className="space-y-3">
      <Button type="button" disabled={prefillCall.isPending} onClick={company ? open : () => setGuestOpen(true)}>Gửi lời mời hợp tác</Button>
      {problem && (
        <div role="alert" className="flex flex-wrap items-center gap-3 rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">
          <span>{problem.message}</span>
          {problem.invitationId !== undefined && (
            <Link to={`/company/invitations?highlight=${problem.invitationId}`} className="underline underline-offset-4">Xem lời mời</Link>
          )}
        </div>
      )}
      {prefill && <InvitationDialog prefill={prefill} onClose={() => setPrefill(undefined)} />}
      <Dialog open={guestOpen} onOpenChange={setGuestOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Gửi lời mời hợp tác</DialogTitle>
            <DialogDescription>Vui lòng đăng nhập hoặc đăng ký tài khoản doanh nghiệp để gửi lời mời.</DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button asChild variant="outline"><Link to="/login">Đăng nhập</Link></Button>
            <Button asChild><Link to="/register/company">Đăng ký doanh nghiệp</Link></Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
