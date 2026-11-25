import { useParams } from "react-router";
import { ErrorBox } from "@/components/error-box";
import { Skeleton } from "@/components/ui/skeleton";
import { useMenuSetup, usePackageOptions, useServingMenu } from "@/features/menu/api/menu-setup";
import { MenuSetupView } from "@/features/menu/components/menu-setup-view";
import { ServingMenuForm } from "@/features/menu/components/serving-menu-form";
import { H1 } from "./profile-page";

const MAIN = "mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8";

/** Khung thực đơn của hợp đồng (UC-26, UC-27; design/ui/dot-6-ca-an-thuc-don.md mục 2). */
export default function MenuSetupPage() {
  const id = Number(useParams().id);
  const { data, isPending, error, refetch } = useMenuSetup(id);
  return (
    <main className={MAIN}>
      <h1 className={H1}>Khung thực đơn</h1>
      {isPending && <Skeleton className="h-64 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && <MenuSetupView setup={data} />}
    </main>
  );
}

/** Thêm thực đơn phục vụ vào một ca (UC-27 bước 1 đến 6, mục 3). */
export function ServingMenuNewPage() {
  const shiftId = Number(useParams().shiftId);
  const { data, isPending, error, refetch } = usePackageOptions(shiftId);
  return (
    <main className={MAIN}>
      <h1 className={H1}>{data ? `Thêm thực đơn phục vụ ca ${data.shift.mealTypeName}` : "Thêm thực đơn phục vụ"}</h1>
      {data && <p className="text-[0.9375rem] text-muted-foreground">Hợp đồng {data.shift.contractNo}</p>}
      {isPending && <Skeleton className="h-64 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && <ServingMenuForm mode="create" options={data} />}
    </main>
  );
}

/** Sửa thực đơn phục vụ (UC-27 luồng 3a, mục 3). */
export function ServingMenuEditPage() {
  const id = Number(useParams().id);
  const { data, isPending, error, refetch } = useServingMenu(id);
  return (
    <main className={MAIN}>
      <h1 className={H1}>{data ? `Thực đơn phục vụ ${data.name}` : "Thực đơn phục vụ"}</h1>
      {data && <p className="text-[0.9375rem] text-muted-foreground">Hợp đồng {data.contractNo} · Ca {data.mealTypeName}</p>}
      {isPending && <Skeleton className="h-64 rounded-2xl" aria-busy="true" />}
      {error && <ErrorBox message={error.message} onRetry={() => void refetch()} />}
      {data && <ServingMenuForm key={data.id} mode="edit" detail={data} />}
    </main>
  );
}
