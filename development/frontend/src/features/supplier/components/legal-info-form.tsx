import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import { z } from "zod";
import { FilePicker } from "@/components/file-picker";
import { TextInput } from "@/components/text-input";
import { Button } from "@/components/ui/button";
import { FieldGroup } from "@/components/ui/field";
import { ApiError } from "@/lib/api/client";
import { FILE_ERROR, legalNameField, taxCodeField, validFile } from "@/lib/validation";
import type { ResubmitInput } from "../api/profile";

const GENERAL_ERROR = "Vui lòng kiểm tra lại các trường được đánh dấu.";
const schema = z.object({
  legalName: legalNameField,
  taxCode: taxCodeField,
  businessLicense: z.instanceof(File).nullable().refine((f) => !f || validFile(f), FILE_ERROR),
});
type Input = z.input<typeof schema>;

/** Luồng 1a: sửa tên pháp lý, mã số thuế rồi gửi xác minh lại; file giấy đăng ký kinh doanh tùy chọn. */
export function LegalInfoForm({ legalName, taxCode, onSubmit }: {
  legalName: string; taxCode: string; onSubmit: (v: ResubmitInput) => Promise<unknown>;
}) {
  const form = useForm<Input, unknown, z.output<typeof schema>>({
    resolver: zodResolver(schema), defaultValues: { legalName, taxCode, businessLicense: null },
  });
  const submit = form.handleSubmit(async (v) => {
    try {
      await onSubmit(v);
    } catch (e) {
      const err = e instanceof ApiError ? e : new ApiError(undefined);
      Object.entries(err.errors).forEach(([name, message]) => form.setError(name as keyof Input, { message }, { shouldFocus: true }));
      if (Object.keys(err.errors).length === 0) form.setError("root", { message: err.message });
    }
  });
  const root = form.formState.errors.root?.message;
  const invalid = Object.keys(form.formState.errors).filter((k) => k !== "root").length > 0;
  return (
    <form onSubmit={submit} noValidate className="space-y-4">
      <FieldGroup>
        <TextInput control={form.control} name="legalName" label="Tên pháp lý" props={{ autoComplete: "organization" }} />
        <TextInput control={form.control} name="taxCode" label="Mã số thuế" props={{ inputMode: "numeric" }} />
        <Controller
          name="businessLicense" control={form.control}
          render={({ field, fieldState }) => (
            <FilePicker
              id="businessLicense" label="Giấy chứng nhận đăng ký kinh doanh (tùy chọn)" value={field.value}
              onChange={field.onChange} onBlur={field.onBlur} error={fieldState.error}
              hint="PDF, JPG, PNG, tối đa 5 MB. Để trống thì dùng lại file của lần gửi trước."
            />
          )}
        />
      </FieldGroup>
      {invalid && <p role="alert" className="text-[0.9375rem] text-destructive">{GENERAL_ERROR}</p>}
      {root && <p role="alert" className="text-[0.9375rem] text-destructive">{root}</p>}
      <Button type="submit" disabled={form.formState.isSubmitting}>
        {form.formState.isSubmitting ? "Đang gửi…" : "Gửi xác minh lại"}
      </Button>
    </form>
  );
}
