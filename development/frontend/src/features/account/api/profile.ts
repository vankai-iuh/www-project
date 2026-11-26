import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { Req } from "@/lib/api/required";
import type { components } from "@/lib/api/schema";
import type { Me } from "@/lib/auth/session";

type S = components["schemas"];

// UC-41 (design/ui/dot-9-tai-khoan-thong-bao.md mục 8).
export type Notification = Omit<Req<S["NotificationItem"]>, "link"> & { link: string | null };

async function unwrap<T>(p: Promise<{ data?: unknown; error?: unknown }>): Promise<T> {
  const { data, error } = await p;
  if (error) throw toError(error);
  return data as T;
}

export const useUpdateProfile = () =>
  useMutation({ mutationFn: (body: S["ProfileUpdate"]) => unwrap<{ me: Me; message: string }>(api.PUT("/api/account/me", { body })) });

export const useChangePassword = () =>
  useMutation({ mutationFn: (body: S["ChangePassword"]) =>
    unwrap<{ message: string }>(api.POST("/api/account/auth/change-password", { body })) });

export const useForgotPassword = () =>
  useMutation({ mutationFn: (email: string) => unwrap<{ message: string }>(api.POST("/api/public/password/forgot", { body: { email } })) });

export const useResetPassword = () =>
  useMutation({ mutationFn: (body: S["ResetPassword"]) => unwrap<{ message: string }>(api.POST("/api/public/password/reset", { body })) });

const KEY = ["notifications"];

/** BR-41.5: chuông làm mới mỗi 60 giây (thiết kế mục 6 đề xuất 5). */
export const useNotifications = () =>
  useQuery({
    queryKey: KEY,
    refetchInterval: 60_000,
    queryFn: () => unwrap<{ unread: number; items: Notification[] }>(api.GET("/api/account/notifications")),
  });

export const useReadNotification = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => unwrap<{ unread: number }>(api.POST("/api/account/notifications/{id}/read", { params: { path: { id } } })),
    onSettled: () => qc.invalidateQueries({ queryKey: KEY }),
  });
};

export const useReadAllNotifications = () => {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: () => unwrap<{ unread: number }>(api.POST("/api/account/notifications/read-all")),
    onSettled: () => qc.invalidateQueries({ queryKey: KEY }),
  });
};
