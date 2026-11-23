import { Link } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { ApiError } from "@/lib/api/client";
import { Skeleton } from "@/components/ui/skeleton";
import { usePublicSupplier } from "../api/search";
import { InviteAction } from "./invite-action";
import { PublicAvatar } from "./public-avatar";
import { SupplierProfileView } from "./supplier-profile-view";

/**
 * Hồ sơ công khai (UC-12 bước 5, 6, ngoại lệ 6.1). company: trang trong khu Admin doanh nghiệp;
 * showInvite: có nút mời (khách hoặc Admin doanh nghiệp, vai trò khác không có).
 */
export function SupplierPublicProfile({ id, backTo, company, showInvite }: { id: number; backTo: string; company: boolean; showInvite: boolean }) {
  const { data: s, isPending, error, refetch } = usePublicSupplier(id);
  const back = <Link to={backTo} className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">Quay lại tìm kiếm</Link>;

  if (isPending) return <Skeleton className="h-64 rounded-2xl" aria-busy="true" />;
  if (error) {
    return error instanceof ApiError && error.status === 404 ? (
      <div className="space-y-3">
        <p role="alert" className="rounded-2xl bg-card p-5 text-[0.9375rem] shadow-card">Nhà cung cấp hiện không công khai.</p>
        {back}
      </div>
    ) : (
      <div className="space-y-3"><ErrorBox message={error.message} onRetry={() => void refetch()} />{back}</div>
    );
  }
  return (
    <div className="space-y-4">
      {back}
      <SupplierProfileView
        model={{
          displayName: s.displayName,
          verified: true,
          verifiedAt: s.verifiedAt,
          hasValidCert: s.foodSafetyCertValid,
          deliveryWards: s.deliveryWards,
          minCapacity: s.minCapacity,
          maxCapacity: s.maxCapacity,
          servesSavory: true,
          servesVegetarian: s.servesVegetarian,
          mealTypeNames: s.mealTypes,
          businessContact: s.businessContact,
          dailyOutput: s.kitchen.dailyOutput,
          preparationNote: s.kitchen.prepTimeNote,
          kitchen: { name: s.kitchen.name, address: s.kitchen.address, wardName: s.kitchen.wardName },
          priceRange: { min: s.minPrice ?? null, max: s.maxPrice ?? null },
          samplePackages: s.samplePackages,
          avatar: <PublicAvatar id={s.id} name={s.displayName} hasAvatar={s.hasAvatar} className="size-20 text-3xl" />,
          photos: s.menuPhotoIds.length > 0 ? (
            <ul className="grid grid-cols-2 gap-3 md:grid-cols-4">
              {s.menuPhotoIds.map((pid) => (
                <li key={pid}><img src={`/api/public/suppliers/${s.id}/menu-photos/${pid}`} alt="Ảnh thực đơn mẫu" className="aspect-square w-full rounded-xl object-cover" /></li>
              ))}
            </ul>
          ) : undefined,
          action: showInvite ? <InviteAction supplier={s} company={company} /> : undefined,
        }}
      />
    </div>
  );
}
