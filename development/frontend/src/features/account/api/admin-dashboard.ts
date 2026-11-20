import { useQuery } from "@tanstack/react-query";
import { api, toError } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";

// springdoc không đánh dấu trường bắt buộc nên mọi trường sinh ra đều optional; backend luôn trả đủ, dùng Required.
export type PendingVerification = Required<components["schemas"]["PendingVerificationResponse"]>;
export type CompanyLockEvent = Required<components["schemas"]["LockEvent"]>;
export type AdminDashboard = Omit<Required<components["schemas"]["AdminDashboardResponse"]>, "verificationQueue" | "recentLockEvents"> & {
  verificationQueue: PendingVerification[]; // tối đa 5, cũ nhất lên trước (BR-06.5)
  recentLockEvents: CompanyLockEvent[]; // tối đa 5, mới nhất lên trước (BR-42.8)
};

export function useAdminDashboard() {
  return useQuery({
    queryKey: ["admin-dashboard"],
    queryFn: async () => {
      const { data, error } = await api.GET("/api/admin/dashboard");
      if (error) throw toError(error);
      return data as AdminDashboard;
    },
  });
}
