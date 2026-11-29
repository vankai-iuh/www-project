import { useState } from "react";
import { ReasonDialog } from "@/components/reason-dialog";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { formatDate, formatDateTime } from "@/lib/format";
import type { AdminCompanyDetail } from "../api/admin-companies";
import { STATUS_LABEL } from "../employee-schema";
import { CompanyStatusBadge } from "./company-list";

const ACCOUNT_VARIANT = { PENDING_ACTIVATION: "pending", ACTIVE: "success", DISABLED: "danger" } as const;
const SECTION = "space-y-3 rounded-2xl bg-card p-4 shadow-card md:p-6";
const H2 = "text-[1.25rem] leading-[1.625rem] font-bold";

/**
 * Chi tiết doanh nghiệp của quản trị nền tảng (UC-42 bước 4): thông tin, Admin, hợp đồng chưa kết thúc, lịch sử khóa.
 * Nút Khóa hoặc Mở khóa theo trạng thái; onSubmit ném lỗi thì hộp thoại giữ mở và hiện câu lỗi (6.2, 3a.2.2).
 */
export function CompanyDetailView({ detail, onSubmit, contractBadge }: {
  detail: AdminCompanyDetail; onSubmit: (action: "lock" | "unlock", reason: string) => Promise<unknown>;
  /** Nhãn trạng thái hợp đồng thuộc feature contract, trang truyền vào (feature không import lẫn nhau). */
  contractBadge: (status: string) => React.ReactNode;
}) {
  const [open, setOpen] = useState(false);
  const c = detail.company;
  const locking = c.status === "ACTIVE";
  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex min-w-0 flex-wrap items-center gap-3">
          <h1 className="text-[1.75rem] leading-[2.125rem] font-bold break-words md:text-[2.125rem] md:leading-[2.5625rem]">{c.legalName}</h1>
          <CompanyStatusBadge status={c.status} />
        </div>
        <Button type="button" variant={locking ? "destructive" : "default"} onClick={() => setOpen(true)}>
          {locking ? "Khóa doanh nghiệp" : "Mở khóa"}
        </Button>
      </div>

      <section className={SECTION} aria-labelledby="company-info">
        <h2 id="company-info" className={H2}>Thông tin doanh nghiệp</h2>
        <dl className="grid grid-cols-1 gap-x-6 gap-y-2 text-[0.9375rem] sm:grid-cols-[10rem_1fr]">
          <dt className="text-muted-foreground">Mã số thuế</dt><dd>{c.taxCode}</dd>
          <dt className="text-muted-foreground">Địa chỉ</dt><dd className="break-words">{detail.address}</dd>
          <dt className="text-muted-foreground">Quy mô nhân sự</dt><dd>{detail.workforceSize ?? "Chưa khai"}</dd>
          <dt className="text-muted-foreground">Ngày kích hoạt</dt><dd>{c.activatedAt ? formatDate(c.activatedAt) : "Chưa có"}</dd>
        </dl>
      </section>

      <section className={SECTION} aria-labelledby="company-admins">
        <h2 id="company-admins" className={H2}>Admin doanh nghiệp</h2>
        <ul className="divide-y">
          {detail.admins.map((a) => (
            <li key={a.id} className="flex flex-wrap items-center justify-between gap-2 py-2.5">
              <div className="min-w-0">
                <p className="font-semibold">{a.fullName}</p>
                <p className="text-[0.8125rem] break-all text-muted-foreground">{a.email}</p>
              </div>
              <Badge variant={ACCOUNT_VARIANT[a.status]}>{STATUS_LABEL[a.status]}</Badge>
            </li>
          ))}
        </ul>
      </section>

      <section className={SECTION} aria-labelledby="company-contracts">
        <h2 id="company-contracts" className={H2}>Hợp đồng chưa kết thúc</h2>
        {detail.openContracts.length === 0 ? (
          <p className="text-[0.9375rem] text-muted-foreground">Không có hợp đồng chưa kết thúc.</p>
        ) : (
          <ul className="divide-y">
            {detail.openContracts.map((k) => (
              <li key={k.id} className="flex flex-wrap items-center justify-between gap-2 py-2.5 text-[0.9375rem]">
                <span><span className="font-semibold">{k.contractNo}</span> · {k.supplierName}</span>
                {contractBadge(k.status)}
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className={SECTION} aria-labelledby="company-lock-log">
        <h2 id="company-lock-log" className={H2}>Lịch sử khóa và mở khóa</h2>
        {detail.lockLog.length === 0 ? (
          <p className="text-[0.9375rem] text-muted-foreground">Doanh nghiệp chưa bị khóa lần nào.</p>
        ) : (
          <ul className="divide-y">
            {detail.lockLog.map((l) => (
              <li key={l.id} className="space-y-1 py-2.5 text-[0.9375rem]">
                <div className="flex flex-wrap items-center gap-2">
                  <Badge variant={l.newStatus === "DISABLED" ? "danger" : "success"}>{l.newStatus === "DISABLED" ? "Khóa" : "Mở khóa"}</Badge>
                  <span className="text-[0.8125rem] text-muted-foreground">{formatDateTime(l.occurredAt)} · {l.performedBy}</span>
                </div>
                <p className="break-words">Lý do: {l.reason}</p>
              </li>
            ))}
          </ul>
        )}
      </section>

      {open && (
        <ReasonDialog
          title={locking ? `Khóa doanh nghiệp ${c.legalName}` : `Mở khóa doanh nghiệp ${c.legalName}`}
          label="Lý do"
          requiredMessage={locking ? "Vui lòng nhập lý do khóa." : "Vui lòng nhập lý do mở khóa."}
          submitLabel={locking ? "Khóa doanh nghiệp" : "Mở khóa"}
          onSubmit={(reason) => onSubmit(locking ? "lock" : "unlock", reason)}
          onClose={() => setOpen(false)}
        />
      )}
    </div>
  );
}
