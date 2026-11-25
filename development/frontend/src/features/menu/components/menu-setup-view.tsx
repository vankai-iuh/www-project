import { useState } from "react";
import { Link } from "react-router";
import { toast } from "sonner";
import { ConfirmDialog } from "@/components/confirm-dialog";
import { Button } from "@/components/ui/button";
import { formatDate } from "@/lib/format";
import { useDeleteShift, type MenuSetup, type ServingMenuRow, type ShiftView } from "../api/menu-setup";
import { describeTime, describeWeekdays, priceLabel } from "../shift-schema";
import { ShiftDialog } from "./shift-dialog";

const card = "rounded-2xl bg-card p-4 shadow-card md:p-5";

/** Trang khung thực đơn của hợp đồng: phạm vi, ca, thực đơn phục vụ (UC-26, UC-27; design/ui/dot-6-ca-an-thuc-don.md mục 2, 3). */
export function MenuSetupView({ setup }: { setup: MenuSetup }) {
  const [dialog, setDialog] = useState<{ kind: "add" } | { kind: "edit" | "delete"; shift: ShiftView }>();
  const remove = useDeleteShift();
  const canAdd = setup.editable && setup.mealTypeOptions.length > 0;

  return (
    <div className="space-y-4">
      <Link to={`/supplier/contracts/${setup.contractId}`} className="text-[0.9375rem] text-status-info underline-offset-4 hover:underline">
        Hợp đồng {setup.contractNo} · {setup.companyName}
      </Link>
      <section className={card} aria-label="Phạm vi hợp đồng">
        <h2 className="text-[1.0625rem] font-semibold">Phạm vi hợp đồng</h2>
        <p className="text-[0.9375rem] text-muted-foreground">
          Thời hạn {setup.startDate ? formatDate(setup.startDate) : ""} đến {setup.endDate ? formatDate(setup.endDate) : ""}
        </p>
        <ul className="mt-2 space-y-1 text-[0.9375rem]">
          {setup.scopes.map((s) => <li key={s.mealTypeId}>{s.mealTypeName}: {describeWeekdays(s.weekdays)}</li>)}
        </ul>
      </section>
      {!setup.editable && (
        <p role="alert" className="rounded-lg bg-status-danger-bg px-3.5 py-3 text-[0.9375rem] text-destructive">
          Hợp đồng chưa được doanh nghiệp xác nhận hoặc đã kết thúc nên không thiết lập được khung thực đơn.
        </p>
      )}
      {canAdd && <Button type="button" onClick={() => setDialog({ kind: "add" })}>Thêm ca</Button>}
      {setup.editable && setup.shifts.length === 0 && (
        <p className={`${card} text-[0.9375rem] text-muted-foreground`}>Hợp đồng chưa có ca nào. Bấm Thêm ca để bắt đầu.</p>
      )}
      {setup.shifts.map((s) => (
        <section key={s.id} className={`${card} space-y-3`} aria-label={`Ca ${s.mealTypeName}`}>
          <div className="flex flex-wrap items-start justify-between gap-2">
            <div>
              <h2 className="text-[1.0625rem] font-semibold">Ca {s.mealTypeName}</h2>
              <p className="text-[0.9375rem]">
                Mở {describeTime(s.openDayOffset, s.openTime)} · Đóng {describeTime(s.closeDayOffset, s.closeTime)} · Giao {describeTime(0, s.deliveryTime)}
              </p>
              <p className="text-[0.9375rem] text-muted-foreground">
                {s.servingWeekdays.length > 0 ? `Ngày phục vụ của ca: ${describeWeekdays(s.servingWeekdays)}` : "Chưa có thực đơn phục vụ, ca chưa mở đặt món"}
              </p>
            </div>
            {setup.editable && (
              <div className="flex flex-wrap gap-2">
                <Button type="button" size="sm" variant="outline" onClick={() => setDialog({ kind: "edit", shift: s })}>Sửa giờ</Button>
                <Button type="button" size="sm" variant="outline" onClick={() => setDialog({ kind: "delete", shift: s })}>Xóa</Button>
              </div>
            )}
          </div>
          <ul className="divide-y">
            {s.servingMenus.map((m) => <ServingMenuItem key={m.id} m={m} />)}
          </ul>
          {setup.editable && (
            <Button asChild size="sm" variant="outline"><Link to={`/supplier/shifts/${s.id}/serving-menus/new`}>Thêm thực đơn phục vụ</Link></Button>
          )}
        </section>
      ))}

      {dialog?.kind === "add" && <ShiftDialog setup={setup} onClose={() => setDialog(undefined)} />}
      {dialog?.kind === "edit" && <ShiftDialog setup={setup} shift={dialog.shift} onClose={() => setDialog(undefined)} />}
      {dialog?.kind === "delete" && (
        <ConfirmDialog
          title="Xóa ca" confirmLabel="Xóa" onClose={() => setDialog(undefined)}
          description={`Xóa ca ${dialog.shift.mealTypeName} cùng các thực đơn phục vụ của ca?`}
          onConfirm={async () => { await remove.mutateAsync(dialog.shift.id); toast.success(`Đã xóa ca ${dialog.shift.mealTypeName}.`); }}
        />
      )}
    </div>
  );
}

function ServingMenuItem({ m }: { m: ServingMenuRow }) {
  return (
    <li>
      <Link to={`/supplier/serving-menus/${m.id}`} className="flex flex-wrap items-baseline justify-between gap-x-4 gap-y-1 py-2 hover:bg-muted/50">
        <span className="font-semibold">{m.name}</span>
        <span className="text-[0.9375rem] text-muted-foreground">{m.packageCode} {m.packageName ?? ""} · {priceLabel(m)}</span>
        <span className="text-[0.9375rem] text-muted-foreground">{describeWeekdays(m.weekdays)} · Món mặc định {m.defaultCount}/{m.itemCount}</span>
      </Link>
    </li>
  );
}
