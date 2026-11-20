import { zodResolver } from "@hookform/resolvers/zod";
import { useRef, useState } from "react";
import { Controller, useForm, type Control, type Path } from "react-hook-form";
import { z } from "zod";
import { Button } from "@/components/ui/button";
import { Field, FieldError, FieldGroup, FieldLabel, FieldLegend, FieldSet } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Separator } from "@/components/ui/separator";
import type { SupplierRegistration } from "../api/registration";
import { applySubmitError, BASE_EMPTY, baseShape, GENERAL_ERROR, type SubmitProblem } from "../registration-schema";
import { ContactFields, ProvinceWardFields, TextInput } from "./registration-fields";

const FILE_ERROR = "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB."; // ngoại lệ 4.3
const MAX_BYTES = 5 * 1024 * 1024;
const validFile = (f: File) => /\.(pdf|jpe?g|png)$/i.test(f.name) && f.size <= MAX_BYTES;

const file = z.instanceof(File).nullable().refine((f) => !f || validFile(f), FILE_ERROR);

// Câu thông báo trùng với SupplierRegistrationRequest và SupplierRegistrationService ở backend.
const schema = z
  .object({
    ...baseShape,
    businessLicense: file.refine((f) => f !== null, "Vui lòng đính kèm giấy chứng nhận đăng ký kinh doanh."),
    foodSafetyCert: file,
    foodSafetyIssuedOn: z.string(),
    foodSafetyExpiresOn: z.string(),
  })
  .superRefine((v, ctx) => {
    const add = (path: string, message: string) => ctx.addIssue({ code: "custom", path: [path], message });
    if (v.foodSafetyCert) {
      if (!v.foodSafetyIssuedOn) add("foodSafetyIssuedOn", "Vui lòng nhập ngày cấp.");
      if (!v.foodSafetyExpiresOn) add("foodSafetyExpiresOn", "Vui lòng nhập ngày hết hạn.");
    } else if (v.foodSafetyIssuedOn || v.foodSafetyExpiresOn) {
      add("foodSafetyCert", "Vui lòng đính kèm giấy chứng nhận an toàn thực phẩm.");
    }
    // yyyy-MM-dd so sánh được theo chuỗi
    if (v.foodSafetyIssuedOn && v.foodSafetyExpiresOn && v.foodSafetyExpiresOn <= v.foodSafetyIssuedOn) {
      add("foodSafetyExpiresOn", "Ngày hết hạn phải sau ngày cấp.");
    }
  });

type FormInput = z.input<typeof schema>;
type FormOutput = z.output<typeof schema>;

const EMPTY: FormInput = {
  ...BASE_EMPTY, businessLicense: null, foodSafetyCert: null, foodSafetyIssuedOn: "", foodSafetyExpiresOn: "",
};

const size = (f: File) =>
  f.size < 0.1 * 1024 * 1024
    ? `${Math.max(1, Math.round(f.size / 1024))} KB`
    : `${(f.size / 1024 / 1024).toLocaleString("vi-VN", { minimumFractionDigits: 1, maximumFractionDigits: 1 })} MB`;

/** Ô chọn file: báo sai loại hoặc quá 5 MB ngay khi chọn (design UC-02 mục 4). */
function FileInput({ control, name, label, onPick }: {
  control: Control<FormInput>; name: "businessLicense" | "foodSafetyCert"; label: string; onPick: () => void;
}) {
  const input = useRef<HTMLInputElement>(null);
  return (
    <Controller
      name={name}
      control={control}
      render={({ field, fieldState }) => (
        <Field data-invalid={fieldState.invalid}>
          <FieldLabel htmlFor={name}>{label}</FieldLabel>
          <Input
            ref={input}
            id={name}
            type="file"
            accept=".pdf,.jpg,.jpeg,.png"
            className="sr-only"
            tabIndex={-1}
            aria-invalid={fieldState.invalid}
            onBlur={field.onBlur}
            onChange={(e) => {
              field.onChange(e.target.files?.[0] ?? null);
              onPick();
            }}
          />
          <div className="flex flex-wrap items-center gap-2 text-[0.8125rem] text-muted-foreground">
            <Button
              type="button"
              variant="outline"
              aria-invalid={fieldState.invalid}
              className={fieldState.invalid ? "border-destructive" : undefined}
              onClick={() => input.current?.click()}
            >
              {field.value instanceof File ? "Chọn file khác" : "Chọn file"}
            </Button>
            {field.value instanceof File ? (
              <>
                <span>{field.value.name} · {size(field.value)}</span>
                <Button
                  type="button"
                  variant="ghost"
                  size="sm"
                  aria-label={`Bỏ file ${label}`}
                  onClick={() => {
                    field.onChange(null);
                    if (input.current) input.current.value = "";
                    onPick();
                  }}
                >
                  Bỏ
                </Button>
              </>
            ) : (
              <span>Chưa chọn file</span>
            )}
          </div>
          <p className="text-[0.8125rem] text-muted-foreground">PDF, JPG, PNG, tối đa 5 MB.</p>
          {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
        </Field>
      )}
    />
  );
}

/**
 * Biểu mẫu UC-02 (design/ui/UC-02-dang-ky-nha-cung-cap.md mục 3). Xử lý lỗi từ backend như biểu mẫu UC-01.
 */
export function SupplierRegistrationForm({
  onSubmit,
  renderProblem,
}: {
  onSubmit: (body: SupplierRegistration) => Promise<unknown>;
  renderProblem: (problem: SubmitProblem) => React.ReactNode;
}) {
  const [problem, setProblem] = useState<SubmitProblem | null>(null);
  const form = useForm<FormInput, unknown, FormOutput>({ resolver: zodResolver(schema), defaultValues: EMPTY });
  const pick = (name: "businessLicense" | "foodSafetyCert") => () => void form.trigger(name);

  const submit = form.handleSubmit(async (v) => {
    setProblem(null);
    try {
      await onSubmit({
        legalName: v.legalName, taxCode: v.taxCode, address: v.address, wardId: Number(v.wardId),
        contactName: v.contactName, email: v.email, phone: v.phone, password: v.password,
        businessLicense: v.businessLicense!,
        foodSafetyCert: v.foodSafetyCert ?? undefined,
        foodSafetyIssuedOn: v.foodSafetyIssuedOn || undefined,
        foodSafetyExpiresOn: v.foodSafetyExpiresOn || undefined,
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
        <FieldLegend>Thông tin pháp lý</FieldLegend>
        <FieldGroup className="grid gap-4 md:grid-cols-2">
          {text("legalName", "Tên pháp lý", { autoComplete: "organization" })}
          {text("taxCode", "Mã số thuế", { inputMode: "numeric" })}
        </FieldGroup>
      </FieldSet>

      <Separator />

      <FieldSet>
        <FieldLegend>Địa chỉ bếp</FieldLegend>
        <FieldGroup className="grid gap-4 md:grid-cols-2">
          <div className="md:col-span-2">{text("address", "Số nhà và đường", { autoComplete: "street-address" })}</div>
          <ProvinceWardFields form={form} />
        </FieldGroup>
      </FieldSet>

      <Separator />

      <FieldSet>
        <FieldLegend>Người liên hệ</FieldLegend>
        <ContactFields control={form.control} />
      </FieldSet>

      <Separator />

      <FieldSet>
        <FieldLegend>Giấy tờ</FieldLegend>
        <FieldGroup className="grid gap-4 md:grid-cols-2">
          <div className="md:col-span-2">
            <FileInput control={form.control} name="businessLicense" label="Giấy chứng nhận đăng ký kinh doanh" onPick={pick("businessLicense")} />
          </div>
          <div className="md:col-span-2">
            <FileInput control={form.control} name="foodSafetyCert" label="Giấy chứng nhận an toàn thực phẩm (tùy chọn)" onPick={pick("foodSafetyCert")} />
          </div>
          {text("foodSafetyIssuedOn", "Ngày cấp", { type: "date" })}
          {text("foodSafetyExpiresOn", "Ngày hết hạn", { type: "date" })}
        </FieldGroup>
      </FieldSet>

      {Object.keys(form.formState.errors).length > 0 && <p className="text-[0.9375rem] text-destructive">{GENERAL_ERROR}</p>}
      {problem && renderProblem(problem)}
      <Button type="submit" className="w-full" disabled={form.formState.isSubmitting}>
        {form.formState.isSubmitting ? "Đang gửi…" : "Đăng ký"}
      </Button>
    </form>
  );
}
