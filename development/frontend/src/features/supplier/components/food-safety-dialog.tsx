import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import { z } from "zod";
import { FilePicker } from "@/components/file-picker";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { TextInput } from "@/components/text-input";
import { ApiError } from "@/lib/api/client";
import { FILE_ERROR, validFile } from "@/lib/validation";
import type { FoodSafetyInput } from "../api/profile";

// Câu trùng với FoodSafetyCertRequest và SupplierProfileService ở backend.
const schema = z
  .object({
    file: z.instanceof(File, { message: "Vui lòng đính kèm giấy chứng nhận an toàn thực phẩm." })
      .nullable().refine((f) => f !== null, "Vui lòng đính kèm giấy chứng nhận an toàn thực phẩm.")
      .refine((f) => !f || validFile(f), FILE_ERROR),
    issuedOn: z.string().min(1, "Vui lòng nhập ngày cấp."),
    expiresOn: z.string().min(1, "Vui lòng nhập ngày hết hạn."),
  })
  .superRefine((v, ctx) => {
    // yyyy-MM-dd so sánh được theo chuỗi
    if (v.issuedOn && v.expiresOn && v.expiresOn <= v.issuedOn) {
      ctx.addIssue({ code: "custom", path: ["expiresOn"], message: "Ngày hết hạn phải sau ngày cấp." });
    }
  });

type Input = z.input<typeof schema>;

/** Luồng 3a: tải giấy chứng nhận an toàn thực phẩm. Hộp chỉ đóng khi lưu thành công. */
export function FoodSafetyDialog({ open, onOpenChange, onSubmit }: {
  open: boolean; onOpenChange: (open: boolean) => void; onSubmit: (v: FoodSafetyInput) => Promise<unknown>;
}) {
  const form = useForm<Input, unknown, z.output<typeof schema>>({
    resolver: zodResolver(schema), defaultValues: { file: null, issuedOn: "", expiresOn: "" },
  });
  const submit = form.handleSubmit(async (v) => {
    try {
      await onSubmit({ file: v.file!, issuedOn: v.issuedOn, expiresOn: v.expiresOn });
      form.reset();
      onOpenChange(false);
    } catch (e) {
      const errors = e instanceof ApiError ? e.errors : {};
      Object.entries(errors).forEach(([name, message]) => form.setError(name as keyof Input, { message }, { shouldFocus: true }));
      if (Object.keys(errors).length === 0) form.setError("root", { message: e instanceof Error ? e.message : "Đã có lỗi xảy ra." });
    }
  });
  return (
    <Dialog open={open} onOpenChange={(o) => { if (!o) form.reset(); onOpenChange(o); }}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Tải giấy chứng nhận an toàn thực phẩm</DialogTitle>
        </DialogHeader>
        <form id="food-safety-form" onSubmit={submit} noValidate className="space-y-4">
          <Controller
            name="file"
            control={form.control}
            render={({ field, fieldState }) => (
              <FilePicker
                id="file" label="Giấy chứng nhận" value={field.value as File | null}
                onChange={field.onChange} onBlur={field.onBlur} error={fieldState.error}
              />
            )}
          />
          <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
            <TextInput control={form.control} name="issuedOn" label="Ngày cấp" props={{ type: "date" }} />
            <TextInput control={form.control} name="expiresOn" label="Ngày hết hạn" props={{ type: "date" }} />
          </div>
          {form.formState.errors.root && <p role="alert" className="text-[0.9375rem] text-destructive">{form.formState.errors.root.message}</p>}
        </form>
        <DialogFooter>
          <Button type="submit" form="food-safety-form" disabled={form.formState.isSubmitting}>
            {form.formState.isSubmitting ? "Đang lưu…" : "Lưu giấy chứng nhận"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
