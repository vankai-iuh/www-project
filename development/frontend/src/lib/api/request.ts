import { authFetch, toError } from "./client";

/**
 * Gọi API chưa có trong schema.d.ts (đợt 5, theo design/ui/dot-5-bang-gia-hop-dong.md mục 9).
 * TODO gen:api: sau khi chạy `npm run gen:api` có thể chuyển sang `api` có kiểu; hàm này vẫn dùng được.
 */
export async function request<T>(method: "GET" | "POST" | "PUT" | "DELETE", url: string, body?: unknown): Promise<T> {
  const res = await authFetch(new Request(new URL(url, globalThis.location.origin), {
    method,
    headers: body === undefined ? undefined : { "Content-Type": "application/json" },
    body: body === undefined ? undefined : JSON.stringify(body),
  }));
  if (!res.ok) throw toError(await res.json().catch(() => ({ status: res.status })));
  return (res.status === 204 ? undefined : await res.json()) as T;
}
