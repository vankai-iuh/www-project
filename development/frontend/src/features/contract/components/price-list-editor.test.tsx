import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { createMemoryRouter, RouterProvider } from "react-router";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import type { PriceListDetail } from "../api/price-lists";
import { SEND_MSG } from "../price-list-schema";
import { PriceListEditor } from "./price-list-editor";

const user = userEvent.setup();
const json = (body: unknown) => new Response(JSON.stringify(body), { status: 200, headers: { "Content-Type": "application/json" } });
const problem = (status: number, detail: string, extra: object = {}) =>
  new Response(JSON.stringify({ status, detail, ...extra }), { status, headers: { "Content-Type": "application/problem+json" } });

const DETAIL: PriceListDetail = {
  id: 5, partnershipId: 3, partnerName: "Công ty An Phát", versionNo: 2, status: "DRAFT",
  proposedEffectiveDate: "2030-01-15", effectiveDate: null, note: null, adjustmentReason: null,
  rejectReason: null, previousRejectReason: null, requiresReason: true,
  sentAt: null, respondedAt: null, confirmedByName: null,
  packages: [{ itemId: 11, packageId: 1, code: "G00001", name: "Suất thường", unitPrice: 35000, portions: [] }], diff: null,
};

type Call = { method: string; path: string; body: unknown };
let calls: Call[];
let sendReplies: (() => Response)[];

beforeEach(() => {
  calls = [];
  sendReplies = [];
  vi.stubGlobal("ResizeObserver", class { observe() {} unobserve() {} disconnect() {} });
  vi.stubGlobal("fetch", vi.fn(async (req: Request) => {
    const { pathname } = new URL(req.url);
    const text = await req.text();
    calls.push({ method: req.method, path: pathname, body: text ? JSON.parse(text) : undefined });
    if (req.method === "PUT" && pathname === "/api/supplier/price-lists/5") return json(DETAIL);
    if (req.method === "POST" && pathname === "/api/supplier/price-lists/5/send") {
      return (sendReplies.shift() ?? (() => json({ priceList: DETAIL, message: "ok" })))();
    }
    return json([]);
  }));
});
afterEach(() => vi.unstubAllGlobals());

function renderEditor(detail = DETAIL) {
  const router = createMemoryRouter([
    { path: "/supplier/price-lists/:id", element: <PriceListEditor detail={detail} /> },
    { path: "/supplier/price-lists/:id/packages/:itemId", element: <p>Trang cơ cấu gói</p> },
  ], { initialEntries: ["/supplier/price-lists/5"] });
  render(<QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}><RouterProvider router={router} /></QueryClientProvider>);
  return router;
}
const writes = () => calls.filter((c) => c.method !== "GET");
const button = (name: string) => screen.getByRole("button", { name, hidden: true }) as HTMLButtonElement;

test("gửi khi thiếu lý do điều chỉnh: báo lỗi tại ô, không gọi API", async () => {
  renderEditor();
  await user.click(screen.getByRole("button", { name: "Gửi" }));
  expect(screen.getByLabelText(/^Lý do điều chỉnh/).getAttribute("aria-invalid")).toBe("true");
  expect(screen.getByText(SEND_MSG.reason)).toBeTruthy();
  expect(writes()).toEqual([]);
});

test("gửi khi xóa đơn giá: lỗi tại gói và khung báo chung, không gọi API", async () => {
  renderEditor({ ...DETAIL, requiresReason: false });
  await user.clear(screen.getByLabelText("Đơn giá G00001 (đ/suất)"));
  await user.click(screen.getByRole("button", { name: "Gửi" }));
  expect(screen.getByLabelText("Đơn giá G00001 (đ/suất)").getAttribute("aria-invalid")).toBe("true");
  expect(screen.getByText(SEND_MSG.checkPackages)).toBeTruthy();
  expect(writes()).toEqual([]);
});

test("ô đơn giá giới hạn 10 ký tự và ô ngày không chọn được ngày đã qua", () => {
  renderEditor();
  expect(screen.getByLabelText("Đơn giá G00001 (đ/suất)").getAttribute("maxlength")).toBe("10");
  expect(screen.getByLabelText("Ngày áp dụng đề xuất").getAttribute("min")).toMatch(/^\d{4}-\d{2}-\d{2}$/);
});

test("gói gắn thực đơn phục vụ: Vẫn gửi thất bại thì hộp thoại giữ mở và hiện câu lỗi", async () => {
  sendReplies.push(
    () => problem(409, "Gói G00001 đang gắn với thực đơn phục vụ Suất trưa.", { droppedPackages: [{ code: "G00001", servingMenuName: "Suất trưa" }] }),
    () => problem(409, "Trạng thái đã thay đổi, vui lòng tải lại."),
  );
  renderEditor({ ...DETAIL, requiresReason: false });
  await user.click(screen.getByRole("button", { name: "Gửi" }));
  const dialog = await screen.findByRole("dialog");
  expect(within(dialog).getByText("Gói đang gắn với thực đơn phục vụ")).toBeTruthy();

  await user.click(within(dialog).getByRole("button", { name: "Vẫn gửi" }));
  expect(await within(dialog).findByText("Trạng thái đã thay đổi, vui lòng tải lại.")).toBeTruthy();
  expect(screen.getByRole("dialog")).toBe(dialog);
  const sends = calls.filter((c) => c.path.endsWith("/send"));
  expect(sends.map((c) => c.body)).toEqual([{ confirmDroppedPackages: false }, { confirmDroppedPackages: true }]);
});

test("còn thay đổi chưa lưu: Sửa cơ cấu lưu nháp trước rồi chuyển trang, không hỏi rời trang", async () => {
  const router = renderEditor();
  await user.clear(screen.getByLabelText("Đơn giá G00001 (đ/suất)"));
  await user.type(screen.getByLabelText("Đơn giá G00001 (đ/suất)"), "36000");
  await user.click(screen.getByRole("link", { name: "Sửa cơ cấu gói G00001" }));
  expect(await screen.findByText("Trang cơ cấu gói")).toBeTruthy();
  expect(router.state.location.pathname).toBe("/supplier/price-lists/5/packages/11");
  expect(screen.queryByText("Rời trang")).toBeNull();
  const put = writes()[0];
  expect(put.method).toBe("PUT");
  expect(put.body).toMatchObject({ prices: [{ itemId: 11, unitPrice: 36000 }] });
});

test("không có thay đổi: Sửa cơ cấu chuyển trang ngay, không lưu", async () => {
  renderEditor();
  await user.click(screen.getByRole("link", { name: "Sửa cơ cấu gói G00001" }));
  expect(await screen.findByText("Trang cơ cấu gói")).toBeTruthy();
  expect(writes()).toEqual([]);
});

test("lưu nháp thất bại khi bấm Sửa cơ cấu: ở lại trang và hiện lỗi", async () => {
  vi.stubGlobal("fetch", vi.fn(async () => problem(409, "Trạng thái đã thay đổi, vui lòng tải lại.")));
  renderEditor();
  await user.type(screen.getByLabelText("Ghi chú"), "x");
  await user.click(screen.getByRole("link", { name: "Sửa cơ cấu gói G00001" }));
  expect(await screen.findByText("Trạng thái đã thay đổi, vui lòng tải lại.")).toBeTruthy();
  expect(screen.queryByText("Trang cơ cấu gói")).toBeNull();
});

test("đang bỏ gói: các nút Thêm gói, Lưu nháp, Gửi bị khóa", async () => {
  let release!: () => void;
  vi.stubGlobal("fetch", vi.fn((req: Request) => req.method === "DELETE"
    ? new Promise<Response>((r) => { release = () => r(json(DETAIL)); })
    : Promise.resolve(json([]))));
  renderEditor();
  await user.click(screen.getByRole("button", { name: "Bỏ gói G00001" }));
  await user.click(within(await screen.findByRole("dialog")).getByRole("button", { name: "Bỏ gói" }));
  await waitFor(() => expect(button("Thêm gói").disabled).toBe(true));
  expect(button("Lưu nháp").disabled).toBe(true);
  expect(button("Gửi").disabled).toBe(true);
  release();
  await waitFor(() => expect(button("Thêm gói").disabled).toBe(false));
});
