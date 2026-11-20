import {
  BuildingsIcon, CalendarBlankIcon, CookingPotIcon, FileTextIcon, ForkKnifeIcon, HouseIcon, IdentificationCardIcon,
  PackageIcon, ReceiptIcon, SealCheckIcon, StorefrontIcon, UserCircleIcon, UsersIcon, type Icon,
} from "@phosphor-icons/react";
import type { Role } from "@/lib/auth/session";

/** tabLabel: nhãn ngắn cho thanh tab điện thoại khi nhãn đầy đủ quá dài cho một ô. */
/** also: đường dẫn tiền tố khác cũng làm mục này sáng (vd "Món và gói suất" sáng cả ở /supplier/packages). */
export type NavItem = { to: string; label: string; tabLabel?: string; icon: Icon; end?: boolean; also?: string };

const account: NavItem = { to: "/account", label: "Tài khoản", icon: UserCircleIcon };

/** Menu theo vai trò chính (design/ui/khung-dieu-huong.md mục 1, sitemap mục 6). */
export const NAVIGATION: Record<Role, NavItem[]> = {
  EMPLOYEE: [{ to: "/employee/menu", label: "Thực đơn", icon: ForkKnifeIcon }, account],
  COMPANY_ADMIN: [
    { to: "/company", label: "Tổng quan", icon: HouseIcon, end: true },
    { to: "/employee/menu", label: "Đặt món", icon: ForkKnifeIcon },
    { to: "/company/suppliers", label: "Nhà cung cấp", icon: StorefrontIcon, also: "/company/invitations" },
    { to: "/company/contracts", label: "Hợp đồng và bảng giá", tabLabel: "Hợp đồng", icon: FileTextIcon },
    { to: "/company/orders", label: "Đơn hàng", icon: PackageIcon },
    { to: "/company/statements", label: "Thanh toán", icon: ReceiptIcon },
    { to: "/company/employees", label: "Nhân viên", icon: UsersIcon },
    account,
  ],
  SUPPLIER_ADMIN: [
    { to: "/supplier", label: "Tổng quan", icon: HouseIcon, end: true },
    { to: "/supplier/orders", label: "Đơn hàng", icon: PackageIcon },
    { to: "/supplier/weekly-menus", label: "Thực đơn tuần", icon: CalendarBlankIcon },
    { to: "/supplier/invitations", label: "Khách hàng", icon: BuildingsIcon },
    { to: "/supplier/contracts", label: "Hợp đồng và bảng giá", tabLabel: "Hợp đồng", icon: FileTextIcon },
    { to: "/supplier/dishes", label: "Món và gói suất", tabLabel: "Món", icon: CookingPotIcon, also: "/supplier/packages" },
    { to: "/supplier/statements", label: "Thanh toán", icon: ReceiptIcon },
    { to: "/supplier/profile", label: "Hồ sơ", icon: IdentificationCardIcon },
    account,
  ],
  PLATFORM_ADMIN: [
    { to: "/admin", label: "Tổng quan", icon: HouseIcon, end: true },
    { to: "/admin/supplier-verifications", label: "Xác minh nhà cung cấp", tabLabel: "Xác minh", icon: SealCheckIcon },
    { to: "/admin/companies", label: "Doanh nghiệp", icon: BuildingsIcon },
    account,
  ],
};

const MAX_TABS = 5;

/** Thanh tab điện thoại tối đa 5 ô: quá 5 mục thì 4 mục đầu cộng tab "Thêm" chứa phần còn lại. */
export function splitTabs(items: NavItem[]): { tabs: NavItem[]; more: NavItem[] } {
  if (items.length <= MAX_TABS) return { tabs: items, more: [] };
  return { tabs: items.slice(0, MAX_TABS - 1), more: items.slice(MAX_TABS - 1) };
}
