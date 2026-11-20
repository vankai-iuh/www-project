import { useSearchParams } from "react-router";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { SetPasswordForm } from "@/features/account/components/set-password-form";
import { PublicShell, PublicTitle } from "./public-shell";

/** UC-04 bước 5: nhân viên đặt mật khẩu bằng link trong email (design/ui/dot-4-hop-tac-nhan-vien.md mục 5.3). */
export default function SetPasswordPage() {
  const token = useSearchParams()[0].get("token") ?? "";
  return (
    <PublicShell>
      <Card>
        <CardHeader><CardTitle><PublicTitle>Đặt mật khẩu</PublicTitle></CardTitle></CardHeader>
        <CardContent><SetPasswordForm token={token} /></CardContent>
      </Card>
    </PublicShell>
  );
}
