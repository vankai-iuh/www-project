import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import type { PackageOptions } from "../api/menu-setup";
import { ServingMenuForm } from "./serving-menu-form";

const user = userEvent.setup();
const requests: Request[] = [];
const options: PackageOptions = {
  shift: { id: 1, mealTypeName: "Trưa", contractId: 1, contractNo: "HĐ-2026-0001", allowedWeekdays: ["MON"] },
  packages: [{
    code: "G00003", name: "Suất chay", currentPrice: 40000, effectiveFrom: "2026-12-07",
    portions: [{ name: "Phần chay", groups: [{
      categoryId: 2, categoryName: "Món chay", role: "MAIN", selectionQuantity: 1,
      items: [
        { structureItemId: 11, displayName: "Món chay 1", defaultDishId: null, dishOptions: [{ id: 5, code: "M00005", name: "Đậu hũ sốt cà" }] },
        { structureItemId: 12, displayName: "Món chay 2", defaultDishId: null, dishOptions: [] },
      ],
    }] }],
  }],
};

beforeEach(() => {
  requests.length = 0;
  // Radix Select cần các API con trỏ mà jsdom không có.
  Object.assign(Element.prototype, { hasPointerCapture: () => false, releasePointerCapture: () => undefined, scrollIntoView: () => undefined });
  vi.stubGlobal("ResizeObserver", class { observe() {} unobserve() {} disconnect() {} });
  vi.stubGlobal("fetch", vi.fn(async (req: Request) => {
    requests.push(req);
    return new Response(JSON.stringify({ message: "Đã lưu thực đơn phục vụ Suất chay." }), { status: 201, headers: { "Content-Type": "application/json" } });
  }));
});
afterEach(() => vi.unstubAllGlobals());

test("không chọn món mặc định cho các dòng vẫn lưu được", async () => {
  render(
    <QueryClientProvider client={new QueryClient()}>
      <MemoryRouter><ServingMenuForm mode="create" options={options} /></MemoryRouter>
    </QueryClientProvider>,
  );
  await user.click(screen.getByRole("combobox", { name: "Gói" }));
  await user.click(await screen.findByRole("option", { name: /G00003 Suất chay/ }));
  await user.click(screen.getByRole("checkbox", { name: "Thứ Hai" }));
  await user.click(screen.getByRole("button", { name: "Lưu" }));
  await vi.waitFor(() => expect(requests).toHaveLength(1));
  expect(await requests[0].json()).toEqual({ packageCode: "G00003", name: "Suất chay", weekdays: ["MON"], defaults: [] });
});
