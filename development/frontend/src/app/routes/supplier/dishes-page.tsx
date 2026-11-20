import { useSearchParams } from "react-router";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { CategoryTab } from "@/features/menu/components/category-tab";
import { DishTab } from "@/features/menu/components/dish-tab";
import { MenuLinks } from "@/features/menu/components/menu-links";
import { StructureItemTab } from "@/features/menu/components/structure-item-tab";
import { H1 } from "./profile-page";

const TABS = ["categories", "structure-items"];

/** Ngân hàng món (design/ui/UC-25-ngan-hang-mon.md, UC-28): thẻ Món, Nhóm món (?tab=categories), Cơ cấu món (?tab=structure-items). */
export default function DishesPage() {
  const [params, setParams] = useSearchParams();
  const tab = TABS.find((t) => t === params.get("tab")) ?? "dishes";
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <MenuLinks current="dishes" />
      <h1 className={H1}>Ngân hàng món</h1>
      <Tabs value={tab} onValueChange={(v) => setParams(v === "dishes" ? {} : { tab: v })}>
        <TabsList>
          <TabsTrigger value="dishes">Món</TabsTrigger>
          <TabsTrigger value="categories">Nhóm món</TabsTrigger>
          <TabsTrigger value="structure-items">Cơ cấu món</TabsTrigger>
        </TabsList>
        <TabsContent value="dishes"><DishTab /></TabsContent>
        <TabsContent value="categories"><CategoryTab /></TabsContent>
        <TabsContent value="structure-items"><StructureItemTab /></TabsContent>
      </Tabs>
    </main>
  );
}
