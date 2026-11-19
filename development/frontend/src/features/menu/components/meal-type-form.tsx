import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import { z } from "zod";
import { Button } from "@/components/ui/button";
import { Field, FieldError, FieldGroup, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";

// Câu thông báo chép đúng đặc tả, trùng với @NotBlank, @NotNull của backend.
const schema = z.object({
  name: z.string().trim().min(1, "Vui lòng nhập tên loại bữa."),
  defaultOpenTime: z.string().min(1, "Vui lòng nhập giờ mở đặt món."),
  defaultCloseTime: z.string().min(1, "Vui lòng nhập giờ đóng đặt món."),
  defaultDeliveryTime: z.string().min(1, "Vui lòng nhập giờ giao."),
});

export type MealTypeFormValues = z.infer<typeof schema>;

const fields = [
  { name: "name", label: "Tên loại bữa", type: "text" },
  { name: "defaultOpenTime", label: "Giờ mở đặt món", type: "time" },
  { name: "defaultCloseTime", label: "Giờ đóng đặt món", type: "time" },
  { name: "defaultDeliveryTime", label: "Giờ giao", type: "time" },
] as const;

export function MealTypeForm({ onSubmit, pending }: { onSubmit: (v: MealTypeFormValues) => void; pending?: boolean }) {
  const form = useForm<MealTypeFormValues>({
    resolver: zodResolver(schema),
    defaultValues: { name: "", defaultOpenTime: "", defaultCloseTime: "", defaultDeliveryTime: "" },
  });

  return (
    <form onSubmit={form.handleSubmit(onSubmit)} noValidate>
      <FieldGroup>
        {fields.map((f) => (
          <Controller
            key={f.name}
            name={f.name}
            control={form.control}
            render={({ field, fieldState }) => (
              <Field data-invalid={fieldState.invalid}>
                <FieldLabel htmlFor={f.name}>{f.label}</FieldLabel>
                <Input id={f.name} type={f.type} aria-invalid={fieldState.invalid} {...field} />
                {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
              </Field>
            )}
          />
        ))}
        <Button type="submit" disabled={pending}>Lưu</Button>
      </FieldGroup>
    </form>
  );
}
