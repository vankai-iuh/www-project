import { useSearchParams } from "react-router";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { CategoryTab } from "@/features/menu/components/category-tab";
import { DishTab } from "@/features/menu/components/dish-tab";
import { H1 } from "./profile-page";

/** Ngân hàng món (design/ui/UC-25-ngan-hang-mon.md): thẻ Món và thẻ Nhóm món (?tab=categories). */
export default function DishesPage() {
  const [params, setParams] = useSearchParams();
  const tab = params.get("tab") === "categories" ? "categories" : "dishes";
  return (
    <main className="mx-auto max-w-[1120px] space-y-6 px-4 py-6 md:px-6 md:py-8">
      <h1 className={H1}>Ngân hàng món</h1>
      <Tabs value={tab} onValueChange={(v) => setParams(v === "categories" ? { tab: v } : {})}>
        <TabsList>
          <TabsTrigger value="dishes">Món</TabsTrigger>
          <TabsTrigger value="categories">Nhóm món</TabsTrigger>
        </TabsList>
        <TabsContent value="dishes"><DishTab /></TabsContent>
        <TabsContent value="categories"><CategoryTab /></TabsContent>
      </Tabs>
    </main>
  );
}
