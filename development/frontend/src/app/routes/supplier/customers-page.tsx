import { useParams } from "react-router";
import { PartnerDetailView } from "@/features/contract/components/partner-detail-view";
import { PartnerList } from "@/features/contract/components/partner-list";
import { CustomerLinks } from "@/features/supplier/components/invitation-parts";
import { H1 } from "./profile-page";
import { HandshakeIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";

const MAIN = "mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8";

/** Doanh nghiệp đang hợp tác (UC-16 bước 1, design/ui/dot-5-bang-gia-hop-dong.md mục 3.1). */
export function SupplierCustomersPage() {
  return (
    <main className={MAIN}>
      <CustomerLinks current="partners" />
      <PageTitle icon={HandshakeIcon} title={"Đối tác"} description={"Các công ty đang đặt suất ăn của bếp."} />
      <PartnerList side="supplier" />
    </main>
  );
}

/** Chi tiết đối tác: thẻ Bảng giá, Hợp đồng (mục 3.2). */
export function SupplierCustomerDetailPage() {
  return (
    <main className={MAIN}>
      <h1 className={H1}>Chi tiết đối tác</h1>
      <PartnerDetailView side="supplier" partnershipId={Number(useParams().partnershipId)} />
    </main>
  );
}
