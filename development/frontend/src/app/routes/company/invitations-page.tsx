import { useSearchParams } from "react-router";
import { SupplierLinks } from "@/features/supplier/components/invitation-parts";
import { SentInvitationList } from "@/features/supplier/components/sent-invitation-list";
import { EnvelopeSimpleIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";

/** Lời mời đã gửi (UC-13 luồng 1a). */
export default function CompanyInvitationsPage() {
  const highlight = Number(useSearchParams()[0].get("highlight")) || undefined;
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <SupplierLinks current="invitations" />
      <PageTitle icon={EnvelopeSimpleIcon} title={"Lời mời đã gửi"} description={"Theo dõi phản hồi của các bếp với lời mời của công ty."} />
      <SentInvitationList highlight={highlight} />
    </main>
  );
}
