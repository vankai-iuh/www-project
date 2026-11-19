import { ForkKnifeIcon } from "@phosphor-icons/react";
import { NavLink, Outlet, useNavigate } from "react-router";
import { Button } from "@/components/ui/button";
import { useSession, type Role } from "@/lib/auth/session";
import { NAVIGATION } from "./navigation";

/**
 * Bố cục sau khi đăng nhập: thanh đầu trang đen trong mờ có tên, tổ chức và nút Đăng xuất ở mọi trang (BR-03.10).
 * Dưới 640 px chỉ còn biểu tượng và nút Đăng xuất (design/ui/he-thong-giao-dien.md mục 5).
 */
export function AppLayout() {
  const { user, logout } = useSession();
  const navigate = useNavigate();
  const items = (user?.roles ?? []).flatMap((r) => NAVIGATION[r as Role] ?? []);
  return (
    <div className="min-h-svh">
      <header className="sticky top-0 z-10 flex h-14 items-center justify-between border-b border-separator-dark bg-surface-dark/90 px-4 text-white backdrop-blur-xl md:px-6">
        <div className="flex items-center gap-2 font-bold whitespace-nowrap">
          <span className="grid size-7 place-items-center rounded-[9px] bg-brand-yellow text-foreground" aria-hidden="true">
            <ForkKnifeIcon weight="bold" className="size-4" />
          </span>
          <span className="hidden sm:inline">Suất ăn doanh nghiệp</span>
        </div>
        <div className="flex items-center gap-3">
          <p className="hidden text-[0.9375rem] sm:block">
            <span>{user?.fullName}</span>
            {user?.organizationName !== user?.fullName && (
              <span className="text-on-dark-muted"> · {user?.organizationName}</span>
            )}
          </p>
          <Button
            variant="ghost"
            className="text-white hover:bg-white/10 hover:text-white"
            onClick={async () => {
              await logout();
              navigate("/login", { replace: true });
            }}
          >
            Đăng xuất
          </Button>
        </div>
      </header>
      {items.length > 0 && (
        <nav aria-label="Menu" className="border-b border-border bg-card">
          <ul className="mx-auto flex max-w-[1120px] gap-1 overflow-x-auto px-2 md:px-4">
            {items.map((i) => (
              <li key={i.to} className="shrink-0">
                <NavLink
                  to={i.to}
                  end={i.end}
                  className={({ isActive }) =>
                    `inline-flex h-11 items-center border-b-2 px-3 text-[0.9375rem] whitespace-nowrap ${isActive ? "border-foreground font-semibold" : "border-transparent text-muted-foreground hover:text-foreground"}`
                  }
                >
                  {i.label}
                </NavLink>
              </li>
            ))}
          </ul>
        </nav>
      )}
      <Outlet />
    </div>
  );
}
