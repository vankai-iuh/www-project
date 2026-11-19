// Access token chỉ giữ trong bộ nhớ, không lưu localStorage (ADR-004). Refresh token nằm trong cookie HttpOnly.
let accessToken: string | null = null;
let refreshing: Promise<boolean> | null = null;

export function getAccessToken() {
  return accessToken;
}

export function setAccessToken(token: string | null) {
  accessToken = token;
}

async function callRefresh(): Promise<boolean> {
  const res = await fetch("/api/account/auth/refresh", { method: "POST", credentials: "same-origin" });
  if (!res.ok) {
    accessToken = null;
    return false;
  }
  accessToken = ((await res.json()) as { accessToken: string }).accessToken;
  return true;
}

/**
 * Làm mới access token. Nhiều yêu cầu cùng gặp 401 trong một tab dùng chung một lần làm mới;
 * giữa các tab dùng navigator.locks, vì refresh token xoay vòng nên hai lần làm mới cùng lúc
 * với cùng cookie thì lần sau bị từ chối (ADR-004, mục Làm mới token đồng thời).
 */
export function refreshAccessToken(): Promise<boolean> {
  if (!refreshing) {
    const run = () => callRefresh().catch(() => false);
    const locked = typeof navigator !== "undefined" && navigator.locks
      ? navigator.locks.request("refresh-token", run)
      : run();
    refreshing = locked.finally(() => {
      refreshing = null;
    });
  }
  return refreshing;
}
