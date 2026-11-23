import { useState } from "react";
import { toast } from "sonner";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldError, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { ApiError } from "@/lib/api/client";
import { useDishCategories } from "../api/dishes";
import {
  useCreateStructureItem, useDeleteStructureItem, useRenameStructureItem, useSetStructureItemActive, useStructureItems,
  type StructureItem, type StructureItemFilter,
} from "../api/structure-items";

const ALL = "all";

/** Hộp thoại thêm (có chọn nhóm) hoặc đổi tên cơ cấu món (design/ui/UC-28-goi-suat-mau.md mục 2, thẻ Cơ cấu món). */
function ItemDialog({ item, items, onClose }: { item?: StructureItem; items: StructureItem[]; onClose: () => void }) {
  const categories = useDishCategories();
  const create = useCreateStructureItem();
  const rename = useRenameStructureItem();
  const [categoryId, setCategoryId] = useState(item?.dishCategoryId ?? 0);
  const [name, setName] = useState(item?.displayName ?? "");
  const [touched, setTouched] = useState(false); // chưa gõ thì tên gợi ý đi theo nhóm đã chọn
  const [error, setError] = useState<string>();
  const [problem, setProblem] = useState<string>();
  const pick = (v: string) => {
    const id = Number(v);
    setCategoryId(id);
    if (!touched) setName(`${categories.data?.find((c) => c.id === id)?.name ?? ""} ${items.filter((x) => x.dishCategoryId === id).length + 1}`);
  };
  const save = async () => {
    setError(undefined);
    setProblem(undefined);
    if (!item && !categoryId) return setProblem("Vui lòng chọn nhóm món.");
    if (!name.trim()) return setError("Vui lòng nhập tên cơ cấu món.");
    try {
      const saved = item
        ? await rename.mutateAsync({ id: item.id, displayName: name.trim() })
        : await create.mutateAsync({ dishCategoryId: categoryId, displayName: name.trim() });
      toast.success(item ? `Đã cập nhật cơ cấu món ${saved.displayName}.` : `Đã thêm cơ cấu món ${saved.displayName}.`);
      onClose();
    } catch (e) {
      const err = e as ApiError;
      if (err.errors?.displayName) setError(err.errors.displayName);
      else setProblem(err.message);
    }
  };
  return (
    <Dialog open onOpenChange={(o) => !o && onClose()}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>{item ? "Đổi tên cơ cấu món" : "Thêm cơ cấu món"}</DialogTitle>
          <DialogDescription className="sr-only">Nhập thông tin cơ cấu món.</DialogDescription>
        </DialogHeader>
        {problem && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{problem}</p>}
        <div className="space-y-4">
          <Field>
            <FieldLabel htmlFor="item-category">Nhóm món</FieldLabel>
            <Select value={categoryId ? String(categoryId) : ""} onValueChange={pick} disabled={!!item}>
              <SelectTrigger id="item-category" className="w-full"><SelectValue placeholder="Chọn nhóm món" /></SelectTrigger>
              <SelectContent>
                {categories.data?.filter((c) => c.status === "ACTIVE" || c.id === categoryId).map((c) => <SelectItem key={c.id} value={String(c.id)}>{c.name}</SelectItem>)}
              </SelectContent>
            </Select>
          </Field>
          <Field data-invalid={!!error}>
            <FieldLabel htmlFor="item-name">Tên hiển thị</FieldLabel>
            <Input id="item-name" maxLength={100} aria-invalid={!!error} value={name} onChange={(e) => { setTouched(true); setName(e.target.value); }} />
            {error && <FieldError errors={[{ message: error }]} />}
          </Field>
        </div>
        <DialogFooter>
          <Button type="button" variant="outline" onClick={onClose}>Hủy</Button>
          <Button type="button" disabled={create.isPending || rename.isPending} onClick={() => void save()}>Lưu</Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

/** Thẻ "Cơ cấu món" (design/ui/UC-28-goi-suat-mau.md mục 2, BR-28.9). */
export function StructureItemTab() {
  const [filter, setFilter] = useState<StructureItemFilter>({});
  const [editing, setEditing] = useState<StructureItem | "new">();
  const [deleting, setDeleting] = useState<StructureItem>();
  const [deleteError, setDeleteError] = useState<string>();
  const [deleteBlocked, setDeleteBlocked] = useState(false);
  const categories = useDishCategories();
  const all = useStructureItems(); // không lọc: để đếm số kế tiếp của nhóm cho tên gợi ý
  const items = useStructureItems(filter);
  const setActive = useSetStructureItemActive();
  const remove = useDeleteStructureItem();
  const busy = setActive.isPending || remove.isPending;
  const filtered = filter.categoryId !== undefined || filter.status !== undefined;

  const toggle = (x: StructureItem) =>
    setActive.mutateAsync({ id: x.id, active: x.status === "INACTIVE" }).then(
      () => { toast.success(x.status === "ACTIVE" ? `Đã ngừng dùng cơ cấu món ${x.displayName}.` : `Đã dùng lại cơ cấu món ${x.displayName}.`); return true; },
      (e: Error) => { toast.error(e.message); return false; },
    );
  const confirmDelete = async (x: StructureItem) => {
    try {
      await remove.mutateAsync(x.id);
      toast.success(`Đã xóa cơ cấu món ${x.displayName}.`);
      setDeleting(undefined);
    } catch (e) {
      setDeleteError((e as Error).message);
      setDeleteBlocked((e as ApiError).status === 409);
    }
  };

  return (
    <div className="space-y-4">
      <p className="text-[0.9375rem] text-muted-foreground">
        Mỗi cơ cấu món trong gói là một dòng trên thực đơn tuần. Cơ cấu món đã dùng trong gói chỉ ngừng dùng được, không xóa.
      </p>
      <div className="flex flex-col gap-3 md:flex-row md:items-end">
        <Field className="md:w-56">
          <FieldLabel htmlFor="filter-item-category">Nhóm món</FieldLabel>
          <Select value={String(filter.categoryId ?? ALL)} onValueChange={(v) => setFilter({ ...filter, categoryId: v === ALL ? undefined : Number(v) })}>
            <SelectTrigger id="filter-item-category" className="w-full"><SelectValue /></SelectTrigger>
            <SelectContent>
              <SelectItem value={ALL}>Tất cả</SelectItem>
              {categories.data?.map((c) => <SelectItem key={c.id} value={String(c.id)}>{c.name}</SelectItem>)}
            </SelectContent>
          </Select>
        </Field>
        <Field className="md:w-56">
          <FieldLabel htmlFor="filter-item-status">Trạng thái</FieldLabel>
          <Select value={filter.status ?? ALL} onValueChange={(v) => setFilter({ ...filter, status: v === ALL ? undefined : (v as StructureItem["status"]) })}>
            <SelectTrigger id="filter-item-status" className="w-full"><SelectValue /></SelectTrigger>
            <SelectContent>
              <SelectItem value={ALL}>Tất cả</SelectItem>
              <SelectItem value="ACTIVE">Đang dùng</SelectItem>
              <SelectItem value="INACTIVE">Ngừng dùng</SelectItem>
            </SelectContent>
          </Select>
        </Field>
        <Button type="button" className="w-full md:ml-auto md:w-auto" disabled={!categories.data} onClick={() => setEditing("new")}>Thêm cơ cấu món</Button>
      </div>

      {items.isPending && <p>Đang tải…</p>}
      {items.error && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{items.error.message}</p>}
      {items.data?.length === 0 && <p>{filtered ? "Không có cơ cấu món phù hợp với bộ lọc." : "Chưa có cơ cấu món nào. Bấm Thêm cơ cấu món để bắt đầu."}</p>}
      {!!items.data?.length && (
        <ul className="divide-y rounded-2xl bg-card shadow-card">
          {items.data.map((x) => (
            <li key={x.id} className="flex flex-wrap items-center gap-x-4 gap-y-2 px-4 py-3">
              <span className="min-w-0 flex-1 font-semibold">{x.displayName}</span>
              <Badge variant="secondary">{x.categoryName}</Badge>
              <Badge variant={x.status === "ACTIVE" ? "success" : "pending"}>{x.status === "ACTIVE" ? "Đang dùng" : "Ngừng dùng"}</Badge>
              <div className="flex flex-wrap gap-2">
                {x.status === "ACTIVE" && <Button type="button" size="sm" variant="outline" aria-label={`Đổi tên cơ cấu món ${x.displayName}`} onClick={() => setEditing(x)}>Đổi tên</Button>}
                <Button type="button" size="sm" variant="outline" disabled={busy} aria-label={`${x.status === "ACTIVE" ? "Ngừng dùng" : "Dùng lại"} cơ cấu món ${x.displayName}`} onClick={() => void toggle(x)}>
                  {x.status === "ACTIVE" ? "Ngừng dùng" : "Dùng lại"}
                </Button>
                <Button type="button" size="sm" variant="outline" aria-label={`Xóa cơ cấu món ${x.displayName}`} onClick={() => { setDeleteError(undefined); setDeleteBlocked(false); setDeleting(x); }}>Xóa</Button>
              </div>
            </li>
          ))}
        </ul>
      )}

      {editing && <ItemDialog key={editing === "new" ? "new" : editing.id} item={editing === "new" ? undefined : editing} items={all.data ?? []} onClose={() => setEditing(undefined)} />}

      <Dialog open={!!deleting} onOpenChange={(o) => !o && setDeleting(undefined)}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Xóa cơ cấu món</DialogTitle>
            <DialogDescription>{deleteError ?? `Xóa cơ cấu món ${deleting?.displayName}?`}</DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button type="button" variant="outline" onClick={() => setDeleting(undefined)}>Hủy</Button>
            {deleteBlocked && deleting?.status === "ACTIVE" && (
              <Button type="button" variant="outline" disabled={busy} onClick={() => void toggle(deleting).then((ok) => ok && setDeleting(undefined))}>Ngừng dùng</Button>
            )}
            <Button type="button" variant="destructive" disabled={busy || deleteBlocked} onClick={() => void confirmDelete(deleting!)}>Xóa</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
