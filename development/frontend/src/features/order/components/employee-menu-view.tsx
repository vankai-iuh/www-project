import { useState } from "react";
import { ErrorBox } from "@/components/error-box";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate, todayIso } from "@/lib/format";
import { cn } from "@/lib/utils";
import { useEmployeeMenu, type MenuDay, type MenuShift } from "../api/bookings";
import { addDays, bookingSummary, NO_SHIFT, stateLabel } from "../booking-rules";
import { BookingDialog } from "./booking-dialog";

const card = "rounded-2xl bg-card p-4 shadow-card md:p-5";

/** Thực đơn 7 ngày và đặt món của nhân viên (UC-32 bước 1 đến 4; design/ui/dot-7-dat-mon-giao-nhan.md mục 3.1). */
export function EmployeeMenuView() {
  const today = todayIso();
  const [from, setFrom] = useState(today);
  const { data, isPending, error, refetch } = useEmployeeMenu(from);
  const [picked, setPicked] = useState<string>();
  const [open, setOpen] = useState<number>();

  const days = data?.days ?? [];
  const fallback = days.find((d) => d.shifts.some((s) => s.state === "OPEN")) ?? days[0];
  const day = days.find((d) => d.date === picked) ?? fallback;
  const shift = day?.shifts.find((s) => s.shiftDayId === open);
  const go = (n: number) => { setFrom(addDays(from, n)); setPicked(undefined); };

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <p className="text-[0.9375rem] text-muted-foreground">
          {data ? `Từ ${formatDate(data.from)} đến ${formatDate(data.to)}` : " "}
        </p>
        <div className="flex gap-2">
          <Button type="button" variant="outline" size="sm" disabled={from <= today} onClick={() => go(-7)}>Tuần trước</Button>
          <Button type="button" variant="outline" size="sm" onClick={() => go(7)}>Tuần sau</Button>
        </div>
      </div>

      {isPending && <Skeleton className="h-48 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && days.length === 0 && <p className={`${card} text-[0.9375rem]`}>{NO_SHIFT}</p>}

      {days.length > 0 && day && (
        <>
          <div className="-mx-4 flex gap-2 overflow-x-auto px-4 pb-1" role="tablist" aria-label="Ngày">
            {days.map((d) => <DayChip key={d.date} day={d} selected={d.date === day.date} onClick={() => setPicked(d.date)} />)}
          </div>
          <div className="space-y-3">
            {day.shifts.map((s) => <ShiftCard key={s.shiftDayId} shift={s} onOpen={() => setOpen(s.shiftDayId)} />)}
          </div>
        </>
      )}

      {shift && day && (
        <BookingDialog key={shift.shiftDayId} shift={shift} dayLabel={`${day.weekday}, ${formatDate(day.date)}`}
          onClose={() => setOpen(undefined)} />
      )}
    </div>
  );
}

function DayChip({ day, selected, onClick }: { day: MenuDay; selected: boolean; onClick: () => void }) {
  const openCount = day.shifts.filter((s) => s.state === "OPEN").length;
  return (
    <button type="button" role="tab" aria-selected={selected} onClick={onClick}
      className={cn("min-w-[7.5rem] shrink-0 rounded-xl border px-3 py-2 text-left",
        selected ? "border-primary bg-primary text-primary-foreground" : "border-input bg-card hover:bg-muted")}>
      <span className="block text-[0.9375rem] font-semibold">{day.weekday}</span>
      <span className="block text-[0.8125rem]">{formatDate(day.date).slice(0, 5)}</span>
      <span className="block text-[0.8125rem]">{openCount > 0 ? `${openCount} ca đang mở` : "Chưa có ca mở"}</span>
    </button>
  );
}

function ShiftCard({ shift, onOpen }: { shift: MenuShift; onOpen: () => void }) {
  const badge = shift.state === "OPEN" ? "success" : shift.state === "NOT_OPEN" ? "pending" : "info";
  const placed = shift.booking && shift.booking.status !== "CANCELLED" ? shift.booking : null;
  return (
    <section className={`${card} space-y-2`} aria-label={`Ca ${shift.mealTypeName} ${shift.supplierName}`}>
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h2 className="text-[1.125rem] font-semibold">{shift.mealTypeName} · {shift.supplierName}</h2>
        <Badge variant={badge}>{stateLabel(shift)}</Badge>
      </div>
      {shift.deliveryAddress && <p className="text-[0.9375rem]">Giao tại: {shift.deliveryAddress}</p>}
      <p className="text-[0.9375rem]">{placed ? bookingSummary(placed) : "Chưa đặt món."}</p>
      <Button type="button" variant={shift.state === "OPEN" ? "default" : "outline"} size="sm" onClick={onOpen}>
        {shift.state !== "OPEN" ? "Xem thực đơn" : placed ? "Đổi hoặc hủy" : "Chọn món"}
      </Button>
    </section>
  );
}
