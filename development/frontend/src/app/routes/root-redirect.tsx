import { Navigate } from "react-router";
import { homePath, useSession } from "@/lib/auth/session";

export function RootRedirect() {
  const { status, user } = useSession();
  if (status === "loading") return <p className="p-6">Đang tải…</p>;
  return <Navigate to={status === "authenticated" ? homePath(user?.roles) : "/login"} replace />;
}
