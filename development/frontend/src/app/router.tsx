import { createBrowserRouter } from "react-router";
import { AppLayout } from "./routes/app-layout";
import MorePage from "./routes/more-page";
import { RequireRole } from "./routes/require-role";
import { RoleHomePage } from "./routes/role-home-page";
import { RootRedirect } from "./routes/root-redirect";
import ActivatePage from "./routes/public/activate-page";
import LoginPage from "./routes/public/login-page";
import RegisterCompanyPage from "./routes/public/register-company-page";
import RegisterSupplierPage from "./routes/public/register-supplier-page";
import RegisterPage from "./routes/public/register-page";
import MealTypesPage from "./routes/public/meal-types-page";
import MealTypeCreatePage from "./routes/admin/meal-type-create-page";
import AdminDashboardPage from "./routes/admin/dashboard-page";
import SupplierVerificationsPage from "./routes/admin/supplier-verifications-page";
import SupplierDashboardPage from "./routes/supplier/dashboard-page";
import SupplierProfilePage from "./routes/supplier/profile-page";
import SupplierDishesPage from "./routes/supplier/dishes-page";
import PackageEditPage from "./routes/supplier/package-edit-page";
import PackagesPage from "./routes/supplier/packages-page";
import SupplierProfileLegalPage from "./routes/supplier/profile-legal-page";
import { CompanySuppliersPage, CompanySupplierProfilePage } from "./routes/company/suppliers-page";
import CompanyInvitationsPage from "./routes/company/invitations-page";
import EmployeesPage from "./routes/company/employees-page";
import CompanyDashboardPage from "./routes/company/dashboard-page";
import { SupplierInvitationsPage, SupplierInvitationDetailPage } from "./routes/supplier/invitations-page";
import { SuppliersPage, SupplierProfilePublicPage } from "./routes/public/suppliers-page";
import SetPasswordPage from "./routes/public/set-password-page";
import SupplierVerificationDetailPage from "./routes/admin/supplier-verification-detail-page";

/** Trang chưa làm: tiêu đề và UC sẽ làm (design/ui/khung-dieu-huong.md mục 3, sitemap mục 2). */
const todo = (path: string, title: string, uc: string) => ({
  path,
  element: <RoleHomePage title={title} note={`Màn hình này sẽ có ở ${uc}.`} />,
});

// Route theo vùng của sitemap (design/ui/sitemap-va-phan-quyen.md); nhóm cần đăng nhập bọc bởi RequireRole.
export const router = createBrowserRouter([
  { path: "/", element: <RootRedirect /> },
  { path: "/login", element: <LoginPage /> },
  { path: "/forgot-password", element: <RoleHomePage title="Quên mật khẩu" note="Màn hình này sẽ có ở UC-41." /> },
  { path: "/register", element: <RegisterPage /> },
  { path: "/register/company", element: <RegisterCompanyPage /> },
  { path: "/register/supplier", element: <RegisterSupplierPage /> },
  { path: "/activate", element: <ActivatePage /> },
  { path: "/set-password", element: <SetPasswordPage /> },
  { path: "/meal-types", element: <MealTypesPage /> },
  { path: "/suppliers", element: <SuppliersPage /> },
  { path: "/suppliers/:id", element: <SupplierProfilePublicPage /> },
  {
    element: <AppLayout />,
    children: [
      {
        element: <RequireRole />,
        children: [todo("/account", "Tài khoản", "UC-41"), { path: "/more", element: <MorePage /> }],
      },
      {
        element: <RequireRole role="PLATFORM_ADMIN" />,
        children: [
          { path: "/admin", element: <AdminDashboardPage /> },
          { path: "/admin/supplier-verifications", element: <SupplierVerificationsPage /> },
          { path: "/admin/supplier-verifications/:supplierId", element: <SupplierVerificationDetailPage /> },
          todo("/admin/companies/*", "Doanh nghiệp", "UC-42"),
          { path: "/admin/meal-types/new", element: <MealTypeCreatePage /> },
        ],
      },
      {
        element: <RequireRole role="SUPPLIER_ADMIN" />,
        children: [
          { path: "/supplier", element: <SupplierDashboardPage /> },
          todo("/supplier/orders/*", "Đơn hàng", "UC-37"),
          todo("/supplier/weekly-menus/*", "Thực đơn tuần", "UC-29"),
          { path: "/supplier/invitations", element: <SupplierInvitationsPage /> },
          { path: "/supplier/invitations/:id", element: <SupplierInvitationDetailPage /> },
          todo("/supplier/contracts/*", "Hợp đồng và bảng giá", "UC-16, UC-18"),
          { path: "/supplier/dishes", element: <SupplierDishesPage /> },
          { path: "/supplier/packages", element: <PackagesPage /> },
          { path: "/supplier/packages/new", element: <PackageEditPage /> },
          { path: "/supplier/packages/:id", element: <PackageEditPage /> },
          todo("/supplier/statements/*", "Thanh toán", "UC-22"),
          { path: "/supplier/profile", element: <SupplierProfilePage /> },
          { path: "/supplier/profile/legal", element: <SupplierProfileLegalPage /> },
        ],
      },
      {
        element: <RequireRole role="COMPANY_ADMIN" />,
        children: [
          { path: "/company", element: <CompanyDashboardPage /> },
          { path: "/company/suppliers", element: <CompanySuppliersPage /> },
          { path: "/company/suppliers/:id", element: <CompanySupplierProfilePage /> },
          { path: "/company/invitations", element: <CompanyInvitationsPage /> },
          todo("/company/contracts/*", "Hợp đồng và bảng giá", "UC-17, UC-19"),
          todo("/company/orders/*", "Đơn hàng", "UC-38"),
          todo("/company/statements/*", "Thanh toán", "UC-22"),
          { path: "/company/employees", element: <EmployeesPage /> },
        ],
      },
      { element: <RequireRole role="EMPLOYEE" />, children: [todo("/employee/menu", "Thực đơn", "UC-32")] },
    ],
  },
]);
