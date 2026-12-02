const number = new Intl.NumberFormat("vi-VN");

/** Khoảng giá của thẻ kết quả (BR-12.6): "35.000 đến 45.000 đ/suất"; không có giá mẫu thì "Chưa có giá tham khảo". */
export function formatPriceRange(min: number | null | undefined, max: number | null | undefined) {
  if (min == null || max == null) return "Chưa có giá tham khảo";
  return min === max ? `${number.format(min)} đ/suất` : `${number.format(min)} đến ${number.format(max)} đ/suất`;
}

/** Khu vực giao trên thẻ: tối đa ba tên, còn lại "và <n> nơi khác". */
export function formatDeliveryWards(names: string[]) {
  if (names.length <= 3) return names.join(", ");
  return `${names.slice(0, 3).join(", ")} và ${names.length - 3} nơi khác`;
}

/** Loại hình của thẻ: nhà cung cấp luôn có món mặn (hồ sơ công khai không khai riêng), có thể thêm chay. */
export const formatKinds = (vegetarian: boolean) => (vegetarian ? "Mặn, chay" : "Mặn");

export const ALL = "all";

export type SearchFilter = {
  q: string; province: string; wardId: string; minCapacity: string; vegetarian: boolean;
  mealTypeId: string; maxPrice: string; sort: "relevance" | "price_asc" | "price_desc"; interpret: boolean;
};

export const EMPTY_FILTER: SearchFilter = {
  q: "", province: "", wardId: "", minCapacity: "", vegetarian: false, mealTypeId: ALL, maxPrice: "", sort: "relevance", interpret: true,
};

const positive = (v: string) => (/^\d+$/.test(v.trim()) && Number(v) > 0 ? Number(v) : undefined);

/**
 * Tham số gửi lên backend. wardId: undefined khi chưa chạm tới ô khu vực (backend dùng khu vực mặc định, BR-12.2);
 * sau đó gửi đúng giá trị trên ô, chuỗi rỗng nghĩa là mọi khu vực.
 */
export function toSearchQuery(f: SearchFilter, sendWard: boolean, page: number) {
  return {
    q: f.q.trim() || undefined,
    wardId: sendWard ? f.wardId : undefined,
    provinceId: positive(f.province),
    minCapacity: positive(f.minCapacity),
    vegetarian: f.vegetarian || undefined,
    mealTypeId: f.mealTypeId === ALL ? undefined : Number(f.mealTypeId),
    maxPrice: positive(f.maxPrice),
    sort: f.sort,
    interpret: f.interpret ? undefined : false,
    page,
  };
}

/** Tìm kiếm ngữ nghĩa, bước 11: các nhãn "Đã hiểu" từ cách backend hiểu câu tìm kiếm, theo thứ tự số suất, chay, ca, giá, từ khóa còn lại. */
export function formatInterpretation(i: {
  minCapacity?: number; maxPrice?: number; vegetarian?: boolean; mealTypeName?: string; keywords?: string;
}) {
  const parts: string[] = [];
  if (i.minCapacity) parts.push(`${number.format(i.minCapacity)} suất`);
  if (i.vegetarian) parts.push("Suất chay");
  if (i.mealTypeName) parts.push(`Ca ${i.mealTypeName.toLowerCase()}`);
  if (i.maxPrice) parts.push(`Giá đến ${number.format(i.maxPrice)}đ`);
  if (i.keywords) parts.push(`"${i.keywords}"`);
  return parts;
}
