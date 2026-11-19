import { Link, Navigate, useNavigate } from "react-router";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { LoginForm } from "@/features/account/components/login-form";
import { homePath, useSession } from "@/lib/auth/session";

/** UC-03 Đăng nhập. Trang công khai nền đen, biểu mẫu trong thẻ trắng (he-thong-giao-dien.md mục 5). */
export default function LoginPage() {
  const session = useSession();
  const navigate = useNavigate();
  if (session.status === "authenticated") return <Navigate to={homePath(session.user?.roles)} replace />;

  return (
    <main className="flex min-h-svh items-center justify-center bg-surface-dark px-4 py-10">
      <Card className="w-full max-w-sm">
        <CardHeader>
          <CardTitle>
            <h1 className="text-[1.375rem] leading-7 font-semibold">Đăng nhập</h1>
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          {session.notice && (
            <p role="status" className="rounded-lg bg-status-info-bg px-3.5 py-3 text-[0.9375rem] text-status-info">
              {session.notice}
            </p>
          )}
          <LoginForm
            onSubmit={async ({ email, password }) => {
              const me = await session.login(email, password);
              navigate(homePath(me.roles), { replace: true });
            }}
          />
          <Link to="/forgot-password" className="inline-block text-[0.9375rem] text-status-info underline-offset-4 hover:underline">
            Quên mật khẩu
          </Link>
        </CardContent>
      </Card>
    </main>
  );
}
