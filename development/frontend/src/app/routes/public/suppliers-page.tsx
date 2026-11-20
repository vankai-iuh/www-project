import { Navigate, useParams } from "react-router";
import { SupplierPublicProfile } from "@/features/supplier/components/supplier-public-profile";
import { SupplierSearch } from "@/features/supplier/components/supplier-search";
import { useSession } from "@/lib/auth/session";
import { PublicPage } from "./public-shell";

/** Tìm nhà cung cấp cho khách (UC-12). Admin doanh nghiệp được chuyển sang /company/suppliers để có menu và khu vực mặc định (đề xuất 5). */
export function SuppliersPage() {
  const { status, user } = useSession();
  if (status === "loading") return <p className="p-6">Đang tải…</p>;
  if (user?.roles?.includes("COMPANY_ADMIN")) return <Navigate to="/company/suppliers" replace />;
  return <PublicPage><SupplierSearch basePath="/suppliers" /></PublicPage>;
}

/** Hồ sơ nhà cung cấp cho khách; vai trò khác Admin doanh nghiệp xem như khách nhưng không có nút mời. */
export function SupplierProfilePublicPage() {
  const id = Number(useParams().id);
  const { status, user } = useSession();
  if (status === "loading") return <p className="p-6">Đang tải…</p>;
  if (user?.roles?.includes("COMPANY_ADMIN")) return <Navigate to={`/company/suppliers/${id}`} replace />;
  return (
    <PublicPage>
      <SupplierPublicProfile id={id} backTo="/suppliers" company={false} showInvite={status === "anonymous"} />
    </PublicPage>
  );
}
