import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { Controller, useForm, useWatch } from "react-hook-form";
import { useNavigate } from "react-router";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { TextInput } from "@/components/text-input";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Field, FieldError, FieldLabel } from "@/components/ui/field";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { ApiError } from "@/lib/api/client";
import { quantityMeaning } from "@/lib/quantity-meaning";
import {
  useDeleteServingMenu, useSaveServingMenu, type PackageOptions, type ServingMenuDetail, type StructurePortion,
} from "../api/menu-setup";
import {
  priceLabel, SHIFT_MSG, servingMenuSchema, toServingMenuRequest, WEEKDAY_NAME, WEEKDAYS, type ServingMenuFormValues,
} from "../shift-schema";

const card = "rounded-2xl bg-card p-4 shadow-card md:p-5";
const NONE = "none";

type Props = { mode: "create"; options: PackageOptions } | { mode: "edit"; detail: ServingMenuDetail };

/** Thêm, sửa thực đơn phục vụ (UC-27 bước 2 đến 6, luồng 3a; design/ui/dot-6-ca-an-thuc-don.md mục 3). */
export function ServingMenuForm(props: Props) {
  const navigate = useNavigate();
  const save = useSaveServingMenu();
  const remove = useDeleteServingMenu();
  const [problem, setProblem] = useState<string>();
  const [deleting, setDeleting] = useState(false);
  const edit = props.mode === "edit" ? props.detail : undefined;
  const options = props.mode === "create" ? props.options : undefined;
  const contractId = edit?.contractId ?? options!.shift.contractId;
  const allowed = edit?.allowedWeekdays ?? options!.shift.allowedWeekdays;
  const back = `/supplier/contracts/${contractId}/setup`;

  const form = useForm<ServingMenuFormValues>({
    resolver: zodResolver(servingMenuSchema),
    defaultValues: edit
      ? {
          packageCode: edit.packageCode, name: edit.name, weekdays: edit.weekdays,
          defaults: Object.fromEntries(edit.portions.flatMap((p) => p.groups.flatMap((g) => g.items))
            .map((i) => [`i${i.structureItemId}`, i.defaultDishId ? String(i.defaultDishId) : ""])),
        }
      : { packageCode: "", name: "", weekdays: [], defaults: {} },
  });
  const code = useWatch({ control: form.control, name: "packageCode" });
  const chosen = options?.packages.find((p) => p.code === code);
  const portions: StructurePortion[] = edit?.portions ?? chosen?.portions ?? [];

  const pickPackage = (c: string) => {
    const prev = options?.packages.find((p) => p.code === form.getValues("packageCode"));
    const next = options?.packages.find((p) => p.code === c);
    form.setValue("packageCode", c, { shouldValidate: true });
    form.setValue("defaults", {});
    const name = form.getValues("name").trim();
    if (next && (name === "" || name === prev?.name)) form.setValue("name", next.name);
  };

  const submit = form.handleSubmit(async (v) => {
    setProblem(undefined);
    try {
      const r = await save.mutateAsync({ id: edit?.id, shiftId: options?.shift.id, body: toServingMenuRequest(v) });
      toast.success(r.message);
      navigate(back);
    } catch (e) {
      const err = e instanceof ApiError ? e : new ApiError(undefined);
      const fields = Object.entries(err.errors).filter(([k]) => ["packageCode", "name", "weekdays"].includes(k));
      fields.forEach(([k, message]) => form.setError(k as keyof ServingMenuFormValues, { message }, { shouldFocus: true }));
      if (fields.length === 0) {
        setProblem(err.message);
        toast.error(err.message); // khung lỗi ở đầu biểu mẫu có thể nằm ngoài màn hình khi bấm Lưu ở cuối trang
      }
    }
  });

  if (options && options.packages.length === 0) {
    return (
      <div className={`${card} space-y-3`}>
        <p role="status" className="text-[0.9375rem]">{SHIFT_MSG.allUsed}</p>
        <Button type="button" variant="outline" onClick={() => navigate(back)}>Quay lại</Button>
      </div>
    );
  }

  return (
    <form onSubmit={submit} noValidate className="space-y-4">
      {problem && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{problem}</p>}
      <section className={`${card} space-y-4`}>
        {options ? (
          <Controller name="packageCode" control={form.control} render={({ field, fieldState }) => (
            <Field data-invalid={fieldState.invalid}>
              <FieldLabel htmlFor="packageCode">Gói</FieldLabel>
              <Select value={field.value} onValueChange={pickPackage}>
                <SelectTrigger id="packageCode" className="w-full" aria-invalid={fieldState.invalid}><SelectValue placeholder="Chọn gói trong bảng giá" /></SelectTrigger>
                <SelectContent>
                  {options.packages.map((p) => <SelectItem key={p.code} value={p.code}>{p.code} {p.name} · {priceLabel(p)}</SelectItem>)}
                </SelectContent>
              </Select>
              {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
            </Field>
          )} />
        ) : (
          <p className="text-[0.9375rem]">Gói {edit!.packageCode} {edit!.packageName ?? ""} · {priceLabel(edit!)}</p>
        )}
        <TextInput control={form.control} name="name" label="Tên thực đơn phục vụ" props={{ maxLength: 100, autoComplete: "off" }} />
        <Controller name="weekdays" control={form.control} render={({ field, fieldState }) => (
          <Field data-invalid={fieldState.invalid}>
            <FieldLabel>Ngày áp dụng</FieldLabel>
            <div className="flex flex-wrap gap-x-4 gap-y-2">
              {WEEKDAYS.map((w) => (
                <label key={w} className="flex items-center gap-2 text-[0.9375rem] has-disabled:opacity-50">
                  <Checkbox
                    aria-label={WEEKDAY_NAME[w]} checked={field.value.includes(w)} disabled={!allowed.includes(w)}
                    onCheckedChange={(c) => field.onChange(c ? [...field.value, w] : field.value.filter((x) => x !== w))}
                  />
                  {WEEKDAY_NAME[w]}
                </label>
              ))}
            </div>
            {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
          </Field>
        )} />
      </section>

      {portions.length > 0 && (
        <section className={`${card} space-y-3`} aria-label="Cơ cấu suất và món mặc định">
          <h2 className="text-[1.0625rem] font-semibold">Cơ cấu suất và món mặc định</h2>
          {portions.map((p, i) => (
            <div key={i} className="space-y-2">
              <p className="font-semibold">{p.name}</p>
              {p.groups.map((g) => (
                <div key={g.categoryId} className="ml-3 space-y-2 border-l pl-3">
                  <p className="text-[0.9375rem]">
                    {g.categoryName}, {g.role === "MAIN" ? "Món chính" : "Món phụ"}, {quantityMeaning(g.selectionQuantity, g.items.length)}
                  </p>
                  {g.items.map((it) => (
                    <Controller key={it.structureItemId} name={`defaults.i${it.structureItemId}`} control={form.control} render={({ field }) => (
                      <div className="grid items-center gap-2 sm:grid-cols-[12rem_1fr]">
                        <label htmlFor={`d-${it.structureItemId}`} className="text-[0.9375rem]">{it.displayName}</label>
                        <Select value={field.value || NONE} onValueChange={(v) => field.onChange(v === NONE ? "" : v)}>
                          <SelectTrigger id={`d-${it.structureItemId}`} className="w-full"><SelectValue /></SelectTrigger>
                          <SelectContent>
                            <SelectItem value={NONE}>Không có món mặc định</SelectItem>
                            {it.dishOptions.map((d) => <SelectItem key={d.id} value={String(d.id)}>{d.code} {d.name}</SelectItem>)}
                          </SelectContent>
                        </Select>
                      </div>
                    )} />
                  ))}
                </div>
              ))}
            </div>
          ))}
        </section>
      )}

      {edit && <p className="text-[0.8125rem] text-muted-foreground">Thay đổi áp dụng cho các tuần khởi tạo sau, hoặc cho các tuần đã khởi tạo khi bạn dùng Cập nhật cấu hình mới nhất.</p>}
      <div className="flex flex-wrap justify-end gap-2">
        {edit && <Button type="button" variant="outline" onClick={() => setDeleting(true)}>Xóa</Button>}
        <Button type="button" variant="outline" onClick={() => navigate(back)}>Hủy</Button>
        <Button type="submit" disabled={form.formState.isSubmitting}>{form.formState.isSubmitting ? "Đang lưu…" : "Lưu"}</Button>
      </div>
      {deleting && edit && (
        <ConfirmDialog
          title="Xóa thực đơn phục vụ" confirmLabel="Xóa" onClose={() => setDeleting(false)}
          description={`Xóa thực đơn phục vụ ${edit.name}?`}
          onConfirm={async () => { await remove.mutateAsync(edit.id); toast.success(`Đã xóa thực đơn phục vụ ${edit.name}.`); navigate(back); }}
        />
      )}
    </form>
  );
}
