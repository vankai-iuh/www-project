import { useInfiniteQuery, useQuery } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";
import type { Req } from "@/lib/api/required";
import { toSearchQuery, type SearchFilter } from "../search-format";

export type SupplierCard = Req<components["schemas"]["SupplierCard"]>;
export type PublicSupplier = Req<components["schemas"]["PublicSupplierProfile"]>;
export type SearchPage = Req<components["schemas"]["SupplierSearchResponse"]>;

/** UC-12 bước 1 đến 4: mỗi lần 20 thẻ, "Xem thêm" nạp trang kế (đề xuất 3). */
export function useSupplierSearch(filter: SearchFilter, sendWard: boolean) {
  return useInfiniteQuery({
    queryKey: ["supplier-search", filter, sendWard],
    initialPageParam: 0,
    queryFn: async ({ pageParam }) => {
      const { data, error } = await api.GET("/api/public/suppliers", { params: { query: toSearchQuery(filter, sendWard, pageParam) } });
      if (error) throw toError(error);
      return data as SearchPage;
    },
    getNextPageParam: (last) => (last.page + 1 < last.totalPages ? last.page + 1 : undefined),
  });
}

/** UC-12 bước 5, 6: 404 là nhà cung cấp không công khai (ngoại lệ 6.1). */
export function usePublicSupplier(id: number) {
  return useQuery({
    queryKey: ["public-supplier", id],
    retry: false,
    queryFn: async () => {
      const { data, error } = await api.GET("/api/public/suppliers/{id}", { params: { path: { id } } });
      if (error) throw toError(error);
      return data as PublicSupplier;
    },
  });
}
