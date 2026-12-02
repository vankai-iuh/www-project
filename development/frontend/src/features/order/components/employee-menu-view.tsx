import {
  CheckCircleIcon, CheckIcon, ForkKnifeIcon, MapPinIcon, MoonStarsIcon, SunDimIcon, SunHorizonIcon, SunIcon,
} from "@phosphor-icons/react";
import { useState } from "react";
import { ErrorBox } from "@/components/error-box";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate, todayIso } from "@/lib/format";
import { cn } from "@/lib/utils";
import { DishThumb } from "@/components/dish-thumb";
import { useEmployeeMenu, type DishRef, type MenuDay, type MenuShift } from "../api/bookings";
import { bookingSummary, NO_SHIFT, stateLabel } from "../booking-rules";
import { addDays, mondayOf, weekLabel } from "@/lib/week";
import { BookingDialog } from "./booking-dialog";

const card = "rounded-2xl bg-card p-4 shadow-card md:p-5";

/** Thực đơn tuần (Thứ Hai đến Chủ Nhật, BR-32.13) và đặt món của nhân viên (UC-32 bước 1 đến 4; design/ui/dot-7-dat-mon-giao-nhan.md mục 3.1). */
export function EmployeeMenuView() {
  const thisWeek = mondayOf(todayIso());
  const [from, setFrom] = useState(thisWeek);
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
          {data ? weekLabel(data.from) : " "}
        </p>
        <div className="flex gap-2">
          <Button type="button" variant="outline" size="sm" disabled={from <= thisWeek} onClick={() => go(-7)}>Tuần trước</Button>
          <Button type="button" variant="outline" size="sm" onClick={() => go(7)}>Tuần sau</Button>
        </div>
      </div>

      {isPending && <Skeleton className="h-48 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && days.length === 0 && <p className={`${card} text-[0.9375rem]`}>{NO_SHIFT}</p>}

      {days.length > 0 && day && (
        <>
          <div className="-mx-4 flex gap-2 overflow-x-auto px-4 pb-1" role="group" aria-label="Ngày">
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
  const booked = day.shifts.filter((s) => s.booking?.status === "PLACED" || s.booking?.status === "LOCKED").length;
  return (
    <button type="button" aria-pressed={selected} onClick={onClick}
      className={cn("relative min-w-[7.5rem] shrink-0 rounded-2xl border px-3.5 py-2.5 text-left transition-colors",
        selected ? "border-brand-primary bg-brand-primary text-brand-primary-foreground shadow-[0_6px_16px_rgba(0,130,114,0.28)]" : "border-border bg-card hover:border-brand-primary/40")}>
      <span className="block text-[0.8125rem] font-medium opacity-80">{day.weekday}</span>
      <span className="block text-[1.25rem] leading-7 font-bold">{formatDate(day.date).slice(0, 5)}</span>
      <span className="flex items-center gap-1 text-[0.75rem]">
        <span className={cn("size-1.5 rounded-full", openCount > 0 ? (selected ? "bg-white" : "bg-status-success") : "bg-current opacity-40")} aria-hidden="true" />
        {openCount > 0 ? `${openCount} ca đang mở` : "Chưa có ca mở"}
      </span>
      {booked > 0 && (
        <span className={cn("absolute top-2 right-2 grid size-5 place-items-center rounded-full", selected ? "bg-white text-brand-deep" : "bg-brand-tint text-brand-deep")}
          title="Đã đặt">
          <CheckIcon weight="bold" className="size-3" aria-hidden="true" />
          <span className="sr-only">Đã đặt</span>
        </span>
      )}
    </button>
  );
}

/** Biểu tượng theo tên ca (sáng, trưa, chiều, tối), chỉ để nhận diện nhanh. */
function MealGlyph({ name }: { name: string }) {
  const n = name.toLowerCase();
  const props = { weight: "duotone" as const, className: "size-6" };
  if (n.includes("sáng")) return <SunHorizonIcon {...props} />;
  if (n.includes("tối") || n.includes("đêm")) return <MoonStarsIcon {...props} />;
  if (n.includes("chiều")) return <SunDimIcon {...props} />;
  return <SunIcon {...props} />;
}

/** Các món của ca để xem trước trên thẻ: món chính trước, không lặp, tối đa max món. */
function previewDishes(shift: MenuShift, max = 4): DishRef[] {
  const seen = new Set<number>();
  const groups = shift.menus.flatMap((m) => m.portions.flatMap((p) => p.groups));
  const ordered = [...groups.filter((g) => g.role === "MAIN"), ...groups.filter((g) => g.role !== "MAIN")];
  const out: DishRef[] = [];
  for (const d of ordered.flatMap((g) => g.dishes)) {
    if (!seen.has(d.id)) { seen.add(d.id); out.push(d); }
  }
  return out.slice(0, max);
}

function ShiftCard({ shift, onOpen }: { shift: MenuShift; onOpen: () => void }) {
  const badge = shift.state === "OPEN" ? "success" : shift.state === "NOT_OPEN" ? "pending" : "info";
  const placed = shift.booking && shift.booking.status !== "CANCELLED" ? shift.booking : null;
  const dishes = previewDishes(shift);
  return (
    <section className={`${card} space-y-4`} aria-label={`Ca ${shift.mealTypeName} ${shift.supplierName}`}>
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div className="flex items-center gap-3">
          <span className="grid size-11 place-items-center rounded-xl bg-brand-tint text-brand-deep" aria-hidden="true">
            <MealGlyph name={shift.mealTypeName} />
          </span>
          <div>
            <h2 className="text-[1.125rem] leading-6 font-semibold">{shift.mealTypeName}</h2>
            <p className="text-[0.875rem] text-muted-foreground">{shift.supplierName}</p>
          </div>
        </div>
        <Badge variant={badge}>{stateLabel(shift)}</Badge>
      </div>

      {dishes.length > 0 && (
        <ul className="grid grid-cols-2 gap-2 sm:grid-cols-4" aria-label="Món trong thực đơn">
          {dishes.map((d) => (
            <li key={d.id} className="overflow-hidden rounded-xl bg-muted/60">
              <DishThumb id={d.id} name={d.name} hasImage={d.hasImage} source="employee" className="aspect-[4/3] w-full rounded-none" />
              <p className="truncate px-2 py-1.5 text-[0.8125rem] font-medium" title={d.name}>{d.name}</p>
            </li>
          ))}
        </ul>
      )}

      <div className="space-y-1.5 text-[0.9375rem]">
        {shift.deliveryAddress && (
          <p className="flex items-start gap-2 text-muted-foreground">
            <MapPinIcon className="mt-0.5 size-4 shrink-0" aria-hidden="true" />
            <span>Giao tại: {shift.deliveryAddress}</span>
          </p>
        )}
        <p className={cn("flex items-start gap-2", placed && "font-medium text-brand-deep")}>
          {placed ? <CheckCircleIcon weight="fill" className="mt-0.5 size-4 shrink-0" aria-hidden="true" /> : <ForkKnifeIcon className="mt-0.5 size-4 shrink-0 text-muted-foreground" aria-hidden="true" />}
          <span>{placed ? bookingSummary(placed) : "Chưa đặt món."}</span>
        </p>
      </div>
      <Button type="button" variant={shift.state === "OPEN" && !placed ? "brand" : "outline"} className="w-full sm:w-auto" onClick={onOpen}>
        {shift.state !== "OPEN" ? "Xem thực đơn" : placed ? "Đổi hoặc hủy" : "Chọn món"}
      </Button>
    </section>
  );
}
