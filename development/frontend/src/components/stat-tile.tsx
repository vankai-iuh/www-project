import { ArrowRightIcon, type Icon } from "@phosphor-icons/react";
import { Link } from "react-router";
import { cn } from "@/lib/utils";

/** Màu ô biểu tượng (he-thong-giao-dien.md mục 9): brand cho số liệu vận hành, warning khi có việc chờ xử lý. */
export type TileTone = "brand" | "info" | "warning" | "success" | "neutral";

const TONE: Record<TileTone, string> = {
  brand: "bg-brand-tint text-brand-deep",
  info: "bg-status-info-bg text-status-info",
  warning: "bg-status-warning-bg text-status-warning",
  success: "bg-status-success-bg text-status-success",
  neutral: "bg-muted text-muted-foreground",
};

/** Ô số liệu trên trang chủ các vai trò (he-thong-giao-dien.md, admin-dashboard.md mục 2; làm mới ở mục 9). */
export function StatTile({ icon: TileIcon, value, label, to, hint, tone = "neutral" }: {
  icon: Icon; value: number | string | undefined; label: string; to: string; hint?: string; tone?: TileTone;
}) {
  return (
    <Link
      to={to}
      className="group flex flex-col gap-3 rounded-2xl bg-card p-4 shadow-card outline-none transition-shadow hover:shadow-lift focus-visible:ring-2 focus-visible:ring-ring md:p-5"
    >
      <span className="flex items-center justify-between">
        <span className={cn("grid size-10 place-items-center rounded-xl", TONE[tone])}>
          <TileIcon weight="duotone" className="size-5" aria-hidden="true" />
        </span>
        <ArrowRightIcon className="size-4 text-muted-foreground opacity-0 transition-opacity group-hover:opacity-100" aria-hidden="true" />
      </span>
      <span className="text-[1.375rem] leading-[1.75rem] font-bold tracking-tight break-all md:text-[1.75rem] md:leading-[2.125rem]">{value ?? "…"}</span>
      <span className="text-[0.9375rem] leading-5 text-muted-foreground">
        {label}
        {hint && <span className="mt-0.5 block text-[0.8125rem]">{hint}</span>}
      </span>
    </Link>
  );
}
