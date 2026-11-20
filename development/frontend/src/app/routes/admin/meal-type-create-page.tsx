import { toast } from "sonner";
import { useCreateMealType } from "@/features/menu/api/meal-types";
import { MealTypeForm } from "@/features/menu/components/meal-type-form";

export default function MealTypeCreatePage() {
  const create = useCreateMealType();
  return (
    <main className="mx-auto max-w-md space-y-4 p-6">
      <h1 className="text-2xl font-semibold">Thêm loại bữa</h1>
      <MealTypeForm
        pending={create.isPending}
        onSubmit={(values) =>
          create.mutate(values, {
            onSuccess: (m) => toast.success(`Đã lưu loại bữa ${m.name}.`),
            onError: (e) => toast.error(e.message),
          })
        }
      />
    </main>
  );
}
