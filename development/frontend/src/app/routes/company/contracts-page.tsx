import { ContractsOverview } from "@/features/contract/components/contracts-overview";
import { FileTextIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";

/** Hợp đồng và bảng giá của doanh nghiệp, mọi đối tác (design/ui/dot-5-bang-gia-hop-dong.md mục 1). */
export default function CompanyContractsPage() {
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <PageTitle icon={FileTextIcon} title={"Hợp đồng và bảng giá"} description={"Theo dõi hợp đồng, bảng giá với các bếp đang hợp tác."} />
      <ContractsOverview side="company" />
    </main>
  );
}
