import { EmployeeMenuView } from "@/features/order/components/employee-menu-view";
import { H1 } from "../supplier/profile-page";

/** UC-32 Đặt món (design/ui/dot-7-dat-mon-giao-nhan.md mục 3.1); Admin doanh nghiệp vào qua mục "Đặt món". */
export default function EmployeeMenuPage() {
  return (
    <main className="mx-auto max-w-[880px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <h1 className={H1}>Thực đơn</h1>
      <EmployeeMenuView />
    </main>
  );
}
