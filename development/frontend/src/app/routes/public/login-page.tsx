import { Link, Navigate, useLocation, useNavigate } from "react-router";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { LoginForm } from "@/features/account/components/login-form";
import { homePath, useSession } from "@/lib/auth/session";
import { PublicShell, PublicTitle } from "./public-shell";

/**
 * UC-03 Đăng nhập. Câu thông báo ở đầu thẻ: sau đăng xuất, hết phiên (từ phiên) hoặc sau kích hoạt
 * (UC-01 bước 7, truyền qua state của điều hướng).
 */
export default function LoginPage() {
  const session = useSession();
  const navigate = useNavigate();
  const location = useLocation();
  if (session.status === "authenticated") return <Navigate to={homePath(session.user?.roles)} replace />;
  const notice = (location.state as { notice?: string } | null)?.notice ?? session.notice;

  return (
    <PublicShell>
      <Card>
        <CardHeader>
          <CardTitle>
            <PublicTitle>Đăng nhập</PublicTitle>
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          {notice && (
            <p role="status" className="rounded-lg bg-status-info-bg px-3.5 py-3 text-[0.9375rem] text-status-info">
              {notice}
            </p>
          )}
          <LoginForm
            onSubmit={async ({ email, password }) => {
              const me = await session.login(email, password);
              navigate(homePath(me.roles), { replace: true });
            }}
          />
          <div className="flex flex-wrap justify-between gap-2 text-[0.9375rem]">
            <Link to="/forgot-password" className="font-medium text-brand-primary underline-offset-4 hover:underline">Quên mật khẩu</Link>
            <Link to="/register" className="font-medium text-brand-primary underline-offset-4 hover:underline">Đăng ký</Link>
          </div>
        </CardContent>
      </Card>
    </PublicShell>
  );
}
