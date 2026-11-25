import { useCallback, useEffect, useMemo, useState } from "react";
import { api, toError } from "@/lib/api/client";
import { refreshAccessToken, setAccessToken } from "./token";
import { onSessionExpired } from "./session-expired";
import { SessionContext, type Me, type Session } from "./session";

async function fetchMe(): Promise<Me> {
  const { data, error } = await api.GET("/api/account/me");
  if (error || !data) throw toError(error);
  return data;
}

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [status, setStatus] = useState<Session["status"]>("loading");
  const [user, setUser] = useState<Me | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const endSession = useCallback((message: string | null) => {
    setAccessToken(null);
    setUser(null);
    setNotice(message);
    setStatus("anonymous");
  }, []);

  // Tải lại trang thì access token trong bộ nhớ mất; dùng cookie refresh token để khôi phục phiên.
  useEffect(() => {
    let cancelled = false;
    (async () => {
      const ok = await refreshAccessToken();
      const me = ok ? await fetchMe().catch(() => null) : null;
      if (cancelled) return;
      setUser(me);
      setStatus(me ? "authenticated" : "anonymous");
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  useEffect(
    () => onSessionExpired(() => endSession("Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại.")),
    [endSession],
  );

  const login = useCallback(async (email: string, password: string) => {
    const { data, error } = await api.POST("/api/account/auth/login", { body: { email, password } });
    if (error || !data?.accessToken) throw toError(error);
    setAccessToken(data.accessToken);
    const me = await fetchMe();
    setUser(me);
    setNotice(null);
    setStatus("authenticated");
    return me;
  }, []);

  const logout = useCallback(async () => {
    await api.POST("/api/account/auth/logout").catch(() => undefined);
    endSession("Bạn đã đăng xuất.");
  }, [endSession]);

  const value = useMemo(() => ({ status, user, notice, login, logout, setUser }), [status, user, notice, login, logout]);
  return <SessionContext.Provider value={value}>{children}</SessionContext.Provider>;
}
