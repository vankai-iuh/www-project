import { Link } from "react-router";
import { Badge } from "@/components/ui/badge";
import type { SupplierCard } from "../api/search";
import { formatDeliveryWards, formatKinds, formatPriceRange } from "../search-format";
import { PublicAvatar } from "./public-avatar";

/** Thẻ kết quả tìm kiếm (design/ui/dot-4-hop-tac-nhan-vien.md mục 2.1 bước 5). */
export function SupplierCardItem({ card: c, to }: { card: SupplierCard; to: string }) {
  const hasPrice = c.minPrice != null && c.maxPrice != null;
  return (
    <Link to={to} className="flex gap-4 rounded-2xl bg-card p-4 shadow-card outline-none transition-shadow hover:shadow-lift focus-visible:ring-2 focus-visible:ring-ring">
      <PublicAvatar id={c.id} name={c.displayName} hasAvatar={c.hasAvatar} className="size-16 text-2xl" />
      <div className="min-w-0 space-y-1">
        <div className="flex flex-wrap items-center gap-2">
          <h2 className="text-[1.0625rem] font-semibold">{c.displayName}</h2>
          <Badge variant="success">Đã xác minh</Badge>
        </div>
        <p className="text-[0.9375rem]">{formatDeliveryWards(c.deliveryWards)}</p>
        <p className="text-[0.9375rem]">{c.minCapacity} đến {c.maxCapacity} suất</p>
        <p className="text-[0.9375rem]">{formatKinds(c.servesVegetarian)}{c.mealTypes.length > 0 && ` · ${c.mealTypes.join(", ")}`}</p>
        <p className="text-[0.9375rem] font-semibold text-brand-deep">{formatPriceRange(c.minPrice, c.maxPrice)}</p>
        {hasPrice && <p className="text-[0.8125rem] text-muted-foreground">Giá tham khảo</p>}
      </div>
    </Link>
  );
}
