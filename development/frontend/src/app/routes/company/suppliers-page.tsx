import { useParams } from "react-router";
import { SupplierLinks } from "@/features/supplier/components/invitation-parts";
import { SupplierPublicProfile } from "@/features/supplier/components/supplier-public-profile";
import { SupplierSearch } from "@/features/supplier/components/supplier-search";

const MAIN = "mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8";

/** Tìm nhà cung cấp cho Admin doanh nghiệp (UC-12, khu vực mặc định BR-12.2). */
export function CompanySuppliersPage() {
  return (
    <main className={MAIN}>
      <SupplierLinks current="search" />
      <SupplierSearch basePath="/company/suppliers" />
    </main>
  );
}

/** Hồ sơ nhà cung cấp và gửi lời mời (UC-12 luồng 6a, UC-13). */
export function CompanySupplierProfilePage() {
  const id = Number(useParams().id);
  return (
    <main className={MAIN}>
      <SupplierLinks current="search" />
      <SupplierPublicProfile id={id} backTo="/company/suppliers" company showInvite />
    </main>
  );
}
