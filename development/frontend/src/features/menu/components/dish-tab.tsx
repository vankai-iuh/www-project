import { useState } from "react";
import { toast } from "sonner";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldLabel } from "@/components/ui/field";
import { ApiError } from "@/lib/api/client";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import {
  hasUsage, useActivateDish, useDeactivateDish, useDeleteDish, useDishCategories, useDishes,
  type Dish, type DishFilter, type DishUsage,
} from "../api/dishes";
import { DishFormDialog } from "./dish-form-dialog";
import { DishThumb } from "./dish-thumb";
import { DishUsageList } from "./dish-usage-list";

const ALL = "all";
const ROW = "md:grid-cols-[3rem_8rem_1fr_1fr_8rem_21rem]";
const ErrorBox = ({ children }: { children: string }) =>
  <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{children}</p>;

/** Thẻ "Món" (design/ui/UC-25-ngan-hang-mon.md mục 2, 3, 5). */
export function DishTab() {
  const [filter, setFilter] = useState<DishFilter>({});
  const [editing, setEditing] = useState<Dish | "new">();
  const [deleting, setDeleting] = useState<Dish>();
  const [deleteError, setDeleteError] = useState<string>();
  const [deleteBlocked, setDeleteBlocked] = useState(false); // chỉ 409: món đang được dùng, không xóa được
  const [usage, setUsage] = useState<{ dish: Dish; usage: DishUsage }>();
  const [stamps, setStamps] = useState<Record<number, number>>({}); // đổi ảnh thì tải lại ảnh của đúng món đó
  const categories = useDishCategories();
  const dishes = useDishes(filter);
  const deactivate = useDeactivateDish();
  const activate = useActivateDish();
  const remove = useDeleteDish();
  const busy = deactivate.isPending || activate.isPending || remove.isPending;
  const filtered = filter.categoryId !== undefined || filter.status !== undefined;

  const stop = async (dish: Dish) => {
    try {
      const r = await deactivate.mutateAsync(dish.id);
      toast.success(`Đã ngừng sử dụng món ${dish.name}.`);
      if (hasUsage(r.usage)) setUsage({ dish, usage: r.usage });
      return true;
    } catch (e) {
      toast.error((e as Error).message);
      return false;
    }
  };
  const reuse = (dish: Dish) =>
    activate.mutateAsync(dish.id).then(() => toast.success(`Đã dùng lại món ${dish.name}.`), (e: Error) => toast.error(e.message));
  const confirmDelete = async (dish: Dish) => {
    try {
      await remove.mutateAsync(dish.id);
      toast.success(`Đã xóa món ${dish.name} (${dish.code}).`);
      setDeleting(undefined);
    } catch (e) {
      setDeleteError((e as Error).message);
      setDeleteBlocked((e as ApiError).status === 409);
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex flex-col gap-3 md:flex-row md:items-end">
        <Field className="md:w-56">
          <FieldLabel htmlFor="filter-category">Nhóm món</FieldLabel>
          <Select value={String(filter.categoryId ?? ALL)} onValueChange={(v) => setFilter({ ...filter, categoryId: v === ALL ? undefined : Number(v) })}>
            <SelectTrigger id="filter-category" className="w-full"><SelectValue /></SelectTrigger>
            <SelectContent>
              <SelectItem value={ALL}>Tất cả</SelectItem>
              {categories.data?.map((c) => <SelectItem key={c.id} value={String(c.id)}>{c.name}</SelectItem>)}
            </SelectContent>
          </Select>
        </Field>
        <Field className="md:w-56">
          <FieldLabel htmlFor="filter-status">Trạng thái</FieldLabel>
          <Select value={filter.status ?? ALL} onValueChange={(v) => setFilter({ ...filter, status: v === ALL ? undefined : (v as Dish["status"]) })}>
            <SelectTrigger id="filter-status" className="w-full"><SelectValue /></SelectTrigger>
            <SelectContent>
              <SelectItem value={ALL}>Tất cả</SelectItem>
              <SelectItem value="ACTIVE">Đang dùng</SelectItem>
              <SelectItem value="INACTIVE">Ngừng sử dụng</SelectItem>
            </SelectContent>
          </Select>
        </Field>
        <Button type="button" className="w-full md:ml-auto md:w-auto" disabled={!categories.data} onClick={() => setEditing("new")}>Thêm món</Button>
      </div>

      {categories.error && <ErrorBox>{categories.error.message}</ErrorBox>}
      {dishes.isPending && <p>Đang tải…</p>}
      {dishes.error && <ErrorBox>{dishes.error.message}</ErrorBox>}
      {dishes.data?.length === 0 && <p>{filtered ? "Không có món phù hợp với bộ lọc." : "Chưa có món nào. Bấm Thêm món để bắt đầu."}</p>}
      {!!dishes.data?.length && (
        <ul className="divide-y rounded-2xl bg-card shadow-card">
          <li aria-hidden="true" className={`hidden gap-3 px-4 py-2 text-[0.8125rem] font-semibold text-muted-foreground md:grid ${ROW}`}>
            <span>Ảnh</span><span>Mã</span><span>Tên món</span><span>Nhóm món</span><span>Trạng thái</span><span />
          </li>
          {dishes.data.map((d) => (
            <li key={d.id} className={`grid grid-cols-[3rem_1fr] items-center gap-x-3 gap-y-2 px-4 py-3 md:gap-3 ${ROW}`}>
              <DishThumb id={d.id} name={d.name} hasImage={d.hasImage} version={stamps[d.id]} className="size-12" />
              <div className="md:contents">
                <p className="text-[0.8125rem] text-muted-foreground min-w-0 break-all md:text-[0.9375rem]">{d.code}</p>
                <p className="min-w-0 break-words font-semibold md:font-normal">{d.name}</p>
              </div>
              <div className="col-span-2 flex flex-wrap gap-1 md:col-span-1">
                {d.categories.map((c) => <Badge key={c.id} variant="secondary">{c.name}</Badge>)}
              </div>
              <div className="col-span-2 md:col-span-1">
                <Badge variant={d.status === "ACTIVE" ? "success" : "pending"}>{d.status === "ACTIVE" ? "Đang dùng" : "Ngừng sử dụng"}</Badge>
              </div>
              <div className="col-span-2 flex flex-wrap gap-2 md:col-span-1 md:justify-end">
                <Button type="button" size="sm" variant="outline" aria-label={`Sửa món ${d.name}`} onClick={() => setEditing(d)}>Sửa</Button>
                {d.status === "ACTIVE"
                  ? <Button type="button" size="sm" variant="outline" disabled={busy} aria-label={`Ngừng sử dụng món ${d.name}`} onClick={() => void stop(d)}>Ngừng sử dụng</Button>
                  : <Button type="button" size="sm" variant="outline" disabled={busy} aria-label={`Dùng lại món ${d.name}`} onClick={() => void reuse(d)}>Dùng lại</Button>}
                <Button type="button" size="sm" variant="outline" aria-label={`Xóa món ${d.name}`} onClick={() => { setDeleteError(undefined); setDeleteBlocked(false); setDeleting(d); }}>Xóa</Button>
              </div>
            </li>
          ))}
        </ul>
      )}

      {editing && categories.data && (
        <DishFormDialog
          key={editing === "new" ? "new" : editing.id} dish={editing === "new" ? undefined : editing} categories={categories.data}
          onClose={() => setEditing(undefined)} onImageChanged={(id) => setStamps((s) => ({ ...s, [id]: (s[id] ?? 0) + 1 }))}
        />
      )}

      <Dialog open={!!deleting} onOpenChange={(o) => !o && setDeleting(undefined)}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Xóa món</DialogTitle>
            <DialogDescription>
              {deleteError ?? `Xóa món ${deleting?.name} (${deleting?.code})? Thao tác này không hoàn tác được.`}
            </DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button type="button" variant="outline" onClick={() => setDeleting(undefined)}>Hủy</Button>
            {deleteBlocked && deleting?.status === "ACTIVE" && (
              <Button type="button" variant="outline" disabled={busy} onClick={() => stop(deleting).then((ok) => ok && setDeleting(undefined))}>Ngừng sử dụng</Button>
            )}
            <Button type="button" variant="destructive" disabled={busy || deleteBlocked} onClick={() => void confirmDelete(deleting!)}>Xóa</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      <Dialog open={!!usage} onOpenChange={(o) => !o && setUsage(undefined)}>
        <DialogContent className="max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>Các chỗ đang dùng món</DialogTitle>
            <DialogDescription>Món {usage?.dish.name} đã ngừng sử dụng nhưng vẫn còn ở các chỗ sau. Vui lòng đổi món ở các chỗ này.</DialogDescription>
          </DialogHeader>
          {usage && <DishUsageList usage={usage.usage} />}
          <DialogFooter><Button type="button" onClick={() => setUsage(undefined)}>Đóng</Button></DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
