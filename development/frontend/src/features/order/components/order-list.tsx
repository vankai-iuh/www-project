import { CaretLeftIcon, CaretRightIcon, ClockIcon, ForkKnifeIcon, MapPinIcon } from "@phosphor-icons/react";
import { Link, useSearchParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate, formatTime, todayIso } from "@/lib/format";
import { addDays } from "../booking-rules";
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
  const go = (d: string) => setParams(d ? { date: d } : {}, { replace: true });
  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-2 rounded-2xl bg-card p-3 shadow-card">
        <Label htmlFor="order-date" className="basis-full px-1 sm:basis-auto">Ngày phục vụ</Label>
        {/* Điện thoại: nhãn một dòng, nút lùi, ô ngày, nút tiến cùng một hàng bên dưới. */}
        <div className="flex min-w-0 basis-full items-center gap-1 sm:basis-auto">
          <Button type="button" variant="ghost" size="icon" aria-label="Ngày trước" onClick={() => go(addDays(date, -1))}>
            <CaretLeftIcon aria-hidden="true" />
          </Button>
          <Input id="order-date" type="date" className="min-w-0 flex-1 sm:w-fit sm:flex-none" value={date} onChange={(e) => go(e.target.value)} />
          <Button type="button" variant="ghost" size="icon" aria-label="Ngày sau" onClick={() => go(addDays(date, 1))}>
            <CaretRightIcon aria-hidden="true" />
          </Button>
        </div>
        {date !== todayIso() && <Button type="button" variant="outline" size="sm" onClick={() => go("")}>Hôm nay</Button>}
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
  const portions = rows.reduce((t, o) => t + o.totalPortions, 0);
  return (
    <section aria-label="Đơn trong ngày" className="space-y-3">
      <p className="text-[0.875rem] text-muted-foreground">{rows.length} đơn, tổng {portions} suất</p>
      {rows.map((o) => <OrderCard key={o.id} side={side} order={o} />)}
    </section>
  );
}

function OrderCard({ side, order: o, withDate }: { side: Side; order: OrderRow; withDate?: boolean }) {
  const waiting = side === "company" && (o.status === "DELIVERED" || o.status === "DELIVERING");
  return (
    <Link to={`/${side}/orders/${o.id}`}
      className={`${card} grid grid-cols-[auto_1fr] gap-x-4 gap-y-3 transition-shadow hover:shadow-lift sm:grid-cols-[auto_1fr_auto]`}>
      <span className="grid size-12 place-items-center rounded-xl bg-brand-tint text-brand-deep" aria-hidden="true">
        <ForkKnifeIcon weight="duotone" className="size-6" />
      </span>
      <div className="min-w-0 space-y-1">
        <p className="font-semibold break-all">{o.orderCode} · {o.mealTypeName}</p>
        <p className="text-[0.9375rem]">{side === "supplier" ? o.companyName : o.supplierName}</p>
        {side === "supplier" && o.deliveryAddress && (
          <p className="flex items-start gap-1.5 text-[0.875rem] text-muted-foreground">
            <MapPinIcon className="mt-0.5 size-4 shrink-0" aria-hidden="true" />{o.deliveryAddress}
          </p>
        )}
        <p className="flex flex-wrap items-center gap-x-3 gap-y-1 text-[0.875rem] text-muted-foreground">
          {withDate && <span>Ngày {formatDate(o.serviceDate)}</span>}
          {o.expectedDeliveryAt && (
            <span className="flex items-center gap-1"><ClockIcon className="size-4" aria-hidden="true" />Giao dự kiến {formatTime(o.expectedDeliveryAt)}</span>
          )}
        </p>
      </div>
      <div className="col-span-2 flex flex-wrap items-center justify-between gap-2 border-t border-border pt-3 sm:col-span-1 sm:flex-col sm:items-end sm:justify-start sm:border-0 sm:pt-0">
        <span className="flex flex-wrap gap-2 sm:justify-end">
          {waiting && <Badge variant="warning">Chờ nhận hàng</Badge>}
          <Badge variant={STATUS_BADGE[o.status]}>{STATUS_LABEL[o.status]}</Badge>
        </span>
        <span className="text-[1.25rem] leading-7 font-bold">{o.totalPortions} suất</span>
      </div>
    </Link>
  );
}
