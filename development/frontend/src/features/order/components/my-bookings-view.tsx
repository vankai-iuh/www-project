import { useState } from "react";
import { ErrorBox } from "@/components/error-box";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate, todayIso } from "@/lib/format";
import { addDays } from "@/lib/week";
import { useMyBookings, type MyBooking } from "../api/bookings";

const card = "rounded-2xl bg-card p-4 shadow-card md:p-5";

const STATUS = {
  PLACED: { label: "Đã đặt", variant: "info" },
  LOCKED: { label: "Đã chốt", variant: "success" },
  CANCELLED: { label: "Đã hủy", variant: "outline" },
} as const satisfies Record<MyBooking["status"], { label: string; variant: string }>;

/** Suất đã đặt của nhân viên (UC-32 luồng 1a, BR-32.14): mặc định 30 ngày trước tới 13 ngày sau hôm nay. */
export function MyBookingsView() {
  const today = todayIso();
  const [from, setFrom] = useState(addDays(today, -30));
  const [to, setTo] = useState(addDays(today, 13));
  const { data, isPending, error, refetch } = useMyBookings(from, to);

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-end gap-3">
        <div className="space-y-1.5">
          <Label htmlFor="from">Từ ngày</Label>
          <Input id="from" type="date" value={from} onChange={(e) => e.target.value && setFrom(e.target.value)} />
        </div>
        <div className="space-y-1.5">
          <Label htmlFor="to">Đến ngày</Label>
          <Input id="to" type="date" value={to} onChange={(e) => e.target.value && setTo(e.target.value)} />
        </div>
      </div>

      {isPending && <Skeleton className="h-40 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && data.length === 0 && <p className={`${card} text-[0.9375rem]`}>Chưa có suất nào trong khoảng ngày này.</p>}
      {data && data.length > 0 && (
        <ul className="space-y-3" aria-label="Suất đã đặt">
          {data.map((b) => (
            <li key={b.id} className={`${card} space-y-1.5`}>
              <div className="flex flex-wrap items-center justify-between gap-2">
                <p className="font-semibold">{b.weekday}, {formatDate(b.serviceDate)} · {b.mealTypeName}</p>
                <Badge variant={STATUS[b.status].variant}>{STATUS[b.status].label}</Badge>
              </div>
              <p className="text-[0.9375rem] text-muted-foreground">{b.supplierName}</p>
              <p className="text-[0.9375rem]">{b.packageName}, {b.portionName}: {b.dishes.join(", ")}</p>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
