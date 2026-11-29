import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { useForm, type Path } from "react-hook-form";
import { z } from "zod";
import { Button } from "@/components/ui/button";
import { FieldGroup, FieldLegend, FieldSet } from "@/components/ui/field";
import { Separator } from "@/components/ui/separator";
import type { CompanyRegistration } from "../api/registration";
import { applySubmitError, BASE_EMPTY, baseShape, GENERAL_ERROR, type SubmitProblem } from "../registration-schema";
import { ContactFields, ProvinceWardFields, TextInput } from "./registration-fields";

const schema = z.object({
  ...baseShape,
  workforceSize: z.string().trim().min(1, "Vui lòng nhập quy mô nhân sự.")
    .refine((v) => /^\d+$/.test(v) && Number(v) > 0, "Quy mô nhân sự phải lớn hơn 0."),
});

type FormInput = z.input<typeof schema>;
type FormOutput = z.output<typeof schema>;

const EMPTY: FormInput = { ...BASE_EMPTY, workforceSize: "" };

export type { SubmitProblem };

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

  const submit = form.handleSubmit(async (v) => {
    setProblem(null);
    try {
      await onSubmit({
        legalName: v.legalName, taxCode: v.taxCode, address: v.address, wardId: Number(v.wardId),
        workforceSize: Number(v.workforceSize), contactName: v.contactName, email: v.email, phone: v.phone, password: v.password,
      });
    } catch (e) {
      setProblem(applySubmitError(e, form));
    }
  });

  const text = (name: Path<FormInput>, label: string, props: React.ComponentProps<"input"> = {}) => (
    <TextInput control={form.control} name={name} label={label} props={props} />
  );

  return (
    <form onSubmit={submit} noValidate className="space-y-6">
      <FieldSet>
        <FieldLegend>Thông tin công ty</FieldLegend>
        <FieldGroup className="grid grid-cols-1 gap-4 md:grid-cols-2">
          {text("legalName", "Tên pháp lý", { autoComplete: "organization" })}
          {text("taxCode", "Mã số thuế", { inputMode: "numeric" })}
          <div className="md:col-span-2">{text("address", "Số nhà và đường", { autoComplete: "street-address" })}</div>
          <ProvinceWardFields form={form} />
          {text("workforceSize", "Quy mô nhân sự", { inputMode: "numeric" })}
        </FieldGroup>
      </FieldSet>

      <Separator />

      <FieldSet>
        <FieldLegend>Người liên hệ</FieldLegend>
        <ContactFields control={form.control} />
      </FieldSet>

      {Object.keys(form.formState.errors).length > 0 && (
        <p className="text-[0.9375rem] text-destructive">{GENERAL_ERROR}</p>
      )}
      {problem && renderProblem(problem)}
      <Button type="submit" className="w-full" disabled={form.formState.isSubmitting}>Đăng ký</Button>
    </form>
  );
}
