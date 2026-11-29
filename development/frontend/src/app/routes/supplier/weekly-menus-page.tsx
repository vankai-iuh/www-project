import { useParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Skeleton } from "@/components/ui/skeleton";
import { useWeeklyMenu } from "@/features/menu/api/weekly-menus";
import { WeeklyMenuGrid } from "@/features/menu/components/weekly-menu-grid";
import { WeeklyMenuPicker } from "@/features/menu/components/weekly-menu-picker";
import { H1 } from "./profile-page";
import { CalendarDotsIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";

const MAIN = "mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8";

/** Chọn hợp đồng và tuần (UC-29 bước 1, design/ui/dot-6-ca-an-thuc-don.md mục 4.1). */
export default function WeeklyMenusPage() {
  return (
    <main className={MAIN}>
      <PageTitle icon={CalendarDotsIcon} title="Thực đơn tuần" description="Khởi tạo tuần mới và điền món cho từng ca theo hợp đồng." />
      <WeeklyMenuPicker />
    </main>
  );
}

/** Lưới thực đơn tuần (UC-29 bước 3 đến 7, mục 4.2). */
export function WeeklyMenuPage() {
  const id = Number(useParams().id);
  const { data, isPending, error, refetch } = useWeeklyMenu(id);
  return (
    <main className={MAIN}>
      <h1 className={H1}>Thực đơn tuần</h1>
      {isPending && <Skeleton className="h-64 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && <WeeklyMenuGrid key={data.id} menu={data} />}
    </main>
  );
}
