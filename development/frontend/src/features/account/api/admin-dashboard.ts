import { useQuery } from "@tanstack/react-query";

/** Dữ liệu trang tổng quan quản trị (design/ui/admin-dashboard.md mục 1). */
export type PendingVerification = {
  submissionId: number;
  legalName: string;
  taxCode: string;
  submittedAt: string;
  status: "SUBMITTED" | "RESUBMITTED";
};

export type CompanyLockEvent = {
  companyId: number;
  companyName: string;
  newStatus: "DISABLED" | "ACTIVE";
  occurredAt: string;
  reason: string;
};

export type AdminDashboard = {
  pendingVerifications: number;
  verifiedSuppliers: number;
  activeCompanies: number;
  disabledCompanies: number;
  verificationQueue: PendingVerification[]; // tối đa 5, cũ nhất lên trước (BR-06.5)
  recentLockEvents: CompanyLockEvent[]; // tối đa 5, mới nhất lên trước (BR-42.8)
};

// shortcut: dữ liệu minh họa, chưa có API. Thay bằng api.GET("/api/admin/dashboard") khi làm UC-06 (đợt 2);
// kiểu ở trên khi đó sinh từ OpenAPI. Tên đơn vị ngoài An Phát, Phúc Lộc là hư cấu.
export const DEMO_ADMIN_DASHBOARD: AdminDashboard = {
  pendingVerifications: 3,
  verifiedSuppliers: 12,
  activeCompanies: 27,
  disabledCompanies: 1,
  verificationQueue: [
    { submissionId: 31, legalName: "Công ty Suất ăn Phúc Lộc", taxCode: "0316789012", submittedAt: "2026-11-15T02:10:00Z", status: "SUBMITTED" },
    { submissionId: 34, legalName: "Công ty TNHH Bếp Xanh", taxCode: "0317654321", submittedAt: "2026-11-17T08:45:00Z", status: "RESUBMITTED" },
    { submissionId: 36, legalName: "Hộ kinh doanh Cơm Nhà Mẹ Nấu", taxCode: "0318123456001", submittedAt: "2026-11-18T23:20:00Z", status: "SUBMITTED" },
  ],
  recentLockEvents: [
    { companyId: 9, companyName: "Công ty Cổ phần Sao Mai", newStatus: "DISABLED", occurredAt: "2026-11-16T03:00:00Z", reason: "Doanh nghiệp yêu cầu tạm ngừng sử dụng." },
    { companyId: 4, companyName: "Công ty TNHH Công nghệ An Phát", newStatus: "ACTIVE", occurredAt: "2026-11-12T07:30:00Z", reason: "Đã xác minh lại thông tin pháp lý." },
  ],
};

export function useAdminDashboard() {
  return useQuery({ queryKey: ["admin-dashboard"], queryFn: async () => DEMO_ADMIN_DASHBOARD });
}
