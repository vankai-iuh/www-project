import { Link, useParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Skeleton } from "@/components/ui/skeleton";
import { useStatement, type Side } from "@/features/payment/api/statements";
import { PaymentMethodsView } from "@/features/payment/components/payment-methods-view";
import { StatementDetailView } from "@/features/payment/components/statement-detail";
import { StatementList } from "@/features/payment/components/statement-list";
import { H1 } from "./supplier/profile-page";

const main = "mx-auto max-w-[880px] space-y-6 px-4 py-6 md:px-6 md:py-8";

/** UC-22 bước 5: danh sách bảng kê của nhà cung cấp hoặc doanh nghiệp (thiết kế đợt 8 mục 4.1). */
export function StatementsPage({ side }: { side: Side }) {
  return (
    <main className={main}>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className={H1}>Thanh toán</h1>
        {side === "supplier" && (
          <Link to="/supplier/payment-methods" className="text-[0.9375rem] text-primary hover:underline">Phương thức thanh toán</Link>
        )}
      </div>
      <StatementList side={side} />
    </main>
  );
}

/** UC-22 bước 2 đến 6, luồng 3a: chi tiết bảng kê (thiết kế đợt 8 mục 3.3, 4.2). */
export function StatementPage({ side }: { side: Side }) {
  const id = Number(useParams().id);
  const { data, isPending, error, refetch } = useStatement(side, id);
  return (
    <main className={main}>
      <Link to={`/${side}/statements`} className="text-[0.9375rem] text-primary hover:underline">Quay lại danh sách</Link>
      <h1 className={H1}>{data ? (data.summary.statementNo ? `Bảng kê ${data.summary.statementNo}` : "Bảng kê nháp") : "Bảng kê"}</h1>
      {isPending && <Skeleton className="h-64 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && <StatementDetailView side={side} detail={data} />}
    </main>
  );
}

/** UC-22 luồng 5b (thiết kế đợt 8 mục 2.2). */
export function PaymentMethodsPage() {
  return (
    <main className={main}>
      <Link to="/supplier/statements" className="text-[0.9375rem] text-primary hover:underline">Quay lại thanh toán</Link>
      <h1 className={H1}>Phương thức thanh toán</h1>
      <PaymentMethodsView />
    </main>
  );
}
