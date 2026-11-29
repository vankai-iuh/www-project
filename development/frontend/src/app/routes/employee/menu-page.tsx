import { EmployeeMenuView } from "@/features/order/components/employee-menu-view";
import { ForkKnifeIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";

/** UC-32 Đặt món (design/ui/dot-7-dat-mon-giao-nhan.md mục 3.1); Admin doanh nghiệp vào qua mục "Đặt món". */
export default function EmployeeMenuPage() {
  return (
    <main className="mx-auto max-w-[880px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <PageTitle icon={ForkKnifeIcon} title={"Thực đơn"} description={"Chọn ngày, xem món từng ca và đặt suất trước giờ đóng ca."} />
      <EmployeeMenuView />
    </main>
  );
}
