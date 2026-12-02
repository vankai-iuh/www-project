import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { formatDate, formatDateTime } from "@/lib/format";
import type { VerificationDetail, VerificationSubmission } from "../api/supplier-verification";
import { RejectDialog } from "./reject-dialog";

const STATUS_BADGE = {
  SUBMITTED: { variant: "info", label: "Gửi lần đầu" },
  RESUBMITTED: { variant: "pending", label: "Gửi lại" },
  NEEDS_INFO: { variant: "warning", label: "Cần bổ sung" },
  VERIFIED: { variant: "success", label: "Đã xác minh" },
} as const;

function StatusBadge({ status }: { status?: VerificationSubmission["status"] }) {
  const b = STATUS_BADGE[status ?? "SUBMITTED"];
  return <Badge variant={b.variant}>{b.label}</Badge>;
}

function Row({ label, children }: { label: string; children: React.ReactNode }) {
  return (
    <div>
      <dt className="text-[0.8125rem] text-muted-foreground">{label}</dt>
      <dd>{children}</dd>
    </div>
  );
}

type Props = {
  detail: VerificationDetail;
  busy?: boolean;
  fileBusy?: boolean;
  // Trả Promise: thành công thì hộp thoại đóng, từ chối (reject) thì hộp giữ mở.
  onVerify: (submissionId: number) => Promise<unknown>;
  onReject: (submissionId: number, reason: string) => Promise<unknown>;
  onOpenLicense: (submissionId: number) => void;
  onOpenCert: () => void;
  /** Hồ sơ như "Xem trước hồ sơ" của nhà cung cấp; trang gọi dựng vì thành phần hiển thị thuộc feature supplier. */
  profile?: React.ReactNode;
};

/** Nội dung trang chi tiết xác minh (design/ui/UC-06-xac-minh-nha-cung-cap.md mục 3). */
export function VerificationDetailView({ detail, busy, fileBusy, onVerify, onReject, onOpenLicense, onOpenCert, profile }: Props) {
  const [confirming, setConfirming] = useState(false);
  const [rejecting, setRejecting] = useState(false);
  const submissions = detail.submissions ?? [];
  const latest = submissions[0];
  const awaiting = latest?.status === "SUBMITTED" || latest?.status === "RESUBMITTED";
  const canReview = awaiting && detail.supplierStatus === "PENDING_VERIFICATION";
  const cert = detail.foodSafetyCert;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center gap-3">
        <h1 className="text-[1.75rem] leading-[2.125rem] font-bold md:text-[2.125rem] md:leading-[2.5625rem]">{detail.legalName}</h1>
        {latest && <StatusBadge status={latest.status} />}
      </div>

      {!canReview && (
        <p className="text-[0.9375rem] font-semibold">
          {detail.supplierStatus === "VERIFIED" ? "Đã xác minh" : "Đang chờ nhà cung cấp bổ sung"}
        </p>
      )}

      <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
        <section className="rounded-2xl bg-card p-4 shadow-card">
          <h2 className="mb-3 text-[1.0625rem] font-semibold">Thông tin pháp lý</h2>
          <dl className="space-y-3">
            <Row label="Mã số thuế">{detail.taxCode}</Row>
            <Row label="Địa chỉ bếp">
              {[detail.kitchen?.address, detail.kitchen?.wardName, detail.kitchen?.provinceName].filter(Boolean).join(", ")}
            </Row>
            <Row label="Người liên hệ">
              {detail.contact?.fullName} · {detail.contact?.email} · {detail.contact?.phone}
            </Row>
          </dl>
        </section>
        <section className="rounded-2xl bg-card p-4 shadow-card">
          <h2 className="mb-3 text-[1.0625rem] font-semibold">Giấy tờ</h2>
          <dl className="space-y-3">
            <Row label="Giấy chứng nhận đăng ký kinh doanh">
              {latest && (
                <Button variant="outline" size="sm" disabled={fileBusy} onClick={() => onOpenLicense(latest.submissionId!)}>
                  Xem file
                </Button>
              )}
            </Row>
            {cert && (
              <Row label="Giấy chứng nhận an toàn thực phẩm">
                <p className="text-[0.9375rem]">
                  Cấp {formatDate(cert.issuedOn!)} · hết hạn {formatDate(cert.expiresOn!)}
                </p>
                <Button variant="outline" size="sm" disabled={fileBusy} onClick={onOpenCert}>
                  Xem file
                </Button>
              </Row>
            )}
          </dl>
        </section>
      </div>

      {profile && (
        <section aria-label="Hồ sơ nhà cung cấp" className="space-y-3">
          <h2 className="text-[1.0625rem] font-semibold">Hồ sơ nhà cung cấp</h2>
          {profile}
        </section>
      )}

      <section className="rounded-2xl bg-card p-4 shadow-card">
        <h2 className="mb-3 text-[1.0625rem] font-semibold">Lịch sử các lần gửi</h2>
        <ul className="space-y-3">
          {submissions.map((s) => (
            <li key={s.submissionId} className="flex flex-col gap-1">
              <div className="flex flex-wrap items-center gap-2">
                <StatusBadge status={s.status} />
                <span className="text-[0.9375rem]">Gửi {formatDate(s.submittedAt!)}</span>
              </div>
              {s.reason && <p className="text-[0.9375rem]">“{s.reason}”</p>}
              {s.reviewedAt && (
                <p className="text-[0.8125rem] text-muted-foreground">
                  {s.reviewerName ? `Bởi ${s.reviewerName} · ` : ""}
                  {formatDateTime(s.reviewedAt)}
                </p>
              )}
            </li>
          ))}
        </ul>
      </section>

      {canReview && latest && (
        <div className="flex flex-col gap-3 md:flex-row-reverse md:justify-start">
          <Button disabled={busy} onClick={() => setConfirming(true)}>Xác minh</Button>
          <Button variant="outline" disabled={busy} onClick={() => setRejecting(true)}>Từ chối</Button>
        </div>
      )}

      <Dialog open={confirming && canReview} onOpenChange={setConfirming}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Xác minh nhà cung cấp</DialogTitle>
            <DialogDescription>Xác minh {detail.legalName}? Nhà cung cấp sẽ hiện trên trang tìm kiếm.</DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button variant="outline" disabled={busy} onClick={() => setConfirming(false)}>Hủy</Button>
            <Button
              disabled={busy}
              onClick={() => onVerify(latest!.submissionId!).then(() => setConfirming(false), () => undefined)}
            >
              Xác minh
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      <RejectDialog
        open={rejecting && canReview} // hết quyền xét (vd 409 rồi tải lại) thì đóng hộp
        onOpenChange={setRejecting}
        pending={busy}
        onSubmit={(reason) => onReject(latest!.submissionId!, reason).then(() => setRejecting(false))}
      />
    </div>
  );
}
