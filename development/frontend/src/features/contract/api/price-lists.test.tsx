import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { renderHook, waitFor } from "@testing-library/react";
import { afterEach, expect, test, vi } from "vitest";
import { usePriceList, useSendPriceList, type PriceListDetail } from "./price-lists";

afterEach(() => vi.unstubAllGlobals());

const json = (body: unknown) => new Response(JSON.stringify(body), { status: 200, headers: { "Content-Type": "application/json" } });
const problem = (status: number, detail: string) =>
  new Response(JSON.stringify({ status, detail }), { status, headers: { "Content-Type": "application/problem+json" } });

test("409 khi gửi: chi tiết bảng giá được tải lại để thấy trạng thái thật", async () => {
  let status: PriceListDetail["status"] = "DRAFT";
  const gets = vi.fn();
  vi.stubGlobal("fetch", vi.fn(async (req: Request) => {
    const { pathname } = new URL(req.url);
    if (req.method === "GET" && pathname === "/api/supplier/price-lists/5") { gets(); return json({ id: 5, status }); }
    if (req.method === "POST" && pathname === "/api/supplier/price-lists/5/send") return problem(409, "Trạng thái đã thay đổi, vui lòng tải lại.");
    return json([]);
  }));
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  const wrapper = ({ children }: { children: React.ReactNode }) => <QueryClientProvider client={qc}>{children}</QueryClientProvider>;
  const { result } = renderHook(() => ({ detail: usePriceList("supplier", 5), send: useSendPriceList(5) }), { wrapper });
  await waitFor(() => expect(result.current.detail.data?.status).toBe("DRAFT"));

  status = "PENDING"; // phía khác đã gửi trước
  result.current.send.mutate(false);
  await waitFor(() => expect(result.current.send.error?.message).toBe("Trạng thái đã thay đổi, vui lòng tải lại."));
  await waitFor(() => expect(result.current.detail.data?.status).toBe("PENDING"));
  expect(gets).toHaveBeenCalledTimes(2);
});
