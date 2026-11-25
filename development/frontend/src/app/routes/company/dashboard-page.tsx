import { EnvelopeSimpleIcon, FileTextIcon, ReceiptIcon } from "@phosphor-icons/react";
import { Link } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { StatTile } from "@/components/stat-tile";
import { useCompanyDashboard } from "@/features/account/api/employees";
import { H1 } from "../supplier/profile-page";

/** Tổng quan Admin doanh nghiệp (design/ui/dot-4-hop-tac-nhan-vien.md mục 5.4). */
export default function CompanyDashboardPage() {
  const { data, error, refetch } = useCompanyDashboard();
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <h1 className={H1}>Tổng quan</h1>
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && (
        <div className="grid gap-4 md:grid-cols-2">
          {data.tempEmployeeCode && (
            <section className="space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-5">
              <h2 className="text-[1.0625rem] font-semibold">Cập nhật mã nhân viên tạm</h2>
              <p className="text-[0.9375rem]">Mã nhân viên của bạn đang là mã tạm ADMIN-01. Hãy cập nhật mã thật để thống nhất với danh sách nhân viên.</p>
              <Link to="/company/employees" className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Mở trang Nhân viên</Link>
            </section>
          )}
          <StatTile icon={EnvelopeSimpleIcon} value={data.pendingInvitations} label="Lời mời đang chờ" to="/company/invitations" />
          <StatTile icon={ReceiptIcon} value={data.pendingPriceLists} label="Bảng giá chờ xác nhận" to="/company/contracts?tab=price-lists&status=PENDING" />
          <StatTile icon={FileTextIcon} value={data.pendingContracts} label="Hợp đồng chờ xác nhận" to="/company/contracts?status=SENT" />
        </div>
      )}
      {data && !data.tempEmployeeCode && data.pendingInvitations === 0 && !data.pendingPriceLists && !data.pendingContracts && (
        <p className="text-[0.9375rem] text-muted-foreground">Chưa có việc cần làm.</p>
      )}
    </main>
  );
}
