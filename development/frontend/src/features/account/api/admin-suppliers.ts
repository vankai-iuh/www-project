import { useQuery } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";

// verifiedAt null khi nhà cung cấp chưa được xác minh; các trường khác backend luôn trả đủ.
export type AdminSupplierRow = Required<components["schemas"]["AdminSupplierRow"]>;
export type SupplierStatus = AdminSupplierRow["status"];

export const SUPPLIER_STATUS = {
  PENDING_VERIFICATION: { label: "Chờ xác minh", variant: "pending" },
  VERIFIED: { label: "Đã xác minh", variant: "success" },
} as const;

/** Trang Nhà cung cấp của quản trị nền tảng: tìm theo tên hoặc mã số thuế, lọc trạng thái. */
export function useAdminSuppliers(q: string, status?: SupplierStatus) {
  return useQuery({
    queryKey: ["admin-suppliers", q, status ?? null],
    queryFn: async () => {
      const { data, error } = await api.GET("/api/admin/suppliers", { params: { query: { q: q || undefined, status } } });
      if (error) throw toError(error);
      return data as AdminSupplierRow[];
    },
  });
}
