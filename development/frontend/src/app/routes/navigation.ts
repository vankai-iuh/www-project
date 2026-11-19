import type { Role } from "@/lib/auth/session";

/** Menu theo vai trò (design/ui/sitemap-va-phan-quyen.md mục 6). Thêm mục của vai trò khác khi làm trang của vai trò đó. */
export const NAVIGATION: Partial<Record<Role, { to: string; label: string; end?: boolean }[]>> = {
  PLATFORM_ADMIN: [
    { to: "/admin", label: "Tổng quan", end: true },
    { to: "/admin/supplier-verifications", label: "Xác minh nhà cung cấp" },
    { to: "/admin/companies", label: "Doanh nghiệp" },
  ],
};
