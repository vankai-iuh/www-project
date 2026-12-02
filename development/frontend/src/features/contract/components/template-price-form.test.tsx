import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { createMemoryRouter, RouterProvider } from "react-router";
import { afterEach, expect, test, vi } from "vitest";
import type { TemplatePriceRow } from "../api/price-lists";
import { TemplatePriceForm } from "./template-price-form";

afterEach(() => vi.unstubAllGlobals());

const user = userEvent.setup();
const json = (body: unknown) => new Response(JSON.stringify(body), { status: 200, headers: { "Content-Type": "application/json" } });
const row = (packageId: number, samplePrice: number | null): TemplatePriceRow =>
  ({ packageId, code: `G0000${packageId}`, name: `Gói ${packageId}`, status: "ACTIVE", portions: [], samplePrice, included: samplePrice !== null });
const value = (label: string) => (screen.getByLabelText(label) as HTMLInputElement).value;

test("danh sách tải lại đổi thứ tự và thêm gói: ô đã nhập vẫn khớp đúng gói", async () => {
  let rows = [row(1, 35000), row(2, null)];
  vi.stubGlobal("ResizeObserver", class { observe() {} unobserve() {} disconnect() {} });
  vi.stubGlobal("fetch", vi.fn(async () => json(rows)));
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  const router = createMemoryRouter([{ path: "/", element: <TemplatePriceForm /> }]);
  render(<QueryClientProvider client={qc}><RouterProvider router={router} /></QueryClientProvider>);

  await user.click(await screen.findByRole("checkbox", { name: "Đưa gói G00002 vào bảng giá mẫu" }));
  await user.type(screen.getByLabelText("Giá mẫu G00002 (đ/suất)"), "40000");

  rows = [row(3, 50000), row(2, null), row(1, 35000)];
  await qc.invalidateQueries({ queryKey: ["template-prices"] });
  expect(await screen.findByLabelText("Giá mẫu G00003 (đ/suất)")).toBeTruthy();

  expect(value("Giá mẫu G00002 (đ/suất)")).toBe("40.000");
  expect(value("Giá mẫu G00001 (đ/suất)")).toBe("35.000");
  expect(value("Giá mẫu G00003 (đ/suất)")).toBe("50.000");
  expect(screen.getByLabelText("Giá mẫu G00001 (đ/suất)").getAttribute("maxlength")).toBe("10");
});
