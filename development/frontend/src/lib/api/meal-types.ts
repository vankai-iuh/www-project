import { useQuery } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";

/** Danh mục loại bữa (ca phục vụ) công khai; dùng ở UC-08 và hồ sơ nhà cung cấp UC-11. */
export function useMealTypes() {
  return useQuery({
    queryKey: ["meal-types"],
    queryFn: async () => {
      const { data, error } = await api.GET("/api/public/meal-types");
      if (error) throw toError(error);
      return data;
    },
  });
}
