import createClient from "openapi-fetch";
import type { paths } from "./schema";
import { getAccessToken, refreshAccessToken } from "@/lib/auth/token";
import { emitSessionExpired } from "@/lib/auth/session-expired";

const AUTH_PATH = "/api/account/auth/";

/**
 * fetch có gắn access token. Gặp 401 ở API nghiệp vụ thì làm mới token một lần rồi gửi lại;
 * làm mới thất bại thì báo hết phiên (UC-03 luồng 5b).
 */
export async function authFetch(request: Request): Promise<Response> {
  const retry = request.clone();
  const send = (req: Request) => {
    const token = getAccessToken();
    if (token) req.headers.set("Authorization", `Bearer ${token}`);
    return fetch(req);
  };
  const res = await send(request);
  if (res.status !== 401 || new URL(request.url).pathname.startsWith(AUTH_PATH)) return res;
  if (await refreshAccessToken()) return send(retry);
  emitSessionExpired();
  return res;
}

// Đường dẫn trong OpenAPI đã có tiền tố /api, nên baseUrl là origin hiện tại (qua proxy của Vite khi phát triển).
export const api = createClient<paths>({ baseUrl: globalThis.location?.origin ?? "", fetch: authFetch });

/** Chuyển lỗi ProblemDetail của backend (0.3) thành Error có câu thông báo. */
export function toError(problem: unknown): Error {
  const p = problem as { detail?: string; title?: string } | undefined;
  return new Error(p?.detail ?? p?.title ?? "Đã có lỗi xảy ra. Vui lòng thử lại.");
}
