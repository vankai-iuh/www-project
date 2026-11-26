import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { useForm } from "react-hook-form";
import { Link, useNavigate } from "react-router";
import { TextInput } from "@/components/text-input";
import { Button } from "@/components/ui/button";
import { FieldGroup } from "@/components/ui/field";
import { emailField } from "@/lib/validation";
import { z } from "zod";
import { useForgotPassword, useResetPassword } from "../api/profile";
import { RESET_INVALID, resetPasswordSchema } from "../profile-schema";

const alertBox = "rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive";

/** UC-41 luồng 1a.1, 1a.2: luôn hiện cùng một câu, không lộ email nào có tài khoản (BR-41.4). */
export function ForgotPasswordForm() {
  const forgot = useForgotPassword();
  const [done, setDone] = useState<string>();
  const [problem, setProblem] = useState<string>();
  const form = useForm({ resolver: zodResolver(z.object({ email: emailField() })), defaultValues: { email: "" } });
  const submit = form.handleSubmit(async (v) => {
    setProblem(undefined);
    try { setDone((await forgot.mutateAsync(v.email)).message); } catch (e) { setProblem((e as Error).message); }
  });
  if (done) {
    return (
      <div className="space-y-4">
        <p role="status" className="text-[0.9375rem]">{done}</p>
        <Button asChild variant="outline" className="w-full"><Link to="/login">Quay lại đăng nhập</Link></Button>
      </div>
    );
  }
  return (
    <form onSubmit={submit} noValidate className="space-y-4">
      <p className="text-[0.9375rem] text-muted-foreground">Nhập email đăng nhập; chúng tôi gửi link đặt lại mật khẩu, hiệu lực 24 giờ.</p>
      <FieldGroup><TextInput control={form.control} name="email" label="Email" props={{ type: "email", autoComplete: "email" }} /></FieldGroup>
      {problem && <p role="alert" className={alertBox}>{problem}</p>}
      <Button type="submit" className="w-full" disabled={form.formState.isSubmitting}>Gửi hướng dẫn</Button>
      <Link to="/login" className="block text-center text-[0.9375rem] text-status-info hover:underline">Quay lại đăng nhập</Link>
    </form>
  );
}

/** UC-41 luồng 1a.3, 1a.4: xong thì về trang đăng nhập kèm câu thành công. */
export function ResetPasswordForm({ token }: { token: string }) {
  const reset = useResetPassword();
  const navigate = useNavigate();
  const [problem, setProblem] = useState<string>(token ? "" : RESET_INVALID);
  const form = useForm({ resolver: zodResolver(resetPasswordSchema), defaultValues: { newPassword: "", confirmPassword: "" } });
  const submit = form.handleSubmit(async (v) => {
    setProblem("");
    try {
      const r = await reset.mutateAsync({ token, password: v.newPassword, confirmPassword: v.confirmPassword });
      void navigate("/login", { replace: true, state: { notice: r.message } });
    } catch (e) {
      setProblem((e as Error).message);
    }
  });
  const pw = { type: "password", autoComplete: "new-password" };
  return (
    <form onSubmit={submit} noValidate className="space-y-4">
      {problem && (
        <div role="alert" className={`${alertBox} space-y-1`}>
          <p>{problem}</p>
          {problem === RESET_INVALID && <Link to="/forgot-password" className="underline">Yêu cầu link mới</Link>}
        </div>
      )}
      {token && problem !== RESET_INVALID && (
        <>
          <FieldGroup>
            <TextInput control={form.control} name="newPassword" label="Mật khẩu mới" props={pw} />
            <TextInput control={form.control} name="confirmPassword" label="Nhập lại mật khẩu mới" props={pw} />
          </FieldGroup>
          <Button type="submit" className="w-full" disabled={form.formState.isSubmitting}>Đặt lại mật khẩu</Button>
        </>
      )}
    </form>
  );
}
