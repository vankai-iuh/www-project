import { DotsThreeOutlineIcon, ForkKnifeIcon } from "@phosphor-icons/react";
import { NavLink, Outlet, useLocation, useNavigate } from "react-router";
import { Button } from "@/components/ui/button";
import { NotificationBell } from "@/features/account/components/notification-bell";
import { primaryRole, useSession } from "@/lib/auth/session";
import { alsoActive, NAVIGATION, splitTabs, type NavItem } from "./navigation";

/**
 * Bố cục sau khi đăng nhập (design/ui/khung-dieu-huong.md): thanh đầu trang đen có Đăng xuất ở mọi trang (BR-03.10);
 * máy tính có hàng tab ở trên, điện thoại có thanh tab dưới cùng tối đa 5 ô, mục dư vào trang /more.
 */
export function AppLayout() {
  const { user, logout } = useSession();
  const navigate = useNavigate();
  const role = primaryRole(user?.roles);
  const items = role ? NAVIGATION[role] : [];
  const { tabs, more } = splitTabs(items);
  const { pathname } = useLocation();

  return (
    <div className="min-h-svh pb-[calc(4rem+env(safe-area-inset-bottom))] md:pb-0">
      <header className="sticky top-0 z-20 flex h-14 items-center justify-between border-b border-separator-dark bg-surface-dark/90 px-4 text-white backdrop-blur-xl md:px-6">
        <div className="flex items-center gap-2 font-bold whitespace-nowrap">
          <span className="grid size-7 place-items-center rounded-[9px] bg-brand-primary text-brand-primary-foreground" aria-hidden="true">
            <ForkKnifeIcon weight="bold" className="size-4" />
          </span>
          <span className="hidden sm:inline">Suất ăn doanh nghiệp</span>
        </div>
        <div className="flex items-center gap-2 sm:gap-3">
          <NotificationBell />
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
        <nav aria-label="Menu" className="hidden border-b border-border bg-card md:block">
          <ul className="mx-auto flex max-w-[1120px] gap-1 overflow-x-auto px-4">
            {items.map((i) => (
              <li key={i.to} className="shrink-0">
                <NavLink
                  to={i.to}
                  end={i.end}
                  className={({ isActive }) =>
                    `inline-flex h-11 items-center border-b-2 px-3 text-[0.9375rem] whitespace-nowrap ${isActive || alsoActive(i, pathname) ? "border-foreground font-semibold" : "border-transparent text-muted-foreground hover:text-foreground"}`
                  }
                >
                  {i.label}
                </NavLink>
              </li>
            ))}
          </ul>
        </nav>
      )}

      <Outlet context={{ more }} />

      {tabs.length > 0 && (
        <nav
          aria-label="Thanh tab"
          className="fixed inset-x-0 bottom-0 z-20 border-t border-border bg-card/90 pb-[env(safe-area-inset-bottom)] backdrop-blur-xl md:hidden"
        >
          <ul className="flex h-14">
            {tabs.map((t) => <Tab key={t.to} item={t} />)}
            {more.length > 0 && <Tab item={{ to: "/more", label: "Thêm", icon: DotsThreeOutlineIcon }} />}
          </ul>
        </nav>
      )}
    </div>
  );
}


function Tab({ item }: { item: NavItem }) {
  const TabIcon = item.icon;
  const also = alsoActive(item, useLocation().pathname);
  return (
    <li className="flex-1">
      <NavLink
        to={item.to}
        end={item.end}
        className={({ isActive }) =>
          `flex h-full flex-col items-center justify-center gap-0.5 text-[0.6875rem] ${isActive || also ? "font-semibold text-foreground" : "text-muted-foreground"}`
        }
      >
        {({ isActive }) => (
          <>
            <TabIcon className="size-6" weight={isActive || also ? "fill" : "regular"} aria-hidden="true" />
            <span className="max-w-full truncate px-1">{item.tabLabel ?? item.label}</span>
          </>
        )}
      </NavLink>
    </li>
  );
}
