import { Controller, useWatch, type FieldValues, type Path, type UseFormReturn } from "react-hook-form";
import { Field, FieldError, FieldLabel } from "@/components/ui/field";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { useProvinces, useWards } from "@/lib/api/locations";

/** Ô Tỉnh/Thành phố và Phường/Xã; đổi tỉnh thì bỏ Phường/Xã cũ. */
export function ProvinceWardFields<T extends FieldValues>({
  form, provinceName: province_ = "province", wardName: ward_ = "wardId",
}: { form: UseFormReturn<T>; provinceName?: string; wardName?: string }) {
  const provinceName = province_ as Path<T>;
  const wardName = ward_ as Path<T>;
  const province = useWatch({ control: form.control, name: provinceName }) as string;
  const provinces = useProvinces();
  const wards = useWards(province ? Number(province) : undefined);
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
                {provinces.data?.map((p) => <SelectItem key={p.id} value={String(p.id)}>{p.name}</SelectItem>)}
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
