import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { createMemoryRouter, RouterProvider } from "react-router";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import { ApiError } from "@/lib/api/client";
import { PackageEditor } from "./package-editor";
import type { PackageFormValues } from "../package-schema";

const user = userEvent.setup();
const json = (body: unknown) => new Response(JSON.stringify(body), { status: 200, headers: { "Content-Type": "application/json" } });
const category = { id: 1, code: "MAN", name: "Món mặn", status: "ACTIVE" };
const item = (id: number, displayName: string, status = "ACTIVE") => ({ id, dishCategoryId: 1, categoryName: "Món mặn", displayName, status });

beforeEach(() => {
  vi.stubGlobal("ResizeObserver", class { observe() {} unobserve() {} disconnect() {} });
  vi.stubGlobal("fetch", vi.fn(async (req: Request) => {
    const { pathname } = new URL(req.url);
    if (pathname === "/api/menu/dish-categories") return json([category]);
    if (pathname === "/api/menu/structure-items") return json([item(10, "Món mặn 1"), item(11, "Món mặn 2"), item(12, "Món mặn 3"), item(13, "Món mặn 4", "INACTIVE")]);
    return json([]);
  }));
});
afterEach(() => vi.unstubAllGlobals());

const saved: PackageFormValues = {
  code: "G01", name: "Suất thường",
  portions: [
    { name: "Phần mặn", groups: [{ dishCategoryId: 1, role: "MAIN", selectionQuantity: 1, structureItemIds: [10, 11], savedItemCount: 2 }] },
    { name: "Phần chay", groups: [{ dishCategoryId: 1, role: "MAIN", selectionQuantity: 1, structureItemIds: [] }] },
  ],
};

function renderEditor(onSubmit = vi.fn().mockResolvedValue(undefined), values = saved) {
  const router = createMemoryRouter([{ path: "/", element: <PackageEditor defaultValues={values} onSubmit={onSubmit} /> }]);
  render(<QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}><RouterProvider router={router} /></QueryClientProvider>);
  return onSubmit;
}

test("cơ cấu món đã chọn ở phần khác bị khóa kèm tên phần; ngừng dùng không hiện khi gói chưa có", async () => {
  renderEditor();
  const second = await screen.findByRole("group", { name: "Phần 2, nhóm 1" });
  const locked = second.querySelector('button[role="checkbox"][disabled]');
  expect(locked).toBeTruthy();
  expect(second.textContent).toContain("Món mặn 1 (đã dùng ở Phần mặn)");
  expect(second.textContent).not.toContain("Món mặn 4");
});

test("sửa gói đã lưu, thêm cơ cấu món làm đổi nghĩa: hiện khung 9a, Giữ đóng khung", async () => {
  renderEditor();
  const first = await screen.findByRole("group", { name: "Phần 1, nhóm 1" });
  expect(first.textContent).not.toContain("đổi từ");
  await user.click(first.querySelectorAll('button[role="checkbox"]')[2]);
  // k từ 2 lên 3, n = 1: cùng nghĩa "Chọn 1 trong ...", đổi n = 2 mới thành "Chọn 2 trong 3" so với "Đi kèm cả 2"
  await user.clear(screen.getAllByLabelText("Số lượng chọn")[0]);
  await user.type(screen.getAllByLabelText("Số lượng chọn")[0], "2");
  expect(await screen.findByText("Số lượng chọn 2: đổi từ Đi kèm cả 2 thành Chọn 2 trong 3")).toBeTruthy();
  await user.click(screen.getByRole("button", { name: "Giữ" }));
  expect(screen.queryByText(/đổi từ/)).toBeNull();
});

test("lưu thiếu Món chính: câu 12.1 dưới phần, không gọi onSubmit", async () => {
  const side: PackageFormValues = { ...saved, portions: [{ name: "Phần mặn", groups: [{ ...saved.portions[0].groups[0], role: "SIDE" }] }] };
  const onSubmit = renderEditor(undefined, side);
  await user.click(await screen.findByRole("button", { name: "Lưu" }));
  expect(await screen.findByText("Mỗi phần cần đúng một nhóm Món chính.")).toBeTruthy();
  expect(onSubmit).not.toHaveBeenCalled();
});

test("lỗi 400 theo đường dẫn gắn đúng ô của phần, nhóm", async () => {
  const onSubmit = vi.fn().mockRejectedValue(new ApiError({
    status: 400, detail: "x",
    errors: { "portions[0].groups[0].selectionQuantity": "Số lượng chọn phải từ 1 tới số cơ cấu món của nhóm.", code: "Mã gói đã tồn tại." },
  }));
  renderEditor(onSubmit, { ...saved, portions: [saved.portions[0]] });
  await user.click(await screen.findByRole("button", { name: "Lưu" }));
  const group = await screen.findByRole("group", { name: "Phần 1, nhóm 1" });
  expect(await vi.waitFor(() => group.textContent)).toContain("Số lượng chọn phải từ 1 tới số cơ cấu món của nhóm.");
  expect(screen.getByText("Mã gói đã tồn tại.")).toBeTruthy();
});
