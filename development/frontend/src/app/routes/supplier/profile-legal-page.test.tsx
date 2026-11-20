import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { afterEach, expect, test, vi } from "vitest";
import type { SupplierProfile } from "@/features/supplier/api/profile";
import SupplierProfileLegalPage from "./profile-legal-page";

let profileBody: SupplierProfile = {};
vi.stubGlobal("fetch", vi.fn(async () => new Response(JSON.stringify(profileBody), { status: 200, headers: { "Content-Type": "application/json" } })));
afterEach(() => vi.clearAllMocks());

const wrap = () => (
  <QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}>
    <MemoryRouter><SupplierProfileLegalPage /></MemoryRouter>
  </QueryClientProvider>
);
const base: SupplierProfile = { legalName: "Công ty Phúc Lộc", taxCode: "0316789012", status: "PENDING_VERIFICATION" };

test("trang pháp lý: chỉ đọc kèm câu liên hệ khi không ở NEEDS_INFO; có biểu mẫu khi NEEDS_INFO", async () => {
  profileBody = { ...base, latestSubmission: { status: "SUBMITTED" } };
  const { unmount } = render(wrap());
  expect(await screen.findByText("Muốn đổi tên pháp lý hoặc mã số thuế, vui lòng liên hệ quản trị nền tảng.")).toBeTruthy();
  expect(screen.queryByRole("button", { name: "Gửi xác minh lại" })).toBeNull();
  unmount();
  profileBody = { ...base, latestSubmission: { status: "NEEDS_INFO", reason: "Thiếu dấu mộc." } };
  render(wrap());
  expect(await screen.findByRole("button", { name: "Gửi xác minh lại" })).toBeTruthy();
});

