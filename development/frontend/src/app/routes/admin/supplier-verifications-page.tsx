import { VerificationQueue } from "@/features/account/components/verification-queue";
import { useVerificationList } from "@/features/account/api/supplier-verification";

/** Danh sách nhà cung cấp chờ xác minh (UC-06 bước 1, 2; ngoại lệ 2.1). */
export default function SupplierVerificationsPage() {
  const { data, isPending, error } = useVerificationList();
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <h1 className="text-[1.75rem] leading-[2.125rem] font-bold md:text-[2.125rem] md:leading-[2.5625rem]">Xác minh nhà cung cấp</h1>
      {error && (
        <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">
          {error.message}
        </p>
      )}
      <section className="overflow-hidden rounded-2xl bg-card shadow-card">
        {isPending ? (
          <p className="px-4 py-5">Đang tải…</p>
        ) : (
          data && <VerificationQueue items={data} emptyText="Không có nhà cung cấp nào đang chờ xác minh." />
        )}
      </section>
    </main>
  );
}
