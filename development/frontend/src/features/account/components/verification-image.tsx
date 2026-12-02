import { cn } from "@/lib/utils";
import { useVerificationImage } from "../api/supplier-verification";

/** Ảnh đại diện (photoId null) hoặc ảnh thực đơn mẫu của nhà cung cấp đang xét; chưa tải xong thì hiện ô trống. */
export function VerificationImage({ supplierId, photoId, alt, className }: {
  supplierId: number; photoId: number | null; alt: string; className?: string;
}) {
  const url = useVerificationImage(supplierId, photoId);
  if (!url) return <div aria-hidden="true" className={cn("rounded-xl bg-muted", className)} />;
  return <img src={url} alt={alt} className={cn("rounded-xl object-cover", className)} />;
}
