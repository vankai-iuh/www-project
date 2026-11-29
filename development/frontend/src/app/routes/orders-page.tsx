import { Link, useParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Skeleton } from "@/components/ui/skeleton";
import { useOrder, type Side } from "@/features/order/api/orders";
import { OrderDetailView } from "@/features/order/components/order-detail";
import { OrderList } from "@/features/order/components/order-list";
import { H1 } from "./supplier/profile-page";
import { TruckIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";

/** UC-37 bước 1, 2 (nhà cung cấp) và UC-38 bước 1 (doanh nghiệp): đơn hàng theo ngày. */
export function OrdersPage({ side }: { side: Side }) {
  return (
    <main className="mx-auto max-w-[880px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <PageTitle icon={TruckIcon} title={side === "supplier" ? "Phiếu giao nhận" : "Đơn hàng"} description={side === "supplier" ? "Số suất cần giao theo từng ngày, từng ca." : "Suất ăn đã chốt theo ngày; ghi nhận số suất khi nhận."} />
      <OrderList side={side} />
    </main>
  );
}

/** UC-37 bước 3 đến 6, luồng 3a (phiếu giao nhận); UC-38 bước 2 đến 5, luồng 1a (xác nhận nhận hàng). */
export function OrderPage({ side }: { side: Side }) {
  const id = Number(useParams().id);
  const { data, isPending, error, refetch } = useOrder(side, id);
  return (
    <main className="mx-auto max-w-[880px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <Link to={`/${side}/orders${data ? `?date=${data.serviceDate}` : ""}`} className="text-[0.9375rem] text-primary hover:underline">
        Quay lại danh sách
      </Link>
      <h1 className={`${H1} break-all`}>{data ? `Đơn ${data.orderCode}` : "Đơn hàng"}</h1>
      {isPending && <Skeleton className="h-64 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && <OrderDetailView side={side} order={data} />}
    </main>
  );
}
