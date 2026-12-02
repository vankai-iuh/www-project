import { useMutation, useQuery, useQueryClient, type QueryClient } from "@tanstack/react-query";
import { request } from "@/lib/api/request";
import type { PriceListDiff, PriceListStatus, SummaryPortion } from "../price-list-schema";

// TODO gen:api: kiểu khai tay theo design/ui/dot-5-bang-gia-hop-dong.md mục 9.2 đến 9.5, 9.8; thay bằng kiểu sinh sau `npm run gen:api`.
export type Side = "supplier" | "company";
const base = (side: Side) => `/api/${side}`;

export type TemplatePriceRow = { packageId: number; code: string; name: string; status: "ACTIVE" | "INACTIVE"; portions: SummaryPortion[]; samplePrice: number | null; included: boolean };
export type PriceListRow = {
  id: number; versionNo: number | null; status: PriceListStatus; proposedEffectiveDate: string | null; effectiveDate: string | null;
  partnershipId: number; partnerName: string;
};
export type ContractRow = { id: number; contractNo: string; status: string; startDate: string | null; endDate: string | null; partnershipId: number; partnerName: string; sentEver: boolean };
export type PartnerRow = {
  partnershipId: number; partnerId: number; partnerName: string; startedAt: string;
  latestPriceList: { id: number; versionNo: number | null; status: PriceListStatus } | null;
  latestContract: { id: number; contractNo: string; status: string } | null;
};
export type PartnerDetail = {
  partnershipId: number; status: string; startedAt: string;
  partner: { id: number; name: string; taxCode: string; address: string };
  priceLists: PriceListRow[]; contracts: ContractRow[];
};
export type PriceListPackage = { itemId: number; packageId: number; code: string; name: string; unitPrice: number | null; portions: SummaryPortion[] };
export type PriceListDetail = {
  id: number; partnershipId: number; partnerName: string; versionNo: number | null; status: PriceListStatus;
  proposedEffectiveDate: string | null; effectiveDate: string | null; note: string | null; adjustmentReason: string | null;
  rejectReason: string | null; previousRejectReason: string | null; requiresReason: boolean;
  sentAt: string | null; respondedAt: string | null; confirmedByName: string | null;
  packages: PriceListPackage[]; diff: PriceListDiff | null;
};
export type PriceListUpdate = { proposedEffectiveDate: string | null; note: string; adjustmentReason: string; prices: { itemId: number; unitPrice: number | null }[] };
export type ActionResult = { priceList: PriceListDetail; message: string };

// "price-list" (chi tiết) phải có: queryKey so theo tiền tố nên "price-lists" không khớp ["price-list", side, id].
const KEYS = ["template-prices", "partners", "partner", "price-lists", "price-list", "supplier-dashboard", "company-dashboard"];
const invalidateAll = (qc: QueryClient) => Promise.all(KEYS.map((k) => qc.invalidateQueries({ queryKey: [k] })));

export const useTemplatePrices = () =>
  useQuery({ queryKey: ["template-prices"], queryFn: () => request<TemplatePriceRow[]>("GET", "/api/supplier/template-prices") });

export function useSaveTemplatePrices() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (items: { packageId: number; samplePrice: number }[]) =>
      request<{ rows: TemplatePriceRow[]; message: string }>("PUT", "/api/supplier/template-prices", { items }),
    onSuccess: (r) => { qc.setQueryData(["template-prices"], r.rows); return invalidateAll(qc); },
  });
}

export const usePartners = (side: Side) =>
  useQuery({ queryKey: ["partners", side], queryFn: () => request<PartnerRow[]>("GET", `${base(side)}/partners`) });
export const usePartnerDetail = (side: Side, id: number) =>
  useQuery({ queryKey: ["partner", side, id], queryFn: () => request<PartnerDetail>("GET", `${base(side)}/partners/${id}`) });
export const usePriceLists = (side: Side, status?: string) =>
  useQuery({
    queryKey: ["price-lists", side, status],
    queryFn: () => request<PriceListRow[]>("GET", `${base(side)}/price-lists${status ? `?status=${status}` : ""}`),
  });
export const usePriceList = (side: Side, id: number) =>
  useQuery({ queryKey: ["price-list", side, id], queryFn: () => request<PriceListDetail>("GET", `${base(side)}/price-lists/${id}`) });

/** Mọi thao tác ghi trả bảng giá mới: đặt vào cache chi tiết rồi làm mới danh sách và ô tổng quan. Lỗi 409 cũng tải lại để thấy trạng thái thật. */
function useWrite<V, R extends PriceListDetail | ActionResult>(side: Side, id: number, fn: (v: V) => Promise<R>) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: fn,
    onSuccess: (r) => qc.setQueryData(["price-list", side, id], "priceList" in r ? r.priceList : r),
    onSettled: () => invalidateAll(qc),
  });
}
const SUP = "/api/supplier/price-lists";

export function useCreatePriceList(partnershipId: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: () => request<PriceListDetail>("POST", `/api/supplier/partners/${partnershipId}/price-lists`),
    onSuccess: () => invalidateAll(qc),
  });
}
export const useSavePriceList = (id: number) =>
  useWrite("supplier", id, (body: PriceListUpdate) => request<PriceListDetail>("PUT", `${SUP}/${id}`, body));
export const useAddPackage = (id: number) =>
  useWrite("supplier", id, (templatePackageId: number) => request<PriceListDetail>("POST", `${SUP}/${id}/packages`, { templatePackageId }));
export const useRemovePackage = (id: number) =>
  useWrite("supplier", id, (itemId: number) => request<PriceListDetail>("DELETE", `${SUP}/${id}/packages/${itemId}`));
export const useSendPriceList = (id: number) =>
  useWrite("supplier", id, (confirmDroppedPackages: boolean) => request<ActionResult>("POST", `${SUP}/${id}/send`, { confirmDroppedPackages }));
export const useWithdrawPriceList = (id: number) =>
  useWrite("supplier", id, () => request<ActionResult>("POST", `${SUP}/${id}/withdraw`));

const COM = "/api/company/price-lists";
export const useConfirmPriceList = (id: number) => useWrite("company", id, () => request<ActionResult>("POST", `${COM}/${id}/confirm`));
export const useRejectPriceList = (id: number) =>
  useWrite("company", id, (reason: string) => request<ActionResult>("POST", `${COM}/${id}/reject`, { reason }));
export const useActivatePriceList = (id: number) => useWrite("company", id, () => request<ActionResult>("POST", `${COM}/${id}/activate`));

export type SupplierDashboard = { rejectedPriceLists: number; sentContracts?: number };
export const useSupplierDashboard = () =>
  useQuery({ queryKey: ["supplier-dashboard"], queryFn: () => request<SupplierDashboard>("GET", "/api/supplier/dashboard") });
