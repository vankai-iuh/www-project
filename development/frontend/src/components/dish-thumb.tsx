import { cn } from "@/lib/utils";
import { useDishImage, type DishImageSource } from "@/lib/dish-image";
import { dishVisual } from "./dish-visual";

/**
 * Ảnh món qua API có xác thực; chưa có ảnh thì ô màu có biểu tượng theo loại món (he-thong-giao-dien.md mục 9).
 * source "employee" đọc ảnh qua thực đơn của công ty (UC-32).
 */
export function DishThumb({ id, name, hasImage, version, source, className, iconClassName }: {
  id: number; name: string; hasImage: boolean; version?: unknown; source?: DishImageSource; className?: string; iconClassName?: string;
}) {
  const url = useDishImage(id, hasImage, version, source);
  if (!url) {
    const v = dishVisual(name);
    const VisualIcon = v.icon;
    return (
      <div aria-hidden="true" className={cn("flex shrink-0 items-center justify-center rounded-xl bg-gradient-to-br", v.tile, v.ink, className)}>
        <VisualIcon weight="duotone" className={cn("size-1/2 max-h-12 max-w-12", iconClassName)} />
      </div>
    );
  }
  return <img src={url} alt={`Ảnh món ${name}`} className={cn("shrink-0 rounded-xl bg-muted object-cover", className)} />;
}
