import { EmployeeList } from "@/features/account/components/employee-list";
import { UsersThreeIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";

/** Quản lý nhân viên doanh nghiệp (UC-04). */
export default function EmployeesPage() {
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <PageTitle icon={UsersThreeIcon} title={"Nhân viên"} description={"Tạo tài khoản cho người được đặt suất ăn của công ty."} />
      <EmployeeList />
    </main>
  );
}
