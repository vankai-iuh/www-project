import { cn } from "@/lib/utils";
import { useAuthImage } from "../api/profile";

type Source = Parameters<typeof useAuthImage>[0];

/** Ảnh cần token (avatar, ảnh thực đơn mẫu); chưa có ảnh thì hiện chữ cái đầu của tên. */
export function AuthImage({ source, version, alt, fallback, className }: {
  source: Source; version?: string; alt: string; fallback?: string; className?: string;
}) {
  const url = useAuthImage(source, version);
  if (!url) {
    return (
      <div aria-hidden="true" className={cn("flex items-center justify-center rounded-xl bg-muted text-xl font-semibold text-muted-foreground", className)}>
        {fallback?.trim().charAt(0).toUpperCase()}
      </div>
    );
  }
  return <img src={url} alt={alt} className={cn("rounded-xl object-cover", className)} />;
}
