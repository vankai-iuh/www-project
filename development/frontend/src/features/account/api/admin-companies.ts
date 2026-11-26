import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";

// springdoc không đánh dấu trường bắt buộc nên mọi trường sinh ra đều optional; backend luôn trả đủ (activatedAt có thể null
// với dữ liệu cũ chưa ghi được thời điểm kích hoạt).
export type AdminCompanyRow = Required<components["schemas"]["AdminCompanyRow"]>;
export type CompanyStatus = AdminCompanyRow["status"];
export type CompanyAdminRow = Required<components["schemas"]["CompanyAdminRow"]>;
export type OpenContractRow = Required<components["schemas"]["OpenContractRow"]>;
export type LockLogRow = Required<components["schemas"]["LockLogRow"]>;
export type AdminCompanyDetail = {
  company: AdminCompanyRow; address: string; workforceSize?: number;
  admins: CompanyAdminRow[]; openContracts: OpenContractRow[]; lockLog: LockLogRow[];
};

export const COMPANY_STATUS = {
  ACTIVE: { label: "Đang hoạt động", variant: "success" },
  DISABLED: { label: "Đã khóa", variant: "danger" },
} as const;

/** UC-42 bước 2: tìm theo tên hoặc mã số thuế, lọc trạng thái. */
export function useAdminCompanies(q: string, status?: CompanyStatus) {
  return useQuery({
    queryKey: ["admin-companies", q, status ?? null],
    queryFn: async () => {
      const { data, error } = await api.GET("/api/admin/companies", { params: { query: { q: q || undefined, status } } });
      if (error) throw toError(error);
      return data as AdminCompanyRow[];
    },
  });
}

/** UC-42 bước 4. */
export function useAdminCompany(id: number) {
  return useQuery({
    queryKey: ["admin-company", id],
    enabled: Number.isInteger(id) && id > 0, // id sai thì không gọi API (trang hiện "Không tìm thấy")
    queryFn: async () => {
      const { data, error } = await api.GET("/api/admin/companies/{id}", { params: { path: { id } } });
      if (error) throw toError(error);
      return data as AdminCompanyDetail;
    },
  });
}

/** UC-42 bước 6, 7 và luồng 3a. Xong hoặc lỗi (409 câu 6.2, 3a.2.2, NFR-14) đều làm mới chi tiết, danh sách, tổng quan. */
export function useCompanyLock(id: number) {
  const queryClient = useQueryClient();
  const refresh = () =>
    Promise.all([["admin-company", id], ["admin-companies"], ["admin-dashboard"]].map((queryKey) => queryClient.invalidateQueries({ queryKey })));
  return useMutation({
    mutationFn: async (v: { action: "lock" | "unlock"; reason: string }) => {
      const options = { params: { path: { id } }, body: { reason: v.reason } };
      const { data, error } = v.action === "lock"
        ? await api.POST("/api/admin/companies/{id}/lock", options)
        : await api.POST("/api/admin/companies/{id}/unlock", options);
      if (error) throw toError(error);
      return data?.message;
    },
    onSuccess: refresh,
    onError: refresh,
  });
}
