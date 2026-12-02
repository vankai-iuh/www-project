import { useEffect, useRef, useState } from "react";
import { Controller, useFieldArray, useForm, useWatch, type Control, type UseFormReturn } from "react-hook-form";
import { useBlocker, useNavigate } from "react-router";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { ApiError } from "@/lib/api/client";
import { useDishCategories, type DishCategory } from "../api/dishes";
import type { PackageRequest } from "../api/packages";
import { useCreateStructureItem, useStructureItems, type StructureItem } from "../api/structure-items";
import { emptyGroup, MSG, quantityMeaning, validatePackage, type PackageFormValues } from "../package-schema";
import { PackageTree } from "./package-tree";

type Form = UseFormReturn<PackageFormValues>;
type Shared = {
  form: Form; values: PackageFormValues; categories: DishCategory[]; items: StructureItem[];
  ownedItems: Set<number>; err: (key: string) => React.ReactNode;
};

const ErrorBox = ({ children }: { children: React.ReactNode }) =>
  <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{children}</p>;

/** Luồng 8a: thêm cơ cấu món ngay trong nhóm, tên gợi ý "<tên nhóm> <số kế tiếp>". */
function AddItemInline({ category, count, onCreated }: { category: DishCategory; count: number; onCreated: (id: number) => void }) {
  const [name, setName] = useState<string>();
  const [error, setError] = useState<string>();
  const create = useCreateStructureItem();
  const add = async () => {
    if (!name?.trim()) return setError("Vui lòng nhập tên cơ cấu món.");
    try {
      const item = await create.mutateAsync({ dishCategoryId: category.id, displayName: name.trim() });
      setName(undefined);
      setError(undefined);
      onCreated(item.id);
    } catch (e) {
      const err = e as ApiError;
      setError(err.errors?.displayName ?? err.message);
    }
  };
  if (name === undefined) {
    return <Button type="button" size="sm" variant="outline" onClick={() => { setError(undefined); setName(`${category.name} ${count + 1}`); }}>Thêm cơ cấu món</Button>;
  }
  return (
    <div className="space-y-1">
      <div className="flex gap-2">
        <Input aria-label="Tên cơ cấu món" maxLength={100} value={name} onChange={(e) => setName(e.target.value)} />
        <Button type="button" size="sm" disabled={create.isPending} onClick={() => void add()}>Thêm</Button>
        <Button type="button" size="sm" variant="outline" onClick={() => setName(undefined)}>Hủy</Button>
      </div>
      {error && <p role="alert" className="text-[0.8125rem] text-destructive">{error}</p>}
    </div>
  );
}

function PortionBlock({ i, control, onRemove, s }: { i: number; control: Control<PackageFormValues>; onRemove: () => void; s: Shared }) {
  const { form, values, categories, items, ownedItems, err } = s;
  const groups = useFieldArray({ control, name: `portions.${i}.groups` });
  const [kept, setKept] = useState<Set<string>>(new Set()); // khung 9a đã bấm Giữ, khóa theo id nhóm và số cơ cấu món lúc bấm
  const portion = values.portions[i];
  if (!portion) return null; // useWatch trễ một lượt khi vừa thêm phần

  // Cơ cấu món đã chọn ở nhóm khác trong gói: tên phần dùng cho chữ "(đã dùng ở ...)".
  const usedAt = (j: number) => {
    const m = new Map<number, string>();
    values.portions.forEach((p, pi) => p.groups.forEach((g, gj) => {
      if (pi !== i || gj !== j) g.structureItemIds.forEach((id) => m.set(id, p.name.trim() || `Phần ${pi + 1}`));
    }));
    return m;
  };
  const setGroup = (j: number, patch: Partial<PackageFormValues["portions"][number]["groups"][number]>) =>
    form.setValue(`portions.${i}.groups.${j}`, { ...portion.groups[j], ...patch }, { shouldDirty: true });

  return (
    <section aria-label={`Phần ${i + 1}`} className="space-y-4 rounded-2xl bg-card p-4 shadow-card">
      <div className="flex items-end gap-3">
        <Controller name={`portions.${i}.name`} control={control} render={({ field }) => (
          <Field className="flex-1">
            <FieldLabel htmlFor={`portion-name-${i}`}>Tên phần</FieldLabel>
            <Input id={`portion-name-${i}`} maxLength={100} aria-invalid={!!s.err(`portions[${i}].name`)} {...field} />
            {err(`portions[${i}].name`)}
            {err(`portions[${i}]`)}
          </Field>
        )} />
        <Button type="button" variant="outline" onClick={onRemove}>Xóa phần</Button>
      </div>

      {groups.fields.map((f, j) => {
        const g = portion.groups[j];
        if (!g) return null;
        const base = `portions[${i}].groups[${j}]`;
        const taken = new Set(portion.groups.filter((_, x) => x !== j).map((x) => x.dishCategoryId));
        const options = categories.filter((c) => !taken.has(c.id) && (c.status === "ACTIVE" || c.id === g.dishCategoryId));
        const category = categories.find((c) => c.id === g.dishCategoryId);
        const elsewhere = usedAt(j);
        const list = items.filter((x) => x.dishCategoryId === g.dishCategoryId && (x.status === "ACTIVE" || ownedItems.has(x.id)));
        const k = g.structureItemIds.length;
        const oldMeaning = g.savedItemCount ? quantityMeaning(g.selectionQuantity, g.savedItemCount) : "";
        const newMeaning = quantityMeaning(g.selectionQuantity, k);
        const notice = !!oldMeaning && !!newMeaning && oldMeaning !== newMeaning && !kept.has(`${f.id}:${k}`);
        return (
          <div key={f.id} role="group" aria-label={`Phần ${i + 1}, nhóm ${j + 1}`} className="space-y-3 rounded-xl border p-3">
            <div className="grid grid-cols-1 gap-3 md:grid-cols-[1fr_10rem_auto] md:items-end">
              <Field>
                <FieldLabel htmlFor={`cat-${i}-${j}`}>Nhóm món</FieldLabel>
                <Select value={g.dishCategoryId ? String(g.dishCategoryId) : ""} onValueChange={(v) => setGroup(j, { dishCategoryId: Number(v), structureItemIds: [], selectionQuantity: 1, savedItemCount: undefined })}>
                  <SelectTrigger id={`cat-${i}-${j}`} className="w-full"><SelectValue placeholder="Chọn nhóm món" /></SelectTrigger>
                  <SelectContent>
                    {options.map((c) => <SelectItem key={c.id} value={String(c.id)}>{c.name}{c.status === "INACTIVE" && " (ngừng dùng)"}</SelectItem>)}
                  </SelectContent>
                </Select>
                {err(`${base}.dishCategoryId`)}
              </Field>
              <Field>
                <FieldLabel htmlFor={`role-${i}-${j}`}>Loại món</FieldLabel>
                <Select value={g.role} onValueChange={(v) => setGroup(j, { role: v as "MAIN" | "SIDE" })}>
                  <SelectTrigger id={`role-${i}-${j}`} className="w-full"><SelectValue /></SelectTrigger>
                  <SelectContent>
                    <SelectItem value="MAIN">Món chính</SelectItem>
                    <SelectItem value="SIDE">Món phụ</SelectItem>
                  </SelectContent>
                </Select>
              </Field>
              <Button type="button" variant="outline" size="sm" onClick={() => groups.remove(j)}>Xóa nhóm món</Button>
            </div>

            {category && (
              <>
                {list.length === 0 && <p className="text-[0.9375rem] text-muted-foreground">Nhóm chưa có cơ cấu món. Bấm Thêm cơ cấu món.</p>}
                <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
                  {list.map((x) => {
                    const on = g.structureItemIds.includes(x.id);
                    const other = elsewhere.get(x.id);
                    const inactive = x.status === "INACTIVE";
                    return (
                      <label key={x.id} className="flex items-center gap-2 text-[0.9375rem]">
                        <Checkbox
                          checked={on} disabled={!!other || (inactive && !on)}
                          onCheckedChange={(v) => setGroup(j, { structureItemIds: v === true ? [...g.structureItemIds, x.id] : g.structureItemIds.filter((id) => id !== x.id) })}
                        />
                        {x.displayName}{inactive && " (ngừng dùng)"}{other && ` (đã dùng ở ${other})`}
                      </label>
                    );
                  })}
                </div>
                <AddItemInline
                  category={category} count={items.filter((x) => x.dishCategoryId === category.id).length}
                  onCreated={(id) => setGroup(j, { structureItemIds: [...portion.groups[j].structureItemIds, id] })}
                />
              </>
            )}
            {err(base)}

            <div className="flex flex-wrap items-center gap-3">
              <FieldLabel htmlFor={`qty-${i}-${j}`}>Số lượng chọn</FieldLabel>
              <Input
                id={`qty-${i}-${j}`} type="number" min={1} max={k || undefined} className="w-20" aria-invalid={!!err(`${base}.selectionQuantity`)}
                value={g.selectionQuantity || ""} onChange={(e) => setGroup(j, { selectionQuantity: e.target.value === "" ? 0 : Number(e.target.value) })}
              />
              <span className="text-[0.9375rem] text-muted-foreground">{newMeaning}</span>
            </div>
            {err(`${base}.selectionQuantity`)}

            {notice && (
              <div role="status" className="space-y-2 rounded-lg bg-status-warning-bg px-3.5 py-3 text-[0.9375rem]">
                <p>Số lượng chọn {g.selectionQuantity}: đổi từ {oldMeaning} thành {newMeaning}</p>
                <div className="flex gap-2">
                  <Button type="button" size="sm" variant="outline" onClick={() => setKept((p) => new Set(p).add(`${f.id}:${k}`))}>Giữ</Button>
                  <Button type="button" size="sm" variant="outline" onClick={() => document.getElementById(`qty-${i}-${j}`)?.focus()}>Đổi</Button>
                </div>
              </div>
            )}
          </div>
        );
      })}
      <Button type="button" variant="outline" onClick={() => groups.append(emptyGroup(groups.fields.length === 0))}>Thêm nhóm món</Button>
    </section>
  );
}

/**
 * Trình soạn gói suất mẫu (design/ui/UC-28-goi-suat-mau.md mục 2 đến 4). Nhận dữ liệu đầu và hàm gửi qua props để UC-16 dùng lại khi sửa bản chép.
 * Lỗi hiển thị theo khóa phẳng portions[i].groups[j].field, cùng dạng với `errors` của backend.
 */
export function PackageEditor({ defaultValues, cancelTo = "/supplier/packages", onSubmit }: {
  defaultValues: PackageFormValues; cancelTo?: string; onSubmit: (request: PackageRequest) => Promise<void>;
}) {
  const navigate = useNavigate();
  const form = useForm<PackageFormValues>({ defaultValues });
  const portions = useFieldArray({ control: form.control, name: "portions" });
  const categories = useDishCategories();
  const items = useStructureItems();
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [problem, setProblem] = useState<string>();
  const [saving, setSaving] = useState(false);
  const bypass = useRef(false); // đang lưu thành công thì trang cha điều hướng, không hỏi rời trang
  const dirty = form.formState.isDirty;
  const blocker = useBlocker(() => dirty && !bypass.current);
  const values = useWatch({ control: form.control }) as PackageFormValues;

  useEffect(() => {
    if (!dirty) return;
    const onBeforeUnload = (e: BeforeUnloadEvent) => {
      if (bypass.current) return;
      e.preventDefault();
      e.returnValue = "";
    };
    window.addEventListener("beforeunload", onBeforeUnload);
    return () => window.removeEventListener("beforeunload", onBeforeUnload);
  }, [dirty]);

  useEffect(() => {
    document.querySelector("[data-error]")?.scrollIntoView?.({ block: "center", behavior: "smooth" });
  }, [errors, problem]);

  const err = (key: string) => errors[key] && <p role="alert" data-error className="text-[0.8125rem] text-destructive">{errors[key]}</p>;
  const shared: Shared = {
    form, values, categories: categories.data ?? [], items: items.data ?? [], err,
    ownedItems: new Set(defaultValues.portions.flatMap((p) => p.groups.flatMap((g) => g.structureItemIds))),
  };

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setProblem(undefined);
    const { errors: found, request } = validatePackage(form.getValues());
    setErrors(found);
    if (!request) return;
    setSaving(true);
    bypass.current = true;
    try {
      await onSubmit(request);
    } catch (x) {
      bypass.current = false;
      const apiError = x instanceof ApiError ? x : new ApiError(undefined);
      setErrors(apiError.errors);
      if (Object.keys(apiError.errors).length === 0) setProblem(apiError.message);
    } finally {
      setSaving(false);
    }
  };

  if (categories.isPending || items.isPending) return <p>Đang tải…</p>;
  const loadError = categories.error ?? items.error;
  if (loadError) return <ErrorBox>{loadError.message}</ErrorBox>;

  return (
    <form onSubmit={(e) => void submit(e)} noValidate className="grid grid-cols-1 gap-6 pb-20 md:grid-cols-[2fr_1fr] md:items-start md:pb-0">
      <div className="space-y-4">
        {(problem || errors.portions) && <ErrorBox>{problem ?? errors.portions}</ErrorBox>}
        <div className="grid grid-cols-1 gap-4 md:grid-cols-[10rem_1fr]">
          <Field>
            <FieldLabel htmlFor="package-code">Mã gói</FieldLabel>
            {defaultValues.code
              ? <Input id="package-code" readOnly value={defaultValues.code} />
              : <p id="package-code" className="text-[0.9375rem] text-muted-foreground">Mã gói được cấp khi lưu.</p>}
          </Field>
          <Controller name="name" control={form.control} render={({ field }) => (
            <Field>
              <FieldLabel htmlFor="package-name">Tên gói</FieldLabel>
              <Input id="package-name" maxLength={255} aria-invalid={!!errors.name} {...field} />
              {err("name")}
            </Field>
          )} />
        </div>

        {portions.fields.map((f, i) => (
          <PortionBlock key={f.id} i={i} control={form.control} onRemove={() => portions.remove(i)} s={shared} />
        ))}
        <Button type="button" variant="outline" onClick={() => portions.append({ name: "", groups: [emptyGroup(true)] })}>Thêm phần</Button>
      </div>

      <aside className="md:sticky md:top-4">
        <PackageTree values={values} categories={shared.categories} items={shared.items} />
      </aside>

      <div className="fixed inset-x-0 bottom-[calc(3.5rem+env(safe-area-inset-bottom))] z-10 flex gap-2 border-t bg-card p-3 md:static md:col-span-full md:justify-end md:border-0 md:bg-transparent md:p-0">
        <Button type="button" variant="outline" className="flex-1 md:flex-none" onClick={() => void navigate(cancelTo)}>Hủy</Button>
        <Button type="submit" className="flex-1 md:flex-none" disabled={saving}>{saving ? "Đang lưu…" : "Lưu"}</Button>
      </div>

      <Dialog open={blocker.state === "blocked"} onOpenChange={(o) => !o && blocker.state === "blocked" && blocker.reset()}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Rời trang</DialogTitle>
            <DialogDescription>{MSG.leave}</DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button type="button" variant="outline" onClick={() => blocker.state === "blocked" && blocker.reset()}>Ở lại</Button>
            <Button type="button" onClick={() => blocker.state === "blocked" && blocker.proceed()}>Rời trang</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </form>
  );
}
