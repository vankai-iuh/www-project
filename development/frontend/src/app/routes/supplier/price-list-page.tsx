import { useParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Skeleton } from "@/components/ui/skeleton";
import { usePriceList } from "@/features/contract/api/price-lists";
import { PriceListEditor } from "@/features/contract/components/price-list-editor";
import { PriceListView } from "@/features/contract/components/price-list-view";
import { H1 } from "./profile-page";

/** Soạn (DRAFT) hoặc xem phiên bản bảng giá (design/ui/dot-5-bang-gia-hop-dong.md mục 4.2, 4.4). */
export default function SupplierPriceListPage() {
  const id = Number(useParams().id);
  const { data, isPending, error, refetch } = usePriceList("supplier", id);
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <h1 className={H1}>{data ? `Bảng giá cho ${data.partnerName}` : "Bảng giá"}</h1>
      {isPending && <Skeleton className="h-64 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && (data.status === "DRAFT"
        ? <PriceListEditor key={`${data.id}-${data.versionNo}-${data.sentAt}`} detail={data} />
        : <PriceListView side="supplier" detail={data} />)}
    </main>
  );
}
