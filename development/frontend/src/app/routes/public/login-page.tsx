import { Link, Navigate, useNavigate } from "react-router";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { LoginForm } from "@/features/account/components/login-form";
import { homePath, useSession } from "@/lib/auth/session";

/** UC-03 Đăng nhập. Đã đăng nhập thì chuyển thẳng tới trang chủ theo vai trò. */
export default function LoginPage() {
  const session = useSession();
  const navigate = useNavigate();
  if (session.status === "authenticated") return <Navigate to={homePath(session.user?.roles)} replace />;

  return (
    <main className="flex min-h-svh items-center justify-center p-6">
      <Card className="w-full max-w-sm">
        <CardHeader>
          <CardTitle>
            <h1>Đăng nhập</h1>
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          {session.notice && <p role="status" className="text-sm text-muted-foreground">{session.notice}</p>}
          <LoginForm
            onSubmit={async ({ email, password }) => {
              const me = await session.login(email, password);
              navigate(homePath(me.roles), { replace: true });
            }}
          />
          <Link to="/forgot-password" className="text-sm underline">Quên mật khẩu</Link>
        </CardContent>
      </Card>
    </main>
  );
}
