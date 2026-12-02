import { createBrowserRouter } from "react-router";
import { AppLayout } from "./routes/app-layout";
import MorePage from "./routes/more-page";
import { RequireRole } from "./routes/require-role";
import { RootRedirect } from "./routes/root-redirect";
import ActivatePage from "./routes/public/activate-page";
import LoginPage from "./routes/public/login-page";
import RegisterCompanyPage from "./routes/public/register-company-page";
import RegisterSupplierPage from "./routes/public/register-supplier-page";
import RegisterPage from "./routes/public/register-page";
import { ForCompaniesPage, ForSuppliersPage, HomePage } from "./routes/public/portal-pages";
import PortalContentPage from "./routes/admin/portal-content-page";
import MealTypeCreatePage from "./routes/admin/meal-type-create-page";
import AdminDashboardPage from "./routes/admin/dashboard-page";
import AdminSuppliersPage from "./routes/admin/suppliers-page";
import { CompaniesPage, CompanyDetailPage } from "./routes/admin/companies-page";
import TemplatePricesPage from "./routes/supplier/template-prices-page";
import { SupplierCustomersPage, SupplierCustomerDetailPage } from "./routes/supplier/customers-page";
import SupplierPriceListPage from "./routes/supplier/price-list-page";
import PriceListPackagePage from "./routes/supplier/price-list-package-page";
import SupplierContractsPage from "./routes/supplier/contracts-page";
import SupplierContractPage from "./routes/supplier/contract-page";
import MenuSetupPage, { ServingMenuEditPage, ServingMenuNewPage } from "./routes/supplier/menu-setup-page";
import WeeklyMenusPage, { WeeklyMenuPage } from "./routes/supplier/weekly-menus-page";
import { CompanyPartnersPage, CompanyPartnerDetailPage } from "./routes/company/partners-page";
import CompanyPriceListPage from "./routes/company/price-list-page";
import CompanyContractsPage from "./routes/company/contracts-page";
import CompanyContractPage from "./routes/company/contract-page";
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
import EmployeeBookingsPage from "./routes/employee/bookings-page";
import EmployeeMenuPage from "./routes/employee/menu-page";
import { OrderPage, OrdersPage } from "./routes/orders-page";
import { PaymentMethodsPage, StatementPage, StatementsPage } from "./routes/statements-page";
import AccountPage from "./routes/account-page";
import { ForgotPasswordPage, ResetPasswordPage } from "./routes/public/password-reset-pages";

// Route theo vùng của sitemap (design/ui/sitemap-va-phan-quyen.md); nhóm cần đăng nhập bọc bởi RequireRole.
export const router = createBrowserRouter([
  { path: "/", element: <RootRedirect /> },
  { path: "/login", element: <LoginPage /> },
  { path: "/forgot-password", element: <ForgotPasswordPage /> },
  { path: "/reset-password", element: <ResetPasswordPage /> },
  { path: "/register", element: <RegisterPage /> },
  { path: "/register/company", element: <RegisterCompanyPage /> },
  { path: "/register/supplier", element: <RegisterSupplierPage /> },
  { path: "/activate", element: <ActivatePage /> },
  { path: "/set-password", element: <SetPasswordPage /> },
  { path: "/home", element: <HomePage /> },
  { path: "/for-companies", element: <ForCompaniesPage /> },
  { path: "/for-suppliers", element: <ForSuppliersPage /> },
  { path: "/suppliers", element: <SuppliersPage /> },
  { path: "/suppliers/:id", element: <SupplierProfilePublicPage /> },
  {
    element: <AppLayout />,
    children: [
      {
        element: <RequireRole />,
        children: [{ path: "/account", element: <AccountPage /> }, { path: "/more", element: <MorePage /> }],
      },
      {
        element: <RequireRole role="PLATFORM_ADMIN" />,
        children: [
          { path: "/admin", element: <AdminDashboardPage /> },
          { path: "/admin/suppliers", element: <AdminSuppliersPage tab="list" /> },
          { path: "/admin/supplier-verifications", element: <AdminSuppliersPage tab="verification" /> },
          { path: "/admin/supplier-verifications/:supplierId", element: <SupplierVerificationDetailPage /> },
          { path: "/admin/companies", element: <CompaniesPage /> },
          { path: "/admin/companies/:id", element: <CompanyDetailPage /> },
          { path: "/admin/portal-content", element: <PortalContentPage /> },
          { path: "/admin/meal-types/new", element: <MealTypeCreatePage /> },
        ],
      },
      {
        element: <RequireRole role="SUPPLIER_ADMIN" />,
        children: [
          { path: "/supplier", element: <SupplierDashboardPage /> },
          { path: "/supplier/orders", element: <OrdersPage side="supplier" /> },
          { path: "/supplier/orders/:id", element: <OrderPage key="supplier" side="supplier" /> },
          { path: "/supplier/weekly-menus", element: <WeeklyMenusPage /> },
          { path: "/supplier/weekly-menus/:id", element: <WeeklyMenuPage /> },
          { path: "/supplier/invitations", element: <SupplierInvitationsPage /> },
          { path: "/supplier/invitations/:id", element: <SupplierInvitationDetailPage /> },
          { path: "/supplier/customers", element: <SupplierCustomersPage /> },
          { path: "/supplier/customers/:partnershipId", element: <SupplierCustomerDetailPage /> },
          { path: "/supplier/contracts", element: <SupplierContractsPage /> },
          { path: "/supplier/contracts/:id", element: <SupplierContractPage /> },
          { path: "/supplier/contracts/:id/setup", element: <MenuSetupPage /> },
          { path: "/supplier/shifts/:shiftId/serving-menus/new", element: <ServingMenuNewPage /> },
          { path: "/supplier/serving-menus/:id", element: <ServingMenuEditPage /> },
          { path: "/supplier/price-lists/:id", element: <SupplierPriceListPage /> },
          { path: "/supplier/price-lists/:id/packages/:itemId", element: <PriceListPackagePage /> },
          { path: "/supplier/template-prices", element: <TemplatePricesPage /> },
          { path: "/supplier/dishes", element: <SupplierDishesPage /> },
          { path: "/supplier/packages", element: <PackagesPage /> },
          { path: "/supplier/packages/new", element: <PackageEditPage /> },
          { path: "/supplier/packages/:id", element: <PackageEditPage /> },
          { path: "/supplier/statements", element: <StatementsPage side="supplier" /> },
          { path: "/supplier/statements/:id", element: <StatementPage key="supplier" side="supplier" /> },
          { path: "/supplier/payment-methods", element: <PaymentMethodsPage /> },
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
          { path: "/company/partners", element: <CompanyPartnersPage /> },
          { path: "/company/partners/:partnershipId", element: <CompanyPartnerDetailPage /> },
          { path: "/company/contracts", element: <CompanyContractsPage /> },
          { path: "/company/contracts/:id", element: <CompanyContractPage /> },
          { path: "/company/price-lists/:id", element: <CompanyPriceListPage /> },
          { path: "/company/orders", element: <OrdersPage side="company" /> },
          { path: "/company/orders/:id", element: <OrderPage key="company" side="company" /> },
          { path: "/company/statements", element: <StatementsPage side="company" /> },
          { path: "/company/statements/:id", element: <StatementPage key="company" side="company" /> },
          { path: "/company/employees", element: <EmployeesPage /> },
        ],
      },
      { element: <RequireRole role="EMPLOYEE" />, children: [
        { path: "/employee/menu", element: <EmployeeMenuPage /> },
        { path: "/employee/bookings", element: <EmployeeBookingsPage /> },
      ] },
    ],
  },
]);
