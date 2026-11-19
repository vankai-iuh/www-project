import { useState } from "react";
import { Link } from "react-router";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { useRegisterCompany, useResendActivation } from "@/features/account/api/registration";
import { CompanyRegistrationForm } from "@/features/account/components/company-registration-form";
import { PublicShell, PublicTitle } from "./public-shell";

const RESENT = "Đã gửi lại email kích hoạt.";

/** UC-01 Đăng ký tài khoản doanh nghiệp, bước 2 đến 5 và luồng 6a (design/ui/UC-01-dang-ky-doanh-nghiep.md). */
export default function RegisterCompanyPage() {
  const register = useRegisterCompany();
  const resend = useResendActivation();
  const [done, setDone] = useState<{ message: string; registrationId?: number } | null>(null);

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
            <PublicTitle>Đăng ký tài khoản doanh nghiệp</PublicTitle>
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
            <CompanyRegistrationForm
              onSubmit={async (body) => {
                const res = await register.mutateAsync(body);
                setDone({ message: res.message ?? "", registrationId: res.registrationId });
              }}
              renderProblem={(p) => (
                <div role="alert" className="space-y-3 rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">
                  <p>{p.message}</p>
                  {p.registrationId && resendButton(p.registrationId, "Gửi lại link")}
                </div>
              )}
            />
          )}
          <p className="mt-6 text-[0.9375rem] text-muted-foreground">
            Đã có tài khoản? <Link to="/login" className="text-status-info underline-offset-4 hover:underline">Đăng nhập</Link>
          </p>
        </CardContent>
      </Card>
    </PublicShell>
  );
}
