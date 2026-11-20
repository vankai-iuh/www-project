import { EmployeeList } from "@/features/account/components/employee-list";
import { H1 } from "../supplier/profile-page";

/** Quản lý nhân viên doanh nghiệp (UC-04). */
export default function EmployeesPage() {
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <h1 className={H1}>Nhân viên</h1>
      <EmployeeList />
    </main>
  );
}
