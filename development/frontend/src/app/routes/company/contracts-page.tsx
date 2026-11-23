import { ContractsOverview } from "@/features/contract/components/contracts-overview";
import { H1 } from "../supplier/profile-page";

/** Hợp đồng và bảng giá của doanh nghiệp, mọi đối tác (design/ui/dot-5-bang-gia-hop-dong.md mục 1). */
export default function CompanyContractsPage() {
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <h1 className={H1}>Hợp đồng và bảng giá</h1>
      <ContractsOverview side="company" />
    </main>
  );
}
