import { cn } from "@/lib/utils";
import { useDishImage } from "../api/dishes";

/** Ảnh món qua API có xác thực; chưa có ảnh thì ô nền xám có chữ cái đầu của tên món. */
export function DishThumb({ id, name, hasImage, version, className }: {
  id: number; name: string; hasImage: boolean; version?: unknown; className?: string;
}) {
  const url = useDishImage(id, hasImage, version);
  if (!url) {
    return (
      <div aria-hidden="true" className={cn("flex shrink-0 items-center justify-center rounded-xl bg-muted font-semibold text-muted-foreground", className)}>
        {name.trim().charAt(0).toUpperCase()}
      </div>
    );
  }
  return <img src={url} alt={`Ảnh món ${name}`} className={cn("shrink-0 rounded-xl object-cover", className)} />;
}
