import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { createMemoryRouter, RouterProvider } from "react-router";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import { contractDetail } from "@/testing/contract-detail";
import { ContractEditor } from "./contract-editor";

const user = userEvent.setup();
const json = (body: unknown) => new Response(JSON.stringify(body), { status: 200, headers: { "Content-Type": "application/json" } });
const problem = (status: number, detail: string, extra: object = {}) =>
  new Response(JSON.stringify({ status, detail, ...extra }), { status, headers: { "Content-Type": "application/problem+json" } });

const OVERLAP = "Thời hạn giao với HĐ-2029-0004 (từ 01/01/2029 đến 31/03/2030). Ngày bắt đầu phải sau 31/03/2030.";
const STALE = "Trạng thái đã thay đổi, vui lòng tải lại.";
let saveReply: () => Response;
let sendReply: () => Response;

beforeEach(() => {
  saveReply = () => json({ contract: contractDetail(), message: "ok" });
  sendReply = () => json({ contract: contractDetail({ status: "SENT" }), message: "Đã gửi." });
  vi.stubGlobal("ResizeObserver", class { observe() {} unobserve() {} disconnect() {} });
  vi.stubGlobal("fetch", vi.fn(async (req: Request) => {
    const { pathname } = new URL(req.url);
    if (req.method === "PUT" && pathname === "/api/supplier/contracts/9") return saveReply();
    if (req.method === "POST" && pathname === "/api/supplier/contracts/9/send") return sendReply();
    return json([]);
  }));
});
afterEach(() => vi.unstubAllGlobals());

function renderEditor() {
  const router = createMemoryRouter([{ path: "/", element: <ContractEditor detail={contractDetail()} /> }]);
  render(<QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}><RouterProvider router={router} /></QueryClientProvider>);
}
const startInvalid = () => screen.getByLabelText("Ngày bắt đầu").getAttribute("aria-invalid");

test("lưu bị trùng thời hạn: câu lỗi nằm dưới ô Ngày bắt đầu, không lặp ở khung báo", async () => {
  saveReply = () => problem(409, OVERLAP, { errors: { startDate: OVERLAP } });
  renderEditor();
  await user.click(screen.getByRole("button", { name: "Lưu" }));
  await waitFor(() => expect(startInvalid()).toBe("true"));
  expect(screen.getAllByText(OVERLAP)).toHaveLength(1);
});

test("lỗi không gắn trường nào thì hiện ở khung báo", async () => {
  saveReply = () => problem(409, "Đã có hợp đồng đang mở với doanh nghiệp này.");
  renderEditor();
  await user.click(screen.getByRole("button", { name: "Lưu" }));
  expect(await screen.findByText("Đã có hợp đồng đang mở với doanh nghiệp này.")).toBeTruthy();
  expect(startInvalid()).not.toBe("true");
});

test("gửi bị trùng thời hạn: hộp thoại giữ mở với câu lỗi và ô Ngày bắt đầu được tô", async () => {
  sendReply = () => problem(409, OVERLAP, { errors: { startDate: OVERLAP } });
  renderEditor();
  await user.click(screen.getByRole("button", { name: "Gửi email" }));
  const dialog = await screen.findByRole("dialog");
  await user.click(within(dialog).getByRole("button", { name: "Gửi" }));
  expect(await within(dialog).findByText(OVERLAP)).toBeTruthy();
  expect(screen.getByRole("dialog")).toBe(dialog);
  expect(startInvalid()).toBe("true");
});

test("gửi gặp trạng thái đã đổi: đóng hộp thoại", async () => {
  sendReply = () => problem(409, STALE);
  renderEditor();
  await user.click(screen.getByRole("button", { name: "Gửi email" }));
  await user.click(within(await screen.findByRole("dialog")).getByRole("button", { name: "Gửi" }));
  await waitFor(() => expect(screen.queryByRole("dialog")).toBeNull());
});

test("xóa dòng phạm vi đã nhập: hỏi trước, Quay lại thì giữ, Xóa dòng thì bỏ", async () => {
  renderEditor();
  await user.click(screen.getByRole("button", { name: "Xóa dòng 1" }));
  const dialog = await screen.findByRole("dialog");
  expect(within(dialog).getByText(/Xóa dòng phạm vi 1 \(Trưa\)/)).toBeTruthy();
  await user.click(within(dialog).getByRole("button", { name: "Quay lại" }));
  expect(screen.getByRole("group", { name: "Dòng phạm vi 1" })).toBeTruthy();

  await user.click(screen.getByRole("button", { name: "Xóa dòng 1" }));
  await user.click(within(await screen.findByRole("dialog")).getByRole("button", { name: "Xóa dòng" }));
  await waitFor(() => expect(screen.queryByRole("group", { name: "Dòng phạm vi 1" })).toBeNull());
});

test("xóa dòng phạm vi còn trống: bỏ ngay, không hỏi", async () => {
  renderEditor();
  await user.click(screen.getByRole("button", { name: "Thêm dòng" }));
  expect(screen.getByRole("group", { name: "Dòng phạm vi 2" })).toBeTruthy();
  await user.click(screen.getByRole("button", { name: "Xóa dòng 2" }));
  expect(screen.queryByRole("dialog")).toBeNull();
  expect(screen.queryByRole("group", { name: "Dòng phạm vi 2" })).toBeNull();
});
