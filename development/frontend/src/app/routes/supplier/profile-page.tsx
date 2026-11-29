import { toast } from "sonner";
import { SupplierProfileForm } from "@/features/supplier/components/supplier-profile-form";
import { MissingFieldsNotice, VerificationNotice } from "@/features/supplier/components/verification-notice";
import { useSaveProfile, useSupplierProfile } from "@/features/supplier/api/profile";
import { IdentificationCardIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";

export const H1 = "text-[1.75rem] leading-[2.125rem] font-bold md:text-[2.125rem] md:leading-[2.5625rem]";

/** Hồ sơ công khai nhà cung cấp (design/ui/UC-11-ho-so-nha-cung-cap.md). */
export default function SupplierProfilePage() {
  const { data: profile, isPending, error } = useSupplierProfile();
  const save = useSaveProfile();
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <PageTitle icon={IdentificationCardIcon} title={"Hồ sơ công khai"} description={"Thông tin doanh nghiệp nhìn thấy khi tìm bếp trên nền tảng."} />
      {isPending && <p>Đang tải…</p>}
      {error && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{error.message}</p>}
      {profile && (
        <>
          <VerificationNotice profile={profile} />
          <MissingFieldsNotice missing={profile.missingFields ?? []} />
          <SupplierProfileForm
            profile={profile}
            onSave={(body) => save.mutateAsync(body).then(() => toast.success("Đã cập nhật hồ sơ công khai."))}
          />
        </>
      )}
    </main>
  );
}
