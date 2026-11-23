import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";

type S = components["schemas"];
// Backend đánh dấu mọi trường là tùy chọn; response luôn có đủ nên dùng Required (như dishes.ts).
export type Status = "ACTIVE" | "INACTIVE";
export type GroupRole = "MAIN" | "SIDE";
export type PackageRequest = S["PackageRequest"] & {
  portions: { name: string; groups: { dishCategoryId: number; role: GroupRole; selectionQuantity: number; structureItemIds: number[] }[] }[];
};
type Group = Required<Omit<S["Group"], "items">>;
type Base = Required<Omit<S["PackageResponse"], "portions" | "samplePrice">> & { samplePrice: number | null };
export type PackageResponse = Base & {
  portions: { id: number; name: string; groups: (Group & { items: Required<S["Item"]>[] })[] }[];
};
export type PackageSummary = Base & { portions: { id: number; name: string; groups: Required<S["SummaryGroup"]>[] }[] };

async function unwrap<T>(p: Promise<{ data?: unknown; error?: unknown }>): Promise<T> {
  const { data, error } = await p;
  if (error) throw toError(error);
  return data as T;
}

const KEY = ["packages"];

export const usePackages = (status?: Status) =>
  useQuery({
    queryKey: [...KEY, "list", status],
    queryFn: () => unwrap<PackageSummary[]>(api.GET("/api/menu/packages", { params: { query: { status } } })),
  });
export const usePackage = (id: number) =>
  useQuery({
    queryKey: [...KEY, id],
    queryFn: () => unwrap<PackageResponse>(api.GET("/api/menu/packages/{id}", { params: { path: { id } } })),
  });

function useWrite<V, R>(fn: (v: V) => Promise<R>) {
  const queryClient = useQueryClient();
  return useMutation({ mutationFn: fn, onSuccess: () => queryClient.invalidateQueries({ queryKey: KEY }) });
}

export const useCreatePackage = () =>
  useWrite((body: PackageRequest) => unwrap<PackageResponse>(api.POST("/api/menu/packages", { body })));
export const useUpdatePackage = () =>
  useWrite((v: { id: number; body: PackageRequest }) =>
    unwrap<PackageResponse>(api.PUT("/api/menu/packages/{id}", { params: { path: { id: v.id } }, body: v.body })));
export const useSetPackageActive = () =>
  useWrite((v: { id: number; active: boolean }) => unwrap<PackageResponse>(
    v.active
      ? api.POST("/api/menu/packages/{id}/activate", { params: { path: { id: v.id } } })
      : api.POST("/api/menu/packages/{id}/deactivate", { params: { path: { id: v.id } } })));
export const useDeletePackage = () =>
  useWrite((id: number) => unwrap<void>(api.DELETE("/api/menu/packages/{id}", { params: { path: { id } } })));
