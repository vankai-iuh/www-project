import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { Controller, useForm } from "react-hook-form";
import { toast } from "sonner";
import { ImageUploadButton } from "@/components/image-upload-button";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldError, FieldGroup, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { ApiError } from "@/lib/api/client";
import {
  useCreateDish, useUpdateDish, useUploadDishImage, type Dish, type DishCategory, type DishUsage,
} from "../api/dishes";
import { dishSchema, NO_CATEGORY_CONFIRM, type DishFormValues } from "../dish-schema";
import { DishThumb } from "./dish-thumb";
import { DishUsageList } from "./dish-usage-list";

/** Hộp thoại thêm hoặc sửa món (design/ui/UC-25-ngan-hang-mon.md mục 2 đến 4). Gắn khi mở, bỏ khi đóng để form luôn mới. */
export function DishFormDialog({ dish: initial, categories, onClose, onImageChanged }: {
  dish?: Dish; categories: DishCategory[]; onClose: () => void; onImageChanged: (id: number) => void;
}) {
  const [dish, setDish] = useState(initial); // thêm món mà lỗi ảnh: chuyển sang sửa món vừa tạo
  const [imageError, setImageError] = useState<string>();
  const [problem, setProblem] = useState<string>();
  const [usage, setUsage] = useState<DishUsage>();
  const [confirming, setConfirming] = useState<DishFormValues>();
  const [saving, setSaving] = useState(false);
  const [file, setFile] = useState<File>();
  const [uploaded, setUploaded] = useState(0); // đếm lần tải ảnh khi sửa, làm mới ảnh xem trước
  const create = useCreateDish();
  const update = useUpdateDish();
  const upload = useUploadDishImage();
  const form = useForm<DishFormValues>({
    resolver: zodResolver(dishSchema),
    defaultValues: {
      code: dish?.code ?? "", name: dish?.name ?? "", description: dish?.description ?? "",
      categoryIds: dish?.categories.map((c) => c.id) ?? [],
    },
  });
  const owned = new Set(dish?.categories.map((c) => c.id));
  // Nhóm ngừng dùng chỉ hiện khi món đang có; bỏ đánh dấu được nhưng không đánh dấu lại được.
  const options = categories.filter((c) => c.status === "ACTIVE" || owned.has(c.id));

  const save = async (v: DishFormValues, confirmNoCategory: boolean) => {
    setProblem(undefined);
    setUsage(undefined);
    setSaving(true);
    const body = { ...v, description: v.description.trim(), confirmNoCategory: confirmNoCategory || undefined };
    try {
      if (dish) {
        await update.mutateAsync({ id: dish.id, body });
        toast.success(`Đã cập nhật món ${v.name} (${dish.code}).`);
      } else {
        const created = await create.mutateAsync(body);
        toast.success(`Đã thêm món ${created.name} (${created.code}).`);
        if (file) {
          try {
            await upload.mutateAsync({ id: created.id, file });
            onImageChanged(created.id);
          } catch (e) {
            setDish(created);
            setFile(undefined);
            setImageError((e as Error).message);
            return; // giữ hộp thoại mở để thấy câu lỗi dưới ô Ảnh
          }
        }
      }
      onClose();
    } catch (e) {
      const err = e instanceof ApiError ? e : new ApiError(undefined);
      Object.entries(err.errors).forEach(([k, message]) => form.setError(k as keyof DishFormValues, { message }, { shouldFocus: true }));
      if (err.message === "Mã món đã tồn tại.") form.setError("code", { message: err.message }, { shouldFocus: true });
      else if (Object.keys(err.errors).length === 0) setProblem(err.message);
      const u = err.properties.usage;
      if (u) setUsage(u as DishUsage);
    } finally {
      setSaving(false);
    }
  };
  const submit = form.handleSubmit((v) => (v.categoryIds.length === 0 ? setConfirming(v) : save(v, false)));

  return (
    <>
      <Dialog open onOpenChange={(o) => !o && onClose()}>
        <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-xl">
          <DialogHeader>
            <DialogTitle>{dish ? "Sửa món" : "Thêm món"}</DialogTitle>
            <DialogDescription className="sr-only">Nhập thông tin món trong ngân hàng món.</DialogDescription>
          </DialogHeader>
          {problem && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{problem}</p>}
          {usage && <DishUsageList usage={usage} />}
          <form onSubmit={submit} noValidate className="space-y-4">
            <FieldGroup>
              <Controller name="code" control={form.control} render={({ field, fieldState }) => (
                <Field data-invalid={fieldState.invalid}>
                  <FieldLabel htmlFor="dish-code">Mã món</FieldLabel>
                  <Input
                    id="dish-code" maxLength={20} readOnly={!!dish} aria-invalid={fieldState.invalid} {...field}
                    onChange={(e) => field.onChange(e.target.value.toUpperCase())}
                  />
                  {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
                </Field>
              )} />
              <Controller name="name" control={form.control} render={({ field, fieldState }) => (
                <Field data-invalid={fieldState.invalid}>
                  <FieldLabel htmlFor="dish-name">Tên món</FieldLabel>
                  <Input id="dish-name" maxLength={255} aria-invalid={fieldState.invalid} {...field} />
                  {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
                </Field>
              )} />
              <Controller name="categoryIds" control={form.control} render={({ field }) => (
                <Field>
                  <FieldLabel>Nhóm món</FieldLabel>
                  <div className="grid gap-2 md:grid-cols-2">
                    {options.map((c) => {
                      const on = field.value.includes(c.id);
                      const inactive = c.status === "INACTIVE";
                      return (
                        <label key={c.id} className="flex items-center gap-2 text-[0.9375rem]">
                          <Checkbox
                            checked={on} disabled={inactive && !on}
                            onCheckedChange={(v) => field.onChange(v === true ? [...field.value, c.id] : field.value.filter((x) => x !== c.id))}
                          />
                          {c.name}{inactive && " (ngừng dùng)"}
                        </label>
                      );
                    })}
                  </div>
                </Field>
              )} />
              <Controller name="description" control={form.control} render={({ field, fieldState }) => (
                <Field data-invalid={fieldState.invalid}>
                  <FieldLabel htmlFor="dish-description">Mô tả</FieldLabel>
                  <Textarea id="dish-description" maxLength={1000} aria-invalid={fieldState.invalid} {...field} />
                  {fieldState.invalid && <FieldError errors={[fieldState.error]} />}
                </Field>
              )} />
              <Field>
                <FieldLabel>Ảnh</FieldLabel>
                <div className="flex items-end gap-4">
                  {dish && <DishThumb id={dish.id} name={dish.name} hasImage={dish.hasImage || uploaded > 0} version={uploaded} className="size-24 text-3xl" />}
                  <ImageUploadButton
                    label={dish ? "Đổi ảnh" : "Chọn ảnh"} pending={upload.isPending}
                    onFile={dish
                      ? (f) => upload.mutateAsync({ id: dish.id, file: f }).then(() => { setImageError(undefined); setUploaded((n) => n + 1); onImageChanged(dish.id); toast.success("Đã cập nhật ảnh món."); })
                      : async (f) => setFile(f)}
                  />
                </div>
                {imageError && <p role="alert" className="text-[0.8125rem] text-destructive">{imageError}</p>}
                {file && <p className="text-[0.8125rem] text-muted-foreground">Đã chọn: {file.name}</p>}
              </Field>
            </FieldGroup>
            <DialogFooter>
              <Button type="button" variant="outline" onClick={onClose}>Hủy</Button>
              <Button type="submit" disabled={saving}>{saving ? "Đang lưu…" : "Lưu"}</Button>
            </DialogFooter>
          </form>
        </DialogContent>
      </Dialog>
      <Dialog open={!!confirming} onOpenChange={(o) => !o && setConfirming(undefined)}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Lưu món chưa có nhóm</DialogTitle>
            <DialogDescription>{NO_CATEGORY_CONFIRM}</DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button type="button" variant="outline" onClick={() => setConfirming(undefined)}>Quay lại</Button>
            <Button type="button" disabled={saving} onClick={() => { const v = confirming!; setConfirming(undefined); void save(v, true); }}>Vẫn lưu</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </>
  );
}
