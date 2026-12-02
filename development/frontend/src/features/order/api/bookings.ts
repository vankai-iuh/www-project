import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { Req } from "@/lib/api/required";
import type { components } from "@/lib/api/schema";

type S = components["schemas"];

// Kiểu sinh từ OpenAPI (design/ui/dot-7-dat-mon-giao-nhan.md mục 10.2); không có trường giá (BR-32.2).
export type ShiftState = "NOT_OPEN" | "OPEN" | "CLOSED";
export type DishRef = Req<S["DishRef"]>;
export type MenuGroup = Req<S["MenuGroup"]>;
export type MenuPortion = Req<S["MenuPortion"]>;
export type MenuPackage = Req<S["MenuPackage"]>;
export type BookingView = Req<S["BookingView"]>;
export type MenuShift = Omit<Req<S["MenuShift"]>, "booking" | "state" | "deliveryAddress"> & {
  booking: BookingView | null; state: ShiftState; deliveryAddress: string | null;
};
export type MenuDay = Omit<Req<S["MenuDay"]>, "shifts"> & { shifts: MenuShift[] };
export type EmployeeMenu = Omit<Req<S["EmployeeMenu"]>, "days"> & { days: MenuDay[] };
export type BookingRequest = Req<S["BookingRequest"]>;

async function unwrap<T>(p: Promise<{ data?: unknown; error?: unknown }>): Promise<T> {
  const { data, error } = await p;
  if (error) throw toError(error);
  return data as T;
}

const KEY = ["employee-menu"];

export const useEmployeeMenu = (from: string | undefined) =>
  useQuery({
    queryKey: [...KEY, from],
    queryFn: () => unwrap<EmployeeMenu>(api.GET("/api/employee/menu", { params: { query: { from } } })),
  });

/** BR-32.14: "Suất đã đặt" của chính nhân viên; from, to trống thì backend lấy mặc định. */
export type MyBooking = Req<S["MyBooking"]>;
export const useMyBookings = (from: string, to: string) =>
  useQuery({
    queryKey: [...KEY, "mine", from, to],
    queryFn: () => unwrap<MyBooking[]>(api.GET("/api/employee/bookings", { params: { query: { from, to } } })),
  });

function useWrite<V, R>(fn: (v: V) => Promise<R>) {
  const qc = useQueryClient();
  return useMutation({ mutationFn: fn, onSettled: () => qc.invalidateQueries({ queryKey: KEY }) });
}

type BookingResult = { booking: BookingView; message: string };

export const usePlaceBooking = () =>
  useWrite((body: BookingRequest) => unwrap<BookingResult>(api.POST("/api/employee/bookings", { body })));
export const useChangeBooking = () =>
  useWrite((v: { id: number; body: BookingRequest }) =>
    unwrap<BookingResult>(api.PUT("/api/employee/bookings/{id}", { params: { path: { id: v.id } }, body: v.body })));
export const useCancelBooking = () =>
  useWrite((id: number) => unwrap<{ message: string }>(api.DELETE("/api/employee/bookings/{id}", { params: { path: { id } } })));
