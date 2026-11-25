import { Link } from "react-router";
import { Button } from "@/components/ui/button";
import { useSupplierDashboard } from "@/features/contract/api/price-lists";
import { useNewInvitationCount } from "@/features/supplier/api/invitations";
import { useSupplierProfile } from "@/features/supplier/api/profile";
import { VerificationNotice } from "@/features/supplier/components/verification-notice";
import { H1 } from "./profile-page";

/** Tổng quan nhà cung cấp (design/ui/UC-11-ho-so-nha-cung-cap.md mục 6). */
export default function SupplierDashboardPage() {
  const { data: profile, isPending, error } = useSupplierProfile();
  const newInvitations = useNewInvitationCount().data;
  const dash = useSupplierDashboard().data;
  const rejected = dash?.rejectedPriceLists;
  const sentContracts = dash?.sentContracts;
  const missing = profile?.missingFields ?? [];
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <h1 className={H1}>Tổng quan</h1>
      {isPending && <p>Đang tải…</p>}
      {error && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{error.message}</p>}
      {profile && (
        <div className="grid gap-4 md:grid-cols-2">
          <section className="space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-5">
            <h2 className="text-[1.0625rem] font-semibold">Trạng thái xác minh</h2>
            <VerificationNotice profile={profile} />
          </section>
          <section className="space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-5">
            <h2 className="text-[1.0625rem] font-semibold">Lời mời mới</h2>
            <p className="text-[0.9375rem]">{newInvitations ? `${newInvitations} lời mời đang chờ phản hồi.` : "Không có lời mời mới."}</p>
            <Link to="/supplier/invitations" className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Xem lời mời</Link>
          </section>
          <section className="space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-5">
            <h2 className="text-[1.0625rem] font-semibold">Bảng giá bị từ chối</h2>
            <p className="text-[0.9375rem]">{rejected ? `${rejected} đối tác đã từ chối bảng giá mới nhất.` : "Không có."}</p>
            {!!rejected && <Link to="/supplier/contracts?tab=price-lists&status=REJECTED" className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Xem bảng giá bị từ chối</Link>}
          </section>
          <section className="space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-5">
            <h2 className="text-[1.0625rem] font-semibold">Hợp đồng chờ doanh nghiệp xác nhận</h2>
            <p className="text-[0.9375rem]">{sentContracts ? `${sentContracts} hợp đồng đang chờ xác nhận.` : "Không có."}</p>
            {!!sentContracts && <Link to="/supplier/contracts?status=SENT" className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Xem hợp đồng chờ xác nhận</Link>}
          </section>
          {missing.length > 0 && (
            <section className="space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-5">
              <h2 className="text-[1.0625rem] font-semibold">Hoàn thiện hồ sơ để hiện trên trang tìm kiếm</h2>
              <p className="text-[0.9375rem]">Còn thiếu: {missing.join(", ")}.</p>
              <Button asChild><Link to="/supplier/profile">Hoàn thiện hồ sơ</Link></Button>
            </section>
          )}
        </div>
      )}
      {profile && missing.length === 0 && profile.status === "VERIFIED" && (
        <p className="text-[0.9375rem] text-muted-foreground">Chưa có việc cần làm.</p>
      )}
    </main>
  );
}
