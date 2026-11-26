import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { Req } from "@/lib/api/required";
import type { components } from "@/lib/api/schema";

type S = components["schemas"];

// Kiểu sinh từ OpenAPI (design/ui/dot-8-bang-ke-thanh-toan.md mục 11.2, 11.4).
export type Bank = Req<S["BankView"]>;
export type MethodType = "CASH" | "BANK_TRANSFER";
export type PaymentMethod = Omit<Req<S["PaymentMethodView"]>, "type" | "status" | "bank" | "accountNo" | "accountHolder"> & {
  type: MethodType; status: "ACTIVE" | "INACTIVE"; bank: Bank | null; accountNo: string | null; accountHolder: string | null;
};
export type MethodRequest = S["PaymentMethodRequest"];
type Result = { method: PaymentMethod; message: string };

async function unwrap<T>(p: Promise<{ data?: unknown; error?: unknown }>): Promise<T> {
  const { data, error } = await p;
  if (error) throw toError(error);
  return data as T;
}

const KEY = ["payment-methods"];

export const useBanks = () =>
  useQuery({ queryKey: ["banks"], staleTime: Infinity, queryFn: () => unwrap<Bank[]>(api.GET("/api/supplier/banks")) });

export const usePaymentMethods = () =>
  useQuery({ queryKey: KEY, queryFn: () => unwrap<PaymentMethod[]>(api.GET("/api/supplier/payment-methods")) });

function useWrite<V, R>(fn: (v: V) => Promise<R>) {
  const qc = useQueryClient();
  return useMutation({ mutationFn: fn, onSettled: () => qc.invalidateQueries({ queryKey: KEY }) });
}

const path = (id: number) => ({ params: { path: { id } } });

export const useSaveMethod = () =>
  useWrite((v: { id?: number; body: MethodRequest }) => unwrap<Result>(v.id
    ? api.PUT("/api/supplier/payment-methods/{id}", { ...path(v.id), body: v.body })
    : api.POST("/api/supplier/payment-methods", { body: v.body })));

export const useSetMethodActive = () =>
  useWrite((v: { id: number; active: boolean }) => unwrap<Result>(v.active
    ? api.POST("/api/supplier/payment-methods/{id}/activate", path(v.id))
    : api.POST("/api/supplier/payment-methods/{id}/deactivate", path(v.id))));

export const useDeleteMethod = () =>
  useWrite((id: number) => unwrap<void>(api.DELETE("/api/supplier/payment-methods/{id}", path(id))));
