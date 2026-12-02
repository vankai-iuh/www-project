import { ReceiptIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";
import { MyBookingsView } from "@/features/order/components/my-bookings-view";

/** UC-32 luồng 1a Suất đã đặt (BR-32.14); Admin doanh nghiệp vào qua liên kết trên trang Thực đơn. */
export default function EmployeeBookingsPage() {
  return (
    <main className="mx-auto max-w-[880px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <PageTitle icon={ReceiptIcon} title="Suất đã đặt" description="Các suất bạn đã đặt, đã chốt hoặc đã hủy theo khoảng ngày." />
      <MyBookingsView />
    </main>
  );
}
