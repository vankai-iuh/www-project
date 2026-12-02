import { useState } from "react";
import { Link, useNavigate, useParams } from "react-router";
import { toast } from "sonner";
import {
  openBusinessLicense,
  openFoodSafetyCert,
  useRejectSupplier,
  useVerificationDetail,
  useVerificationProfile,
  useVerifySupplier,
  type VerificationDetail,
  type VerificationProfile,
} from "@/features/account/api/supplier-verification";
import { VerificationDetailView } from "@/features/account/components/verification-detail-view";
import { VerificationImage } from "@/features/account/components/verification-image";
import { PublicAvatar } from "@/features/supplier/components/public-avatar";
import { SupplierProfileView } from "@/features/supplier/components/supplier-profile-view";
import { ApiError } from "@/lib/api/client";

/** Chi tiết và xử lý hồ sơ (UC-06 bước 3 đến 6; luồng 5a). */
export default function SupplierVerificationDetailPage() {
  const supplierId = Number(useParams().supplierId);
  const navigate = useNavigate();
  const validId = Number.isInteger(supplierId) && supplierId > 0;
  const { data, isPending, error } = useVerificationDetail(supplierId);
  const profile = useVerificationProfile(supplierId);
  const verify = useVerifySupplier(supplierId);
  const reject = useRejectSupplier(supplierId);
  const [fileBusy, setFileBusy] = useState(false);

  // Lỗi (409, mạng): hiện thông báo rồi ném lại để hộp thoại giữ mở; truy vấn đã được làm mới trong hook.
  const finish = (p: Promise<string | undefined>) =>
    p.then(
      (message) => {
        toast.success(message);
        navigate("/admin/supplier-verifications");
      },
      (e: Error) => {
        toast.error(e.message);
        throw e;
      },
    );
  const openFile = async (open: () => Promise<void>) => {
    setFileBusy(true);
    try {
      await open();
    } catch (e) {
      toast.error(e instanceof ApiError ? e.message : "Không mở được file.");
    } finally {
      setFileBusy(false);
    }
  };

  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <Link to="/admin/suppliers" className="text-[0.9375rem] text-status-info hover:underline">
        Danh sách
      </Link>
      {!validId && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">Không tìm thấy nhà cung cấp.</p>}
      {validId && error && (
        <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">
          {error.message}
        </p>
      )}
      {validId && isPending && <p>Đang tải…</p>}
      {validId && data && (
        <VerificationDetailView
          detail={data}
          busy={verify.isPending || reject.isPending}
          fileBusy={fileBusy}
          onVerify={(submissionId) => finish(verify.mutateAsync({ submissionId }))}
          onReject={(submissionId, reason) => finish(reject.mutateAsync({ submissionId, reason }))}
          onOpenLicense={(submissionId) => openFile(() => openBusinessLicense(supplierId, submissionId))}
          onOpenCert={() => openFile(() => openFoodSafetyCert(supplierId))}
          profile={profile.error
            ? <p role="alert" className="text-[0.9375rem] text-destructive">{profile.error.message}</p>
            : profile.data ? <ProfilePreview detail={data} p={profile.data} /> : <p>Đang tải…</p>}
        />
      )}
    </main>
  );
}

/** Cùng thành phần với "Xem trước hồ sơ" của nhà cung cấp (UC-11), thêm tên pháp lý và mã số thuế. */
function ProfilePreview({ detail, p }: { detail: VerificationDetail; p: VerificationProfile }) {
  const id = p.id!;
  const name = p.displayName ?? "";
  return (
    <SupplierProfileView
      model={{
        displayName: name,
        legalName: detail.legalName,
        taxCode: detail.taxCode,
        verified: detail.supplierStatus === "VERIFIED",
        verifiedAt: p.verifiedAt,
        hasValidCert: !!p.foodSafetyCertValid,
        certIssuedOn: detail.foodSafetyCert?.issuedOn,
        certExpiresOn: detail.foodSafetyCert?.expiresOn,
        deliveryWards: (p.deliveryWards ?? []).map((w) => ({ id: w.id!, name: w.name ?? "", provinceName: w.provinceName ?? "" })),
        minCapacity: p.minCapacity,
        maxCapacity: p.maxCapacity,
        servesSavory: !!p.servesSavory,
        servesVegetarian: !!p.servesVegetarian,
        mealTypeNames: p.mealTypes ?? [],
        businessContact: p.businessContact,
        dailyOutput: p.kitchen?.dailyOutput,
        preparationNote: p.kitchen?.prepTimeNote,
        kitchen: { name: p.kitchen?.name, address: p.kitchen?.address, wardName: p.kitchen?.wardName },
        priceRange: { min: p.minPrice ?? null, max: p.maxPrice ?? null },
        samplePackages: (p.samplePackages ?? []).map((s) => ({
          code: s.code ?? "", name: s.name ?? "", structureSummary: s.structureSummary ?? [], samplePrice: s.samplePrice ?? 0,
        })),
        avatar: p.hasAvatar
          ? <VerificationImage supplierId={id} photoId={null} alt="Ảnh đại diện" className="size-20 shrink-0" />
          : <PublicAvatar id={id} name={name} hasAvatar={false} className="size-20 text-3xl" />,
        photos: p.menuPhotoIds?.length ? (
          <ul className="grid grid-cols-2 gap-3 md:grid-cols-4">
            {p.menuPhotoIds.map((pid) => (
              <li key={pid}><VerificationImage supplierId={id} photoId={pid} alt="Ảnh thực đơn mẫu" className="aspect-square w-full" /></li>
            ))}
          </ul>
        ) : undefined,
      }}
    />
  );
}
