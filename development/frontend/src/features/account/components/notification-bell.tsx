import { BellIcon } from "@phosphor-icons/react";
import { useNavigate } from "react-router";
import { Button } from "@/components/ui/button";
import {
  DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuLabel, DropdownMenuSeparator, DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { formatDateTime } from "@/lib/format";
import { useNotifications, useReadAllNotifications, useReadNotification } from "../api/profile";

/** Chuông thông báo trên thanh đầu trang (UC-41 luồng 1b, 1c; design/ui/dot-9-tai-khoan-thong-bao.md mục 4). */
export function NotificationBell() {
  const { data } = useNotifications();
  const read = useReadNotification();
  const readAll = useReadAllNotifications();
  const navigate = useNavigate();
  const unread = data?.unread ?? 0;
  const label = unread > 0 ? `Thông báo, ${unread} chưa đọc` : "Thông báo";
  return (
    <DropdownMenu>
      <DropdownMenuTrigger asChild>
        <Button variant="ghost" size="icon" className="relative text-white hover:bg-white/10 hover:text-white md:text-foreground md:hover:bg-muted md:hover:text-foreground" aria-label={label}>
          <BellIcon className="size-5" aria-hidden="true" />
          {unread > 0 && (
            <span className="absolute -top-0.5 -right-0.5 grid min-w-5 place-items-center rounded-full bg-destructive px-1 text-[0.6875rem] font-bold text-white">
              {unread > 99 ? "99+" : unread}
            </span>
          )}
        </Button>
      </DropdownMenuTrigger>
      <DropdownMenuContent align="end" className="max-h-[70vh] w-[min(22rem,calc(100vw-2rem))] overflow-y-auto">
        <div className="flex items-center justify-between gap-2 px-2 py-1.5">
          <DropdownMenuLabel className="p-0">Thông báo</DropdownMenuLabel>
          {unread > 0 && (
            <Button type="button" variant="link" size="sm" className="h-auto p-0" onClick={() => readAll.mutate()}>
              Đánh dấu tất cả đã đọc
            </Button>
          )}
        </div>
        <DropdownMenuSeparator />
        {(data?.items ?? []).length === 0 && <p className="px-2 py-3 text-[0.9375rem] text-muted-foreground">Chưa có thông báo nào.</p>}
        {data?.items.map((n) => (
          <DropdownMenuItem key={n.id} className="flex flex-col items-start gap-0.5 whitespace-normal"
            onSelect={() => {
              if (!n.read) read.mutate(n.id);
              if (n.link) void navigate(n.link);
            }}>
            <span className={`flex items-start gap-2 text-[0.9375rem] ${n.read ? "" : "font-semibold"}`}>
              {!n.read && <span className="mt-2 size-2 shrink-0 rounded-full bg-status-info" aria-label="Chưa đọc" />}
              {n.title}
            </span>
            <span className="text-[0.8125rem] text-muted-foreground">{formatDateTime(n.createdAt)}</span>
          </DropdownMenuItem>
        ))}
      </DropdownMenuContent>
    </DropdownMenu>
  );
}
