import { useMealTypes } from "@/features/menu/api/meal-types";
import { MealTypeList } from "@/features/menu/components/meal-type-list";

export default function MealTypesPage() {
  const { data, isPending, error } = useMealTypes();
  return (
    <main className="mx-auto max-w-3xl space-y-4 p-6">
      <h1 className="text-2xl font-semibold">Loại bữa</h1>
      {isPending && <p>Đang tải…</p>}
      {error && <p className="text-destructive">{error.message}</p>}
      {data && <MealTypeList items={data} />}
    </main>
  );
}
