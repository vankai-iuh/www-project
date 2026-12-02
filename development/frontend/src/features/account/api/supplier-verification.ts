import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";
import { openFile } from "@/lib/open-file";
import type { PendingVerification } from "./admin-dashboard";

export type VerificationDetail = components["schemas"]["SupplierVerificationDetailResponse"];
export type VerificationSubmission = components["schemas"]["Submission"];
export type VerificationProfile = components["schemas"]["PublicSupplierProfile"];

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

/** Hồ sơ như "Xem trước hồ sơ" (UC-11) để quản trị đánh giá trước khi xác minh, kể cả khi chưa công khai. */
export function useVerificationProfile(supplierId: number) {
  return useQuery({
    queryKey: ["supplier-verification-profile", supplierId],
    enabled: Number.isInteger(supplierId) && supplierId > 0,
    queryFn: async () => {
      const { data, error } = await api.GET("/api/admin/supplier-verifications/{supplierId}/profile", { params: { path: { supplierId } } });
      if (error) throw toError(error);
      return data;
    },
  });
}

/** Ảnh đại diện (photoId null) hoặc ảnh thực đơn mẫu; API cần token nên tải thành blob rồi tạo URL tạm. */
export function useVerificationImage(supplierId: number, photoId: number | null) {
  const [url, setUrl] = useState<string>();
  useEffect(() => {
    let created: string | undefined;
    let cancelled = false;
    const request = photoId === null
      ? api.GET("/api/admin/supplier-verifications/{supplierId}/avatar", { params: { path: { supplierId } }, parseAs: "blob" })
      : api.GET("/api/admin/supplier-verifications/{supplierId}/menu-photos/{photoId}", {
          params: { path: { supplierId, photoId } }, parseAs: "blob",
        });
    request.then(({ data }) => {
      if (cancelled || !(data instanceof Blob)) return;
      created = URL.createObjectURL(data);
      setUrl(created);
    });
    return () => {
      cancelled = true;
      if (created) URL.revokeObjectURL(created);
    };
  }, [supplierId, photoId]);
  return url;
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
