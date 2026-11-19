import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { Controller, useForm, useWatch, type Path } from "react-hook-form";
import { z } from "zod";
import { Button } from "@/components/ui/button";
import { Field, FieldError, FieldGroup, FieldLabel, FieldLegend, FieldSet } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Separator } from "@/components/ui/separator";
import { ApiError } from "@/lib/api/client";
import { useProvinces, useWards, type CompanyRegistration } from "../api/registration";

/** Bỏ khoảng trắng, dấu chấm, dấu gạch trước khi kiểm, như backend (BR-01.1, Q-90). */
const digitsOnly = (s: string) => s.replace(/[\s.-]/g, "");

// Câu thông báo trùng với @NotBlank, @Pattern của CompanyRegistrationRequest ở backend.
const schema = z.object({
  legalName: z.string().trim().min(1, "Vui lòng nhập tên pháp lý."),
  taxCode: z.string().transform(digitsOnly).pipe(
    z.string().min(1, "Vui lòng nhập mã số thuế.")
      .regex(/^\d{10}(\d{3})?$/, "Mã số thuế gồm 10 chữ số, hoặc 10 chữ số kèm 3 chữ số chi nhánh."),
  ),
  address: z.string().trim().min(1, "Vui lòng nhập số nhà và đường."),
  province: z.string().min(1, "Vui lòng chọn Tỉnh/Thành phố."),
  wardId: z.string().min(1, "Vui lòng chọn Phường/Xã."),
  workforceSize: z.string().trim().min(1, "Vui lòng nhập quy mô nhân sự.")
    .refine((v) => /^\d+$/.test(v) && Number(v) > 0, "Quy mô nhân sự phải lớn hơn 0."),
  contactName: z.string().trim().min(1, "Vui lòng nhập họ tên người liên hệ."),
  email: z.string().trim().min(1, "Vui lòng nhập email.").pipe(z.email("Email không đúng định dạng.")),
  phone: z.string().transform(digitsOnly).pipe(
    z.string().min(1, "Vui lòng nhập số điện thoại.").regex(/^0\d{9}$/, "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0."),
  ),
  password: z.string().min(1, "Vui lòng nhập mật khẩu.").regex(/^(?=.*\p{L})(?=.*\d).{8,72}$/u, "Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số."),
});

type FormInput = z.input<typeof schema>;
type FormOutput = z.output<typeof schema>;

const EMPTY: FormInput = {
  legalName: "", taxCode: "", address: "", province: "", wardId: "", workforceSize: "",
  contactName: "", email: "", phone: "", password: "",
};

type TextField = Exclude<keyof FormInput, "province" | "wardId">;

/** Lỗi trả về từ backend sau khi gửi: câu chung và, ở ngoại lệ 4.4, id bản đăng ký để gửi lại link. */
export type SubmitProblem = { message: string; registrationId?: number };

/**
 * Biểu mẫu UC-01 (design/ui/UC-01-dang-ky-doanh-nghiep.md mục 3). onSubmit ném ApiError thì: lỗi theo trường
 * tô đỏ đúng ô; "Email đã được sử dụng." (4.3) hiện dưới ô Email; câu khác (4.2, 4.4) hiện dưới biểu mẫu.
 */
export function CompanyRegistrationForm({
  onSubmit,
  renderProblem,
}: {
  onSubmit: (body: CompanyRegistration) => Promise<unknown>;
  renderProblem: (problem: SubmitProblem) => React.ReactNode;
}) {
  const [problem, setProblem] = useState<SubmitProblem | null>(null);
  const form = useForm<FormInput, unknown, FormOutput>({ resolver: zodResolver(schema), defaultValues: EMPTY });
  const province = useWatch({ control: form.control, name: "province" });
  const provinces = useProvinces();
  const wards = useWards(province || undefined);

  const submit = form.handleSubmit(async (v) => {
    setProblem(null);
    try {
      await onSubmit({
        legalName: v.legalName, taxCode: v.taxCode, address: v.address, wardId: Number(v.wardId),
        workforceSize: Number(v.workforceSize), contactName: v.contactName, email: v.email, phone: v.phone, password: v.password,
      });
    } catch (e) {
      const err = e instanceof ApiError ? e : new ApiError(undefined);
      const fieldErrors = Object.entries(err.errors);
      fieldErrors.forEach(([name, message]) => form.setError(name as Path<FormInput>, { message }, { shouldFocus: true }));
      if (err.message === "Email đã được sử dụng.") {
        form.setError("email", { message: err.message }, { shouldFocus: true });
        return;
      }
      const registrationId = err.properties.registrationId;
      setProblem({ message: err.message, registrationId: typeof registrationId === "number" ? registrationId : undefined });
    }
  });

  const text = (name: TextField, label: string, props: React.ComponentProps<"input"> = {}) => (
    <Controller
      name={name}
      control={form.control}
      render={({ field, fieldState }) => (
        <Field data-invalid={fieldState.invalid}>
          <FieldLabel htmlFor={name}>{label}</FieldLabel>
          <Input id={name} aria-invalid={fieldState.invalid} {...props} {...field} />
          {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
        </Field>
      )}
    />
  );

  return (
    <form onSubmit={submit} noValidate className="space-y-6">
      <FieldSet>
        <FieldLegend>Thông tin công ty</FieldLegend>
        <FieldGroup className="grid gap-4 md:grid-cols-2">
          {text("legalName", "Tên pháp lý", { autoComplete: "organization" })}
          {text("taxCode", "Mã số thuế", { inputMode: "numeric" })}
          <div className="md:col-span-2">{text("address", "Số nhà và đường", { autoComplete: "street-address" })}</div>
          <Controller
            name="province"
            control={form.control}
            render={({ field, fieldState }) => (
              <Field data-invalid={fieldState.invalid}>
                <FieldLabel htmlFor="province">Tỉnh/Thành phố</FieldLabel>
                <Select
                  value={field.value}
                  onValueChange={(v) => {
                    field.onChange(v);
                    form.setValue("wardId", ""); // đổi tỉnh thì bỏ Phường/Xã cũ (thiết kế UC-01 mục 2)
                  }}
                  disabled={provinces.isPending}
                >
                  <SelectTrigger id="province" className="w-full" aria-invalid={fieldState.invalid}>
                    <SelectValue placeholder={provinces.isPending ? "Đang tải…" : "Chọn Tỉnh/Thành phố"} />
                  </SelectTrigger>
                  <SelectContent>
                    {provinces.data?.map((p) => <SelectItem key={p} value={p}>{p}</SelectItem>)}
                  </SelectContent>
                </Select>
                {provinces.data?.length === 0 && (
                  <p className="text-[0.8125rem] text-muted-foreground">Chưa có dữ liệu Phường/Xã. Vui lòng liên hệ quản trị nền tảng.</p>
                )}
                {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
              </Field>
            )}
          />
          <Controller
            name="wardId"
            control={form.control}
            render={({ field, fieldState }) => (
              <Field data-invalid={fieldState.invalid}>
                <FieldLabel htmlFor="wardId">Phường/Xã</FieldLabel>
                <Select value={field.value} onValueChange={field.onChange} disabled={!province || wards.isPending}>
                  <SelectTrigger id="wardId" className="w-full" aria-invalid={fieldState.invalid}>
                    <SelectValue placeholder={province ? "Chọn Phường/Xã" : "Chọn Tỉnh/Thành phố trước"} />
                  </SelectTrigger>
                  <SelectContent>
                    {wards.data?.map((w) => <SelectItem key={w.id} value={String(w.id)}>{w.name}</SelectItem>)}
                  </SelectContent>
                </Select>
                {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
              </Field>
            )}
          />
          {text("workforceSize", "Quy mô nhân sự", { inputMode: "numeric" })}
        </FieldGroup>
      </FieldSet>

      <Separator />

      <FieldSet>
        <FieldLegend>Người liên hệ</FieldLegend>
        <FieldGroup className="grid gap-4 md:grid-cols-2">
          {text("contactName", "Họ tên", { autoComplete: "name" })}
          {text("email", "Email", { type: "email", autoComplete: "email" })}
          {text("phone", "Số điện thoại", { type: "tel", inputMode: "tel", autoComplete: "tel" })}
          {text("password", "Mật khẩu", { type: "password", autoComplete: "new-password" })}
        </FieldGroup>
      </FieldSet>

      {Object.keys(form.formState.errors).length > 0 && (
        <p className="text-[0.9375rem] text-destructive">Vui lòng kiểm tra lại các trường được đánh dấu.</p>
      )}
      {problem && renderProblem(problem)}
      <Button type="submit" className="w-full" disabled={form.formState.isSubmitting}>Đăng ký</Button>
    </form>
  );
}
