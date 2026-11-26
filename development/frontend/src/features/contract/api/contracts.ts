import { useMutation, useQuery, useQueryClient, type QueryClient } from "@tanstack/react-query";
import { authFetch, toError } from "@/lib/api/client";
import { request } from "@/lib/api/request";
import type { ContractRow, Side } from "./price-lists";
import type { BillingCycle, Weekday } from "../contract-schema";

// TODO gen:api: kiểu khai tay theo design/ui/dot-5-bang-gia-hop-dong.md mục 9.6 đến 9.8; thay bằng kiểu sinh sau `npm run gen:api`.
export type ContractStatus = "DRAFT" | "SENT" | "REJECTED" | "CONFIRMED" | "ACTIVE" | "TERMINATING" | "EXPIRED" | "TERMINATED" | "CANCELLED";
export type TerminationKind = "AGREEMENT" | "UNILATERAL" | "CANCEL";
export type PartySide = "COMPANY" | "SUPPLIER";
/** UC-21: yêu cầu chấm dứt hoặc hủy, side là bên gửi (design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md mục 8). */
export type Termination = {
  id: number; kind: TerminationKind; side: PartySide; reason: string; terminationDate: string | null;
  status: "OPEN" | "ACCEPTED" | "REJECTED" | "WITHDRAWN"; responseReason: string | null; createdAt: string; respondedAt: string | null;
};
export type Party = { legalName: string; taxCode: string; address: string; representative: string | null; representativeTitle: string | null };
export type ContractDetail = {
  id: number; contractNo: string; status: ContractStatus; partnershipId: number; templateName: string;
  partyA: Party; partyB: Party & { kitchen: { code: string; name: string; address: string } };
  servingTarget: string | null;
  scopes: { mealTypeId: number; mealTypeName: string; weekdays: Weekday[]; expectedMin: number; expectedMax: number }[];
  delivery: {
    pointName: string | null; street: string | null; wardId: number | null; wardName: string | null; provinceId: number | null; provinceName: string | null;
    receiverName: string | null; receiverPhone: string | null; note: string | null;
  };
  startDate: string | null; endDate: string | null; billingCycle: BillingCycle | null; paymentDueDays: number | null; noticeDays: number | null;
  priceClause: string; partBText: string; sentAt: string | null; hasSentPdf: boolean;
  confirmedAt: string | null; confirmedByName: string | null; hasScan: boolean; scanFileName: string | null;
  rejectReason: string | null; cancelReason: string | null; supplierMealTypes: { id: number; name: string }[];
  terminationDate: string | null; lastServiceDate: string | null; earliestUnilateralDate: string | null; terminationRequests: Termination[];
};
export type ContractRequest = {
  representativeA: string; representativeATitle: string; representativeB: string; representativeBTitle: string; servingTarget: string;
  scopes: { mealTypeId: number; weekdays: Weekday[]; expectedMin: number; expectedMax: number }[];
  delivery: { pointName: string; street: string; wardId: number; receiverName: string; receiverPhone: string; note: string };
  startDate: string; endDate: string; billingCycle: BillingCycle; paymentDueDays: number | null; noticeDays: number; partBText: string;
};
export type ContractResult = { contract: ContractDetail; message: string; warnings?: string[] };

const KEYS = ["contracts", "partners", "partner", "supplier-dashboard", "company-dashboard"];
const invalidateAll = (qc: QueryClient) => Promise.all(KEYS.map((k) => qc.invalidateQueries({ queryKey: [k] })));
const SUP = "/api/supplier/contracts";
const COM = "/api/company/contracts";

export const useContracts = (side: Side, status?: string) =>
  useQuery({
    queryKey: ["contracts", side, status],
    queryFn: () => request<ContractRow[]>("GET", `/api/${side}/contracts${status ? `?status=${status}` : ""}`),
  });
export const useContract = (side: Side, id: number) =>
  useQuery({ queryKey: ["contract", side, id], queryFn: () => request<ContractDetail>("GET", `/api/${side}/contracts/${id}`) });

/** Điều kiện tạo hợp đồng (UC-18 bước 2): thành công trả danh sách mẫu; 409 mang câu 2.1 hoặc 2.2 (kèm contractId). */
export const checkEligibility = (partnershipId: number) =>
  request<{ templates: { id: number; name: string }[] }>("GET", `/api/supplier/partners/${partnershipId}/contract-eligibility`);

export function useCreateContract(partnershipId: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (templateId: number) => request<ContractResult>("POST", `/api/supplier/partners/${partnershipId}/contracts`, { templateId }),
    onSuccess: () => invalidateAll(qc),
  });
}

/** Mọi thao tác ghi trả hợp đồng mới: đặt vào cache chi tiết rồi làm mới danh sách và ô tổng quan; lỗi 409 cũng tải lại. */
function useWrite<V>(side: Side, id: number, fn: (v: V) => Promise<ContractResult>) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: fn,
    onSuccess: (r) => qc.setQueryData(["contract", side, id], r.contract),
    onSettled: () => Promise.all([qc.invalidateQueries({ queryKey: ["contract", side, id] }), invalidateAll(qc)]),
  });
}
export const useSaveContract = (id: number) => useWrite("supplier", id, (body: ContractRequest) => request<ContractResult>("PUT", `${SUP}/${id}`, body));
export const useSendContract = (id: number) => useWrite("supplier", id, () => request<ContractResult>("POST", `${SUP}/${id}/send`));
export const useWithdrawContract = (id: number) => useWrite("supplier", id, () => request<ContractResult>("POST", `${SUP}/${id}/withdraw`));
export const useCancelContract = (id: number) => useWrite("supplier", id, (reason: string) => request<ContractResult>("POST", `${SUP}/${id}/cancel`, { reason }));

export const useRejectContract = (id: number) => useWrite("company", id, (reason: string) => request<ContractResult>("POST", `${COM}/${id}/reject`, { reason }));
export const useActivateContract = (id: number) => useWrite("company", id, () => request<ContractResult>("POST", `${COM}/${id}/activate`));
/** multipart/form-data, phần `scan` tùy chọn; không đặt Content-Type để trình duyệt tự thêm boundary. */
export const useConfirmContract = (id: number) =>
  useWrite("company", id, async (scan: File | null) => {
    const form = new FormData();
    if (scan) form.append("scan", scan);
    const res = await authFetch(new Request(new URL(`${COM}/${id}/confirm`, globalThis.location.origin), { method: "POST", body: form }));
    if (!res.ok) throw toError(await res.json().catch(() => ({ status: res.status })));
    return (await res.json()) as ContractResult;
  });

/** UC-21: gửi thông báo đơn phương, đề xuất chấm dứt hoặc đề xuất hủy; xác nhận, từ chối, rút yêu cầu. */
export type TerminationBody = { kind: TerminationKind; reason: string; terminationDate?: string };
export const useRequestTermination = (side: Side, id: number) =>
  useWrite(side, id, (body: TerminationBody) => request<ContractResult>("POST", `/api/${side}/contracts/${id}/termination-requests`, body));
export const useTerminationAction = (side: Side, id: number) =>
  useWrite(side, id, ({ requestId, action, reason }: { requestId: number; action: "accept" | "reject" | "withdraw"; reason?: string }) =>
    request<ContractResult>("POST", `/api/${side}/contracts/${id}/termination-requests/${requestId}/${action}`, reason === undefined ? undefined : { reason }));

/** UC-21 luồng 1d: kết thúc quan hệ hợp tác. */
export function useEndPartnership(side: Side, partnershipId: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: () => request<{ message: string }>("POST", `/api/${side}/partners/${partnershipId}/end`),
    onSettled: () => invalidateAll(qc),
  });
}

/** Tải file hợp đồng bằng client có token, đưa vào openFile. */
export type ContractFile = "pdf" | "sent-pdf" | "scan";
export const contractFile = (side: Side, id: number, kind: ContractFile) => async (): Promise<{ data?: Blob; error?: unknown }> => {
  const res = await authFetch(new Request(new URL(`/api/${side}/contracts/${id}/${kind}`, globalThis.location.origin)));
  return res.ok ? { data: await res.blob() } : { error: await res.json().catch(() => ({ status: res.status })) };
};
