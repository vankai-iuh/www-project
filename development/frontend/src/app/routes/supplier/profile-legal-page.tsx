import { Link, useNavigate } from "react-router";
import { toast } from "sonner";
import { LegalInfoForm } from "@/features/supplier/components/legal-info-form";
import { needsInfo, useResubmitVerification, useSupplierProfile } from "@/features/supplier/api/profile";
import { H1 } from "./profile-page";

/** Thông tin pháp lý và gửi xác minh lại (UC-11 luồng 1a). */
export default function SupplierProfileLegalPage() {
  const { data: profile, isPending, error, refetch } = useSupplierProfile();
  const resubmit = useResubmitVerification();
  const navigate = useNavigate();
  return (
    <main className="mx-auto max-w-[640px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <h1 className={H1}>Thông tin pháp lý</h1>
      <Link to="/supplier/profile" className="text-[0.9375rem] text-status-info hover:underline">Về hồ sơ công khai</Link>
      {isPending && <p>Đang tải…</p>}
      {error && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{error.message}</p>}
      {profile && needsInfo(profile) && (
        <>
          <p className="text-[0.9375rem]">Lý do cần bổ sung: {profile.latestSubmission?.reason}</p>
          <LegalInfoForm
            legalName={profile.legalName ?? ""}
            taxCode={profile.taxCode ?? ""}
            onSubmit={(v) =>
              resubmit.mutateAsync(v).then(
                () => { toast.success("Đã gửi lại hồ sơ xác minh."); navigate("/supplier/profile"); },
                (e) => { if ((e as { status?: number }).status === 409) void refetch(); throw e; }, // NFR-14: tải lại trạng thái
              )
            }
          />
        </>
      )}
      {profile && !needsInfo(profile) && (
        <dl className="space-y-3 text-[0.9375rem]">
          <div><dt className="text-[0.8125rem] text-muted-foreground">Tên pháp lý</dt><dd>{profile.legalName}</dd></div>
          <div><dt className="text-[0.8125rem] text-muted-foreground">Mã số thuế</dt><dd>{profile.taxCode}</dd></div>
          <p className="text-muted-foreground">Muốn đổi tên pháp lý hoặc mã số thuế, vui lòng liên hệ quản trị nền tảng.</p>
        </dl>
      )}
    </main>
  );
}
