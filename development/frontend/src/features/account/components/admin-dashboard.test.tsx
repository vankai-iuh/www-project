import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, renderHook, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { afterEach, expect, test, vi } from "vitest";
import { useAdminDashboard, type AdminDashboard } from "../api/admin-dashboard";
import { LockHistory } from "./lock-history";
import { VerificationQueue } from "./verification-queue";

const DASHBOARD: AdminDashboard = {
  pendingVerifications: 2,
  verifiedSuppliers: 12,
  activeCompanies: 27,
  disabledCompanies: 1,
  verificationQueue: [
    { supplierId: 7, submissionId: 31, legalName: "Công ty Suất ăn Phúc Lộc", taxCode: "0316789012", submittedAt: "2026-11-15T02:10:00Z", status: "SUBMITTED" },
    { supplierId: 8, submissionId: 34, legalName: "Công ty TNHH Bếp Xanh", taxCode: "0317654321", submittedAt: "2026-11-17T08:45:00Z", status: "RESUBMITTED" },
  ],
  recentLockEvents: [
    { companyId: 9, companyName: "Công ty Cổ phần Sao Mai", newStatus: "DISABLED", occurredAt: "2026-11-16T03:00:00Z", reason: "Tạm ngừng." },
    { companyId: 4, companyName: "Công ty TNHH An Phát", newStatus: "ACTIVE", occurredAt: "2026-11-12T07:30:00Z", reason: "Đã xác minh lại." },
  ],
};

const inRouter = (ui: React.ReactNode) => render(<MemoryRouter>{ui}</MemoryRouter>);
afterEach(() => vi.unstubAllGlobals());

test("hàng chờ xác minh: mỗi hồ sơ một dòng, huy hiệu theo lần gửi, link theo supplierId", () => {
  inRouter(<VerificationQueue items={DASHBOARD.verificationQueue} />);
  expect(screen.getAllByRole("link")).toHaveLength(2);
  expect(screen.getByRole("link", { name: /Phúc Lộc/ }).getAttribute("href")).toBe("/admin/supplier-verifications/7");
  expect(screen.getByText("Gửi lại")).toBeTruthy();
  expect(screen.getByText("Gửi lần đầu")).toBeTruthy();
  expect(screen.getByText(/gửi ngày 15\/11\/2026/)).toBeTruthy();
});

test("danh sách chờ trống hiện câu 2.1; lịch sử khóa trống hiện câu trạng thái trống", () => {
  inRouter(
    <>
      <VerificationQueue items={[]} emptyText="Không có nhà cung cấp nào đang chờ xác minh." />
      <LockHistory items={[]} />
    </>,
  );
  expect(screen.getByText("Không có nhà cung cấp nào đang chờ xác minh.")).toBeTruthy();
  expect(screen.getByText("Chưa có doanh nghiệp nào bị khóa hoặc mở khóa.")).toBeTruthy();
});

test("lịch sử khóa: huy hiệu Khóa, Mở khóa và thời điểm giờ Việt Nam", () => {
  inRouter(<LockHistory items={DASHBOARD.recentLockEvents} />);
  expect(screen.getByText("Khóa")).toBeTruthy();
  expect(screen.getByText("Mở khóa")).toBeTruthy();
  expect(screen.getByText(/10:00 16\/11\/2026/)).toBeTruthy();
});

test("useAdminDashboard đọc số liệu từ GET /api/admin/dashboard", async () => {
  vi.stubGlobal("fetch", vi.fn(async () => new Response(JSON.stringify(DASHBOARD), { headers: { "Content-Type": "application/json" } })));
  const wrapper = ({ children }: { children: React.ReactNode }) => (
    <QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}>{children}</QueryClientProvider>
  );
  const { result } = renderHook(() => useAdminDashboard(), { wrapper });
  await waitFor(() => expect(result.current.data).toEqual(DASHBOARD));
});
