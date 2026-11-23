import type { DishCategory } from "../api/dishes";
import type { StructureItem } from "../api/structure-items";
import { quantityMeaning, type PackageFormValues } from "../package-schema";

/** Cây "Cơ cấu suất" cập nhật theo từng thay đổi của trình soạn (design/ui/UC-28-goi-suat-mau.md bước 6). */
export function PackageTree({ values, categories, items }: { values: PackageFormValues; categories: DishCategory[]; items: StructureItem[] }) {
  return (
    <section aria-label="Cơ cấu suất" className="space-y-2 rounded-2xl bg-card p-4 shadow-card">
      <h2 className="text-[1.0625rem] font-semibold">Cơ cấu suất</h2>
      <p className="font-semibold">{[values.code.trim().toUpperCase(), values.name.trim()].filter(Boolean).join(" ") || "Gói chưa đặt tên"}</p>
      <ul className="space-y-2">
        {values.portions.map((p, i) => (
          <li key={i}>
            <p className="font-semibold">{p.name.trim() || `Phần ${i + 1}`}</p>
            <ul className="ml-3 space-y-1 border-l pl-3">
              {p.groups.map((g, j) => {
                const meaning = quantityMeaning(g.selectionQuantity, g.structureItemIds.length);
                return (
                  <li key={j} className="text-[0.9375rem]">
                    {categories.find((c) => c.id === g.dishCategoryId)?.name ?? "Chưa chọn nhóm món"}, {g.role === "MAIN" ? "chính" : "phụ"}{meaning && `, ${meaning}`}
                    <ul className="ml-3 text-muted-foreground">
                      {g.structureItemIds.map((id) => <li key={id}>{items.find((x) => x.id === id)?.displayName}</li>)}
                    </ul>
                  </li>
                );
              })}
            </ul>
          </li>
        ))}
      </ul>
    </section>
  );
}
