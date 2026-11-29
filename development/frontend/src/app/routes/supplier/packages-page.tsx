import { MenuLinks } from "@/features/menu/components/menu-links";
import { PackageList } from "@/features/menu/components/package-list";
import { StackIcon } from "@phosphor-icons/react";
import { PageTitle } from "@/components/page-title";

/** Danh sách gói suất mẫu (design/ui/UC-28-goi-suat-mau.md). */
export default function PackagesPage() {
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <MenuLinks current="packages" />
      <PageTitle icon={StackIcon} title={"Gói suất mẫu"} description={"Cơ cấu suất và các phần món, dùng khi lập bảng giá."} />
      <PackageList />
    </main>
  );
}
