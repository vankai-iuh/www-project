import { Badge } from "@/components/ui/badge";
import { CONTRACT_STATUS, PRICE_LIST_STATUS, type PriceListStatus } from "../price-list-schema";

export const PriceListBadge = ({ status }: { status: PriceListStatus }) =>
  <Badge variant={PRICE_LIST_STATUS[status].variant}>{PRICE_LIST_STATUS[status].label}</Badge>;

export function ContractBadge({ status }: { status: string }) {
  const s = CONTRACT_STATUS[status] ?? { label: status, variant: "pending" as const };
  return <Badge variant={s.variant}>{s.label}</Badge>;
}
