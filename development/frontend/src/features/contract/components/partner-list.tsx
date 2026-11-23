import { Link } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate } from "@/lib/format";
import { usePartners, type Side } from "../api/price-lists";
import { versionLabel } from "../price-list-schema";
import { ContractBadge, PriceListBadge } from "./status-badge";

const ROW = "md:grid-cols-[1.5fr_8rem_1fr_1fr]";

/** Danh sách đối tác đang hợp tác (design/ui/dot-5-bang-gia-hop-dong.md mục 3.1). */
export function PartnerList({ side }: { side: Side }) {
  const { data, isPending, error, refetch } = usePartners(side);
  const supplier = side === "supplier";
  if (isPending) return <Skeleton className="h-24 rounded-2xl" aria-busy="true" />;
  if (error) return <ErrorBox message={error.message} onRetry={() => void refetch()} />;
  if (data.length === 0) {
    return (
      <div className="rounded-2xl bg-card p-5 text-[0.9375rem] shadow-card">
        <p>{supplier ? "Chưa có doanh nghiệp hợp tác." : "Chưa hợp tác với nhà cung cấp nào."}</p>
        <Link to={supplier ? "/supplier/invitations" : "/company/suppliers"} className="text-status-info underline-offset-4 hover:underline">
          {supplier ? "Lời mời hợp tác" : "Tìm nhà cung cấp"}
        </Link>
      </div>
    );
  }
  return (
    <ul className="divide-y rounded-2xl bg-card shadow-card">
      <li aria-hidden="true" className={`hidden gap-3 px-4 py-2 text-[0.8125rem] font-semibold text-muted-foreground md:grid ${ROW}`}>
        <span>{supplier ? "Doanh nghiệp" : "Nhà cung cấp"}</span><span>Bắt đầu hợp tác</span><span>Bảng giá mới nhất</span><span>Hợp đồng mới nhất</span>
      </li>
      {data.map((p) => (
        <li key={p.partnershipId} className={`relative grid items-center gap-x-3 gap-y-2 px-4 py-3 text-[0.9375rem] hover:bg-muted md:gap-3 ${ROW}`}>
          <Link to={`/${side}/${supplier ? "customers" : "partners"}/${p.partnershipId}`} className="min-w-0 break-words font-semibold underline-offset-2 after:absolute after:inset-0 hover:underline">{p.partnerName}</Link>
          <span>{formatDate(p.startedAt)}</span>
          <span className="flex flex-wrap items-center gap-2">
            {p.latestPriceList ? <>{versionLabel(p.latestPriceList.versionNo)} <PriceListBadge status={p.latestPriceList.status} /></> : <span className="text-muted-foreground">Chưa có</span>}
          </span>
          <span className="flex flex-wrap items-center gap-2">
            {p.latestContract ? <>{p.latestContract.contractNo} <ContractBadge status={p.latestContract.status} /></> : <span className="text-muted-foreground">Chưa có</span>}
          </span>
        </li>
      ))}
    </ul>
  );
}
