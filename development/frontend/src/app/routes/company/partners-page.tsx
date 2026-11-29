import { useParams } from "react-router";
import { PartnerDetailView } from "@/features/contract/components/partner-detail-view";
import { PartnerList } from "@/features/contract/components/partner-list";
import { SupplierLinks } from "@/features/supplier/components/invitation-parts";
import { H1 } from "../supplier/profile-page";
import { HandshakeIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";

const MAIN = "mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8";

/** Nhà cung cấp đang hợp tác (UC-17 bước 1, design/ui/dot-5-bang-gia-hop-dong.md mục 3.1). */
export function CompanyPartnersPage() {
  return (
    <main className={MAIN}>
      <SupplierLinks current="partners" />
      <PageTitle icon={HandshakeIcon} title={"Đối tác"} description={"Các bếp đang cùng công ty phục vụ suất ăn."} />
      <PartnerList side="company" />
    </main>
  );
}

/** Chi tiết đối tác: thẻ Bảng giá, Hợp đồng (mục 3.2). */
export function CompanyPartnerDetailPage() {
  return (
    <main className={MAIN}>
      <h1 className={H1}>Chi tiết đối tác</h1>
      <PartnerDetailView side="company" partnershipId={Number(useParams().partnershipId)} />
    </main>
  );
}
