import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";

export type SupplierProfile = components["schemas"]["SupplierProfileResponse"];
export type SupplierProfileInput = components["schemas"]["SupplierProfileRequest"];

/** Luồng 1a: chỉ sửa pháp lý được khi lần gửi gần nhất cần bổ sung (BR-11.7). */
export const needsInfo = (p: SupplierProfile) =>
  p.status === "PENDING_VERIFICATION" && p.latestSubmission?.status === "NEEDS_INFO";

const KEY = ["supplier-profile"];

/** UC-11 bước 1: hồ sơ hiện tại (đủ mọi mục, kể cả mục còn thiếu). */
export function useSupplierProfile() {
  return useQuery({
    queryKey: KEY,
    queryFn: async () => {
      const { data, error } = await api.GET("/api/supplier/profile");
      if (error) throw toError(error);
      return data;
    },
  });
}

/** Mọi thao tác ghi đều làm mới hồ sơ để danh sách mục còn thiếu và ảnh cập nhật. */
function useProfileMutation<V>(fn: (v: V) => Promise<unknown>) {
  const queryClient = useQueryClient();
  return useMutation({ mutationFn: fn, onSuccess: () => queryClient.invalidateQueries({ queryKey: KEY }) });
}

/** UC-11 bước 6. */
export const useSaveProfile = () =>
  useProfileMutation(async (body: SupplierProfileInput) => {
    const { data, error } = await api.PUT("/api/supplier/profile", { body });
    if (error) throw toError(error);
    return data;
  });

/** Multipart: chỉ gắn trường có giá trị; kiểu sinh ra coi file là string nên cast. */
function multipart(fields: Record<string, string | File | undefined | null>) {
  const fd = new FormData();
  Object.entries(fields).forEach(([k, v]) => v && fd.append(k, v));
  return fd;
}

export const useUploadAvatar = () =>
  useProfileMutation(async (file: File) => {
    const { data, error } = await api.POST("/api/supplier/profile/avatar", {
      body: { file } as unknown as { file: string },
      bodySerializer: () => multipart({ file }),
    });
    if (error) throw toError(error);
    return data;
  });

export const useAddMenuPhoto = () =>
  useProfileMutation(async (file: File) => {
    const { data, error } = await api.POST("/api/supplier/profile/menu-photos", {
      body: { file } as unknown as { file: string },
      bodySerializer: () => multipart({ file }),
    });
    if (error) throw toError(error);
    return data;
  });

export const useDeleteMenuPhoto = () =>
  useProfileMutation(async (photoId: number) => {
    const { error } = await api.DELETE("/api/supplier/profile/menu-photos/{photoId}", { params: { path: { photoId } } });
    if (error) throw toError(error);
  });

export type FoodSafetyInput = { file: File; issuedOn: string; expiresOn: string };

/** Luồng 3a. */
export const useUploadFoodSafetyCert = () =>
  useProfileMutation(async (v: FoodSafetyInput) => {
    const { data, error } = await api.POST("/api/supplier/profile/food-safety-cert", {
      body: v as unknown as components["schemas"]["FoodSafetyCertRequest"],
      bodySerializer: () => multipart(v),
    });
    if (error) throw toError(error);
    return data;
  });

export type ResubmitInput = { legalName: string; taxCode: string; businessLicense: File | null };

/** Luồng 1a. */
export const useResubmitVerification = () =>
  useProfileMutation(async (v: ResubmitInput) => {
    const { data, error } = await api.POST("/api/supplier/verification/resubmit", {
      body: v as unknown as components["schemas"]["ResubmitVerificationRequest"],
      bodySerializer: () => multipart(v),
    });
    if (error) throw toError(error);
    return data;
  });

/**
 * Ảnh cần token nên không gắn thẳng vào src: tải bằng client có token rồi tạo object URL; thu hồi khi đổi ảnh
 * hoặc khi rời trang. `version` đổi (vd tên file mới) thì tải lại. path null thì không tải.
 */
export function useAuthImage(path: "avatar" | `menu-photos/${number}` | null, version?: string) {
  const [url, setUrl] = useState<string>();
  useEffect(() => {
    if (!path) return;
    let created: string | undefined;
    let cancelled = false;
    const request = path === "avatar"
      ? api.GET("/api/supplier/profile/avatar", { parseAs: "blob" })
      : api.GET("/api/supplier/profile/menu-photos/{photoId}", {
          params: { path: { photoId: Number(path.split("/")[1]) } }, parseAs: "blob",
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
  }, [path, version]);
  return path ? url : undefined;
}

/** Luồng 3a: mở giấy chứng nhận đã lưu. */
export const requestFoodSafetyCert = () =>
  api.GET("/api/supplier/profile/food-safety-cert", { parseAs: "blob" });
