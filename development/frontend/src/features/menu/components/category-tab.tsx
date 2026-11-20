import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { Controller, useForm } from "react-hook-form";
import { toast } from "sonner";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldError, FieldGroup, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { ApiError } from "@/lib/api/client";
import {
  useCreateCategory, useDishCategories, useRenameCategory, useSetCategoryActive, type DishCategory,
} from "../api/dishes";
import { categorySchema, type CategoryFormValues } from "../dish-schema";

function CategoryDialog({ category, onClose }: { category?: DishCategory; onClose: () => void }) {
  const [problem, setProblem] = useState<string>();
  const create = useCreateCategory();
  const rename = useRenameCategory();
  const form = useForm<CategoryFormValues>({
    resolver: zodResolver(categorySchema), defaultValues: { code: category?.code ?? "", name: category?.name ?? "" },
  });
  const submit = form.handleSubmit(async (v) => {
    setProblem(undefined);
    try {
      if (category) {
        await rename.mutateAsync({ id: category.id, name: v.name });
        toast.success(`Đã cập nhật nhóm món ${v.name}.`);
      } else {
        await create.mutateAsync(v);
        toast.success(`Đã thêm nhóm món ${v.name}.`);
      }
      onClose();
    } catch (e) {
      const err = e instanceof ApiError ? e : new ApiError(undefined);
      Object.entries(err.errors).forEach(([k, message]) => form.setError(k as keyof CategoryFormValues, { message }, { shouldFocus: true }));
      if (err.message === "Mã nhóm món đã tồn tại.") form.setError("code", { message: err.message }, { shouldFocus: true });
      else if (Object.keys(err.errors).length === 0) setProblem(err.message);
    }
  });
  return (
    <Dialog open onOpenChange={(o) => !o && onClose()}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>{category ? "Sửa tên nhóm món" : "Thêm nhóm món"}</DialogTitle>
          <DialogDescription className="sr-only">Nhập thông tin nhóm món.</DialogDescription>
        </DialogHeader>
        {problem && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{problem}</p>}
        <form onSubmit={submit} noValidate className="space-y-4">
          <FieldGroup>
            <Controller name="code" control={form.control} render={({ field, fieldState }) => (
              <Field data-invalid={fieldState.invalid}>
                <FieldLabel htmlFor="category-code">Mã</FieldLabel>
                <Input
                  id="category-code" maxLength={20} readOnly={!!category} aria-invalid={fieldState.invalid} {...field}
                  onChange={(e) => field.onChange(e.target.value.toUpperCase())}
                />
                {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
              </Field>
            )} />
            <Controller name="name" control={form.control} render={({ field, fieldState }) => (
              <Field data-invalid={fieldState.invalid}>
                <FieldLabel htmlFor="category-name">Tên</FieldLabel>
                <Input id="category-name" maxLength={255} aria-invalid={fieldState.invalid} {...field} />
                {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
              </Field>
            )} />
          </FieldGroup>
          <DialogFooter>
            <Button type="button" variant="outline" onClick={onClose}>Hủy</Button>
            <Button type="submit" disabled={form.formState.isSubmitting}>{form.formState.isSubmitting ? "Đang lưu…" : "Lưu"}</Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}

/** Thẻ "Nhóm món" (design/ui/UC-25-ngan-hang-mon.md luồng 3e). */
export function CategoryTab() {
  const [editing, setEditing] = useState<DishCategory | "new">();
  const categories = useDishCategories();
  const setActive = useSetCategoryActive();
  const toggle = (c: DishCategory) =>
    setActive.mutateAsync({ id: c.id, active: c.status === "INACTIVE" }).then(
      () => toast.success(c.status === "ACTIVE" ? `Đã ngừng dùng nhóm món ${c.name}.` : `Đã dùng lại nhóm món ${c.name}.`),
      (e: Error) => toast.error(e.message),
    );
  return (
    <div className="space-y-4">
      <div className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
        <p className="text-[0.9375rem] text-muted-foreground">
          Nhóm ngừng dùng không chọn được cho món mới và cơ cấu mới; món, gói và thực đơn đang dùng nhóm giữ nguyên.
        </p>
        <Button type="button" className="w-full md:w-auto" onClick={() => setEditing("new")}>Thêm nhóm món</Button>
      </div>
      {categories.isPending && <p>Đang tải…</p>}
      {categories.error && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{categories.error.message}</p>}
      {categories.data?.length === 0 && <p>Chưa có nhóm món nào. Bấm Thêm nhóm món để bắt đầu.</p>}
      {!!categories.data?.length && (
        <ul className="divide-y rounded-2xl bg-card shadow-card">
          {categories.data.map((c) => (
            <li key={c.id} className="flex flex-wrap items-center gap-x-4 gap-y-2 px-4 py-3">
              <span className="w-40 break-all text-[0.9375rem] text-muted-foreground">{c.code}</span>
              <span className="min-w-0 flex-1 font-semibold">{c.name}</span>
              <Badge variant={c.status === "ACTIVE" ? "success" : "pending"}>{c.status === "ACTIVE" ? "Đang dùng" : "Ngừng dùng"}</Badge>
              <div className="flex gap-2">
                <Button type="button" size="sm" variant="outline" aria-label={`Sửa tên nhóm món ${c.name}`} onClick={() => setEditing(c)}>Sửa tên</Button>
                <Button type="button" size="sm" variant="outline" disabled={setActive.isPending} aria-label={`${c.status === "ACTIVE" ? "Ngừng dùng" : "Dùng lại"} nhóm món ${c.name}`} onClick={() => void toggle(c)}>
                  {c.status === "ACTIVE" ? "Ngừng dùng" : "Dùng lại"}
                </Button>
              </div>
            </li>
          ))}
        </ul>
      )}
      {editing && <CategoryDialog key={editing === "new" ? "new" : editing.id} category={editing === "new" ? undefined : editing} onClose={() => setEditing(undefined)} />}
    </div>
  );
}
