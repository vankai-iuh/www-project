import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { renderHook, waitFor } from "@testing-library/react";
import { afterEach, expect, test, vi } from "vitest";
import { openBusinessLicense, useRejectSupplier } from "./supplier-verification";

afterEach(() => vi.unstubAllGlobals());

const stubFetch = (res: () => Response) => vi.stubGlobal("fetch", vi.fn(async () => res()));
const problem = (status: number, detail: string) =>
  new Response(JSON.stringify({ status, detail }), { status, headers: { "Content-Type": "application/problem+json" } });

function fakeTab() {
  const tab = { opener: {} as unknown, close: vi.fn(), location: { href: "" } };
  vi.stubGlobal("open", vi.fn(() => tab));
  return tab;
}

test("409 khi từ chối: lỗi mang đúng câu NFR-14", async () => {
  stubFetch(() => problem(409, "Trạng thái đã thay đổi, vui lòng tải lại."));
  const wrapper = ({ children }: { children: React.ReactNode }) => (
    <QueryClientProvider client={new QueryClient()}>{children}</QueryClientProvider>
  );
  const { result } = renderHook(() => useRejectSupplier(7), { wrapper });
  result.current.mutate({ submissionId: 31, reason: "x" });
  await waitFor(() => expect(result.current.error?.message).toBe("Trạng thái đã thay đổi, vui lòng tải lại."));
});

test("openFile: PDF thì mở trong tab đã mở sẵn và bỏ opener", async () => {
  const tab = fakeTab();
  URL.createObjectURL = vi.fn(() => "blob:abc");
  stubFetch(() => new Response("%PDF", { headers: { "Content-Type": "application/pdf" } }));
  await openBusinessLicense(7, 31);
  expect(tab.location.href).toBe("blob:abc");
  expect(tab.opener).toBeNull();
});

test("openFile: kiểu không cho phép (HTML) thì đóng tab, tải xuống, không mở", async () => {
  const tab = fakeTab();
  URL.createObjectURL = vi.fn(() => "blob:abc");
  const click = vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => undefined);
  stubFetch(() => new Response("<script>1</script>", { headers: { "Content-Type": "text/html" } }));
  await openBusinessLicense(7, 31);
  expect(tab.location.href).toBe("");
  expect(tab.close).toHaveBeenCalled();
  expect(click).toHaveBeenCalled();
});

test("openFile: 404 thì đóng tab trống và ném câu 'Không tìm thấy file.'", async () => {
  const tab = fakeTab();
  stubFetch(() => problem(404, "Không tìm thấy file."));
  await expect(openBusinessLicense(7, 31)).rejects.toThrow("Không tìm thấy file.");
  expect(tab.close).toHaveBeenCalled();
});
