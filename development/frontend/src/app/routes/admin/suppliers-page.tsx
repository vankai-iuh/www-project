import { useNavigate, useSearchParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { useAdminSuppliers, type SupplierStatus } from "@/features/account/api/admin-suppliers";
import { useVerificationList } from "@/features/account/api/supplier-verification";
import { SupplierFilters, SupplierList } from "@/features/account/components/supplier-list";
import { VerificationQueue } from "@/features/account/components/verification-queue";

const STATUSES: SupplierStatus[] = ["PENDING_VERIFICATION", "VERIFIED"];
type Tab = "list" | "verification";

/**
 * Trang Nhà cung cấp của quản trị nền tảng. Tab theo đường dẫn: /admin/suppliers là danh sách (từ khóa, trạng thái
 * giữ trên địa chỉ ?q=, ?status=), /admin/supplier-verifications là hàng chờ xác minh (UC-06 bước 1, 2; ngoại lệ 2.1).
 */
export default function AdminSuppliersPage({ tab }: { tab: Tab }) {
  const navigate = useNavigate();
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <h1 className="text-[1.75rem] leading-[2.125rem] font-bold md:text-[2.125rem] md:leading-[2.5625rem]">Nhà cung cấp</h1>
      <Tabs value={tab} onValueChange={(v) => navigate(v === "verification" ? "/admin/supplier-verifications" : "/admin/suppliers")}>
        <TabsList>
          <TabsTrigger value="list">Danh sách</TabsTrigger>
          <TabsTrigger value="verification">Xác minh nhà cung cấp</TabsTrigger>
        </TabsList>
        <TabsContent value="list" className="space-y-6 pt-4">{tab === "list" && <SupplierListTab />}</TabsContent>
        <TabsContent value="verification" className="pt-4">{tab === "verification" && <VerificationTab />}</TabsContent>
      </Tabs>
    </main>
  );
}

function SupplierListTab() {
  const [params, setParams] = useSearchParams();
  const q = params.get("q") ?? "";
  const status = STATUSES.find((s) => s === params.get("status"));
  const { data, isPending, error } = useAdminSuppliers(q, status);
  return (
    <>
      <SupplierFilters key={q} q={q} status={status} onChange={(nq, ns) => setParams({ ...(nq && { q: nq }), ...(ns && { status: ns }) })} />
      {error && <ErrorBox message={error.message} />}
      {isPending ? <p>Đang tải…</p> : data && <SupplierList rows={data} />}
    </>
  );
}

function VerificationTab() {
  const { data, isPending, error } = useVerificationList();
  return (
    <>
      {error && <ErrorBox message={error.message} />}
      <section className="overflow-hidden rounded-2xl bg-card shadow-card">
        {isPending ? (
          <p className="px-4 py-5">Đang tải…</p>
        ) : (
          data && <VerificationQueue items={data} emptyText="Không có nhà cung cấp nào đang chờ xác minh." />
        )}
      </section>
    </>
  );
}
