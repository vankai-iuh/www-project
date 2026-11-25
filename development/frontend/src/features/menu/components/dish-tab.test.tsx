import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import type { Dish } from "../api/dishes";
import { DishTab } from "./dish-tab";

const user = userEvent.setup();
const dish: Dish = { id: 5, code: "M00001", name: "Gà kho gừng", description: "", hasImage: false, status: "ACTIVE", categories: [] };
const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json" } });
let handle: (req: Request) => Response;

beforeEach(() => {
  vi.stubGlobal("ResizeObserver", class { observe() {} unobserve() {} disconnect() {} });
  vi.stubGlobal("fetch", vi.fn(async (req: Request) => {
    const { pathname } = new URL(req.url);
    if (pathname === "/api/menu/dish-categories") return json([]);
    if (pathname === "/api/menu/dishes" && req.method === "GET") return json([dish]);
    return handle(req);
  }));
});
afterEach(() => vi.unstubAllGlobals());

const renderTab = () => render(<QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}><DishTab /></QueryClientProvider>);
const openDelete = async () => {
  await user.click(await screen.findByRole("button", { name: "Xóa món Gà kho gừng" }));
  await user.click(screen.getByRole("button", { name: "Xóa" }));
};

test("xóa bị chặn 409: câu 3d.2.1, nút Xóa khóa, có nút Ngừng sử dụng", async () => {
  const detail = "Món đã được dùng trong thực đơn tuần nên không xóa được. Bạn có thể chọn Ngừng sử dụng.";
  handle = () => json({ status: 409, detail }, 409);
  renderTab();
  await openDelete();
  expect(await screen.findByText(detail)).toBeTruthy();
  expect((screen.getByRole("button", { name: "Xóa" }) as HTMLButtonElement).disabled).toBe(true);
  expect(screen.getAllByRole("button", { name: "Ngừng sử dụng" }).length).toBeGreaterThan(0);
});

test("xóa lỗi 404: chỉ hiện câu lỗi, nút Xóa không khóa", async () => {
  handle = () => json({ status: 404, detail: "Không tìm thấy món." }, 404);
  renderTab();
  await openDelete();
  expect(await screen.findByText("Không tìm thấy món.")).toBeTruthy();
  expect((screen.getByRole("button", { name: "Xóa" }) as HTMLButtonElement).disabled).toBe(false);
});

test("ngừng sử dụng có chỗ đang dùng: hiện hộp Các chỗ đang dùng món", async () => {
  handle = () => json({
    dish: { ...dish, status: "INACTIVE" },
    usage: { cells: [{ serviceDate: "2026-11-25", mealTypeName: "Trưa", packageCode: "G01", structureItemName: "Món mặn 1" }], defaults: [] },
  });
  renderTab();
  await user.click(await screen.findByRole("button", { name: "Ngừng sử dụng món Gà kho gừng" }));
  expect(await screen.findByText("Các chỗ đang dùng món")).toBeTruthy();
  expect(screen.getByText("Món Gà kho gừng đã ngừng sử dụng nhưng vẫn còn ở các chỗ sau. Vui lòng đổi món ở các chỗ này.")).toBeTruthy();
  expect(screen.getByText(/gói G01, Món mặn 1/)).toBeTruthy();
});
