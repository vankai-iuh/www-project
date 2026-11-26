import { createContext, useContext } from "react";
import type { components } from "@/lib/api/schema";

export type Me = components["schemas"]["MeResponse"];
export type Role = "COMPANY_ADMIN" | "EMPLOYEE" | "SUPPLIER_ADMIN" | "PLATFORM_ADMIN";

export type Session = {
  status: "loading" | "anonymous" | "authenticated";
  user: Me | null;
  /** Câu hiện ở trang đăng nhập sau khi đăng xuất hoặc hết phiên (UC-03 5a.2, 5b.2). */
  notice: string | null;
  login: (email: string, password: string) => Promise<Me>;
  logout: () => Promise<void>;
  /** UC-41: cập nhật thông tin người dùng sau khi sửa tài khoản cá nhân. */
  setUser: (me: Me) => void;
};

export const SessionContext = createContext<Session | null>(null);

export function useSession() {
  const s = useContext(SessionContext);
  if (!s) throw new Error("useSession must be used inside AuthProvider");
  return s;
}

/** Trang chủ theo vai trò (UC-03 bước 5). Admin doanh nghiệp có cả EMPLOYEE nên xét COMPANY_ADMIN trước. */
const HOME: [Role, string][] = [
  ["PLATFORM_ADMIN", "/admin"],
  ["SUPPLIER_ADMIN", "/supplier"],
  ["COMPANY_ADMIN", "/company"],
  ["EMPLOYEE", "/employee/menu"],
];

export function homePath(roles: string[] = []) {
  return HOME.find(([role]) => roles.includes(role))?.[1] ?? "/login";
}

/** Vai trò chính, quyết định menu và trang chủ (Admin doanh nghiệp có cả EMPLOYEE nhưng là COMPANY_ADMIN). */
export function primaryRole(roles: string[] = []): Role | undefined {
  return HOME.find(([role]) => roles.includes(role))?.[0];
}
