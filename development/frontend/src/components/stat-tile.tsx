import type { Icon } from "@phosphor-icons/react";
import { Link } from "react-router";

/** Ô số liệu trên trang chủ các vai trò (he-thong-giao-dien.md, admin-dashboard.md mục 2). */
export function StatTile({ icon: TileIcon, value, label, to }: { icon: Icon; value: number | undefined; label: string; to: string }) {
  return (
    <Link
      to={to}
      className="flex flex-col gap-3 rounded-2xl bg-card p-4 shadow-card outline-none transition-colors hover:bg-muted focus-visible:ring-2 focus-visible:ring-ring md:p-5"
    >
      <TileIcon className="size-6 text-muted-foreground" aria-hidden="true" />
      <span className="text-[1.75rem] leading-[2.125rem] font-bold">{value ?? "…"}</span>
      <span className="text-[0.9375rem] leading-5 text-muted-foreground">{label}</span>
    </Link>
  );
}
