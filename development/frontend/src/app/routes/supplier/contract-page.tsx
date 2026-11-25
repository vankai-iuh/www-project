import { useParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Skeleton } from "@/components/ui/skeleton";
import { useContract } from "@/features/contract/api/contracts";
import { ContractEditor } from "@/features/contract/components/contract-editor";
import { ContractView } from "@/features/contract/components/contract-view";
import { H1 } from "./profile-page";

/** Soạn (DRAFT, REJECTED) hoặc xem hợp đồng (UC-18, design/ui/dot-5-bang-gia-hop-dong.md mục 5.2, 5.3). */
export default function SupplierContractPage() {
  const id = Number(useParams().id);
  const { data, isPending, error, refetch } = useContract("supplier", id);
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <h1 className={H1}>{data ? `Hợp đồng ${data.contractNo}` : "Hợp đồng"}</h1>
      {isPending && <Skeleton className="h-64 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && (data.status === "DRAFT" || data.status === "REJECTED"
        ? <ContractEditor key={data.id} detail={data} />
        : <ContractView side="supplier" detail={data} />)}
    </main>
  );
}
