import { BowlFoodIcon, EnvelopeSimpleIcon, FileTextIcon, ForkKnifeIcon, ReceiptIcon, StorefrontIcon, UsersIcon, WalletIcon } from "@phosphor-icons/react";
import { Link } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { PageHero } from "@/components/page-hero";
import { Panel, TodoItem } from "@/components/panel";
import { StatTile } from "@/components/stat-tile";
import { Button } from "@/components/ui/button";
import { useCompanyDashboard } from "@/features/account/api/employees";
import { useCompanyOrders } from "@/features/order/api/orders";
import { useStatements } from "@/features/payment/api/statements";
import { useSession } from "@/lib/auth/session";
import { formatMoney, todayIso } from "@/lib/format";
import { openStatements, sumRemaining, todayLabel } from "../dashboard-data";
import { OrderRows, Shortcut, StatementRows } from "../dashboard-widgets";

/** Tổng quan Admin doanh nghiệp (design/ui/dot-4-hop-tac-nhan-vien.md mục 5.4; bố cục mới ở he-thong-giao-dien.md mục 9). */
export default function CompanyDashboardPage() {
  const { user } = useSession();
  const { data, error, refetch } = useCompanyDashboard();
  const today = useCompanyOrders(todayIso());
  const statements = openStatements(useStatements("company", "").data);
  const orders = today.data;
  const portions = (orders ?? []).reduce((t, o) => t + o.totalPortions, 0);
  const overdueStatements = statements.filter((s) => s.overdue).length;
  const todos = [
    data?.tempEmployeeCode && (
      <TodoItem key="code" to="/company/employees" action="Mở trang Nhân viên">
        <span className="font-medium">Cập nhật mã nhân viên tạm.</span> Mã nhân viên của bạn đang là mã tạm ADMIN-01. Hãy cập nhật mã thật để thống nhất với danh sách nhân viên.
      </TodoItem>
    ),
    overdueStatements > 0 && (
      <TodoItem key="due" to="/company/statements" action="Thanh toán">
        {overdueStatements} bảng kê đã quá hạn thanh toán.
      </TodoItem>
    ),
  ].filter(Boolean);

  return (
    <main className="mx-auto max-w-[1180px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <PageHero
        eyebrow={`${todayLabel()}${user?.organizationName ? ` · ${user.organizationName}` : ""}`}
        title="Tổng quan hôm nay"
        image="/images/mam-com.jpg"
        actions={
          <>
            <Button asChild className="bg-white text-brand-deep hover:bg-white/90"><Link to="/employee/menu">Đặt món</Link></Button>
            <Button asChild variant="outline" className="border-white/40 bg-transparent text-white hover:bg-white/10 hover:text-white">
              <Link to="/company/suppliers">Tìm nhà cung cấp</Link>
            </Button>
          </>
        }
      >
        {orders === undefined
          ? "Theo dõi suất ăn, đối tác và thanh toán của công ty."
          : orders.length > 0
            ? `Hôm nay công ty có ${portions} suất ăn trong ${orders.length} đơn.`
            : "Hôm nay chưa có đơn suất ăn nào được chốt."}
      </PageHero>

      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}

      <div className="grid grid-cols-2 gap-3 md:gap-4 lg:grid-cols-4">
        <StatTile icon={EnvelopeSimpleIcon} tone="info" value={data?.pendingInvitations} label="Lời mời đang chờ" to="/company/invitations" />
        <StatTile icon={ReceiptIcon} tone={data?.pendingPriceLists ? "warning" : "neutral"} value={data?.pendingPriceLists}
          label="Bảng giá chờ xác nhận" to="/company/contracts?tab=price-lists&status=PENDING" />
        <StatTile icon={FileTextIcon} tone={data?.pendingContracts ? "warning" : "neutral"} value={data?.pendingContracts}
          label="Hợp đồng chờ xác nhận" to="/company/contracts?status=SENT" />
        <StatTile icon={WalletIcon} tone={statements.length ? "warning" : "success"} value={formatMoney(sumRemaining(statements))}
          label="Cần thanh toán" hint={`${statements.length} bảng kê`} to="/company/statements" />
      </div>

      <div className="grid grid-cols-1 gap-4 lg:grid-cols-[1.4fr_1fr]">
        <Panel title="Suất ăn hôm nay" to="/company/orders">
          <OrderRows side="company" orders={orders} loading={today.isPending} />
        </Panel>
        <Panel title="Việc cần làm">
          {todos.length > 0
            ? <ul className="divide-y divide-border">{todos}</ul>
            : <p className="text-[0.9375rem] text-muted-foreground">Chưa có việc cần làm.</p>}
        </Panel>
      </div>

      <div className="grid grid-cols-1 gap-4 lg:grid-cols-[1.4fr_1fr]">
        <Panel title="Bảng kê cần thanh toán" to="/company/statements">
          <StatementRows side="company" rows={statements} />
        </Panel>
        <Panel title="Lối tắt">
          <div className="grid grid-cols-2 gap-2">
            <Shortcut to="/employee/menu" icon={ForkKnifeIcon} label="Đặt món" />
            <Shortcut to="/company/employees" icon={UsersIcon} label="Nhân viên" />
            <Shortcut to="/company/suppliers" icon={StorefrontIcon} label="Nhà cung cấp" />
            <Shortcut to="/company/orders" icon={BowlFoodIcon} label="Đơn hàng" />
          </div>
        </Panel>
      </div>
    </main>
  );
}
