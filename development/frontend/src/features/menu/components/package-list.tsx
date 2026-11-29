import { TrashIcon } from "@phosphor-icons/react";
import { useState } from "react";
import { Link } from "react-router";
import { toast } from "sonner";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Field, FieldLabel } from "@/components/ui/field";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { ApiError } from "@/lib/api/client";
import { useDeletePackage, usePackages, useSetPackageActive, type PackageSummary, type Status } from "../api/packages";
import { quantityMeaning } from "../package-schema";

const ALL = "all";
const ROW = "md:grid-cols-[6rem_1fr_2fr_9rem_8rem_15rem]";

/** Mỗi phần một dòng: "Phần mặn: Món mặn (Chọn 1 trong 2), Cơm (Đi kèm)". */
const summaryLines = (p: PackageSummary) =>
  p.portions.map((pt) => `${pt.name}: ${pt.groups.map((g) => `${g.categoryName} (${quantityMeaning(g.selectionQuantity, g.itemCount)})`).join(", ")}`);

/** Danh sách gói suất mẫu (design/ui/UC-28-goi-suat-mau.md mục 2, 3, 5). */
export function PackageList() {
  const [status, setStatus] = useState<Status>();
  const [deleting, setDeleting] = useState<PackageSummary>();
  const [deleteError, setDeleteError] = useState<string>();
  const [deleteBlocked, setDeleteBlocked] = useState(false);
  const packages = usePackages(status);
  const setActive = useSetPackageActive();
  const remove = useDeletePackage();
  const busy = setActive.isPending || remove.isPending;

  const toggle = (p: PackageSummary) =>
    setActive.mutateAsync({ id: p.id, active: p.status === "INACTIVE" }).then(
      () => { toast.success(p.status === "ACTIVE" ? `Đã ngừng dùng gói ${p.name}.` : `Đã dùng lại gói ${p.name}.`); return true; },
      (e: Error) => { toast.error(e.message); return false; },
    );
  const confirmDelete = async (p: PackageSummary) => {
    try {
      await remove.mutateAsync(p.id);
      toast.success(`Đã xóa gói ${p.name} (${p.code}).`);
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
          <FieldLabel htmlFor="filter-package-status">Trạng thái</FieldLabel>
          <Select value={status ?? ALL} onValueChange={(v) => setStatus(v === ALL ? undefined : (v as Status))}>
            <SelectTrigger id="filter-package-status" className="w-full"><SelectValue /></SelectTrigger>
            <SelectContent>
              <SelectItem value={ALL}>Tất cả</SelectItem>
              <SelectItem value="ACTIVE">Đang dùng</SelectItem>
              <SelectItem value="INACTIVE">Ngừng dùng</SelectItem>
            </SelectContent>
          </Select>
        </Field>
        <Button asChild className="w-full md:ml-auto md:w-auto"><Link to="/supplier/packages/new">Thêm gói</Link></Button>
      </div>

      {packages.isPending && <p>Đang tải…</p>}
      {packages.error && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{packages.error.message}</p>}
      {packages.data?.length === 0 && <p>{status ? "Không có gói phù hợp với bộ lọc." : "Chưa có gói suất mẫu nào. Bấm Thêm gói để bắt đầu."}</p>}
      {!!packages.data?.length && (
        <ul className="divide-y rounded-2xl bg-card shadow-card">
          <li aria-hidden="true" className={`hidden gap-3 px-4 py-2 text-[0.8125rem] font-semibold text-muted-foreground md:grid ${ROW}`}>
            <span>Mã</span><span>Tên gói</span><span>Cơ cấu</span><span>Giá mẫu</span><span>Trạng thái</span><span />
          </li>
          {packages.data.map((p) => (
            <li key={p.id} className={`grid items-start gap-x-3 gap-y-2 px-4 py-3 md:gap-3 ${ROW}`}>
              <p className="break-all text-[0.9375rem] text-muted-foreground">{p.code}</p>
              <Link to={`/supplier/packages/${p.id}`} className="min-w-0 break-words font-semibold underline-offset-2 hover:underline">{p.name}</Link>
              <div className="space-y-0.5 text-[0.9375rem]">{summaryLines(p).map((l) => <p key={l}>{l}</p>)}</div>
              <p className="text-[0.9375rem]">{p.samplePrice === null ? "Chưa có giá mẫu" : `${p.samplePrice.toLocaleString("vi-VN")}đ`}</p>
              <div><Badge variant={p.status === "ACTIVE" ? "success" : "pending"}>{p.status === "ACTIVE" ? "Đang dùng" : "Ngừng dùng"}</Badge></div>
              <div className="flex flex-wrap items-center gap-2 md:flex-nowrap md:justify-end">
                <Button asChild size="sm" variant="outline"><Link to={`/supplier/packages/${p.id}`} aria-label={`Sửa gói ${p.name}`}>Sửa</Link></Button>
                <Button type="button" size="sm" variant="outline" disabled={busy} aria-label={`${p.status === "ACTIVE" ? "Ngừng dùng" : "Dùng lại"} gói ${p.name}`} onClick={() => void toggle(p)}>
                  {p.status === "ACTIVE" ? "Ngừng dùng" : "Dùng lại"}
                </Button>
                <Button type="button" size="icon-sm" variant="ghost" className="text-muted-foreground hover:bg-status-danger-bg hover:text-destructive" title="Xóa"
                  aria-label={`Xóa gói ${p.name}`} onClick={() => { setDeleteError(undefined); setDeleteBlocked(false); setDeleting(p); }}>
                  <TrashIcon aria-hidden="true" />
                </Button>
              </div>
            </li>
          ))}
        </ul>
      )}

      <Dialog open={!!deleting} onOpenChange={(o) => !o && setDeleting(undefined)}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Xóa gói</DialogTitle>
            <DialogDescription>{deleteError ?? `Xóa gói ${deleting?.name} (${deleting?.code})? Mã gói sẽ không dùng lại được.`}</DialogDescription>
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
