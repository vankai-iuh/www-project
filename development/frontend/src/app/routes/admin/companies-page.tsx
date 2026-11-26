import { Link, useParams, useSearchParams } from "react-router";
import { toast } from "sonner";
import { ErrorBox } from "@/components/error-box";
import { useAdminCompanies, useAdminCompany, useCompanyLock, type CompanyStatus } from "@/features/account/api/admin-companies";
import { CompanyDetailView } from "@/features/account/components/company-detail-view";
import { CompanyFilters, CompanyList } from "@/features/account/components/company-list";
import { ContractBadge } from "@/features/contract/components/status-badge";

const MAIN = "mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8";
const STATUSES: CompanyStatus[] = ["ACTIVE", "DISABLED"];

/** Danh sách doanh nghiệp (UC-42 bước 1, 2); từ khóa và trạng thái giữ trên địa chỉ (?q=, ?status=). */
export function CompaniesPage() {
  const [params, setParams] = useSearchParams();
  const q = params.get("q") ?? "";
  const status = STATUSES.find((s) => s === params.get("status"));
  const { data, isPending, error } = useAdminCompanies(q, status);
  return (
    <main className={MAIN}>
      <h1 className="text-[1.75rem] leading-[2.125rem] font-bold md:text-[2.125rem] md:leading-[2.5625rem]">Doanh nghiệp</h1>
      <CompanyFilters key={q} q={q} status={status} onChange={(nq, ns) => setParams({ ...(nq && { q: nq }), ...(ns && { status: ns }) })} />
      {error && <ErrorBox message={error.message} />}
      {isPending ? <p>Đang tải…</p> : data && <CompanyList rows={data} />}
    </main>
  );
}

/** Chi tiết, khóa và mở khóa doanh nghiệp (UC-42 bước 3 đến 7, luồng 3a). */
export function CompanyDetailPage() {
  const id = Number(useParams().id);
  const validId = Number.isInteger(id) && id > 0;
  const { data, isPending, error } = useAdminCompany(id);
  const lock = useCompanyLock(id);
  return (
    <main className={MAIN}>
      <Link to="/admin/companies" className="text-[0.9375rem] text-status-info hover:underline">Danh sách</Link>
      {!validId && <ErrorBox message="Không tìm thấy doanh nghiệp." />}
      {validId && error && <ErrorBox message={error.message} />}
      {validId && isPending && <p>Đang tải…</p>}
      {validId && data && (
        <CompanyDetailView
          detail={data}
          contractBadge={(status) => <ContractBadge status={status} />}
          onSubmit={async (action, reason) => toast.success(await lock.mutateAsync({ action, reason }))}
        />
      )}
    </main>
  );
}
