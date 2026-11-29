import { DotsThreeOutlineIcon, ForkKnifeIcon, SignOutIcon } from "@phosphor-icons/react";
import { NavLink, Outlet, useLocation, useNavigate } from "react-router";
import { Button } from "@/components/ui/button";
import { NotificationBell } from "@/features/account/components/notification-bell";
import { primaryRole, useSession, type Role } from "@/lib/auth/session";
import { alsoActive, NAVIGATION, splitTabs, type NavItem } from "./navigation";

const ROLE_LABEL: Record<Role, string> = {
  EMPLOYEE: "Nhân viên",
  COMPANY_ADMIN: "Quản trị doanh nghiệp",
  SUPPLIER_ADMIN: "Nhà cung cấp",
  PLATFORM_ADMIN: "Quản trị nền tảng",
};

/**
 * Bố cục sau khi đăng nhập (design/ui/khung-dieu-huong.md; làm mới ở he-thong-giao-dien.md mục 9):
 * máy tính có thanh bên tối (từ md là dải biểu tượng, từ lg đầy đủ nhãn) và thanh trên sáng; điện thoại giữ thanh đầu
 * trang đen và thanh tab dưới cùng tối đa 5 ô, mục dư vào trang /more. Nút Đăng xuất có ở mọi trang (BR-03.10).
 */
export function AppLayout() {
  const { user, logout } = useSession();
  const navigate = useNavigate();
  const role = primaryRole(user?.roles);
  const items = role ? NAVIGATION[role] : [];
  const { tabs, more } = splitTabs(items);
  const { pathname } = useLocation();
  const showOrg = user?.organizationName && user.organizationName !== user.fullName;

  return (
    <div className="min-h-svh pb-[calc(4rem+env(safe-area-inset-bottom))] md:flex md:pb-0">
      {items.length > 0 && (
        // Cột thanh bên kéo dài hết chiều cao trang (nền tối không bị cụt khi trang dài); nội dung bên trong dính ở đầu màn hình khi cuộn.
        <aside className="hidden w-20 shrink-0 bg-sidebar text-sidebar-foreground md:block lg:w-64">
          <div className="sticky top-0 flex h-svh flex-col">
          <div className="flex h-16 items-center gap-2.5 px-5 lg:px-5">
            <Logo />
            <span className="hidden leading-tight lg:block">
              <span className="block text-[0.9375rem] font-bold">Suất ăn doanh nghiệp</span>
              {role && <span className="block text-[0.75rem] text-sidebar-muted">{ROLE_LABEL[role]}</span>}
            </span>
          </div>
          <nav aria-label="Menu" className="flex-1 overflow-y-auto px-3 py-2">
            <ul className="space-y-1">
              {items.map((i) => <SideLink key={i.to} item={i} pathname={pathname} />)}
            </ul>
          </nav>
          {user && (
            <div className="m-3 hidden items-center gap-3 rounded-2xl bg-sidebar-active p-3 lg:flex">
              <Avatar name={user.fullName ?? ""} />
              <div className="min-w-0 text-[0.8125rem] leading-tight">
                <p className="truncate font-semibold">{user.fullName}</p>
                {showOrg && <p className="truncate text-sidebar-muted">{user.organizationName}</p>}
              </div>
            </div>
          )}
          </div>
        </aside>
      )}

      <div className="min-w-0 flex-1">

      <header className="sticky top-0 z-20 flex h-14 items-center justify-between gap-3 border-b border-separator-dark bg-surface-dark/90 px-4 text-white backdrop-blur-xl md:h-16 md:border-border md:bg-background/85 md:px-6 md:text-foreground">
        <div className="flex min-w-0 items-center gap-2 font-bold whitespace-nowrap md:hidden">
          <Logo />
          <span className="hidden sm:inline">Suất ăn doanh nghiệp</span>
        </div>
        <div className="hidden min-w-0 md:block">
          <p className="truncate text-[0.8125rem] text-muted-foreground">{greeting()}</p>
          <p className="truncate text-[0.9375rem] font-semibold">
            {user?.fullName}
            {showOrg && <span className="font-normal text-muted-foreground"> · {user?.organizationName}</span>}
          </p>
        </div>
        <div className="flex shrink-0 items-center gap-1 sm:gap-2">
          <NotificationBell />
          <span className="hidden md:block lg:hidden">{user && <Avatar name={user.fullName ?? ""} light />}</span>
          <Button
            variant="ghost"
            className="text-white hover:bg-white/10 hover:text-white md:text-foreground md:hover:bg-muted md:hover:text-foreground"
            onClick={async () => {
              await logout();
              navigate("/login", { replace: true });
            }}
          >
            <SignOutIcon className="hidden size-4 md:block" aria-hidden="true" />
            Đăng xuất
          </Button>
        </div>
      </header>

      <Outlet context={{ more }} />
      </div>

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

function Logo() {
  return (
    <span className="grid size-9 shrink-0 place-items-center rounded-xl bg-brand-primary text-brand-primary-foreground shadow-[0_4px_12px_rgba(0,130,114,0.35)] max-md:size-7 max-md:rounded-[9px]" aria-hidden="true">
      <ForkKnifeIcon weight="bold" className="size-5 max-md:size-4" />
    </span>
  );
}

function Avatar({ name, light = false }: { name: string; light?: boolean }) {
  const initials = (name.trim() || "?").split(/\s+/).slice(-2).map((w) => w[0]).join("").toUpperCase();
  return (
    <span
      className={`grid size-9 shrink-0 place-items-center rounded-full text-[0.8125rem] font-bold ${light ? "bg-brand-tint text-brand-deep" : "bg-brand-primary text-brand-primary-foreground"}`}
      aria-hidden="true"
    >
      {initials}
    </span>
  );
}

function greeting() {
  const h = new Date().getHours();
  if (h < 11) return "Chào buổi sáng";
  if (h < 14) return "Chào buổi trưa";
  if (h < 18) return "Chào buổi chiều";
  return "Chào buổi tối";
}

/** Mục thanh bên: từ md chỉ biểu tượng (nhãn đọc bằng aria-label qua title và sr-only), từ lg có nhãn. */
function SideLink({ item, pathname }: { item: NavItem; pathname: string }) {
  const ItemIcon = item.icon;
  const also = alsoActive(item, pathname);
  return (
    <li>
      <NavLink
        to={item.to}
        end={item.end}
        title={item.label}
        className={({ isActive }) =>
          `group flex min-h-11 items-center py-1.5 justify-center gap-3 rounded-xl px-3 text-[0.9375rem] transition-colors lg:justify-start ${isActive || also ? "bg-sidebar-active font-semibold text-white" : "text-sidebar-muted hover:bg-white/5 hover:text-white"}`
        }
      >
        {({ isActive }) => (
          <>
            <span className={`grid size-8 shrink-0 place-items-center rounded-lg ${isActive || also ? "bg-brand-primary text-white" : ""}`}>
              <ItemIcon className="size-5" weight={isActive || also ? "fill" : "regular"} aria-hidden="true" />
            </span>
            <span className="sr-only lg:not-sr-only lg:leading-tight">{item.label}</span>
          </>
        )}
      </NavLink>
    </li>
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
          `flex h-full flex-col items-center justify-center gap-0.5 text-[0.6875rem] ${isActive || also ? "font-semibold text-brand-primary" : "text-muted-foreground"}`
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
