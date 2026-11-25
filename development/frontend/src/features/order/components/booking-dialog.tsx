import { useState } from "react";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { cn } from "@/lib/utils";
import { useCancelBooking, useChangeBooking, usePlaceBooking, type MenuShift } from "../api/bookings";
import { checkSelection, choiceLabel, pickedOf, stateLabel, toggleDish } from "../booking-rules";

const chip = "min-h-11 rounded-xl border px-4 py-2 text-left text-[0.9375rem] transition-colors";
const chipOn = "border-primary bg-primary text-primary-foreground";
const chipOff = "border-input bg-card hover:bg-muted";

/**
 * Khung chọn gói, phần, món của một ca (UC-32 bước 3 đến 7, luồng 3a, 3b; design/ui/dot-7-dat-mon-giao-nhan.md mục 3.1).
 * Ca chưa mở hoặc đã đóng chỉ xem. Trên điện thoại hộp thoại chiếm gần trọn màn hình như một trang con. Gắn khi mở.
 */
export function BookingDialog({ shift, dayLabel, onClose }: { shift: MenuShift; dayLabel: string; onClose: () => void }) {
  const booking = shift.booking?.status === "PLACED" ? shift.booking : null;
  const readOnly = shift.state !== "OPEN" || (shift.booking !== null && booking === null);
  const initialMenu = shift.menus.find((m) => m.servingMenuId === shift.booking?.servingMenuId) ?? shift.menus[0];
  const [menuId, setMenuId] = useState(initialMenu?.servingMenuId);
  const menu = shift.menus.find((m) => m.servingMenuId === menuId);
  const firstPortion = (m = menu) => m?.portions.find((p) => p.name === shift.booking?.portionName && p.selectable)
    ?? m?.portions.find((p) => p.selectable);
  const [portionName, setPortionName] = useState(firstPortion()?.name);
  const portion = menu?.portions.find((p) => p.name === portionName);
  const [picked, setPicked] = useState<number[]>(() => pickedOf(shift.booking, portion));
  const [problem, setProblem] = useState<string>();
  const [confirmCancel, setConfirmCancel] = useState(false);
  const place = usePlaceBooking();
  const change = useChangeBooking();
  const cancel = useCancelBooking();
  const pending = place.isPending || change.isPending;

  const pickMenu = (id: number) => {
    setMenuId(id);
    setPortionName(firstPortion(shift.menus.find((m) => m.servingMenuId === id))?.name);
    setPicked([]);
    setProblem(undefined);
  };
  const pickPortion = (name: string) => {
    setPortionName(name);
    setPicked([]);
    setProblem(undefined);
  };

  const submit = async () => {
    if (!menu || !portion) return;
    const invalid = checkSelection(portion, picked);
    if (invalid) { setProblem(invalid); return; }
    setProblem(undefined);
    const body = { shiftDayId: shift.shiftDayId, servingMenuId: menu.servingMenuId, portionName: portion.name, dishIds: picked };
    try {
      const r = booking ? await change.mutateAsync({ id: booking.id, body }) : await place.mutateAsync(body);
      toast.success(r.message);
      onClose();
    } catch (e) {
      setProblem((e as Error).message);
    }
  };

  return (
    <>
      <Dialog open onOpenChange={(o) => !o && !pending && onClose()}>
        <DialogContent className="max-h-[92vh] overflow-y-auto sm:max-w-lg">
          <DialogHeader>
            <DialogTitle>{shift.mealTypeName} {dayLabel}</DialogTitle>
            <DialogDescription>{shift.supplierName}. {stateLabel(shift)}</DialogDescription>
          </DialogHeader>
          {problem && <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">{problem}</p>}

          <section aria-label="Gói" className="space-y-2">
            <h3 className="text-[0.9375rem] font-semibold">Gói</h3>
            <div className="flex flex-wrap gap-2">
              {shift.menus.map((m) => (
                <button key={m.servingMenuId} type="button" disabled={readOnly} aria-pressed={m.servingMenuId === menuId}
                  className={cn(chip, m.servingMenuId === menuId ? chipOn : chipOff)} onClick={() => pickMenu(m.servingMenuId)}>
                  {m.packageName}
                </button>
              ))}
            </div>
          </section>

          {menu && (
            <section aria-label="Phần" className="space-y-2">
              <h3 className="text-[0.9375rem] font-semibold">Phần</h3>
              <div className="flex flex-wrap gap-2">
                {menu.portions.map((p) => (
                  <button key={p.name} type="button" disabled={readOnly || !p.selectable} aria-pressed={p.name === portionName}
                    className={cn(chip, p.name === portionName ? chipOn : chipOff, !p.selectable && "opacity-50")}
                    onClick={() => pickPortion(p.name)}>
                    {p.name}{!p.selectable && " (hết món chính)"}
                  </button>
                ))}
              </div>
            </section>
          )}

          {portion && (
            <div className="space-y-4">
              {portion.groups.map((g) => (
                <fieldset key={g.categoryName} className="space-y-2 rounded-xl border border-border p-3">
                  <legend className="px-1 text-[0.9375rem] font-semibold">
                    {g.categoryName} <span className="font-normal text-muted-foreground">{g.fixed ? "Đi kèm" : choiceLabel(g)}</span>
                  </legend>
                  {g.fixed ? (
                    <ul className="list-disc pl-5 text-[0.9375rem]">{g.dishes.map((d) => <li key={d.id}>{d.name}</li>)}</ul>
                  ) : (
                    g.dishes.map((d) => (
                      <label key={d.id} className="flex min-h-11 cursor-pointer items-center gap-3 text-[0.9375rem]">
                        <Checkbox checked={picked.includes(d.id)} disabled={readOnly}
                          onCheckedChange={() => setPicked((p) => toggleDish(g, p, d.id))} />
                        {d.name}
                      </label>
                    ))
                  )}
                </fieldset>
              ))}
            </div>
          )}

          <DialogFooter className="gap-2">
            {booking && !readOnly && (
              <Button type="button" variant="outline" className="text-destructive" disabled={pending} onClick={() => setConfirmCancel(true)}>
                Hủy đặt món
              </Button>
            )}
            {readOnly ? (
              <Button type="button" variant="outline" onClick={onClose}>Đóng</Button>
            ) : (
              <Button type="button" disabled={pending || !portion} onClick={submit}>
                {pending ? "Đang lưu…" : booking ? "Lưu" : "Đặt món"}
              </Button>
            )}
          </DialogFooter>
        </DialogContent>
      </Dialog>
      {confirmCancel && booking && (
        <ConfirmDialog title="Hủy đặt món" confirmLabel="Hủy đặt món"
          description={`Hủy suất ${booking.packageName}, ${booking.portionName} bữa ${shift.mealTypeName} ${dayLabel}?`}
          onConfirm={async () => { toast.success((await cancel.mutateAsync(booking.id)).message); onClose(); }}
          onClose={() => setConfirmCancel(false)} />
      )}
    </>
  );
}
