import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { useForm } from "react-hook-form";
import { Link } from "react-router";
import { TextInput } from "@/components/text-input";
import { Button } from "@/components/ui/button";
import { FieldGroup } from "@/components/ui/field";
import { ApiError } from "@/lib/api/client";
import { useSetPassword } from "../api/employees";
import { INVALID_LINK, setPasswordSchema } from "../employee-schema";

/** Đặt mật khẩu bằng link trong email (UC-04 bước 5; design/ui/dot-4-hop-tac-nhan-vien.md mục 5.3). */
export function SetPasswordForm({ token }: { token: string }) {
  const setPassword = useSetPassword();
  const [done, setDone] = useState<string>();
  const [problem, setProblem] = useState<string>(token ? "" : INVALID_LINK);
  const form = useForm<{ password: string; confirm: string }>({ resolver: zodResolver(setPasswordSchema), defaultValues: { password: "", confirm: "" } });

  const submit = form.handleSubmit(async (v) => {
    setProblem("");
    try {
      setDone((await setPassword.mutateAsync({ token, password: v.password })).message);
    } catch (e) {
      const err = e instanceof ApiError ? e : new ApiError(undefined);
      if (err.errors.password) form.setError("password", { message: err.errors.password });
      else setProblem(err.message);
    }
  });

  if (done) {
    return (
      <div className="space-y-4">
        <p role="status" className="text-[0.9375rem]">{done}</p>
        <Button asChild className="w-full"><Link to="/login">Đăng nhập</Link></Button>
      </div>
    );
  }
  if (!token) return <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{INVALID_LINK}</p>;
  return (
    <form onSubmit={submit} noValidate className="space-y-4">
      <FieldGroup>
        <TextInput control={form.control} name="password" label="Mật khẩu mới" props={{ type: "password", autoComplete: "new-password" }} />
        <TextInput control={form.control} name="confirm" label="Nhập lại mật khẩu" props={{ type: "password", autoComplete: "new-password" }} />
      </FieldGroup>
      {problem && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{problem}</p>}
      <Button type="submit" className="w-full" disabled={form.formState.isSubmitting}>Đặt mật khẩu</Button>
    </form>
  );
}
