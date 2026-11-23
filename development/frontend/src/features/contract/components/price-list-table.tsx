import { Link } from "react-router";
import { formatDate } from "@/lib/format";
import type { PriceListRow, Side } from "../api/price-lists";
import { versionLabel } from "../price-list-schema";
import { PriceListBadge } from "./status-badge";

/** Danh sách phiên bản bảng giá; showPartner thêm cột đối tác (trang chung mọi đối tác). Bấm dòng mở chi tiết. */
export function PriceListTable({ rows, side, showPartner }: { rows: PriceListRow[]; side: Side; showPartner?: boolean }) {
  const cols = showPartner ? "md:grid-cols-[1.5fr_8rem_9rem_9rem_11rem]" : "md:grid-cols-[8rem_9rem_9rem_11rem]";
  return (
    <ul className="divide-y rounded-2xl bg-card shadow-card">
      <li aria-hidden="true" className={`hidden gap-3 px-4 py-2 text-[0.8125rem] font-semibold text-muted-foreground md:grid ${cols}`}>
        {showPartner && <span>Đối tác</span>}<span>Phiên bản</span><span>Ngày áp dụng đề xuất</span><span>Ngày hiệu lực</span><span>Trạng thái</span>
      </li>
      {rows.map((r) => (
        <li key={r.id} className={`relative grid items-center gap-x-3 gap-y-1 px-4 py-3 text-[0.9375rem] hover:bg-muted md:gap-3 ${cols}`}>
          {showPartner && <span className="font-semibold">{r.partnerName}</span>}
          <Link to={`/${side}/price-lists/${r.id}`} className="font-semibold underline-offset-2 after:absolute after:inset-0 hover:underline">{versionLabel(r.versionNo)}</Link>
          <span><span className="text-muted-foreground md:hidden">Ngày áp dụng đề xuất: </span>{r.proposedEffectiveDate ? formatDate(r.proposedEffectiveDate) : "Chưa có"}</span>
          <span><span className="text-muted-foreground md:hidden">Ngày hiệu lực: </span>{r.effectiveDate ? formatDate(r.effectiveDate) : "Chưa có"}</span>
          <span><PriceListBadge status={r.status} /></span>
        </li>
      ))}
    </ul>
  );
}
