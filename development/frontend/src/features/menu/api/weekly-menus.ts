import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { Req } from "@/lib/api/required";
import type { components } from "@/lib/api/schema";

type S = components["schemas"];

// Kiểu sinh từ OpenAPI (design/ui/dot-6-ca-an-thuc-don.md mục 10.4); trường có thể rỗng khai lại là "| null".
export type CellView = Omit<Req<S["CellView"]>, "dishId" | "dishName"> & { dishId: number | null; dishName: string | null };
export type DayGroup = Omit<Req<S["DayGroup"]>, "cells"> & { cells: CellView[] };
export type DayMenu = Omit<Req<S["DayMenu"]>, "portions"> & { portions: { name: string; groups: DayGroup[] }[] };
export type DayShift = Omit<Req<S["DayShift"]>, "menus"> & { menus: DayMenu[] };
export type WeekDay = Omit<Req<S["WeekDay"]>, "shifts"> & { shifts: DayShift[] };
export type DishOption = Req<S["DishOption"]>;
export type WeeklyMenuDetail = Omit<Req<S["WeeklyMenuDetail"]>, "days" | "publishedAt" | "dishOptions"> & {
  days: WeekDay[]; publishedAt: string | null; dishOptions: Record<string, DishOption[]>;
};
export type WeeklyMenuRow = Req<S["WeeklyMenuRow"]>;
export type WeeklyContract = Req<S["WeeklyContract"]>;
export type SkippedMenu = Req<S["SkippedMenu"]>;
export type SyncPreview = Req<S["SyncPreview"]>;
export type MissingCell = { cellId: number; date: string; mealTypeName: string; servingMenuName: string; displayName: string };

async function unwrap<T>(p: Promise<{ data?: unknown; error?: unknown }>): Promise<T> {
  const { data, error } = await p;
  if (error) throw toError(error);
  return data as T;
}

const KEY = ["weekly-menu"];

export const useWeeklyContracts = () =>
  useQuery({ queryKey: [...KEY, "contracts"], queryFn: () => unwrap<WeeklyContract[]>(api.GET("/api/supplier/weekly-menus/contracts")) });

export const useWeeklyMenus = (contractId: number | undefined) =>
  useQuery({
    queryKey: [...KEY, "list", contractId],
    enabled: !!contractId,
    queryFn: () => unwrap<WeeklyMenuRow[]>(api.GET("/api/supplier/contracts/{contractId}/weekly-menus", { params: { path: { contractId: contractId! } } })),
  });

export const useWeeklyMenu = (id: number) =>
  useQuery({ queryKey: [...KEY, id], queryFn: () => unwrap<WeeklyMenuDetail>(api.GET("/api/supplier/weekly-menus/{id}", { params: { path: { id } } })) });

export const useSyncPreview = (id: number, enabled: boolean) =>
  useQuery({
    queryKey: [...KEY, id, "sync-preview"], enabled, gcTime: 0,
    queryFn: () => unwrap<SyncPreview>(api.GET("/api/supplier/weekly-menus/{id}/sync-preview", { params: { path: { id } } })),
  });

function useWrite<V, R>(fn: (v: V) => Promise<R>) {
  const qc = useQueryClient();
  return useMutation({ mutationFn: fn, onSettled: () => qc.invalidateQueries({ queryKey: KEY }) });
}

export const useCreateWeeklyMenu = (contractId: number) =>
  useWrite((weekStart: string) => unwrap<{ weeklyMenu: WeeklyMenuDetail; skipped: SkippedMenu[]; message: string }>(
    api.POST("/api/supplier/contracts/{contractId}/weekly-menus", { params: { path: { contractId } }, body: { weekStart } })));
export const useUpdateCell = (id: number) =>
  useWrite((v: { cellId: number; dishId: number | null }) => unwrap<{ cell: CellView; emptyCount: number; warning: string | null }>(
    api.PUT("/api/supplier/weekly-menus/{id}/cells/{cellId}", { params: { path: { id, cellId: v.cellId } }, body: { dishId: v.dishId ?? undefined } })));
export const usePublishWeeklyMenu = (id: number) =>
  useWrite(() => unwrap<{ weeklyMenu: WeeklyMenuDetail; message: string }>(api.POST("/api/supplier/weekly-menus/{id}/publish", { params: { path: { id } } })));
export const useSyncWeeklyMenu = (id: number) =>
  useWrite(() => unwrap<{ weeklyMenu: WeeklyMenuDetail; message: string }>(api.POST("/api/supplier/weekly-menus/{id}/sync", { params: { path: { id } } })));
