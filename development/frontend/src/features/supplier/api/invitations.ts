import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";
import type { Req } from "@/lib/api/required";

type S = components["schemas"];
export type InvitationStatus = "SENT" | "VIEWED" | "ACCEPTED" | "DECLINED" | "CANCELLED";
export type InvitationRequest = S["InvitationRequest"];
export type InvitationPrefill = Req<S["InvitationPrefill"]>;
export type SentInvitation = Req<S["SentInvitation"]>;
export type ReceivedInvitation = Req<S["ReceivedInvitation"]>;
export type InvitationDetail = Req<S["InvitationDetail"]>;
/** Bộ lọc trạng thái của hai danh sách; ALL là không lọc (UC-13, UC-14). */
export type StatusFilter = "ALL" | "PENDING" | "ACCEPTED" | "DECLINED" | "CANCELLED";

const status = (f: StatusFilter) => (f === "ALL" ? undefined : f);

/** UC-13 bước 1: kiểm trước và lấy dữ liệu điền sẵn; 409 mang invitationId (câu 2.1) trong properties. */
export function usePrefillInvitation() {
  return useMutation({
    mutationFn: async (supplierId: number) => {
      const { data, error } = await api.GET("/api/company/invitations/prefill", { params: { query: { supplierId } } });
      if (error) throw toError(error);
      return data as InvitationPrefill;
    },
  });
}

/** UC-13 bước 4. Thành công làm mới hồ sơ công khai (nhãn "Đã gửi lời mời") và danh sách đã gửi. */
export function useSendInvitation() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (body: InvitationRequest) => {
      const { data, error } = await api.POST("/api/company/invitations", { body });
      if (error) throw toError(error);
      return data as Req<S["InvitationCreated"]>;
    },
    onSuccess: () => Promise.all([
      queryClient.invalidateQueries({ queryKey: ["public-supplier"] }),
      queryClient.invalidateQueries({ queryKey: ["sent-invitations"] }),
      queryClient.invalidateQueries({ queryKey: ["company-dashboard"] }),
    ]),
  });
}

export function useSentInvitations(filter: StatusFilter) {
  return useQuery({
    queryKey: ["sent-invitations", filter],
    queryFn: async () => {
      const { data, error } = await api.GET("/api/company/invitations", { params: { query: { status: status(filter) } } });
      if (error) throw toError(error);
      return data as SentInvitation[];
    },
  });
}

export function useCancelInvitation() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (id: number) => {
      const { data, error } = await api.POST("/api/company/invitations/{id}/cancel", { params: { path: { id } } });
      if (error) throw toError(error);
      return data as SentInvitation;
    },
    // Lỗi 409 (đã được phản hồi) cũng làm mới danh sách để thấy trạng thái thật.
    onSettled: () => Promise.all([
      queryClient.invalidateQueries({ queryKey: ["sent-invitations"] }),
      queryClient.invalidateQueries({ queryKey: ["public-supplier"] }),
      queryClient.invalidateQueries({ queryKey: ["company-dashboard"] }),
    ]),
  });
}

export function useReceivedInvitations(filter: StatusFilter) {
  return useQuery({
    queryKey: ["received-invitations", filter],
    queryFn: async () => {
      const { data, error } = await api.GET("/api/supplier/invitations", { params: { query: { status: status(filter) } } });
      if (error) throw toError(error);
      return data as ReceivedInvitation[];
    },
  });
}

/** Mở chi tiết lần đầu chuyển SENT thành VIEWED ở backend (BR-14.1), nên làm mới số lời mời mới và danh sách. */
export function useInvitationDetail(id: number) {
  const queryClient = useQueryClient();
  return useQuery({
    queryKey: ["received-invitation", id],
    queryFn: async () => {
      const { data, error } = await api.GET("/api/supplier/invitations/{id}", { params: { path: { id } } });
      if (error) throw toError(error);
      void queryClient.invalidateQueries({ queryKey: ["new-invitation-count"] });
      void queryClient.invalidateQueries({ queryKey: ["received-invitations"] });
      return data as InvitationDetail;
    },
  });
}

function useRespond<V>(call: (v: V) => Promise<{ data?: unknown; error?: unknown }>, id: number) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (v: V) => {
      const { data, error } = await call(v);
      if (error) throw toError(error);
      return data as InvitationDetail;
    },
    onSuccess: (detail) => queryClient.setQueryData(["received-invitation", id], detail),
    // 409 do doanh nghiệp vừa hủy: tải lại chi tiết để hiện trạng thái thật (câu 6.1).
    onSettled: () => Promise.all([
      queryClient.invalidateQueries({ queryKey: ["received-invitation", id] }),
      queryClient.invalidateQueries({ queryKey: ["received-invitations"] }),
      queryClient.invalidateQueries({ queryKey: ["new-invitation-count"] }),
    ]),
  });
}

export const useAcceptInvitation = (id: number) =>
  useRespond<void>(() => api.POST("/api/supplier/invitations/{id}/accept", { params: { path: { id } } }), id);

export const useDeclineInvitation = (id: number) =>
  useRespond<string>((reason) => api.POST("/api/supplier/invitations/{id}/decline", { params: { path: { id } }, body: { reason } }), id);

/** Ô "Lời mời mới" trên trang tổng quan nhà cung cấp (design mục 4.2). */
export function useNewInvitationCount() {
  return useQuery({
    queryKey: ["new-invitation-count"],
    queryFn: async () => {
      const { data, error } = await api.GET("/api/supplier/invitations/new-count");
      if (error) throw toError(error);
      return (data as Req<S["NewInvitationCount"]>).count;
    },
  });
}
