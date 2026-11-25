import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { Req } from "@/lib/api/required";
import type { components } from "@/lib/api/schema";

type S = components["schemas"];
type Nullable<T, K extends keyof T> = Omit<T, K> & { [P in K]: T[P] | null };

// Kiểu sinh từ OpenAPI (design/ui/dot-6-ca-an-thuc-don.md mục 10.2, 10.3); trường có thể rỗng khai lại là "| null".
export type StructureLine = Nullable<Req<S["StructureLine"]>, "defaultDishId">;
export type StructureGroup = Omit<Req<S["StructureGroup"]>, "items"> & { items: StructureLine[] };
export type StructurePortion = { name: string; groups: StructureGroup[] };
export type ServingMenuRow = Nullable<Req<S["ServingMenuRow"]>, "packageName" | "currentPrice" | "effectiveFrom">;
export type ShiftView = Omit<Req<S["ShiftView"]>, "servingMenus"> & { servingMenus: ServingMenuRow[] };
export type MenuSetup = Omit<Req<S["MenuSetup"]>, "shifts" | "mealTypeOptions"> & {
  shifts: ShiftView[];
  mealTypeOptions: Nullable<Req<S["SetupMealType"]>, "defaultOpenTime" | "defaultCloseTime" | "defaultDeliveryTime">[];
};
export type ShiftRequest = S["ShiftRequest"];
export type PackageOption = Omit<Nullable<Req<S["PackageOption"]>, "effectiveFrom">, "portions"> & { portions: StructurePortion[] };
export type PackageOptions = { shift: Req<S["OptionShift"]>; packages: PackageOption[] };
export type ServingMenuDetail = Omit<Nullable<Req<S["ServingMenuDetail"]>, "packageName" | "currentPrice" | "effectiveFrom">, "portions"> & {
  portions: StructurePortion[];
};
export type ServingMenuRequest = Req<S["ServingMenuRequest"]>;

async function unwrap<T>(p: Promise<{ data?: unknown; error?: unknown }>): Promise<T> {
  const { data, error } = await p;
  if (error) throw toError(error);
  return data as T;
}

const SETUP = ["menu-setup"];
const MENU = ["serving-menu"];

export const useMenuSetup = (contractId: number) =>
  useQuery({
    queryKey: [...SETUP, contractId],
    queryFn: () => unwrap<MenuSetup>(api.GET("/api/supplier/contracts/{contractId}/setup", { params: { path: { contractId } } })),
  });

export const usePackageOptions = (shiftId: number) =>
  useQuery({
    queryKey: ["package-options", shiftId],
    queryFn: () => unwrap<PackageOptions>(api.GET("/api/supplier/shifts/{shiftId}/package-options", { params: { path: { shiftId } } })),
  });

export const useServingMenu = (id: number) =>
  useQuery({
    queryKey: [...MENU, id],
    queryFn: () => unwrap<ServingMenuDetail>(api.GET("/api/supplier/serving-menus/{id}", { params: { path: { id } } })),
  });

function useWrite<V, R>(fn: (v: V) => Promise<R>) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: fn,
    onSettled: () => Promise.all([SETUP, MENU, ["package-options"]].map((queryKey) => qc.invalidateQueries({ queryKey }))),
  });
}

export const useSaveShift = (contractId: number) =>
  useWrite((v: { id?: number; body: ShiftRequest }) => unwrap<{ shift: ShiftView; message: string }>(v.id
    ? api.PUT("/api/supplier/shifts/{id}", { params: { path: { id: v.id } }, body: v.body })
    : api.POST("/api/supplier/contracts/{contractId}/shifts", { params: { path: { contractId } }, body: v.body })));
export const useDeleteShift = () =>
  useWrite((id: number) => unwrap<void>(api.DELETE("/api/supplier/shifts/{id}", { params: { path: { id } } })));
export const useSaveServingMenu = () =>
  useWrite((v: { shiftId?: number; id?: number; body: ServingMenuRequest }) => unwrap<{ servingMenu: ServingMenuDetail; message: string }>(v.id
    ? api.PUT("/api/supplier/serving-menus/{id}", { params: { path: { id: v.id } }, body: v.body })
    : api.POST("/api/supplier/shifts/{shiftId}/serving-menus", { params: { path: { shiftId: v.shiftId! } }, body: v.body })));
export const useDeleteServingMenu = () =>
  useWrite((id: number) => unwrap<void>(api.DELETE("/api/supplier/serving-menus/{id}", { params: { path: { id } } })));
