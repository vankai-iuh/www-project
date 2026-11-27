import { useEffect, useRef } from "react";
import { Link, useNavigate, useSearchParams } from "react-router";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { useActivate } from "@/features/account/api/registration";
import { ResendActivationButton } from "@/features/account/components/resend-activation-button";
import { ApiError } from "@/lib/api/client";
import { PublicShell, PublicTitle } from "./public-shell";

/** UC-01 bước 6, 7 và ngoại lệ 7.1, 7.2 (design/ui/UC-01-dang-ky-doanh-nghiep.md). */
export default function ActivatePage() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const activate = useActivate();
  const started = useRef(false);
  const token = params.get("token") ?? "";

  useEffect(() => {
    // Token dùng một lần: chạy đúng một lần dù StrictMode gọi effect hai lần khi phát triển.
    if (started.current) return;
    started.current = true;
    activate.mutate(token, {
      onSuccess: (res) => navigate("/login", { replace: true, state: { notice: res.message } }),
    });
  }, [activate, navigate, token]);

  const error = activate.error instanceof ApiError ? activate.error : null;
  const registrationId = error?.properties.registrationId;

  return (
    <PublicShell>
      <Card>
        <CardHeader>
          <CardTitle>
            <PublicTitle>Kích hoạt tài khoản</PublicTitle>
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          {!activate.error && <p role="status">Đang kích hoạt…</p>}
          {activate.error && (
            <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">
              {activate.error.message}
            </p>
          )}
          {typeof registrationId === "number" && (
            <ResendActivationButton registrationId={registrationId} variant="default" className="w-full" />
          )}
          {activate.error && (
            <Link to="/register" className="inline-block text-[0.9375rem] text-status-info underline-offset-4 hover:underline">
              Về trang đăng ký
            </Link>
          )}
        </CardContent>
      </Card>
    </PublicShell>
  );
}
