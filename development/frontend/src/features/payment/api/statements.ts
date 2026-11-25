import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { Req } from "@/lib/api/required";
import type { components } from "@/lib/api/schema";
import type { PaymentMethod } from "./payment-methods";

type S = components["schemas"];

// Kiểu sinh từ OpenAPI (design/ui/dot-8-bang-ke-thanh-toan.md mục 11.2 đến 11.4); trường có thể trống khai lại là null.
export type Side = "supplier" | "company";
export type StatementStatus = "DRAFT" | "UNPAID" | "PARTIALLY_PAID" | "PAID";
export type StatementRow = Omit<Req<S["StatementRow"]>, "status" | "statementNo"> & {
  status: StatementStatus; statementNo: string | null;
};
type Nullable = "createdByName" | "sentAt" | "sentByName" | "dueDateMin" | "dueDateMax";
export type PaymentStatus = "PENDING" | "RECORDED" | "VOIDED";
export type PaymentView = Omit<Req<S["PaymentView"]>, "status" | "method" | "receivedMethod" | "amount" | "paidDate"
  | "transactionRef" | "voidReason" | "source" | "createdByName" | "recordedAt" | "recordedByName" | "voidedAt" | "voidedByName"> & {
  status: PaymentStatus; method: PaymentMethod; receivedMethod: PaymentMethod | null; amount: number | null; paidDate: string | null;
  transactionRef: string | null; voidReason: string | null; source: "MANUAL" | "SIMULATED" | null; createdByName: string | null;
  recordedAt: string | null; recordedByName: string | null; voidedAt: string | null; voidedByName: string | null;
};
export type StatementDetail = Omit<Req<S["StatementDetail"]>, Nullable | "summary" | "payments" | "activeMethods" | "pendingPaymentId"> & {
  [K in Nullable]: string | null } & {
  summary: StatementRow; payments: PaymentView[]; activeMethods: PaymentMethod[]; pendingPaymentId: number | null;
};
export type PaymentInstruction = Omit<Req<S["PaymentInstruction"]>, "methodType" | "bankShortName" | "bankBin" | "accountNo"
  | "accountHolder" | "transferContent" | "qrPayload"> & {
  methodType: "CASH" | "BANK_TRANSFER"; bankShortName: string | null; bankBin: string | null; accountNo: string | null;
  accountHolder: string | null; transferContent: string | null; qrPayload: string | null;
};
export type Ledger = Req<S["Ledger"]>;
export type BillablePeriod = Req<S["BillablePeriod"]>;
export type PendingStatements = { periods: Req<S["PendingPeriod"]>[]; drafts: StatementRow[] };
export type StatementResult = { statement: StatementDetail; message: string };

async function unwrap<T>(p: Promise<{ data?: unknown; error?: unknown }>): Promise<T> {
  const { data, error } = await p;
  if (error) throw toError(error);
  return data as T;
}

const KEY = ["statements"];

export const useStatements = (side: Side, status: string) =>
  useQuery({
    queryKey: [...KEY, side, "list", status],
    queryFn: () => unwrap<StatementRow[]>(side === "supplier"
      ? api.GET("/api/supplier/statements", { params: { query: { status: status || undefined } } })
      : api.GET("/api/company/statements", { params: { query: { status: status || undefined } } })),
  });

export const useStatement = (side: Side, id: number) =>
  useQuery({
    queryKey: [...KEY, side, "detail", id],
    queryFn: () => unwrap<StatementDetail>(side === "supplier"
      ? api.GET("/api/supplier/statements/{id}", { params: { path: { id } } })
      : api.GET("/api/company/statements/{id}", { params: { path: { id } } })),
  });

export const usePendingStatements = () =>
  useQuery({ queryKey: [...KEY, "pending"], queryFn: () => unwrap<PendingStatements>(api.GET("/api/supplier/statements/pending")) });

export const useBillablePeriods = (contractId: number) =>
  useQuery({
    queryKey: [...KEY, "billable", contractId],
    queryFn: () => unwrap<BillablePeriod[]>(api.GET("/api/supplier/contracts/{id}/billable-periods",
      { params: { path: { id: contractId } } })),
  });

function useWrite<V>(fn: (v: V) => Promise<StatementResult>) {
  const qc = useQueryClient();
  return useMutation({ mutationFn: fn, onSettled: () => qc.invalidateQueries({ queryKey: KEY }) });
}

export const useCreateStatement = () =>
  useWrite((v: { contractId: number; periodStart: string }) => unwrap<StatementResult>(
    api.POST("/api/supplier/contracts/{id}/statements", { params: { path: { id: v.contractId } }, body: { periodStart: v.periodStart } })));

export const useChangeDueDate = () =>
  useWrite((v: { id: number; dueDate: string }) => unwrap<StatementResult>(
    api.PUT("/api/supplier/statements/{id}/due-date", { params: { path: { id: v.id } }, body: { dueDate: v.dueDate } })));

export const useSendStatement = () =>
  useWrite((v: { id: number; dueDate: string }) => unwrap<StatementResult>(
    api.POST("/api/supplier/statements/{id}/send", { params: { path: { id: v.id } }, body: { dueDate: v.dueDate } })));

// ---- lượt 8b: phiếu thanh toán, sổ đối soát (thiết kế đợt 8 mục 5, 7) ----

export const useCreatePayment = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (v: { statementId: number; methodId: number }) => unwrap<{ payment: PaymentInstruction; message: string }>(
      api.POST("/api/company/statements/{id}/payments", { params: { path: { id: v.statementId } }, body: { methodId: v.methodId } })),
    onSettled: () => qc.invalidateQueries({ queryKey: KEY }),
  });
};

export const usePaymentInstruction = (id: number) =>
  useQuery({
    queryKey: [...KEY, "instruction", id],
    queryFn: () => unwrap<PaymentInstruction>(api.GET("/api/company/payments/{id}/instruction", { params: { path: { id } } })),
  });

export const useSimulatePayment = () =>
  useWrite((id: number) => unwrap<StatementResult>(api.POST("/api/company/payments/{id}/simulate", { params: { path: { id } } })));

export const useRecordPayment = () =>
  useWrite((v: { id: number; body: S["RecordRequest"] }) => unwrap<StatementResult>(
    api.POST("/api/supplier/payments/{id}/record", { params: { path: { id: v.id } }, body: v.body })));

export const useVoidPayment = () =>
  useWrite((v: { id: number; reason: string }) => unwrap<StatementResult>(
    api.POST("/api/supplier/payments/{id}/void", { params: { path: { id: v.id } }, body: { reason: v.reason } })));

export const useLedger = (side: Side, contractId: number | undefined, from: string, to: string) =>
  useQuery({
    queryKey: [...KEY, side, "ledger", contractId, from, to],
    enabled: contractId !== undefined,
    queryFn: () => {
      const query = { contractId: contractId!, from, to };
      return unwrap<Ledger>(side === "supplier"
        ? api.GET("/api/supplier/ledger", { params: { query } })
        : api.GET("/api/company/ledger", { params: { query } }));
    },
  });
