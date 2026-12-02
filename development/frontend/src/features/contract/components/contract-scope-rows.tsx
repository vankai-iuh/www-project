import { useState } from "react";
import { Controller, useFieldArray, type UseFormReturn } from "react-hook-form";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { TextInput } from "@/components/text-input";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Field, FieldError, FieldLabel } from "@/components/ui/field";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { emptyScope, WEEKDAYS, WEEKDAY_LABEL, type ContractFormValues } from "../contract-schema";

type Scope = ContractFormValues["scopes"][number];
const isBlank = (s: Scope) => !s.mealTypeId && s.weekdays.length === 0 && !s.expectedMin.trim() && !s.expectedMax.trim();

/** Các dòng phạm vi phục vụ của hợp đồng (loại bữa, số suất dự kiến, ngày phục vụ). Dòng đã nhập thì hỏi trước khi xóa. */
export function ContractScopeRows({ form, mealTypes }: { form: UseFormReturn<ContractFormValues>; mealTypes: { id: number; name: string }[] }) {
  const scopes = useFieldArray({ control: form.control, name: "scopes" });
  const [removing, setRemoving] = useState<number>();
  const errors = form.formState.errors;
  const scopesError = errors.scopes?.root?.message ?? errors.scopes?.message;

  const askRemove = (i: number) => (isBlank(form.getValues(`scopes.${i}`)) ? scopes.remove(i) : setRemoving(i));
  const removingName = removing === undefined ? undefined
    : mealTypes.find((m) => String(m.id) === form.getValues(`scopes.${removing}.mealTypeId`))?.name;

  return (
    <>
      {scopes.fields.map((f, i) => (
        <div key={f.id} role="group" aria-label={`Dòng phạm vi ${i + 1}`} className="space-y-3 rounded-xl border p-3">
          <div className="grid grid-cols-1 gap-3 md:grid-cols-3">
            <Controller name={`scopes.${i}.mealTypeId`} control={form.control} render={({ field, fieldState }) => (
              <Field data-invalid={fieldState.invalid}>
                <FieldLabel htmlFor={field.name}>Loại bữa</FieldLabel>
                <Select value={field.value} onValueChange={field.onChange}>
                  <SelectTrigger id={field.name} className="w-full" aria-invalid={fieldState.invalid}><SelectValue placeholder="Chọn loại bữa" /></SelectTrigger>
                  <SelectContent>{mealTypes.map((m) => <SelectItem key={m.id} value={String(m.id)}>{m.name}</SelectItem>)}</SelectContent>
                </Select>
                {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
              </Field>
            )} />
            <TextInput control={form.control} name={`scopes.${i}.expectedMin`} label="Số suất dự kiến tối thiểu" props={{ inputMode: "numeric" }} />
            <TextInput control={form.control} name={`scopes.${i}.expectedMax`} label="Số suất dự kiến tối đa" props={{ inputMode: "numeric" }} />
          </div>
          <Controller name={`scopes.${i}.weekdays`} control={form.control} render={({ field, fieldState }) => (
            <Field data-invalid={fieldState.invalid}>
              <span className="text-sm font-medium">Ngày phục vụ</span>
              <div className="flex flex-wrap gap-4">
                {WEEKDAYS.map((w) => (
                  <label key={w} className="flex items-center gap-2 text-[0.9375rem]">
                    <Checkbox
                      aria-label={`${WEEKDAY_LABEL[w]} dòng ${i + 1}`} checked={field.value.includes(w)}
                      onCheckedChange={(c) => field.onChange(c ? [...field.value, w] : field.value.filter((x) => x !== w))}
                    />
                    {WEEKDAY_LABEL[w]}
                  </label>
                ))}
              </div>
              {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
            </Field>
          )} />
          <Button type="button" size="sm" variant="outline" aria-label={`Xóa dòng ${i + 1}`} onClick={() => askRemove(i)}>Xóa dòng</Button>
        </div>
      ))}
      {scopesError && <p role="alert" className="text-[0.8125rem] text-destructive">{scopesError}</p>}
      <Button type="button" variant="outline" onClick={() => scopes.append(emptyScope())}>Thêm dòng</Button>

      {removing !== undefined && (
        <ConfirmDialog
          title="Xóa dòng phạm vi" confirmLabel="Xóa dòng" onClose={() => setRemoving(undefined)}
          description={`Xóa dòng phạm vi ${removing + 1}${removingName ? ` (${removingName})` : ""}? Thay đổi chỉ được lưu khi bấm Lưu.`}
          onConfirm={async () => scopes.remove(removing)}
        />
      )}
    </>
  );
}
