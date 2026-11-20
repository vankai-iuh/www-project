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

type ProblemDetail = { status?: number; detail?: string; title?: string; errors?: Record<string, string> } & Record<string, unknown>;

/**
 * Lỗi từ ProblemDetail của backend (0.3): message là câu thông báo của đặc tả; errors là câu theo từng trường
 * (lỗi kiểm dữ liệu); properties giữ thuộc tính thêm như registrationId (UC-01 ngoại lệ 4.4, 7.1).
 */
export class ApiError extends Error {
  readonly status?: number;
  readonly errors: Record<string, string>;
  readonly properties: Record<string, unknown>;

  constructor(problem: ProblemDetail | undefined) {
    super(problem?.detail ?? problem?.title ?? "Đã có lỗi xảy ra. Vui lòng thử lại.");
    this.status = problem?.status;
    this.errors = problem?.errors ?? {};
    this.properties = problem ?? {};
  }
}

export function toError(problem: unknown): ApiError {
  return new ApiError(problem as ProblemDetail | undefined);
}
