import { expect, test } from "vitest";
import { diffLines, diffSummary, formatPrice, parsePrice, reformatPrice, validateTemplatePrices, type GroupDiff, type PackageDiff } from "./price-list-schema";

test("giá mẫu: trống, 0, quá 10.000.000 bị chặn; bỏ chọn thì không kiểm", () => {
  const { errors, items } = validateTemplatePrices([
    { packageId: 1, checked: true, price: "" }, { packageId: 2, checked: true, price: "0" },
    { packageId: 3, checked: true, price: "10.000.001" }, { packageId: 4, checked: false, price: "0" },
  ]);
  expect(errors).toEqual({ 1: "Giá mẫu phải lớn hơn 0.", 2: "Giá mẫu phải lớn hơn 0.", 3: "Giá mẫu phải lớn hơn 0." });
  expect(items).toBeUndefined();
});

test("giá mẫu hợp lệ gửi số nguyên, bỏ qua gói không chọn", () => {
  const r = validateTemplatePrices([{ packageId: 1, checked: true, price: "35.000" }, { packageId: 2, checked: false, price: "" }, { packageId: 3, checked: true, price: "10.000.000" }]);
  expect(r.items).toEqual([{ packageId: 1, samplePrice: 35000 }, { packageId: 3, samplePrice: 10000000 }]);
});

test("định dạng và đọc ô giá", () => {
  expect(formatPrice(35000)).toBe("35.000");
  expect(parsePrice("35.000 đ")).toBe(35000);
  expect(parsePrice("abc")).toBeNull();
  expect(reformatPrice("1234567")).toBe("1.234.567");
});

const group = (over: Partial<GroupDiff>): GroupDiff => ({
  portionName: "Phần mặn", categoryName: "Tráng miệng", change: "CHANGED", oldRole: "SIDE", newRole: "SIDE",
  oldQuantity: 2, oldItemCount: 2, newQuantity: 1, newItemCount: 2, addedItems: [], removedItems: [], ...over,
});
const pkg = (over: Partial<PackageDiff>): PackageDiff => ({ code: "G01", name: "Suất thường", change: "CHANGED", oldPrice: 35000, newPrice: 37000, groups: [], ...over });

test("dòng so sánh: giá, đổi loại, đổi số lượng chọn kèm nghĩa, cơ cấu món", () => {
  const lines = diffLines(pkg({ groups: [group({ newRole: "MAIN", addedItems: ["Tráng miệng 3"], removedItems: ["Tráng miệng 1"] })] }));
  expect(lines).toEqual([
    "Giá: 35.000 đ thành 37.000 đ",
    "Tráng miệng: Món phụ thành Món chính",
    "Tráng miệng: Đi kèm cả 2 thành Chọn 1 trong 2",
    "Tráng miệng: thêm cơ cấu món Tráng miệng 3",
    "Tráng miệng: bỏ cơ cấu món Tráng miệng 1",
  ]);
});

test("dòng so sánh: nhóm thêm, bỏ; gói không đổi hoặc thêm mới không có dòng", () => {
  expect(diffLines(pkg({ oldPrice: 35000, newPrice: 35000, groups: [group({ change: "ADDED" }), group({ change: "REMOVED", categoryName: "Canh" })] })))
    .toEqual(["Thêm nhóm món Tráng miệng (Phần mặn)", "Bỏ nhóm món Canh (Phần mặn)"]);
  expect(diffLines(pkg({ change: "UNCHANGED" }))).toEqual([]);
  expect(diffLines(pkg({ change: "ADDED" }))).toEqual([]);
});

test("dòng tóm tắt theo cờ đổi cơ cấu", () => {
  expect(diffSummary({ baseVersionNo: 1, structureChanged: true, packages: [] })).toBe("Phiên bản này đổi cơ cấu suất.");
  expect(diffSummary({ baseVersionNo: 1, structureChanged: false, packages: [] })).toBe("Phiên bản này chỉ đổi giá.");
});
