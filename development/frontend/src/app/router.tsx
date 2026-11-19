import { createBrowserRouter } from "react-router";
import { AppLayout } from "./routes/app-layout";
import { RequireRole } from "./routes/require-role";
import { RoleHomePage } from "./routes/role-home-page";
import { RootRedirect } from "./routes/root-redirect";
import LoginPage from "./routes/public/login-page";
import MealTypesPage from "./routes/public/meal-types-page";
import MealTypeCreatePage from "./routes/admin/meal-type-create-page";
import AdminDashboardPage from "./routes/admin/dashboard-page";

// Route chia theo vai trò (public, company, employee, supplier, admin); nhóm cần đăng nhập bọc bởi RequireRole.
export const router = createBrowserRouter([
  { path: "/", element: <RootRedirect /> },
  { path: "/login", element: <LoginPage /> },
  { path: "/forgot-password", element: <RoleHomePage title="Quên mật khẩu (UC-41)" /> },
  { path: "/meal-types", element: <MealTypesPage /> },
  {
    element: <AppLayout />,
    children: [
      {
        element: <RequireRole role="PLATFORM_ADMIN" />,
        children: [
          { path: "/admin", element: <AdminDashboardPage /> },
          { path: "/admin/supplier-verifications/*", element: <RoleHomePage title="Xác minh nhà cung cấp" /> },
          { path: "/admin/companies/*", element: <RoleHomePage title="Doanh nghiệp" /> },
          { path: "/admin/meal-types/new", element: <MealTypeCreatePage /> },
        ],
      },
      { element: <RequireRole role="SUPPLIER_ADMIN" />, children: [{ path: "/supplier", element: <RoleHomePage title="Tổng quan nhà cung cấp" /> }] },
      { element: <RequireRole role="COMPANY_ADMIN" />, children: [{ path: "/company", element: <RoleHomePage title="Quản lý doanh nghiệp" /> }] },
      { element: <RequireRole role="EMPLOYEE" />, children: [{ path: "/employee/menu", element: <RoleHomePage title="Thực đơn" /> }] },
    ],
  },
]);
