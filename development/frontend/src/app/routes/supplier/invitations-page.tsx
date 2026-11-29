import { useParams } from "react-router";
import { CustomerLinks } from "@/features/supplier/components/invitation-parts";
import { InvitationDetailView } from "@/features/supplier/components/invitation-detail-view";
import { ReceivedInvitationList } from "@/features/supplier/components/received-invitation-list";
import { H1 } from "./profile-page";
import { EnvelopeSimpleIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";

const MAIN = "mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8";

/** Lời mời nhận được (UC-14 bước 1, 2). */
export function SupplierInvitationsPage() {
  return (
    <main className={MAIN}>
      <CustomerLinks current="invitations" />
      <PageTitle icon={EnvelopeSimpleIcon} title={"Lời mời hợp tác"} description={"Lời mời từ doanh nghiệp muốn đặt suất ăn của bếp."} />
      <ReceivedInvitationList />
    </main>
  );
}

/** Chi tiết và phản hồi lời mời (UC-14 bước 3 đến 6). */
export function SupplierInvitationDetailPage() {
  const id = Number(useParams().id);
  return (
    <main className={MAIN}>
      <h1 className={H1}>Chi tiết lời mời</h1>
      <InvitationDetailView id={id} />
    </main>
  );
}
