import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";

type S = components["schemas"];
// Backend đánh dấu mọi trường là tùy chọn; response luôn có đủ nên dùng Required để component không phải kiểm từng trường.
export type DishCategory = Required<S["DishCategoryResponse"]>;
export type Dish = Required<Omit<S["DishResponse"], "categories">> & { categories: DishCategory[] };
export type DishRequest = S["DishRequest"] & { categoryIds: number[] };
export type DishUsage = { cells: Required<S["Cell"]>[]; defaults: Required<S["DefaultDish"]>[] };
export type DishFilter = { categoryId?: number; status?: "ACTIVE" | "INACTIVE" };

export const hasUsage = (u?: DishUsage) => !!u && u.cells.length + u.defaults.length > 0;

/** Bỏ `error` của openapi-fetch thành ApiError; response đã kiểm nên ép kiểu về dạng Required. */
async function unwrap<T>(p: Promise<{ data?: unknown; error?: unknown }>): Promise<T> {
  const { data, error } = await p;
  if (error) throw toError(error);
  return data as T;
}

const CATEGORIES = ["dish-categories"];
const DISHES = ["dishes"];

export const useDishCategories = () =>
  useQuery({ queryKey: CATEGORIES, queryFn: () => unwrap<DishCategory[]>(api.GET("/api/menu/dish-categories")) });

export function useDishes(filter: DishFilter) {
  return useQuery({
    queryKey: [...DISHES, filter],
    queryFn: () => unwrap<Dish[]>(api.GET("/api/menu/dishes", { params: { query: filter } })),
  });
}

/** Mọi thao tác ghi làm mới cả nhóm món lẫn món (món chứa tên nhóm, nhóm ngừng dùng ảnh hưởng ô chọn). */
function useWrite<V, R>(fn: (v: V) => Promise<R>) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: fn,
    onSuccess: () => Promise.all([queryClient.invalidateQueries({ queryKey: CATEGORIES }), queryClient.invalidateQueries({ queryKey: DISHES })]),
  });
}

export const useCreateCategory = () =>
  useWrite((body: { code: string; name: string }) => unwrap<DishCategory>(api.POST("/api/menu/dish-categories", { body })));
export const useRenameCategory = () =>
  useWrite((v: { id: number; name: string }) =>
    unwrap<DishCategory>(api.PUT("/api/menu/dish-categories/{id}", { params: { path: { id: v.id } }, body: { name: v.name } })));
export const useSetCategoryActive = () =>
  useWrite((v: { id: number; active: boolean }) => unwrap<DishCategory>(
    v.active
      ? api.POST("/api/menu/dish-categories/{id}/activate", { params: { path: { id: v.id } } })
      : api.POST("/api/menu/dish-categories/{id}/deactivate", { params: { path: { id: v.id } } })));

export const useCreateDish = () => useWrite((body: DishRequest) => unwrap<Dish>(api.POST("/api/menu/dishes", { body })));
export const useUpdateDish = () =>
  useWrite((v: { id: number; body: DishRequest }) =>
    unwrap<Dish>(api.PUT("/api/menu/dishes/{id}", { params: { path: { id: v.id } }, body: v.body })));
export const useDeactivateDish = () =>
  useWrite((id: number) => unwrap<{ dish: Dish; usage: DishUsage }>(api.POST("/api/menu/dishes/{id}/deactivate", { params: { path: { id } } })));
export const useActivateDish = () =>
  useWrite((id: number) => unwrap<Dish>(api.POST("/api/menu/dishes/{id}/activate", { params: { path: { id } } })));
export const useDeleteDish = () =>
  useWrite((id: number) => unwrap<void>(api.DELETE("/api/menu/dishes/{id}", { params: { path: { id } } })));
/** Multipart: kiểu sinh ra coi file là string nên cast (như useUploadAvatar). */
export const useUploadDishImage = () =>
  useWrite((v: { id: number; file: File }) => {
    const fd = new FormData();
    fd.append("file", v.file);
    return unwrap<Dish>(api.POST("/api/menu/dishes/{id}/image", {
      params: { path: { id: v.id } }, body: { file: v.file } as unknown as { file: string }, bodySerializer: () => fd,
    }));
  });

/** Ảnh cần token nên tải bằng client có token rồi tạo object URL (như useAuthImage của UC-11); chỉ tải khi hasImage. */
export function useDishImage(id: number, enabled: boolean, version: unknown) {
  const [url, setUrl] = useState<string>();
  useEffect(() => {
    if (!enabled) return;
    let created: string | undefined;
    let cancelled = false;
    api.GET("/api/menu/dishes/{id}/image", { params: { path: { id } }, parseAs: "blob" }).then(({ data: blob }) => {
      if (cancelled || !(blob instanceof Blob)) return;
      created = URL.createObjectURL(blob);
      setUrl(created);
    });
    return () => {
      cancelled = true;
      if (created) URL.revokeObjectURL(created);
    };
  }, [id, enabled, version]);
  return enabled ? url : undefined;
}
