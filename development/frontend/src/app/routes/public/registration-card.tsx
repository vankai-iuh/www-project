import { useState } from "react";
import { Link } from "react-router";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { useResendActivation } from "@/features/account/api/registration";
import type { SubmitProblem } from "@/features/account/registration-schema";
import { PublicShell, PublicTitle } from "./public-shell";

const RESENT = "Đã gửi lại email kích hoạt.";

type Done = { message?: string; registrationId?: number };

/**
 * Khung trang đăng ký dùng chung UC-01, UC-02: thẻ, tiêu đề, khung thành công kèm nút gửi lại (luồng 6a),
 * khung lỗi, liên kết đăng nhập. Biểu mẫu nhận onDone để báo thành công và renderProblem để hiện lỗi.
 */
export function RegistrationCard({
  title,
  form,
}: {
  title: string;
  form: (props: { onDone: (res: Done) => void; renderProblem: (p: SubmitProblem) => React.ReactNode }) => React.ReactNode;
}) {
  const resend = useResendActivation();
  const [done, setDone] = useState<Done | null>(null);

  const resendButton = (registrationId: number, label: string) => (
    <Button
      variant="outline"
      disabled={resend.isPending}
      onClick={() =>
        resend.mutate(registrationId, {
          onSuccess: () => toast.success(RESENT),
          onError: (e) => toast.error(e.message),
        })
      }
    >
      {label}
    </Button>
  );

  return (
    <PublicShell wide>
      <Card>
        <CardHeader>
          <CardTitle>
            <PublicTitle>{title}</PublicTitle>
          </CardTitle>
        </CardHeader>
        <CardContent>
          {done ? (
            <div className="space-y-4">
              <p role="status" className="rounded-lg bg-status-success-bg px-3.5 py-3 text-[0.9375rem] text-status-success">
                {done.message}
              </p>
              {done.registrationId && resendButton(done.registrationId, "Gửi lại email kích hoạt")}
            </div>
          ) : (
            form({
              onDone: setDone,
              renderProblem: (p) => (
                <div role="alert" className="space-y-3 rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">
                  <p>{p.message}</p>
                  {p.registrationId && resendButton(p.registrationId, "Gửi lại link")}
                </div>
              ),
            })
          )}
          <p className="mt-6 text-[0.9375rem] text-muted-foreground">
            Đã có tài khoản? <Link to="/login" className="text-status-info underline-offset-4 hover:underline">Đăng nhập</Link>
          </p>
        </CardContent>
      </Card>
    </PublicShell>
  );
}
