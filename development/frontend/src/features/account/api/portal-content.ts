import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";

// Trang giới thiệu cho khách (design/ui/cong-thong-tin-khach.md mục 10): khách đọc công khai, quản trị nền tảng sửa.
type S = components["schemas"];
export type PortalTexts = S["PortalTexts"];
export type PortalContentView = { content: PortalTexts; version: number; updatedAt: string; updatedByName?: string | null };

/** Nội dung ít đổi nên giữ 5 phút; quản trị lưu thì làm mới ngay. */
export function usePortalContent() {
  return useQuery({
    queryKey: ["portal-content"],
    staleTime: 5 * 60_000,
    queryFn: async () => {
      const { data, error } = await api.GET("/api/public/portal-content");
      if (error) throw toError(error);
      return data as PortalTexts;
    },
  });
}

export function useAdminPortalContent() {
  return useQuery({
    queryKey: ["admin-portal-content"],
    queryFn: async () => {
      const { data, error } = await api.GET("/api/admin/portal-content");
      if (error) throw toError(error);
      return data as PortalContentView;
    },
  });
}

export function useSavePortalContent() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (body: { content: PortalTexts; version: number }) => {
      const { data, error } = await api.PUT("/api/admin/portal-content", { body });
      if (error) throw toError(error);
      return data as { portal: PortalContentView; message: string };
    },
    onSuccess: (r) => {
      queryClient.setQueryData(["admin-portal-content"], r.portal);
      queryClient.setQueryData(["portal-content"], r.portal.content);
    },
  });
}
