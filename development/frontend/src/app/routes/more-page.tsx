import { CaretRightIcon } from "@phosphor-icons/react";
import { Link, useOutletContext } from "react-router";
import type { NavItem } from "./navigation";

/** Tab "Thêm" trên điện thoại: các mục menu không vừa thanh tab (design/ui/khung-dieu-huong.md mục 2). */
export default function MorePage() {
  const { more } = useOutletContext<{ more: NavItem[] }>();
  return (
    <main className="mx-auto max-w-[1120px] space-y-4 px-4 py-6">
      <h1 className="text-[1.75rem] leading-[2.125rem] font-bold">Thêm</h1>
      <ul className="overflow-hidden rounded-2xl bg-card shadow-card">
        {more.map((m) => {
          const ItemIcon = m.icon;
          return (
            <li key={m.to} className="relative [&+li]:before:absolute [&+li]:before:top-0 [&+li]:before:right-0 [&+li]:before:left-14 [&+li]:before:border-t [&+li]:before:border-border">
              <Link to={m.to} className="flex min-h-14 items-center gap-3 px-4 hover:bg-muted">
                <ItemIcon className="size-6 text-muted-foreground" aria-hidden="true" />
                <span className="flex-1">{m.label}</span>
                <CaretRightIcon className="size-4 text-muted-foreground" aria-hidden="true" />
              </Link>
            </li>
          );
        })}
      </ul>
    </main>
  );
}
