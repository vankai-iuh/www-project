import { useQuery } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";

/** Danh mục Tỉnh/Thành phố, Phường/Xã (BR-01.2); ít đổi nên giữ lâu trong cache. */
export function useProvinces() {
  return useQuery({
    queryKey: ["provinces"],
    staleTime: Infinity,
    queryFn: async () => {
      const { data, error } = await api.GET("/api/public/provinces");
      if (error) throw toError(error);
      return data;
    },
  });
}

export function useWards(province: string | undefined) {
  return useQuery({
    queryKey: ["wards", province],
    enabled: !!province,
    staleTime: Infinity,
    queryFn: async () => {
      const { data, error } = await api.GET("/api/public/wards", { params: { query: { province: province! } } });
      if (error) throw toError(error);
      return data;
    },
  });
}
