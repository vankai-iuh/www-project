import { useParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Skeleton } from "@/components/ui/skeleton";
import { usePriceList } from "@/features/contract/api/price-lists";
import { PriceListView } from "@/features/contract/components/price-list-view";
import { versionLabel } from "@/features/contract/price-list-schema";
import { H1 } from "../supplier/profile-page";

/** Xem, xác nhận, từ chối bảng giá (UC-17, design/ui/dot-5-bang-gia-hop-dong.md mục 4.6). */
export default function CompanyPriceListPage() {
  const id = Number(useParams().id);
  const { data, isPending, error, refetch } = usePriceList("company", id);
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <h1 className={H1}>{data ? `Bảng giá ${versionLabel(data.versionNo).toLowerCase()} của ${data.partnerName}` : "Bảng giá"}</h1>
      {isPending && <Skeleton className="h-64 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && <PriceListView side="company" detail={data} />}
    </main>
  );
}
