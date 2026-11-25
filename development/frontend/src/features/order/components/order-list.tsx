import { Link, useSearchParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate, formatTime, todayIso } from "@/lib/format";
import { useCompanyOrders, useSupplierOrders, type OrderRow, type Side } from "../api/orders";
import { STATUS_BADGE, STATUS_LABEL } from "../order-rules";

const card = "block rounded-2xl bg-card p-4 shadow-card md:p-5";

/**
 * Danh sách đơn theo ngày (UC-37 bước 1, 2; UC-38 bước 1; design/ui/dot-7-dat-mon-giao-nhan.md mục 5.1, 6). Ngày lấy từ
 * tham số ?date= để mở lại được từ email và nút Quay lại.
 */
export function OrderList({ side }: { side: Side }) {
  const [params, setParams] = useSearchParams();
  const date = params.get("date") || todayIso();
  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-3">
        <Label htmlFor="order-date">Ngày phục vụ</Label>
        <Input id="order-date" type="date" className="w-fit" value={date}
          onChange={(e) => setParams(e.target.value ? { date: e.target.value } : {}, { replace: true })} />
      </div>
      {side === "supplier" ? <SupplierList date={date} /> : <CompanyList date={date} />}
    </div>
  );
}

function SupplierList({ date }: { date: string }) {
  const { data, isPending, error, refetch } = useSupplierOrders(date);
  return (
    <>
      {data && data.overdue.length > 0 && (
        <section aria-label="Đơn của ngày trước chưa hoàn thành" className="space-y-3">
          <h2 className="text-[1.125rem] font-semibold">Đơn của ngày trước chưa hoàn thành</h2>
          {data.overdue.map((o) => <OrderCard key={o.id} side="supplier" order={o} withDate />)}
        </section>
      )}
      <Rows rows={data?.orders} isPending={isPending} error={error} refetch={refetch} side="supplier" />
    </>
  );
}

function CompanyList({ date }: { date: string }) {
  const { data, isPending, error, refetch } = useCompanyOrders(date);
  return <Rows rows={data} isPending={isPending} error={error} refetch={refetch} side="company" />;
}

function Rows({ rows, isPending, error, refetch, side }: {
  rows: OrderRow[] | undefined; isPending: boolean; error: Error | null; refetch: () => unknown; side: Side;
}) {
  if (isPending) return <Skeleton className="h-32 rounded-2xl" aria-busy="true" />;
  if (error) return <ErrorBox message={error.message} onRetry={() => void refetch()} />;
  if (!rows || rows.length === 0) return <p className={`${card} text-[0.9375rem]`}>Không có đơn hàng nào trong ngày.</p>;
  return (
    <section aria-label="Đơn trong ngày" className="space-y-3">
      {rows.map((o) => <OrderCard key={o.id} side={side} order={o} />)}
    </section>
  );
}

function OrderCard({ side, order: o, withDate }: { side: Side; order: OrderRow; withDate?: boolean }) {
  const waiting = side === "company" && (o.status === "DELIVERED" || o.status === "DELIVERING");
  return (
    <Link to={`/${side}/orders/${o.id}`} className={`${card} space-y-1.5 hover:bg-muted/40`}>
      <div className="flex flex-wrap items-center justify-between gap-2">
        <span className="font-semibold break-all">{o.orderCode} · {o.mealTypeName}</span>
        <span className="flex flex-wrap gap-2">
          {waiting && <Badge variant="warning">Chờ nhận hàng</Badge>}
          <Badge variant={STATUS_BADGE[o.status]}>{STATUS_LABEL[o.status]}</Badge>
        </span>
      </div>
      <p className="text-[0.9375rem]">{side === "supplier" ? o.companyName : o.supplierName}</p>
      {side === "supplier" && o.deliveryAddress && <p className="text-[0.9375rem] text-muted-foreground">{o.deliveryAddress}</p>}
      <p className="text-[0.9375rem] text-muted-foreground">
        {withDate && `Ngày ${formatDate(o.serviceDate)}. `}
        {o.expectedDeliveryAt && `Giao dự kiến ${formatTime(o.expectedDeliveryAt)}. `}
        {o.totalPortions} suất
      </p>
    </Link>
  );
}
