import { useState } from "react";
import { Link } from "react-router";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { formatDate } from "@/lib/format";
import { SUPPLIER_STATUS, type AdminSupplierRow, type SupplierStatus } from "../api/admin-suppliers";

const ALL = "all";
const COLS = "md:grid-cols-[1.6fr_9rem_9rem_10rem]";

/** Như CompanyFilters: tìm khi bấm Tìm hoặc Enter; đổi trạng thái thì lọc ngay. */
export function SupplierFilters({ q, status, onChange }: {
  q: string; status?: SupplierStatus; onChange: (q: string, status?: SupplierStatus) => void;
}) {
  const [text, setText] = useState(q);
  return (
    <form role="search" className="flex flex-wrap items-end gap-3" onSubmit={(e) => { e.preventDefault(); onChange(text.trim(), status); }}>
      <div className="min-w-0 flex-1 basis-60 space-y-1.5">
        <label htmlFor="supplier-search" className="text-[0.9375rem]">Tên hoặc mã số thuế</label>
        <Input id="supplier-search" type="search" value={text} onChange={(e) => setText(e.target.value)} />
      </div>
      <div className="space-y-1.5">
        <label htmlFor="supplier-status" className="block text-[0.9375rem]">Trạng thái</label>
        <Select value={status ?? ALL} onValueChange={(v) => onChange(text.trim(), v === ALL ? undefined : (v as SupplierStatus))}>
          <SelectTrigger id="supplier-status" className="w-44"><SelectValue /></SelectTrigger>
          <SelectContent>
            <SelectItem value={ALL}>Tất cả</SelectItem>
            <SelectItem value="PENDING_VERIFICATION">{SUPPLIER_STATUS.PENDING_VERIFICATION.label}</SelectItem>
            <SelectItem value="VERIFIED">{SUPPLIER_STATUS.VERIFIED.label}</SelectItem>
          </SelectContent>
        </Select>
      </div>
      <Button type="submit">Tìm</Button>
    </form>
  );
}

/** Bảng ở máy tính, thẻ ở điện thoại. Bấm dòng mở hồ sơ và lịch sử xác minh (UC-06 bước 4). */
export function SupplierList({ rows }: { rows: AdminSupplierRow[] }) {
  if (rows.length === 0) {
    return <p className="rounded-2xl bg-card px-4 py-5 text-[0.9375rem] text-muted-foreground shadow-card">Không tìm thấy nhà cung cấp phù hợp.</p>;
  }
  return (
    <ul className="divide-y rounded-2xl bg-card shadow-card">
      <li aria-hidden="true" className={`hidden gap-3 px-4 py-2 text-[0.8125rem] font-semibold text-muted-foreground md:grid ${COLS}`}>
        <span>Tên pháp lý</span><span>Mã số thuế</span><span>Ngày xác minh</span><span>Trạng thái</span>
      </li>
      {rows.map((r) => (
        <li key={r.id} className={`relative grid items-center gap-x-3 gap-y-1 px-4 py-3 text-[0.9375rem] hover:bg-muted md:gap-3 ${COLS}`}>
          <Link to={`/admin/supplier-verifications/${r.id}`} className="font-semibold break-words underline-offset-2 after:absolute after:inset-0 hover:underline">{r.legalName}</Link>
          <span><span className="text-muted-foreground md:hidden">Mã số thuế: </span>{r.taxCode}</span>
          <span><span className="text-muted-foreground md:hidden">Ngày xác minh: </span>{r.verifiedAt ? formatDate(r.verifiedAt) : "Chưa có"}</span>
          <span><Badge variant={SUPPLIER_STATUS[r.status].variant}>{SUPPLIER_STATUS[r.status].label}</Badge></span>
        </li>
      ))}
    </ul>
  );
}
