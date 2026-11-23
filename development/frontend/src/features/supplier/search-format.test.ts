import { expect, test } from "vitest";
import { EMPTY_FILTER, formatDeliveryWards, formatKinds, formatPriceRange, toSearchQuery } from "./search-format";

test("khoảng giá: có giá, cùng giá, chưa có giá tham khảo (BR-12.6)", () => {
  expect(formatPriceRange(35000, 45000)).toBe("35.000 đến 45.000 đ/suất");
  expect(formatPriceRange(35000, 35000)).toBe("35.000 đ/suất");
  expect(formatPriceRange(null, null)).toBe("Chưa có giá tham khảo");
  expect(formatPriceRange(undefined, undefined)).toBe("Chưa có giá tham khảo");
});

test("khu vực giao: tối đa ba tên, còn lại ghi và n nơi khác", () => {
  expect(formatDeliveryWards(["A", "B", "C"])).toBe("A, B, C");
  expect(formatDeliveryWards(["A", "B", "C", "D", "E"])).toBe("A, B, C và 2 nơi khác");
});

test("loại hình: Mặn hoặc Mặn, chay", () => {
  expect(formatKinds(false)).toBe("Mặn");
  expect(formatKinds(true)).toBe("Mặn, chay");
});

test("tham số tìm: lần đầu không gửi wardId, sau đó gửi đúng ô kể cả chuỗi rỗng; bỏ giá trị không hợp lệ", () => {
  expect(toSearchQuery(EMPTY_FILTER, false, 0)).toMatchObject({ wardId: undefined, q: undefined, sort: "price_asc", page: 0 });
  expect(toSearchQuery(EMPTY_FILTER, true, 1).wardId).toBe("");
  const q = toSearchQuery({ ...EMPTY_FILTER, q: " bep ", wardId: "7", minCapacity: "50", vegetarian: true, mealTypeId: "3", maxPrice: "abc" }, true, 0);
  expect(q).toMatchObject({ q: "bep", wardId: "7", minCapacity: 50, vegetarian: true, mealTypeId: 3, maxPrice: undefined });
});
