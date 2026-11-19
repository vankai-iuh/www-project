import createClient, { type Middleware } from "openapi-fetch";
import type { paths } from "./schema";
import { getAccessToken } from "@/lib/auth/token";

const auth: Middleware = {
  onRequest({ request }) {
    const token = getAccessToken();
    if (token) request.headers.set("Authorization", `Bearer ${token}`);
    return request;
  },
};

// Đường dẫn trong OpenAPI đã có tiền tố /api, nên baseUrl là origin hiện tại (qua proxy của Vite khi phát triển).
export const api = createClient<paths>({ baseUrl: globalThis.location?.origin ?? "" });
api.use(auth);

/** Chuyển lỗi ProblemDetail của backend (0.3) thành Error có câu thông báo. */
export function toError(problem: unknown): Error {
  const p = problem as { detail?: string; title?: string } | undefined;
  return new Error(p?.detail ?? p?.title ?? "Đã có lỗi xảy ra. Vui lòng thử lại.");
}
