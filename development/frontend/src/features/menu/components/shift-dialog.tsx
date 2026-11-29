import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { Controller, useForm } from "react-hook-form";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldError, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { ApiError } from "@/lib/api/client";
import { useSaveShift, type MenuSetup, type ShiftView } from "../api/menu-setup";
import { hhmm, inferOffset, SHIFT_MSG, shiftSchema, toShiftRequest, type ShiftFormValues } from "../shift-schema";

/** Hộp thoại "Thêm ca" và "Sửa giờ" (UC-26 bước 3 đến 6, luồng 3a; design/ui/dot-6-ca-an-thuc-don.md mục 2). Gắn khi mở. */
export function ShiftDialog({ setup, shift, onClose }: { setup: MenuSetup; shift?: ShiftView; onClose: () => void }) {
  const save = useSaveShift(setup.contractId);
  const [problem, setProblem] = useState<string>();
  const form = useForm<ShiftFormValues>({
    resolver: zodResolver(shiftSchema),
    defaultValues: shift
      ? {
          mealTypeId: String(shift.mealTypeId), openDayOffset: String(shift.openDayOffset) as "-1" | "0", openTime: hhmm(shift.openTime),
          closeDayOffset: String(shift.closeDayOffset) as "-1" | "0", closeTime: hhmm(shift.closeTime), deliveryTime: hhmm(shift.deliveryTime),
        }
      : { mealTypeId: "", openDayOffset: "-1", openTime: "", closeDayOffset: "0", closeTime: "", deliveryTime: "" },
  });

  // BR-26.10: chọn loại bữa thì điền giờ mẫu; ngày của giờ mẫu suy theo giờ giao.
  const pickMealType = (id: string) => {
    form.setValue("mealTypeId", id, { shouldValidate: true });
    const m = setup.mealTypeOptions.find((x) => String(x.id) === id);
    if (!m?.defaultDeliveryTime) return;
    const delivery = m.defaultDeliveryTime;
    form.setValue("deliveryTime", hhmm(delivery));
    if (m.defaultOpenTime) { form.setValue("openTime", hhmm(m.defaultOpenTime)); form.setValue("openDayOffset", inferOffset(m.defaultOpenTime, delivery)); }
    if (m.defaultCloseTime) { form.setValue("closeTime", hhmm(m.defaultCloseTime)); form.setValue("closeDayOffset", inferOffset(m.defaultCloseTime, delivery)); }
  };

  const submit = form.handleSubmit(async (v) => {
    setProblem(undefined);
    try {
      const r = await save.mutateAsync({ id: shift?.id, body: toShiftRequest(v) });
      toast.success(r.message);
      onClose();
    } catch (e) {
      const err = e instanceof ApiError ? e : new ApiError(undefined);
      const fields = Object.entries(err.errors).filter(([k]) => k in v);
      fields.forEach(([k, message]) => form.setError(k as keyof ShiftFormValues, { message }));
      if (fields.length === 0) setProblem(err.message);
    }
  });

  const day = (name: "openDayOffset" | "closeDayOffset", label: string) => (
    <Controller name={name} control={form.control} render={({ field }) => (
      <Field>
        <FieldLabel htmlFor={name}>{label}</FieldLabel>
        <Select value={field.value} onValueChange={field.onChange}>
          <SelectTrigger id={name} className="w-full"><SelectValue /></SelectTrigger>
          <SelectContent>
            <SelectItem value="-1">Ngày hôm trước</SelectItem>
            <SelectItem value="0">Ngày phục vụ</SelectItem>
          </SelectContent>
        </Select>
      </Field>
    )} />
  );
  const time = (name: "openTime" | "closeTime" | "deliveryTime", label: string) => (
    <Controller name={name} control={form.control} render={({ field, fieldState }) => (
      <Field data-invalid={fieldState.invalid}>
        <FieldLabel htmlFor={name}>{label}</FieldLabel>
        <Input id={name} type="time" aria-invalid={fieldState.invalid} {...field} />
        {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
      </Field>
    )} />
  );

  return (
    <Dialog open onOpenChange={(o) => !o && onClose()}>
      <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>{shift ? `Sửa giờ ca ${shift.mealTypeName}` : "Thêm ca"}</DialogTitle>
          <DialogDescription>Giờ mở và giờ đóng đặt món tính theo ngày phục vụ; giờ giao nằm trong ngày phục vụ.</DialogDescription>
        </DialogHeader>
        {problem && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{problem}</p>}
        <form onSubmit={submit} noValidate className="space-y-4">
          {!shift && (
            <Controller name="mealTypeId" control={form.control} render={({ field, fieldState }) => (
              <Field data-invalid={fieldState.invalid}>
                <FieldLabel htmlFor="mealTypeId">Loại bữa</FieldLabel>
                <Select value={field.value} onValueChange={pickMealType}>
                  <SelectTrigger id="mealTypeId" className="w-full" aria-invalid={fieldState.invalid}><SelectValue placeholder="Chọn loại bữa" /></SelectTrigger>
                  <SelectContent>
                    {setup.mealTypeOptions.map((m) => <SelectItem key={m.id} value={String(m.id)}>{m.name}</SelectItem>)}
                  </SelectContent>
                </Select>
                {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
              </Field>
            )} />
          )}
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            {day("openDayOffset", "Ngày mở đặt món")}
            {time("openTime", "Giờ mở đặt món")}
            {day("closeDayOffset", "Ngày đóng đặt món")}
            {time("closeTime", "Giờ đóng đặt món")}
            {time("deliveryTime", "Giờ giao dự kiến")}
          </div>
          {shift && <p className="text-[0.8125rem] text-muted-foreground">{SHIFT_MSG.editNote}</p>}
          <DialogFooter>
            <Button type="button" variant="outline" onClick={onClose}>Hủy</Button>
            <Button type="submit" disabled={form.formState.isSubmitting}>{form.formState.isSubmitting ? "Đang lưu…" : "Lưu"}</Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
