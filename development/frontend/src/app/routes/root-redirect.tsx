import { Navigate } from "react-router";
import { homePath, useSession } from "@/lib/auth/session";
import { HomePage } from "./public/portal-pages";

/** Khách mở "/" thấy trang chủ giới thiệu (design/ui/cong-thong-tin-khach.md mục 1); đã đăng nhập thì về trang chủ theo vai trò. */
export function RootRedirect() {
  const { status, user } = useSession();
  if (status === "loading") return <p className="p-6">Đang tải…</p>;
  return status === "authenticated" ? <Navigate to={homePath(user?.roles)} replace /> : <HomePage />;
}
