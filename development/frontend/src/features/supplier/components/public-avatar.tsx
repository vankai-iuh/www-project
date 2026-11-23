import { cn } from "@/lib/utils";

/** Ảnh đại diện công khai (không cần token); chưa có ảnh thì hiện chữ cái đầu của tên (UC-12 bước 5). */
export function PublicAvatar({ id, name, hasAvatar, className }: { id: number; name: string; hasAvatar: boolean; className?: string }) {
  if (!hasAvatar) {
    return (
      <div aria-hidden="true" className={cn("flex shrink-0 items-center justify-center rounded-xl bg-muted text-xl font-semibold text-muted-foreground", className)}>
        {name.trim().charAt(0).toUpperCase()}
      </div>
    );
  }
  return <img src={`/api/public/suppliers/${id}/avatar`} alt="" className={cn("shrink-0 rounded-xl object-cover", className)} />;
}
