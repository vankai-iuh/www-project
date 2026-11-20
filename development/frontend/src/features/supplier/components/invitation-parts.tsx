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

/** Hàng liên kết đầu trang của Admin doanh nghiệp (cách làm của menu-links.tsx). */
export function SupplierLinks({ current }: { current: "search" | "invitations" }) {
  const cls = (on: boolean) => `rounded-full px-3 py-1.5 text-[0.9375rem] ${on ? "bg-foreground font-semibold text-background" : "bg-muted text-muted-foreground hover:text-foreground"}`;
  return (
    <nav aria-label="Nhà cung cấp" className="flex gap-2">
      <Link to="/company/suppliers" aria-current={current === "search" ? "page" : undefined} className={cls(current === "search")}>Tìm nhà cung cấp</Link>
      <Link to="/company/invitations" aria-current={current === "invitations" ? "page" : undefined} className={cls(current === "invitations")}>Lời mời đã gửi</Link>
    </nav>
  );
}
