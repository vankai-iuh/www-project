import { Link } from "react-router";
import { formatDate } from "@/lib/format";
import type { ContractRow, Side } from "../api/price-lists";
import { ContractBadge } from "./status-badge";

/** Danh sách hợp đồng; showPartner thêm cột đối tác (trang chung mọi đối tác). Bấm dòng mở chi tiết. */
export function ContractTable({ rows, side, showPartner }: { rows: ContractRow[]; side: Side; showPartner?: boolean }) {
  const cols = showPartner ? "md:grid-cols-[1.5fr_10rem_8rem_8rem_12rem]" : "md:grid-cols-[10rem_8rem_8rem_12rem]";
  return (
    <ul className="divide-y rounded-2xl bg-card shadow-card">
      <li aria-hidden="true" className={`hidden gap-3 px-4 py-2 text-[0.8125rem] font-semibold text-muted-foreground md:grid ${cols}`}>
        {showPartner && <span>Đối tác</span>}<span>Số hợp đồng</span><span>Từ ngày</span><span>Đến ngày</span><span>Trạng thái</span>
      </li>
      {rows.map((r) => (
        <li key={r.id} className={`relative grid items-center gap-x-3 gap-y-1 px-4 py-3 text-[0.9375rem] hover:bg-muted md:gap-3 ${cols}`}>
          {showPartner && <span className="font-semibold">{r.partnerName}</span>}
          <Link to={`/${side}/contracts/${r.id}`} className="font-semibold underline-offset-2 after:absolute after:inset-0 hover:underline">{r.contractNo}</Link>
          <span><span className="text-muted-foreground md:hidden">Từ ngày: </span>{r.startDate ? formatDate(r.startDate) : "Chưa có"}</span>
          <span><span className="text-muted-foreground md:hidden">Đến ngày: </span>{r.endDate ? formatDate(r.endDate) : "Chưa có"}</span>
          <span><ContractBadge status={r.status} editing={side === "company"} /></span>
        </li>
      ))}
    </ul>
  );
}
