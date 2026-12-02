import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import { FILE_ERROR } from "@/lib/validation";
import { todayIso } from "@/lib/format";
import { contractDetail } from "@/testing/contract-detail";
import type { ContractDetail } from "../api/contracts";
import { ContractView } from "./contract-view";

const user = userEvent.setup();
const problem = (status: number, detail: string, extra: object = {}) =>
  new Response(JSON.stringify({ status, detail, ...extra }), { status, headers: { "Content-Type": "application/problem+json" } });
let confirmReply: () => Response;

beforeEach(() => {
  vi.stubGlobal("ResizeObserver", class { observe() {} unobserve() {} disconnect() {} });
  vi.stubGlobal("fetch", vi.fn(async (req: Request) =>
    new URL(req.url).pathname === "/api/company/contracts/9/confirm" ? confirmReply() : new Response("[]", { headers: { "Content-Type": "application/json" } })));
});
afterEach(() => vi.unstubAllGlobals());

const renderView = (d: ContractDetail) =>
  render(<QueryClientProvider client={new QueryClient()}><MemoryRouter><ContractView side="company" detail={d} /></MemoryRouter></QueryClientProvider>);
const shift = (days: number) => {
  const d = new Date(`${todayIso()}T00:00:00Z`);
  d.setUTCDate(d.getUTCDate() + days);
  return d.toISOString().slice(0, 10);
};

test("xác nhận, backend báo lỗi bản scan: câu lỗi về ô chọn file, nút Xác nhận bị khóa", async () => {
  confirmReply = () => problem(400, FILE_ERROR, { errors: { scan: FILE_ERROR } });
  renderView(contractDetail({ status: "SENT" }));
  await user.click(screen.getByRole("button", { name: "Xác nhận hợp đồng" }));
  await user.click(within(await screen.findByRole("dialog")).getByRole("button", { name: "Xác nhận" }));
  await waitFor(() => expect(screen.queryByRole("dialog")).toBeNull());
  expect(screen.getByText(FILE_ERROR)).toBeTruthy();
  expect((screen.getByRole("button", { name: "Xác nhận hợp đồng" }) as HTMLButtonElement).disabled).toBe(true);
});

test("xác nhận gặp lỗi khác (không thuộc bản scan): hiện trong hộp thoại, ô file không bị đánh lỗi", async () => {
  confirmReply = () => problem(400, "Yêu cầu không hợp lệ.");
  renderView(contractDetail({ status: "SENT" }));
  await user.click(screen.getByRole("button", { name: "Xác nhận hợp đồng" }));
  const dialog = await screen.findByRole("dialog");
  await user.click(within(dialog).getByRole("button", { name: "Xác nhận" }));
  expect(await within(dialog).findByText("Yêu cầu không hợp lệ.")).toBeTruthy();
  expect((screen.getByRole("button", { name: "Xác nhận hợp đồng", hidden: true }) as HTMLButtonElement).disabled).toBe(false);
});

test("Chuyển hiệu lực: hiện khi đã tới ngày bắt đầu và còn trong thời hạn", () => {
  renderView(contractDetail({ status: "CONFIRMED", startDate: shift(-3), endDate: shift(30) }));
  expect(screen.getByRole("button", { name: "Chuyển hiệu lực" })).toBeTruthy();
});

test("Chuyển hiệu lực: ẩn khi chưa tới ngày bắt đầu hoặc đã quá ngày kết thúc", () => {
  const { unmount } = renderView(contractDetail({ status: "CONFIRMED", startDate: shift(2), endDate: shift(30) }));
  expect(screen.queryByRole("button", { name: "Chuyển hiệu lực" })).toBeNull();
  unmount();
  renderView(contractDetail({ status: "CONFIRMED", startDate: shift(-30), endDate: shift(-1) }));
  expect(screen.queryByRole("button", { name: "Chuyển hiệu lực" })).toBeNull();
});
