import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { Req } from "@/lib/api/required";
import type { components } from "@/lib/api/schema";

type S = components["schemas"];

// Kiểu sinh từ OpenAPI (design/ui/dot-7-dat-mon-giao-nhan.md mục 10.3, 10.4); trường có thể trống khai lại là null.
export type OrderStatus = "CLOSED" | "DELIVERING" | "DELIVERED" | "COMPLETED";
export type Side = "supplier" | "company";
export type OrderRow = Omit<Req<S["OrderRow"]>, "status" | "deliveryAddress" | "expectedDeliveryAt"> & {
  status: OrderStatus; deliveryAddress: string | null; expectedDeliveryAt: string | null;
};
export type PortionLine = Omit<Req<S["PortionLine"]>, "deliveredQty" | "acceptedQty"> & {
  deliveredQty: number | null; acceptedQty: number | null;
};
type Nullable = "deliveryAddress" | "expectedDeliveryAt" | "receiverName" | "receiverPhone" | "deliveryInstruction"
  | "dispatchedAt" | "deliveredAt" | "completedAt" | "completedBy" | "confirmedByName" | "deliveryNote" | "receiptNote"
  | "billingCycle" | "totalAmount" | "completeAfter" | "statementId";
export type OrderDetail = Omit<Req<S["OrderDetail"]>, Nullable | "status" | "portions"> & {
  [K in Nullable]: Req<S["OrderDetail"]>[K] | null } & { status: OrderStatus; portions: PortionLine[] };
type Result = { order: OrderDetail; message: string };

async function unwrap<T>(p: Promise<{ data?: unknown; error?: unknown }>): Promise<T> {
  const { data, error } = await p;
  if (error) throw toError(error);
  return data as T;
}

const KEY = ["orders"];

export const useSupplierOrders = (date: string) =>
  useQuery({
    queryKey: [...KEY, "supplier", date],
    queryFn: () => unwrap<{ orders: OrderRow[]; overdue: OrderRow[] }>(api.GET("/api/supplier/orders", { params: { query: { date } } })),
  });

export const useCompanyOrders = (date: string) =>
  useQuery({
    queryKey: [...KEY, "company", date],
    queryFn: () => unwrap<OrderRow[]>(api.GET("/api/company/orders", { params: { query: { date } } })),
  });

export const useOrder = (side: Side, id: number) =>
  useQuery({
    queryKey: [...KEY, side, "detail", id],
    queryFn: () => unwrap<OrderDetail>(side === "supplier"
      ? api.GET("/api/supplier/orders/{id}", { params: { path: { id } } })
      : api.GET("/api/company/orders/{id}", { params: { path: { id } } })),
  });

/** BR-38.7: nhân viên đã đặt trong đơn, chỉ Admin doanh nghiệp; enabled false thì chưa tải. */
export type OrderRegistration = Req<S["OrderRegistration"]>;
export const useOrderRegistrations = (id: number, enabled: boolean) =>
  useQuery({
    queryKey: [...KEY, "company", "registrations", id],
    queryFn: () => unwrap<OrderRegistration[]>(api.GET("/api/company/orders/{id}/registrations", { params: { path: { id } } })),
    enabled,
  });

function useWrite<V>(fn: (v: V) => Promise<Result>) {
  const qc = useQueryClient();
  return useMutation({ mutationFn: fn, onSettled: () => qc.invalidateQueries({ queryKey: KEY }) });
}

const path = (id: number) => ({ params: { path: { id } } });
export const useDispatch = () => useWrite((id: number) => unwrap<Result>(api.POST("/api/supplier/orders/{id}/dispatch", path(id))));
export const useComplete = () => useWrite((id: number) => unwrap<Result>(api.POST("/api/supplier/orders/{id}/complete", path(id))));
export const useDeliver = () =>
  useWrite((v: { id: number; body: S["DeliverRequest"] }) =>
    unwrap<Result>(api.POST("/api/supplier/orders/{id}/deliver", { ...path(v.id), body: v.body })));
export const useReceive = () =>
  useWrite((v: { id: number; body: S["ReceiveRequest"] }) =>
    unwrap<Result>(api.POST("/api/company/orders/{id}/receive", { ...path(v.id), body: v.body })));
