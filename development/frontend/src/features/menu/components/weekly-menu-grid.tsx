import { useState } from "react";
import { Link, useLocation } from "react-router";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { ApiError } from "@/lib/api/client";
import { formatDate, formatDateTime } from "@/lib/format";
import { quantityMeaning } from "@/lib/quantity-meaning";
import { cn } from "@/lib/utils";
import {
  usePublishWeeklyMenu, useSyncPreview, useSyncWeeklyMenu, useUpdateCell,
  type CellView, type DayShift, type MissingCell, type SkippedMenu, type WeeklyMenuDetail,
} from "../api/weekly-menus";
import { WEEKDAY_NAME } from "../shift-schema";
import { weekLabel } from "@/lib/week";
import { WeeklyStatusBadge } from "./weekly-menu-picker";

const card = "rounded-2xl bg-card p-4 shadow-card md:p-5";
const NONE = "none";

/** Lưới thực đơn tuần theo ngày (UC-29 bước 3 đến 7, luồng 4a, 4b, 5a; design/ui/dot-6-ca-an-thuc-don.md mục 4.2). */
export function WeeklyMenuGrid({ menu }: { menu: WeeklyMenuDetail }) {
  const location = useLocation();
  const skipped = (location.state as { skipped?: SkippedMenu[] } | null)?.skipped ?? [];
  const firstEmpty = menu.days.findIndex((d) => d.emptyCount > 0);
  const [dayIndex, setDayIndex] = useState(firstEmpty >= 0 ? firstEmpty : Math.max(0, menu.days.findIndex((d) => d.shifts.length > 0)));
  const [missing, setMissing] = useState<MissingCell[]>([]);
  const [dialog, setDialog] = useState<"publish" | "sync">();
  const publish = usePublishWeeklyMenu(menu.id);
  const day = menu.days[dayIndex];

  const doPublish = async () => {
    try {
      toast.success((await publish.mutateAsync()).message);
      setMissing([]);
    } catch (e) {
      const list = e instanceof ApiError ? (e.properties.missing as MissingCell[] | undefined) : undefined;
      if (list) { setMissing(list); return; }
      throw e;
    }
  };
  const jump = (m: MissingCell) => {
    setDayIndex(menu.days.findIndex((d) => d.date === m.date));
    setTimeout(() => document.getElementById(`cell-${m.cellId}`)?.focus(), 0);
  };

  return (
    <div className="space-y-4">
      <Link to={`/supplier/weekly-menus?contractId=${menu.contractId}`} className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">
        Hợp đồng {menu.contractNo} · {menu.companyName}
      </Link>
      <section className={`${card} flex flex-wrap items-center justify-between gap-3`} aria-label="Tóm tắt">
        <div className="space-y-1">
          <p className="font-semibold">{weekLabel(menu.weekStart)}</p>
          <div className="flex flex-wrap items-center gap-2 text-[0.9375rem]">
            <WeeklyStatusBadge status={menu.status} />
            <span>{menu.emptyCount > 0 ? `Còn ${menu.emptyCount} ô chưa có món` : "Mọi ô đã có món"}</span>
            {menu.publishedAt && <span className="text-muted-foreground">Công bố lúc {formatDateTime(menu.publishedAt)}</span>}
          </div>
        </div>
        <div className="flex flex-wrap gap-2">
          <Button type="button" variant="outline" onClick={() => setDialog("sync")}>Cập nhật cấu hình mới nhất</Button>
          {menu.status === "DRAFT" && <Button type="button" onClick={() => setDialog("publish")}>Công bố</Button>}
        </div>
      </section>

      {skipped.length > 0 && (
        <div role="status" className="rounded-lg bg-muted px-3.5 py-3 text-[0.9375rem]">
          <p>Một số thực đơn phục vụ không có ở các ngày sau vì gói không có trong bảng giá áp dụng ngày đó:</p>
          <ul className="ml-5 list-disc">{skipped.map((s, i) => <li key={i}>{s.servingMenuName} ngày {formatDate(s.date)}</li>)}</ul>
        </div>
      )}
      {missing.length > 0 && (
        <div role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">
          <p>Còn {missing.length} ô chưa có món.</p>
          <ul className="ml-5 list-disc">
            {missing.map((m) => (
              <li key={m.cellId}>
                <button type="button" className="underline-offset-4 hover:underline" onClick={() => jump(m)}>
                  {formatDate(m.date)} · {m.mealTypeName} · {m.servingMenuName} · {m.displayName}
                </button>
              </li>
            ))}
          </ul>
        </div>
      )}

      <div className="grid grid-cols-4 gap-2 sm:grid-cols-7" role="group" aria-label="Ngày trong tuần">
        {menu.days.map((d, i) => (
          <button
            key={d.date} type="button" aria-pressed={i === dayIndex} disabled={d.shifts.length === 0} onClick={() => setDayIndex(i)}
            className={cn("rounded-xl border px-2 py-2 text-left text-[0.8125rem] disabled:opacity-50", i === dayIndex ? "border-primary bg-primary/5" : "bg-card")}
          >
            <span className="block font-semibold">{WEEKDAY_NAME[d.weekday]}</span>
            <span className="block">{formatDate(d.date).slice(0, 5)}</span>
            <span className={cn("block", d.emptyCount > 0 && "text-status-warning")}>
              {d.shifts.length === 0 ? "Không phục vụ" : d.emptyCount > 0 ? `${d.emptyCount} ô trống` : "Đủ món"}
            </span>
          </button>
        ))}
      </div>

      {day && day.shifts.map((s) => <ShiftBlock key={s.shiftDayId} menu={menu} shift={s} date={day.date} />)}

      {dialog === "publish" && (
        <ConfirmDialog
          title="Công bố thực đơn tuần" confirmLabel="Công bố" onClose={() => setDialog(undefined)} onConfirm={doPublish}
          description={`Công bố ${weekLabel(menu.weekStart)}? Admin doanh nghiệp và nhân viên sẽ được thông báo.`}
        />
      )}
      {dialog === "sync" && <SyncDialog id={menu.id} onClose={() => setDialog(undefined)} />}
    </div>
  );
}

function ShiftBlock({ menu, shift, date }: { menu: WeeklyMenuDetail; shift: DayShift; date: string }) {
  return (
    <section className={`${card} space-y-3`} aria-label={`Ca ${shift.mealTypeName} ${formatDate(date)}`}>
      <div className="flex flex-wrap items-baseline justify-between gap-2">
        <h2 className="text-[1.0625rem] font-semibold">Ca {shift.mealTypeName}</h2>
        <span className="text-[0.9375rem] text-muted-foreground">
          {shift.locked ? "Đã mở đặt món, không sửa được" : `Mở đặt món ${formatDateTime(shift.openAt)}`}
        </span>
      </div>
      {shift.menus.map((m) => (
        <div key={m.servingMenuId} className="space-y-2 rounded-xl border p-3">
          <p className="font-semibold">{m.servingMenuName} <span className="font-normal text-muted-foreground">({m.packageCode})</span></p>
          {m.portions.map((p, i) => (
            <div key={i} className="space-y-2">
              {p.name && <p className="text-[0.9375rem] font-semibold">{p.name}</p>}
              {p.groups.map((g, j) => (
                <div key={j} className="ml-2 space-y-2 border-l pl-3">
                  {g.categoryName && (
                    <p className="text-[0.9375rem]">{g.categoryName}, {g.role === "MAIN" ? "Món chính" : "Món phụ"}, {quantityMeaning(g.selectionQuantity, g.cells.length)}</p>
                  )}
                  {g.cells.map((c) => (
                    <CellSelect key={c.id} menu={menu} cell={c} categoryId={g.categoryId} locked={shift.locked} />
                  ))}
                </div>
              ))}
            </div>
          ))}
        </div>
      ))}
    </section>
  );
}

function CellSelect({ menu, cell, categoryId, locked }: { menu: WeeklyMenuDetail; cell: CellView; categoryId: number; locked: boolean }) {
  const update = useUpdateCell(menu.id);
  const [error, setError] = useState<string>();
  const [warning, setWarning] = useState<string | null>(null);
  const options = menu.dishOptions[String(categoryId)] ?? [];
  const change = async (v: string) => {
    setError(undefined);
    try {
      const r = await update.mutateAsync({ cellId: cell.id, dishId: v === NONE ? null : Number(v) });
      setWarning(r.warning);
      if (r.warning) toast.warning(r.warning);
    } catch (e) {
      setError((e as Error).message);
    }
  };
  const empty = cell.dishId == null;
  return (
    <div className="grid items-center gap-1 sm:grid-cols-[12rem_1fr]">
      <label htmlFor={`cell-${cell.id}`} className="text-[0.9375rem]">{cell.displayName}</label>
      <div>
        <Select value={empty ? "" : String(cell.dishId)} onValueChange={change} disabled={locked || update.isPending}>
          <SelectTrigger id={`cell-${cell.id}`} className={cn("w-full", empty && "border-status-warning")} aria-invalid={!!error}>
            <SelectValue placeholder="Chưa có món" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value={NONE}>Chưa có món</SelectItem>
            {/* món đã chọn có thể đã ngừng sử dụng nên không còn trong danh sách */}
            {!empty && !options.some((o) => o.id === cell.dishId) && <SelectItem value={String(cell.dishId)}>{cell.dishName}</SelectItem>}
            {options.map((o) => <SelectItem key={o.id} value={String(o.id)}>{o.code} {o.name}</SelectItem>)}
          </SelectContent>
        </Select>
        {error && <p role="alert" className="text-[0.8125rem] text-destructive">{error}</p>}
        {warning && <p className="text-[0.8125rem] text-status-warning">{warning}</p>}
      </div>
    </div>
  );
}

function SyncDialog({ id, onClose }: { id: number; onClose: () => void }) {
  const preview = useSyncPreview(id, true);
  const sync = useSyncWeeklyMenu(id);
  const [problem, setProblem] = useState<string>();
  const apply = async () => {
    try {
      toast.success((await sync.mutateAsync()).message);
      onClose();
    } catch (e) {
      setProblem((e as Error).message);
    }
  };
  const p = preview.data;
  const list = (title: string, items: { date: string; name: string }[]) => items.length > 0 && (
    <div>
      <p className="font-semibold">{title}</p>
      <ul className="ml-5 list-disc">{items.map((x, i) => <li key={i}>{formatDate(x.date)} · {x.name}</li>)}</ul>
    </div>
  );
  return (
    <Dialog open onOpenChange={(o) => !o && onClose()}>
      <DialogContent className="max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>Cập nhật cấu hình mới nhất</DialogTitle>
          <DialogDescription>Đồng bộ ca và thực đơn phục vụ từ khung cho các ngày chưa mở đặt món; món ở các dòng còn lại giữ nguyên.</DialogDescription>
        </DialogHeader>
        {preview.isPending && <p aria-busy="true">Đang tải bản xem trước…</p>}
        {preview.error && <p role="alert" className="text-destructive">{preview.error.message}</p>}
        {problem && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{problem}</p>}
        {p && (p.unchanged
          ? <p>Thực đơn tuần đã khớp cấu hình mới nhất.</p>
          : (
            <div className="space-y-3 text-[0.9375rem]">
              {list("Được thêm", p.added)}
              {list("Bị gỡ", p.removed)}
              {list("Đổi giờ ca", p.timeChanged)}
              <p>Số ô mất món: {p.lostCells}</p>
            </div>
          ))}
        <DialogFooter>
          <Button type="button" variant="outline" onClick={onClose}>Đóng</Button>
          {p && !p.unchanged && <Button type="button" disabled={sync.isPending} onClick={apply}>Áp dụng</Button>}
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
