import { useSearchParams } from "react-router";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { ForgotPasswordForm, ResetPasswordForm } from "@/features/account/components/password-reset-forms";
import { PublicShell, PublicTitle } from "./public-shell";

/** UC-41 luồng 1a.1, 1a.2 (design/ui/dot-9-tai-khoan-thong-bao.md mục 3). */
export function ForgotPasswordPage() {
  return (
    <PublicShell>
      <Card>
        <CardHeader><CardTitle><PublicTitle>Quên mật khẩu</PublicTitle></CardTitle></CardHeader>
        <CardContent><ForgotPasswordForm /></CardContent>
      </Card>
    </PublicShell>
  );
}

/** UC-41 luồng 1a.3, 1a.4. */
export function ResetPasswordPage() {
  const token = useSearchParams()[0].get("token") ?? "";
  return (
    <PublicShell>
      <Card>
        <CardHeader><CardTitle><PublicTitle>Đặt lại mật khẩu</PublicTitle></CardTitle></CardHeader>
        <CardContent><ResetPasswordForm token={token} /></CardContent>
      </Card>
    </PublicShell>
  );
}
