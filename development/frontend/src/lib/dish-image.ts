import { useEffect, useState } from "react";
import { api } from "@/lib/api/client";

/** Ảnh cần token nên tải bằng client có token rồi tạo object URL (như useAuthImage của UC-11); chỉ tải khi hasImage. */
export function useDishImage(id: number, enabled: boolean, version: unknown, source: DishImageSource = "supplier") {
  const key = `${source}:${id}:${String(version ?? "")}`;
  const [loaded, setLoaded] = useState<{ key: string; url?: string }>();
  useEffect(() => {
    if (!enabled) return;
    let cancelled = false;
    loadDishImage(key, source, id).then((url) => !cancelled && setLoaded({ key, url }));
    return () => {
      cancelled = true;
    };
  }, [key, source, id, enabled]);
  return enabled && loaded?.key === key ? loaded.url : undefined;
}

/**
 * Nguồn ảnh: nhà cung cấp đọc ảnh món của mình, nhân viên đọc ảnh món có trong thực đơn của công ty (UC-32).
 * Ảnh tải qua API có xác thực nên giữ bộ nhớ đệm theo phiên: nhiều ô cùng một món và lần xem lại không tải lần nữa.
 */
export type DishImageSource = "supplier" | "employee";
const imageCache = new Map<string, Promise<string | undefined>>();

function loadDishImage(key: string, source: DishImageSource, id: number) {
  let p = imageCache.get(key);
  if (!p) {
    const req = source === "employee"
      ? api.GET("/api/employee/dishes/{id}/image", { params: { path: { id } }, parseAs: "blob" })
      : api.GET("/api/menu/dishes/{id}/image", { params: { path: { id } }, parseAs: "blob" });
    p = req.then(({ data }) => (data instanceof Blob ? URL.createObjectURL(data) : undefined), () => undefined);
    p.then((url) => !url && imageCache.delete(key)); // lỗi thì lần sau thử lại
    imageCache.set(key, p);
  }
  return p;
}
