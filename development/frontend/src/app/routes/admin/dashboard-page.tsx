import { BuildingsIcon, LockKeyIcon, SealCheckIcon, StorefrontIcon } from "@phosphor-icons/react";
import { Link } from "react-router";
import { Button } from "@/components/ui/button";
import { StatTile } from "@/components/stat-tile";
import { useAdminDashboard } from "@/features/account/api/admin-dashboard";
import { LockHistory } from "@/features/account/components/lock-history";
import { VerificationQueue } from "@/features/account/components/verification-queue";
import { formatDate } from "@/lib/format";

/** Trang tổng quan quản trị nền tảng (design/ui/admin-dashboard.md). */
export default function AdminDashboardPage() {
  const { data, isPending, error } = useAdminDashboard();
  const oldest = data?.verificationQueue[0];

  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <div>
        <h1 className="text-[1.75rem] leading-[2.125rem] font-bold md:text-[2.125rem] md:leading-[2.5625rem]">Tổng quan</h1>
        <p className="text-[0.9375rem] text-muted-foreground">Dữ liệu minh họa</p>
      </div>

      {error && (
        <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">
          {error.message}
        </p>
      )}

      <div className="grid grid-cols-2 gap-3 md:grid-cols-4 md:gap-4">
        <StatTile icon={SealCheckIcon} value={data?.pendingVerifications} label="Hồ sơ chờ xác minh" to="/admin/supplier-verifications" />
        <StatTile icon={StorefrontIcon} value={data?.verifiedSuppliers} label="Nhà cung cấp đã xác minh" to="/admin/supplier-verifications" />
        <StatTile icon={BuildingsIcon} value={data?.activeCompanies} label="Doanh nghiệp đang hoạt động" to="/admin/companies" />
        <StatTile icon={LockKeyIcon} value={data?.disabledCompanies} label="Doanh nghiệp đang bị khóa" to="/admin/companies" />
      </div>

      {data && data.pendingVerifications > 0 && oldest && (
        <section className="flex flex-col gap-4 rounded-3xl bg-brand-yellow p-6 md:flex-row md:items-center md:justify-between">
          <div>
            <h2 className="text-[1.375rem] leading-7 font-semibold">Có {data.pendingVerifications} hồ sơ chờ xác minh</h2>
            <p className="text-[0.9375rem]">Hồ sơ cũ nhất gửi ngày {formatDate(oldest.submittedAt)}.</p>
          </div>
          <Button asChild className="self-start md:self-auto">
            <Link to="/admin/supplier-verifications">Xác minh ngay</Link>
          </Button>
        </section>
      )}

      <div className="grid gap-6 md:grid-cols-2">
        <section className="overflow-hidden rounded-2xl bg-card shadow-card">
          <header className="flex items-center justify-between px-4 pt-4 pb-2">
            <h2 className="text-[1.0625rem] font-semibold">Hàng chờ xác minh</h2>
            <Link to="/admin/supplier-verifications" className="text-[0.9375rem] text-status-info hover:underline">Xem tất cả</Link>
          </header>
          {isPending ? <p className="px-4 py-5">Đang tải…</p> : data && <VerificationQueue items={data.verificationQueue} />}
        </section>
        <section className="overflow-hidden rounded-2xl bg-card shadow-card">
          <header className="flex items-center justify-between px-4 pt-4 pb-2">
            <h2 className="text-[1.0625rem] font-semibold">Khóa, mở khóa gần đây</h2>
            <Link to="/admin/companies" className="text-[0.9375rem] text-status-info hover:underline">Xem tất cả</Link>
          </header>
          {isPending ? <p className="px-4 py-5">Đang tải…</p> : data && <LockHistory items={data.recentLockEvents} />}
        </section>
      </div>
    </main>
  );
}
