import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { Req } from "@/lib/api/required";
import type { components } from "@/lib/api/schema";

type S = components["schemas"];

// Kiểu sinh từ OpenAPI (design/ui/dot-8-bang-ke-thanh-toan.md mục 11.2 đến 11.4); trường có thể trống khai lại là null.
export type Side = "supplier" | "company";
export type StatementStatus = "DRAFT" | "UNPAID" | "PARTIALLY_PAID" | "PAID";
export type StatementRow = Omit<Req<S["StatementRow"]>, "status" | "statementNo"> & {
  status: StatementStatus; statementNo: string | null;
};
type Nullable = "createdByName" | "sentAt" | "sentByName" | "dueDateMin" | "dueDateMax";
export type StatementDetail = Omit<Req<S["StatementDetail"]>, Nullable | "summary"> & {
  [K in Nullable]: string | null } & { summary: StatementRow };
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
