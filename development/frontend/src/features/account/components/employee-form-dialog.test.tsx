import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import { EmployeeFormDialog } from "./employee-form-dialog";

const user = userEvent.setup();
const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json" } });
let release!: (r: Response) => void;

beforeEach(() => {
  vi.stubGlobal("ResizeObserver", class { observe() {} unobserve() {} disconnect() {} });
  vi.stubGlobal("fetch", vi.fn((req: Request) => (req.method === "POST"
    ? new Promise<Response>((r) => { release = r; })
    : Promise.resolve(json([])))));
});
afterEach(() => vi.unstubAllGlobals());

async function fillAndSave(onClose: () => void) {
  render(<QueryClientProvider client={new QueryClient()}><EmployeeFormDialog onClose={onClose} /></QueryClientProvider>);
  await user.type(screen.getByLabelText("Mã NV"), "NV010");
  await user.type(screen.getByLabelText("Họ tên"), "Phạm Thị D");
  await user.type(screen.getByLabelText("Phòng ban"), "Kế toán");
  await user.type(screen.getByLabelText("Email"), "d@anphat.vn");
  await user.type(screen.getByLabelText("Số điện thoại"), "0909123456");
  await user.click(screen.getByRole("button", { name: "Lưu" }));
  await screen.findByRole("button", { name: "Đang lưu…" });
}

test("đang lưu: nút Hủy bị khóa, Esc không đóng hộp thoại; lưu xong mới đóng", async () => {
  const onClose = vi.fn();
  await fillAndSave(onClose);
  expect((screen.getByRole("button", { name: "Hủy" }) as HTMLButtonElement).disabled).toBe(true);
  await user.keyboard("{Escape}");
  expect(onClose).not.toHaveBeenCalled();

  release(json({ employee: {}, message: "Đã thêm nhân viên." }));
  await waitFor(() => expect(onClose).toHaveBeenCalledTimes(1));
});

test("lưu lỗi trùng không gắn trường: giữ hộp thoại và dữ liệu, hiện câu lỗi", async () => {
  const onClose = vi.fn();
  await fillAndSave(onClose);
  release(new Response(JSON.stringify({ status: 409, detail: "Email đã được dùng." }), { status: 409, headers: { "Content-Type": "application/problem+json" } }));
  expect(await screen.findByText("Email đã được dùng.")).toBeTruthy();
  expect((screen.getByLabelText("Mã NV") as HTMLInputElement).value).toBe("NV010");
  expect(onClose).not.toHaveBeenCalled();
  expect((screen.getByRole("button", { name: "Hủy" }) as HTMLButtonElement).disabled).toBe(false);
});
