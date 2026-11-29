import { Link, useParams, useSearchParams } from "react-router";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { useContracts } from "@/features/contract/api/contracts";
import { LedgerView } from "@/features/payment/components/ledger-view";
import { ErrorBox } from "@/components/error-box";
import { Skeleton } from "@/components/ui/skeleton";
import { useStatement, type Side } from "@/features/payment/api/statements";
import { PaymentMethodsView } from "@/features/payment/components/payment-methods-view";
import { StatementDetailView } from "@/features/payment/components/statement-detail";
import { StatementList } from "@/features/payment/components/statement-list";
import { H1 } from "./supplier/profile-page";
import { WalletIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";

const main = "mx-auto max-w-[880px] space-y-6 px-4 py-6 md:px-6 md:py-8";

/** UC-22 bước 5: danh sách bảng kê của nhà cung cấp hoặc doanh nghiệp (thiết kế đợt 8 mục 4.1). */
export function StatementsPage({ side }: { side: Side }) {
  const [params, setParams] = useSearchParams();
  const tab = params.get("tab") === "ledger" ? "ledger" : "statements";
  const contracts = useContracts(side);
  return (
    <main className={main}>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <PageTitle icon={WalletIcon} title={"Thanh toán"} description={"Bảng kê theo chu kỳ của hợp đồng và sổ đối soát công nợ."} />
        {side === "supplier" && (
          <Link to="/supplier/payment-methods" className="text-[0.9375rem] text-primary hover:underline">Phương thức thanh toán</Link>
        )}
      </div>
      <Tabs value={tab} onValueChange={(v) => setParams(v === "ledger" ? { tab: v } : {}, { replace: true })}>
        <TabsList>
          <TabsTrigger value="statements">Bảng kê</TabsTrigger>
          <TabsTrigger value="ledger">Sổ đối soát</TabsTrigger>
        </TabsList>
        <TabsContent value="statements" className="pt-4"><StatementList side={side} /></TabsContent>
        <TabsContent value="ledger" className="pt-4">
          {contracts.data && <LedgerView side={side} contracts={contracts.data.filter((c) => c.sentEver)
            .map((c) => ({ id: c.id, label: `${c.contractNo} · ${c.partnerName}` }))} />}
        </TabsContent>
      </Tabs>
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
