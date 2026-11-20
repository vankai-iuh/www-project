import { expect, test } from "vitest";
import { emptyPackage, MSG, quantityMeaning, validatePackage, type PackageFormValues } from "./package-schema";

const group = (over = {}) => ({ dishCategoryId: 1, role: "MAIN" as const, selectionQuantity: 1, structureItemIds: [10, 11], ...over });
const pkg = (groups: ReturnType<typeof group>[], extra: Partial<PackageFormValues> = {}): PackageFormValues =>
  ({ code: "g01", name: "Suất thường", portions: [{ name: "Phần mặn", groups }], ...extra });

test("quantityMeaning", () => {
  expect(quantityMeaning(1, 2)).toBe("Chọn 1 trong 2");
  expect(quantityMeaning(2, 2)).toBe("Đi kèm cả 2");
  expect(quantityMeaning(1, 1)).toBe("Đi kèm");
  expect(quantityMeaning(3, 2)).toBe("");
});

test("gói hợp lệ ra request, mã đổi sang chữ hoa, bỏ trường chỉ dùng cho giao diện", () => {
  const r = validatePackage(pkg([group({ savedItemCount: 2 } as object)]));
  expect(r.errors).toEqual({});
  expect(r.request?.code).toBe("G01");
  expect(r.request?.portions[0].groups[0]).toEqual({ dishCategoryId: 1, role: "MAIN", selectionQuantity: 1, structureItemIds: [10, 11] });
});

test("12.1 phần không có hoặc hơn một Món chính", () => {
  expect(validatePackage(pkg([group({ role: "SIDE" })])).errors["portions[0]"]).toBe(MSG.mainGroup);
  expect(validatePackage(pkg([group(), group({ dishCategoryId: 2, structureItemIds: [20] })])).errors["portions[0]"]).toBe(MSG.mainGroup);
});

test("12.2 nhóm không có cơ cấu món, nhóm lặp, cơ cấu món lặp trong gói", () => {
  expect(validatePackage(pkg([group({ structureItemIds: [] })])).errors["portions[0].groups[0]"]).toBe(MSG.groupItems);
  const side = group({ role: "SIDE", structureItemIds: [20] });
  expect(validatePackage(pkg([group(), { ...side, dishCategoryId: 1 }])).errors["portions[0].groups[1]"]).toBe(MSG.groupItems);
  expect(validatePackage(pkg([group(), { ...side, dishCategoryId: 2, structureItemIds: [11] }])).errors["portions[0].groups[1]"]).toBe(MSG.groupItems);
});

test("12.3 số lượng chọn ngoài 1 tới k", () => {
  expect(validatePackage(pkg([group({ selectionQuantity: 3 })])).errors["portions[0].groups[0].selectionQuantity"]).toBe(MSG.quantity);
  expect(validatePackage(pkg([group({ selectionQuantity: 0 })])).errors["portions[0].groups[0].selectionQuantity"]).toBe(MSG.quantity);
});

test("thiếu phần, thiếu ô bắt buộc", () => {
  expect(validatePackage(pkg([], { portions: [] })).errors.portions).toBe(MSG.noPortion);
  const e = validatePackage(emptyPackage()).errors;
  expect(e.code).toBe("Vui lòng nhập mã gói.");
  expect(e.name).toBe("Vui lòng nhập tên gói.");
  expect(e["portions[0].name"]).toBe("Vui lòng nhập tên phần.");
  expect(e["portions[0].groups[0].dishCategoryId"]).toBe("Vui lòng chọn nhóm món.");
});
