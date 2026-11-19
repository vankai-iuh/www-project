import { Badge } from "@/components/ui/badge";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import type { MealType } from "../api/meal-types";

export function MealTypeList({ items }: { items: MealType[] }) {
  if (items.length === 0) return <p className="text-muted-foreground">Chưa có loại bữa nào.</p>;
  return (
    <div className="grid gap-3 sm:grid-cols-2">
      {items.map((m) => (
        <Card key={m.id}>
          <CardHeader>
            <CardTitle>{m.name}</CardTitle>
          </CardHeader>
          <CardContent className="flex flex-wrap gap-2 text-sm">
            <Badge variant="secondary">Mở {m.defaultOpenTime?.slice(0, 5)}</Badge>
            <Badge variant="secondary">Đóng {m.defaultCloseTime?.slice(0, 5)}</Badge>
            <Badge variant="secondary">Giao {m.defaultDeliveryTime?.slice(0, 5)}</Badge>
          </CardContent>
        </Card>
      ))}
    </div>
  );
}
