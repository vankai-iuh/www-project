import { formatDate } from "@/lib/format";
import type { DishUsage } from "../api/dishes";

/** Hai nhóm chỗ đang dùng món (design/ui/UC-25-ngan-hang-mon.md mục 3). */
export function DishUsageList({ usage }: { usage: DishUsage }) {
  return (
    <div className="space-y-3 text-[0.9375rem]">
      {usage.cells.length > 0 && (
        <section>
          <h3 className="font-semibold">Ô thực đơn tuần từ hôm nay</h3>
          <ul className="list-disc pl-5">
            {usage.cells.map((c, i) => (
              <li key={i}>{formatDate(c.serviceDate)}, {c.mealTypeName}, gói {c.packageCode}, {c.structureItemName}</li>
            ))}
          </ul>
        </section>
      )}
      {usage.defaults.length > 0 && (
        <section>
          <h3 className="font-semibold">Món mặc định của thực đơn phục vụ</h3>
          <ul className="list-disc pl-5">
            {usage.defaults.map((d, i) => <li key={i}>{d.servingMenuName}, gói {d.packageCode}, {d.structureItemName}</li>)}
          </ul>
        </section>
      )}
    </div>
  );
}
