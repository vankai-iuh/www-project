import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import type { EmployeeRow } from "../api/employees";
import { EmployeeList } from "./employee-list";

const user = userEvent.setup();
const json = (body: unknown) => new Response(JSON.stringify(body), { status: 200, headers: { "Content-Type": "application/json" } });
const problem = (status: number, detail: string) =>
  new Response(JSON.stringify({ status, detail }), { status, headers: { "Content-Type": "application/problem+json" } });

const row = (id: number, o: Partial<EmployeeRow> = {}): EmployeeRow => ({
  id, employeeCode: `NV00${id}`, fullName: `Nhân viên ${id}`, departmentId: 1, departmentName: "Kế toán", email: `nv${id}@anphat.vn`,
  phone: "0909123456", role: "EMPLOYEE", status: "ACTIVE", self: false, ...o,
} as EmployeeRow);
const DEPARTMENTS = [{ id: 1, name: "Kế toán" }, { id: 2, name: "Kho" }];

type Handler = (req: Request, url: URL) => Response | Promise<Response> | undefined;
let handler: Handler;

beforeEach(() => {
  handler = () => undefined;
  // Radix Select và DropdownMenu cần các API này, jsdom không có.
  Element.prototype.hasPointerCapture ??= () => false;
  Element.prototype.releasePointerCapture ??= () => undefined;
  Element.prototype.scrollIntoView ??= () => undefined;
  vi.stubGlobal("ResizeObserver", class { observe() {} unobserve() {} disconnect() {} });
  vi.stubGlobal("fetch", vi.fn(async (req: Request) => {
    const url = new URL(req.url);
    const custom = await handler(req, url);
    if (custom) return custom;
    if (url.pathname === "/api/company/departments") return json(DEPARTMENTS);
    if (url.pathname === "/api/company/employees") return json(url.searchParams.get("departmentId") === "2" ? [] : [row(1), row(2, { status: "PENDING_ACTIVATION" })]);
    return json({});
  }));
});
afterEach(() => vi.unstubAllGlobals());

const renderList = () =>
  render(<QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}><EmployeeList /></QueryClientProvider>);

test("lọc phòng ban không có ai: báo không có nhân viên phù hợp, không báo chưa có nhân viên", async () => {
  renderList();
  expect((await screen.findAllByText("Nhân viên 1")).length).toBeGreaterThan(0);
  await user.click(screen.getByLabelText("Phòng ban"));
  await user.click(await screen.findByRole("option", { name: "Kho" }));
  expect(await screen.findByText("Không có nhân viên phù hợp.")).toBeTruthy();
  expect(screen.queryByText("Chưa có nhân viên nào.")).toBeNull();
});

test("doanh nghiệp chưa có nhân viên: báo chưa có nhân viên nào", async () => {
  handler = (_req, url) => (url.pathname === "/api/company/employees" ? json([]) : undefined);
  renderList();
  expect(await screen.findByText("Chưa có nhân viên nào.")).toBeTruthy();
});

test("không tải được phòng ban: hiện lỗi kèm Thử lại", async () => {
  let fail = true;
  handler = (_req, url) => (url.pathname === "/api/company/departments" && fail ? problem(500, "Máy chủ đang bận.") : undefined);
  renderList();
  expect(await screen.findByText(/Không tải được danh sách phòng ban: Máy chủ đang bận\./)).toBeTruthy();
  fail = false;
  await user.click(screen.getByRole("button", { name: "Thử lại" }));
  await waitFor(() => expect(screen.queryByText(/Không tải được danh sách phòng ban/)).toBeNull());
});

test("gửi lại email đặt mật khẩu: đang gửi thì mục menu bị khóa, chỉ một yêu cầu", async () => {
  let release!: () => void;
  const resend = vi.fn();
  handler = (req, url) => {
    if (req.method !== "POST" || !url.pathname.endsWith("/resend-setup")) return undefined;
    resend();
    return new Promise<Response>((r) => { release = () => r(new Response(null, { status: 204 })); });
  };
  renderList();
  const [menu] = await screen.findAllByRole("button", { name: "Thao tác của Nhân viên 2" });
  await user.click(menu);
  await user.click(await screen.findByRole("menuitem", { name: "Gửi lại email đặt mật khẩu" }));
  await waitFor(() => expect(resend).toHaveBeenCalledTimes(1));

  await user.click(menu);
  const pending = await screen.findByRole("menuitem", { name: "Đang gửi lại email…" });
  expect(pending.getAttribute("aria-disabled")).toBe("true");
  await user.click(pending);
  expect(resend).toHaveBeenCalledTimes(1);
  release();
});
