import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";
import { openFile } from "@/lib/open-file";
import type { PendingVerification } from "./admin-dashboard";

export type VerificationDetail = components["schemas"]["SupplierVerificationDetailResponse"];
export type VerificationSubmission = components["schemas"]["Submission"];

export function useVerificationList() {
  return useQuery({
    queryKey: ["supplier-verifications"],
    queryFn: async () => {
      const { data, error } = await api.GET("/api/admin/supplier-verifications");
      if (error) throw toError(error);
      return data as PendingVerification[];
    },
  });
}

export function useVerificationDetail(supplierId: number) {
  return useQuery({
    queryKey: ["supplier-verification", supplierId],
    enabled: Number.isInteger(supplierId) && supplierId > 0, // id sai thì không gọi API (trang hiện "Không tìm thấy")
    queryFn: async () => {
      const { data, error } = await api.GET("/api/admin/supplier-verifications/{supplierId}", { params: { path: { supplierId } } });
      if (error) throw toError(error);
      return data;
    },
  });
}

/** Xử lý xong thì làm mới danh sách, chi tiết, tổng quan. Lỗi 409 (NFR-14) cũng làm mới chi tiết. */
function useReview(supplierId: number, run: (submissionId: number, reason: string) => Promise<{ data?: { message?: string }; error?: unknown }>) {
  const queryClient = useQueryClient();
  const refresh = () =>
    Promise.all(
      [["supplier-verifications"], ["supplier-verification", supplierId], ["admin-dashboard"]].map((queryKey) =>
        queryClient.invalidateQueries({ queryKey }),
      ),
    );
  return useMutation({
    mutationFn: async (v: { submissionId: number; reason?: string }) => {
      const { data, error } = await run(v.submissionId, v.reason ?? "");
      if (error) throw toError(error);
      return data?.message;
    },
    onSuccess: refresh,
    onError: refresh,
  });
}

export function useVerifySupplier(supplierId: number) {
  return useReview(supplierId, (submissionId) =>
    api.POST("/api/admin/supplier-verifications/{supplierId}/submissions/{submissionId}/verify", {
      params: { path: { supplierId, submissionId } },
    }),
  );
}

export function useRejectSupplier(supplierId: number) {
  return useReview(supplierId, (submissionId, reason) =>
    api.POST("/api/admin/supplier-verifications/{supplierId}/submissions/{submissionId}/reject", {
      params: { path: { supplierId, submissionId } },
      body: { reason },
    }),
  );
}

export const openBusinessLicense = (supplierId: number, submissionId: number) =>
  openFile(() =>
    api.GET("/api/admin/supplier-verifications/{supplierId}/submissions/{submissionId}/business-license", {
      params: { path: { supplierId, submissionId } },
      parseAs: "blob",
    }),
    "giay-dang-ky-kinh-doanh",
  );

export const openFoodSafetyCert = (supplierId: number) =>
  openFile(() =>
    api.GET("/api/admin/supplier-verifications/{supplierId}/food-safety-cert", {
      params: { path: { supplierId } },
      parseAs: "blob",
    }),
  "giay-an-toan-thuc-pham",
  );
