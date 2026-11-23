import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Link, useNavigate, useParams } from "react-router";
import { toast } from "sonner";
import { ErrorBox } from "@/components/error-box";
import { Skeleton } from "@/components/ui/skeleton";
import { usePriceList } from "@/features/contract/api/price-lists";
import type { PackageRequest, PackageResponse } from "@/features/menu/api/packages";
import { PackageEditor } from "@/features/menu/components/package-editor";
import { toFormValues } from "@/features/menu/package-schema";
import { request } from "@/lib/api/request";
import { H1 } from "./profile-page";

/** Sửa cơ cấu một gói trong phiên bản nháp; dùng lại trình soạn của UC-28, khóa mã gói (BR-16.8). Mục 4.3. */
export default function PriceListPackagePage() {
  const params = useParams();
  const id = Number(params.id);
  const itemId = Number(params.itemId);
  const url = `/api/supplier/price-lists/${id}/packages/${itemId}`;
  const back = `/supplier/price-lists/${id}`;
  const navigate = useNavigate();
  const qc = useQueryClient();
  const list = usePriceList("supplier", id);
  const pkg = useQuery({ queryKey: ["price-list-package", id, itemId], queryFn: () => request<PackageResponse>("GET", url) });
  const update = useMutation({ mutationFn: (body: PackageRequest) => request<PackageResponse>("PUT", url, body) });

  const error = list.error ?? pkg.error;
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <h1 className={H1}>{pkg.data && list.data ? `Gói ${pkg.data.code} trong bảng giá cho ${list.data.partnerName}` : "Sửa cơ cấu gói"}</h1>
      {(list.isPending || pkg.isPending) && !error && <Skeleton className="h-64 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} />}
      {list.data && list.data.status !== "DRAFT" && (
        <p role="status" className="text-[0.9375rem]">Phiên bản không còn là nháp nên chỉ xem được. <Link to={back} className="text-status-info underline-offset-4 hover:underline">Quay về phiên bản</Link></p>
      )}
      {pkg.data && list.data?.status === "DRAFT" && (
        <PackageEditor
          key={pkg.data.id} defaultValues={toFormValues(pkg.data)} codeLocked cancelTo={back}
          onSubmit={async (body) => {
            const saved = await update.mutateAsync(body);
            await Promise.all([qc.invalidateQueries({ queryKey: ["price-list", "supplier", id] }), qc.invalidateQueries({ queryKey: ["price-list-package", id, itemId] })]);
            toast.success(`Đã lưu cơ cấu gói ${saved.code}.`);
            void navigate(back);
          }}
        />
      )}
    </main>
  );
}
