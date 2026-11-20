import { Controller, useWatch, type Control, type FieldValues, type Path, type UseFormReturn } from "react-hook-form";
import { Field, FieldError, FieldGroup, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { useProvinces, useWards } from "../api/registration";

export function TextInput<T extends FieldValues>({
  control, name, label, props = {},
}: { control: Control<T>; name: Path<T>; label: string; props?: React.ComponentProps<"input"> }) {
  return (
    <Controller
      name={name}
      control={control}
      render={({ field, fieldState }) => (
        <Field data-invalid={fieldState.invalid}>
          <FieldLabel htmlFor={name}>{label}</FieldLabel>
          <Input id={name} aria-invalid={fieldState.invalid} {...props} {...field} />
          {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
        </Field>
      )}
    />
  );
}

/** Ô Tỉnh/Thành phố và Phường/Xã; đổi tỉnh thì bỏ Phường/Xã cũ. */
export function ProvinceWardFields<T extends FieldValues>({ form }: { form: UseFormReturn<T> }) {
  const provinceName = "province" as Path<T>;
  const wardName = "wardId" as Path<T>;
  const province = useWatch({ control: form.control, name: provinceName }) as string;
  const provinces = useProvinces();
  const wards = useWards(province || undefined);
  return (
    <>
      <Controller
        name={provinceName}
        control={form.control}
        render={({ field, fieldState }) => (
          <Field data-invalid={fieldState.invalid}>
            <FieldLabel htmlFor="province">Tỉnh/Thành phố</FieldLabel>
            <Select
              value={field.value}
              onValueChange={(v) => {
                field.onChange(v);
                form.setValue(wardName, "" as never);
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
        name={wardName}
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
    </>
  );
}

/** Nhóm "Người liên hệ" giống nhau ở hai biểu mẫu. */
export function ContactFields<T extends FieldValues>({ control }: { control: Control<T> }) {
  const t = (name: string, label: string, props: React.ComponentProps<"input">) => (
    <TextInput control={control} name={name as Path<T>} label={label} props={props} />
  );
  return (
    <FieldGroup className="grid gap-4 md:grid-cols-2">
      {t("contactName", "Họ tên", { autoComplete: "name" })}
      {t("email", "Email", { type: "email", autoComplete: "email" })}
      {t("phone", "Số điện thoại", { type: "tel", inputMode: "tel", autoComplete: "tel" })}
      {t("password", "Mật khẩu", { type: "password", autoComplete: "new-password" })}
    </FieldGroup>
  );
}
