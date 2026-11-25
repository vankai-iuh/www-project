import { Badge } from "@/components/ui/badge";
import { CONTRACT_STATUS, PRICE_LIST_STATUS, type PriceListStatus } from "../price-list-schema";

export const PriceListBadge = ({ status }: { status: PriceListStatus }) =>
  <Badge variant={PRICE_LIST_STATUS[status].variant}>{PRICE_LIST_STATUS[status].label}</Badge>;

/** editing: phía doanh nghiệp thấy hợp đồng đã thu hồi về nháp là "Nhà cung cấp đang sửa" (mục 8, đề xuất 8). */
export function ContractBadge({ status, editing }: { status: string; editing?: boolean }) {
  if (editing && status === "DRAFT") return <Badge variant="pending">Nhà cung cấp đang sửa</Badge>;
  const s = CONTRACT_STATUS[status] ?? { label: status, variant: "pending" as const };
  return <Badge variant={s.variant}>{s.label}</Badge>;
}
