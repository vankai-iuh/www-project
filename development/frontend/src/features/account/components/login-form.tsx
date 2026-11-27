import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { Controller, useForm } from "react-hook-form";
import { z } from "zod";
import { Button } from "@/components/ui/button";
import { Field, FieldError, FieldGroup, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { ApiError } from "@/lib/api/client";
import { ResendActivationButton } from "./resend-activation-button";

const schema = z.object({
  email: z.string().trim().min(1, "Vui lòng nhập email.").pipe(z.email("Email không đúng định dạng.")),
  password: z.string().min(1, "Vui lòng nhập mật khẩu."),
});

export type LoginValues = z.infer<typeof schema>;

/**
 * UC-03 bước 2, 3. onSubmit ném lỗi thì hiện câu thông báo của backend (ngoại lệ 4.1 đến 4.5) dưới biểu mẫu;
 * tài khoản chưa kích hoạt thì backend trả kèm registrationId để hiện nút gửi lại link (UC-01 luồng 6a).
 */
export function LoginForm({ onSubmit }: { onSubmit: (v: LoginValues) => Promise<unknown> }) {
  const [serverError, setServerError] = useState<{ message: string; registrationId?: number } | null>(null);
  const form = useForm<LoginValues>({ resolver: zodResolver(schema), defaultValues: { email: "", password: "" } });

  const submit = form.handleSubmit(async (values) => {
    setServerError(null);
    try {
      await onSubmit(values);
    } catch (e) {
      const id = e instanceof ApiError ? e.properties.registrationId : undefined;
      setServerError({ message: (e as Error).message, registrationId: typeof id === "number" ? id : undefined });
    }
  });

  return (
    <form onSubmit={submit} noValidate>
      <FieldGroup>
        <Controller
          name="email"
          control={form.control}
          render={({ field, fieldState }) => (
            <Field data-invalid={fieldState.invalid}>
              <FieldLabel htmlFor="email">Email</FieldLabel>
              <Input id="email" type="email" autoComplete="username" aria-invalid={fieldState.invalid} {...field} />
              {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
            </Field>
          )}
        />
        <Controller
          name="password"
          control={form.control}
          render={({ field, fieldState }) => (
            <Field data-invalid={fieldState.invalid}>
              <FieldLabel htmlFor="password">Mật khẩu</FieldLabel>
              <Input id="password" type="password" autoComplete="current-password" aria-invalid={fieldState.invalid} {...field} />
              {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
            </Field>
          )}
        />
        {serverError && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{serverError.message}</p>}
        {serverError?.registrationId && <ResendActivationButton registrationId={serverError.registrationId} className="w-full" />}
        <Button type="submit" className="w-full" disabled={form.formState.isSubmitting}>Đăng nhập</Button>
      </FieldGroup>
    </form>
  );
}
