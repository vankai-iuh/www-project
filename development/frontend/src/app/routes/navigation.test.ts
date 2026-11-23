import { expect, test } from "vitest";
import { primaryRole } from "@/lib/auth/session";
import { alsoActive, NAVIGATION, splitTabs } from "./navigation";

test("vai trò tối đa 5 mục thì hiện hết, không có tab Thêm", () => {
  expect(splitTabs(NAVIGATION.PLATFORM_ADMIN)).toEqual({ tabs: NAVIGATION.PLATFORM_ADMIN, more: [] });
  expect(splitTabs(NAVIGATION.EMPLOYEE).more).toHaveLength(0);
});

test("hơn 5 mục thì 4 tab đầu, phần còn lại vào Thêm", () => {
  const { tabs, more } = splitTabs(NAVIGATION.SUPPLIER_ADMIN);
  expect(tabs.map((t) => t.label)).toEqual(["Tổng quan", "Đơn hàng", "Thực đơn tuần", "Khách hàng"]);
  expect(more).toHaveLength(5);
  expect(more.at(-1)?.label).toBe("Tài khoản");
});

test("Admin doanh nghiệp dùng menu Admin, không gộp menu nhân viên", () => {
  expect(primaryRole(["COMPANY_ADMIN", "EMPLOYEE"])).toBe("COMPANY_ADMIN");
  expect(primaryRole(["EMPLOYEE"])).toBe("EMPLOYEE");
  expect(primaryRole([])).toBeUndefined();
});

test("mục menu sáng ở nhiều tiền tố liên quan", () => {
  const byLabel = (role: "SUPPLIER_ADMIN" | "COMPANY_ADMIN", label: string) => NAVIGATION[role].find((i) => i.label === label)!;
  expect(byLabel("SUPPLIER_ADMIN", "Khách hàng").to).toBe("/supplier/customers");
  expect(alsoActive(byLabel("SUPPLIER_ADMIN", "Khách hàng"), "/supplier/invitations/3")).toBe(true);
  expect(alsoActive(byLabel("SUPPLIER_ADMIN", "Món và gói suất"), "/supplier/template-prices")).toBe(true);
  expect(alsoActive(byLabel("SUPPLIER_ADMIN", "Món và gói suất"), "/supplier/packages/new")).toBe(true);
  expect(alsoActive(byLabel("SUPPLIER_ADMIN", "Hợp đồng và bảng giá"), "/supplier/price-lists/2")).toBe(true);
  expect(alsoActive(byLabel("COMPANY_ADMIN", "Nhà cung cấp"), "/company/partners/4")).toBe(true);
  expect(alsoActive(byLabel("COMPANY_ADMIN", "Hợp đồng và bảng giá"), "/company/price-lists/2")).toBe(true);
  expect(alsoActive(byLabel("COMPANY_ADMIN", "Đơn hàng"), "/company/orders")).toBe(false);
});
