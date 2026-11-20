import { useState } from "react";
import { Link, useNavigate, useParams } from "react-router";
import { toast } from "sonner";
import {
  openBusinessLicense,
  openFoodSafetyCert,
  useRejectSupplier,
  useVerificationDetail,
  useVerifySupplier,
} from "@/features/account/api/supplier-verification";
import { VerificationDetailView } from "@/features/account/components/verification-detail-view";
import { ApiError } from "@/lib/api/client";

/** Chi tiết và xử lý hồ sơ (UC-06 bước 3 đến 6; luồng 5a). */
export default function SupplierVerificationDetailPage() {
  const supplierId = Number(useParams().supplierId);
  const navigate = useNavigate();
  const validId = Number.isInteger(supplierId) && supplierId > 0;
  const { data, isPending, error } = useVerificationDetail(supplierId);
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
      <Link to="/admin/supplier-verifications" className="text-[0.9375rem] text-status-info hover:underline">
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
        />
      )}
    </main>
  );
}
