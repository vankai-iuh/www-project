import { MenuLinks } from "@/features/menu/components/menu-links";
import { TemplatePriceForm } from "@/features/contract/components/template-price-form";
import { H1 } from "./profile-page";

/** Bảng giá mẫu (design/ui/dot-5-bang-gia-hop-dong.md mục 2, UC-16 luồng 1a). */
export default function TemplatePricesPage() {
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <MenuLinks current="template-prices" />
      <h1 className={H1}>Bảng giá mẫu</h1>
      <TemplatePriceForm />
    </main>
  );
}
