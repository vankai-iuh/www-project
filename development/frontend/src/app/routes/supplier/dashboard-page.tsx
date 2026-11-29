import { BowlFoodIcon, CalendarBlankIcon, EnvelopeSimpleIcon, PackageIcon, WalletIcon } from "@phosphor-icons/react";
import { Link } from "react-router";
import { PageHero } from "@/components/page-hero";
import { Panel, TodoItem } from "@/components/panel";
import { StatTile } from "@/components/stat-tile";
import { Button } from "@/components/ui/button";
import { useSupplierDashboard } from "@/features/contract/api/price-lists";
import { useSupplierOrders } from "@/features/order/api/orders";
import { useStatements } from "@/features/payment/api/statements";
import { useNewInvitationCount } from "@/features/supplier/api/invitations";
import { useSupplierProfile } from "@/features/supplier/api/profile";
import { VerificationNotice } from "@/features/supplier/components/verification-notice";
import { formatMoney, todayIso } from "@/lib/format";
import { useSession } from "@/lib/auth/session";
import { openStatements, sumRemaining, todayLabel } from "../dashboard-data";
import { OrderRows, Shortcut, StatementRows } from "../dashboard-widgets";

/** Tổng quan nhà cung cấp (design/ui/UC-11-ho-so-nha-cung-cap.md mục 6; bố cục mới ở he-thong-giao-dien.md mục 9). */
export default function SupplierDashboardPage() {
  const { user } = useSession();
  const { data: profile, isPending, error } = useSupplierProfile();
  const newInvitations = useNewInvitationCount().data;
  const dash = useSupplierDashboard().data;
  const today = useSupplierOrders(todayIso());
  const statements = openStatements(useStatements("supplier", "").data);
  const rejected = dash?.rejectedPriceLists;
  const sentContracts = dash?.sentContracts;
  const missing = profile?.missingFields ?? [];
  const orders = today.data?.orders;
  const overdue = today.data?.overdue ?? [];
  const portions = (orders ?? []).filter((o) => o.status === "CLOSED" || o.status === "DELIVERING").reduce((t, o) => t + o.totalPortions, 0);
  const overdueStatements = statements.filter((s) => s.overdue).length;
  const todos = [
    !!newInvitations && (
      <TodoItem key="inv" tone="info" to="/supplier/invitations" action="Xem lời mời">
        <span className="font-medium">Lời mời mới:</span> {newInvitations} lời mời đang chờ phản hồi.
      </TodoItem>
    ),
    overdue.length > 0 && (
      <TodoItem key="overdue" to="/supplier/orders" action="Xem đơn">
        {overdue.length} đơn của ngày trước chưa hoàn tất giao nhận.
      </TodoItem>
    ),
    !!rejected && (
      <TodoItem key="rejected" to="/supplier/contracts?tab=price-lists&status=REJECTED" action="Xem bảng giá bị từ chối">
        Bảng giá bị từ chối: {rejected} đối tác đã từ chối bảng giá mới nhất.
      </TodoItem>
    ),
    !!sentContracts && (
      <TodoItem key="sent" tone="info" to="/supplier/contracts?status=SENT" action="Xem hợp đồng chờ xác nhận">
        Hợp đồng chờ doanh nghiệp xác nhận: {sentContracts} hợp đồng.
      </TodoItem>
    ),
    overdueStatements > 0 && (
      <TodoItem key="due" to="/supplier/statements" action="Xem bảng kê">
        {overdueStatements} bảng kê đã quá hạn thanh toán.
      </TodoItem>
    ),
    missing.length > 0 && (
      <TodoItem key="missing" to="/supplier/profile" action="Hoàn thiện hồ sơ">
        Hoàn thiện hồ sơ để hiện trên trang tìm kiếm. Còn thiếu: {missing.join(", ")}.
      </TodoItem>
    ),
  ].filter(Boolean);

  return (
    <main className="mx-auto max-w-[1180px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <PageHero
        eyebrow={`${todayLabel()}${user?.organizationName ? ` · ${user.organizationName}` : ""}`}
        title="Tổng quan hôm nay"
        image="/images/khay-com.jpg"
        actions={
          <>
            <Button asChild className="bg-white text-brand-deep hover:bg-white/90"><Link to="/supplier/orders">Đơn hàng hôm nay</Link></Button>
            <Button asChild variant="outline" className="border-white/40 bg-transparent text-white hover:bg-white/10 hover:text-white">
              <Link to="/supplier/weekly-menus">Thực đơn tuần</Link>
            </Button>
          </>
        }
      >
        {orders === undefined
          ? "Theo dõi đơn hàng, thực đơn và công nợ của bếp trong ngày."
          : orders.length > 0
            ? `Hôm nay có ${orders.length} đơn, còn ${portions} suất cần chuẩn bị và giao.`
            : "Hôm nay chưa có đơn nào được chốt."}
      </PageHero>

      {isPending && <p>Đang tải…</p>}
      {error && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{error.message}</p>}

      <div className="grid grid-cols-2 gap-3 md:gap-4 lg:grid-cols-4">
        <StatTile icon={PackageIcon} tone="brand" value={orders?.length} label="Đơn hôm nay" to="/supplier/orders" />
        <StatTile icon={BowlFoodIcon} tone="brand" value={orders ? portions : undefined} label="Suất cần giao" to="/supplier/orders" />
        <StatTile icon={WalletIcon} tone={statements.length ? "warning" : "success"} value={formatMoney(sumRemaining(statements))}
          label="Chờ thu" hint={`${statements.length} bảng kê`} to="/supplier/statements" />
        <StatTile icon={EnvelopeSimpleIcon} tone="info" value={newInvitations} label="Lời mời mới" to="/supplier/invitations" />
      </div>

      <div className="grid grid-cols-1 gap-4 lg:grid-cols-[1.4fr_1fr]">
        <Panel title="Đơn hàng hôm nay" to="/supplier/orders">
          <OrderRows side="supplier" orders={orders} loading={today.isPending} />
        </Panel>
        <div className="space-y-4">
          {profile && (
            <Panel title="Trạng thái xác minh">
              <VerificationNotice profile={profile} />
            </Panel>
          )}
          <Panel title="Việc cần làm">
            {todos.length > 0
              ? <ul className="divide-y divide-border">{todos}</ul>
              : <p className="text-[0.9375rem] text-muted-foreground">Chưa có việc cần làm.</p>}
          </Panel>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-4 lg:grid-cols-[1.4fr_1fr]">
        <Panel title="Bảng kê chờ thu" to="/supplier/statements">
          <StatementRows side="supplier" rows={statements} />
        </Panel>
        <Panel title="Lối tắt">
          <div className="grid grid-cols-2 gap-2">
            <Shortcut to="/supplier/weekly-menus" icon={CalendarBlankIcon} label="Điền thực đơn tuần" />
            <Shortcut to="/supplier/dishes" icon={BowlFoodIcon} label="Ngân hàng món" />
            <Shortcut to="/supplier/customers" icon={EnvelopeSimpleIcon} label="Khách hàng" />
            <Shortcut to="/supplier/statements" icon={WalletIcon} label="Thanh toán" />
          </div>
        </Panel>
      </div>
    </main>
  );
}
