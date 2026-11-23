import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";

// Backend đánh dấu mọi trường là tùy chọn; response luôn có đủ nên dùng Required (như dishes.ts).
export type StructureItem = Required<components["schemas"]["StructureItemResponse"]>;
export type StructureItemFilter = { categoryId?: number; status?: StructureItem["status"] };

async function unwrap<T>(p: Promise<{ data?: unknown; error?: unknown }>): Promise<T> {
  const { data, error } = await p;
  if (error) throw toError(error);
  return data as T;
}

const KEY = ["structure-items"];

export const useStructureItems = (filter: StructureItemFilter = {}) =>
  useQuery({
    queryKey: [...KEY, filter],
    queryFn: () => unwrap<StructureItem[]>(api.GET("/api/menu/structure-items", { params: { query: filter } })),
  });

/** Cơ cấu món hiện trong cây của gói, nên ghi xong làm mới cả danh sách gói. */
function useWrite<V, R>(fn: (v: V) => Promise<R>) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: fn,
    onSuccess: () => Promise.all([queryClient.invalidateQueries({ queryKey: KEY }), queryClient.invalidateQueries({ queryKey: ["packages"] })]),
  });
}

export const useCreateStructureItem = () =>
  useWrite((body: { dishCategoryId: number; displayName: string }) => unwrap<StructureItem>(api.POST("/api/menu/structure-items", { body })));
export const useRenameStructureItem = () =>
  useWrite((v: { id: number; displayName: string }) =>
    unwrap<StructureItem>(api.PUT("/api/menu/structure-items/{id}", { params: { path: { id: v.id } }, body: { displayName: v.displayName } })));
export const useSetStructureItemActive = () =>
  useWrite((v: { id: number; active: boolean }) => unwrap<StructureItem>(
    v.active
      ? api.POST("/api/menu/structure-items/{id}/activate", { params: { path: { id: v.id } } })
      : api.POST("/api/menu/structure-items/{id}/deactivate", { params: { path: { id: v.id } } })));
export const useDeleteStructureItem = () =>
  useWrite((id: number) => unwrap<void>(api.DELETE("/api/menu/structure-items/{id}", { params: { path: { id } } })));
