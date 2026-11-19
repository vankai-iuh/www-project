import { Navigate, Outlet } from "react-router";
import { type Role, useSession } from "@/lib/auth/session";

/** Chặn trang theo vai trò. Chưa đăng nhập hoặc hết phiên thì về /login; sai vai trò thì về trang chủ của mình. */
export function RequireRole({ role }: { role: Role }) {
  const { status, user } = useSession();
  if (status === "loading") return <p className="p-6">Đang tải…</p>;
  if (status === "anonymous" || !user) return <Navigate to="/login" replace />;
  if (!user.roles?.includes(role)) return <Navigate to="/" replace />;
  return <Outlet />;
}
