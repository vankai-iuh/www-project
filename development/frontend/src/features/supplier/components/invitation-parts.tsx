import { Link } from "react-router";
import { Badge } from "@/components/ui/badge";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import type { InvitationStatus, StatusFilter } from "../api/invitations";
import { STATUS_LABEL } from "../invitation-schema";

const VARIANT = { SENT: "info", VIEWED: "warning", ACCEPTED: "success", DECLINED: "danger", CANCELLED: "pending" } as const;

/** Nhãn trạng thái lời mời; phía nhà cung cấp lời mời chưa mở ghi "Mới". */
export function InvitationBadge({ status, supplierSide = false }: { status: InvitationStatus; supplierSide?: boolean }) {
  return <Badge variant={VARIANT[status]}>{supplierSide && status === "SENT" ? "Mới" : STATUS_LABEL[status]}</Badge>;
}

const FILTERS: [StatusFilter, string][] = [
  ["ALL", "Tất cả"], ["PENDING", "Đang chờ"], ["ACCEPTED", "Đã chấp nhận"], ["DECLINED", "Đã từ chối"], ["CANCELLED", "Đã hủy"],
];

export function StatusFilterSelect({ value, onChange }: { value: StatusFilter; onChange: (v: StatusFilter) => void }) {
  return (
    <div className="flex items-center gap-2">
      <label htmlFor="status-filter" className="text-[0.9375rem]">Trạng thái</label>
      <Select value={value} onValueChange={(v) => onChange(v as StatusFilter)}>
        <SelectTrigger id="status-filter" className="w-44"><SelectValue /></SelectTrigger>
        <SelectContent>{FILTERS.map(([v, label]) => <SelectItem key={v} value={v}>{label}</SelectItem>)}</SelectContent>
      </Select>
    </div>
  );
}

const pill = (on: boolean) => `rounded-full px-3 py-1.5 text-[0.9375rem] ${on ? "bg-foreground font-semibold text-background" : "bg-muted text-muted-foreground hover:text-foreground"}`;

/** Hàng liên kết đầu trang của Admin doanh nghiệp (cách làm của menu-links.tsx). */
export function SupplierLinks({ current }: { current: "search" | "invitations" | "partners" }) {
  const link = (to: string, key: typeof current, label: string) =>
    <Link to={to} aria-current={current === key ? "page" : undefined} className={pill(current === key)}>{label}</Link>;
  return (
    <nav aria-label="Nhà cung cấp" className="flex flex-wrap gap-2">
      {link("/company/suppliers", "search", "Tìm nhà cung cấp")}
      {link("/company/invitations", "invitations", "Lời mời đã gửi")}
      {link("/company/partners", "partners", "Đối tác")}
    </nav>
  );
}

/** Hàng liên kết đầu trang "Khách hàng" của nhà cung cấp: Đối tác và Lời mời hợp tác. */
export function CustomerLinks({ current }: { current: "partners" | "invitations" }) {
  return (
    <nav aria-label="Khách hàng" className="flex flex-wrap gap-2">
      <Link to="/supplier/customers" aria-current={current === "partners" ? "page" : undefined} className={pill(current === "partners")}>Đối tác</Link>
      <Link to="/supplier/invitations" aria-current={current === "invitations" ? "page" : undefined} className={pill(current === "invitations")}>Lời mời hợp tác</Link>
    </nav>
  );
}
