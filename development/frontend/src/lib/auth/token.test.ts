import { afterEach, expect, test, vi } from "vitest";
import { getAccessToken, refreshAccessToken, setAccessToken } from "./token";
import { authFetch } from "@/lib/api/client";
import { onSessionExpired } from "./session-expired";
import { homePath } from "./session";

const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status });

afterEach(() => {
  vi.unstubAllGlobals();
  setAccessToken(null);
});

test("nhiều yêu cầu cùng làm mới thì chỉ gọi /refresh một lần", async () => {
  const fetchMock = vi.fn(async () => json({ accessToken: "new" }));
  vi.stubGlobal("fetch", fetchMock);
  const results = await Promise.all([refreshAccessToken(), refreshAccessToken(), refreshAccessToken()]);
  expect(results).toEqual([true, true, true]);
  expect(fetchMock).toHaveBeenCalledTimes(1);
  expect(getAccessToken()).toBe("new");
});

test("gặp 401 thì làm mới rồi gửi lại với token mới", async () => {
  setAccessToken("old");
  const seen: (string | null)[] = [];
  vi.stubGlobal("fetch", vi.fn(async (input: RequestInfo) => {
    if (typeof input === "string") return json({ accessToken: "new" }); // /refresh gọi bằng đường dẫn tương đối
    seen.push((input as Request).headers.get("Authorization"));
    return seen.length === 1 ? json({}, 401) : json({ ok: true });
  }));
  const res = await authFetch(new Request("http://localhost/api/account/me"));
  expect(res.status).toBe(200);
  expect(seen).toEqual(["Bearer old", "Bearer new"]);
});

test("làm mới thất bại thì báo hết phiên (UC-03 5b)", async () => {
  vi.stubGlobal("fetch", vi.fn(async () => json({}, 401)));
  const expired = vi.fn();
  const off = onSessionExpired(expired);
  const res = await authFetch(new Request("http://localhost/api/account/me"));
  off();
  expect(res.status).toBe(401);
  expect(expired).toHaveBeenCalledTimes(1);
});

test("trang chủ theo vai trò; Admin doanh nghiệp vào trang quản lý dù có cả EMPLOYEE", () => {
  expect(homePath(["COMPANY_ADMIN", "EMPLOYEE"])).toBe("/company");
  expect(homePath(["EMPLOYEE"])).toBe("/employee/menu");
  expect(homePath(["SUPPLIER_ADMIN"])).toBe("/supplier");
  expect(homePath(["PLATFORM_ADMIN"])).toBe("/admin");
});
