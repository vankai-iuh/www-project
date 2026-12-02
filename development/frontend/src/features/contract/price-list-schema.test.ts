import { expect, test } from "vitest";
import { diffLines, diffSummary, formatPrice, parsePrice, reformatPrice, SEND_MSG, validateBeforeSend, validateTemplatePrices, type GroupDiff, type PackageDiff } from "./price-list-schema";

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

const draft = (o: Partial<Parameters<typeof validateBeforeSend>[0]> = {}) => ({
  proposedEffectiveDate: "2030-01-15", adjustmentReason: "", requiresReason: false,
  prices: [{ itemId: 11, unitPrice: 35000 }], ...o,
});

test("kiểm trước khi gửi: đủ thông tin thì không lỗi, không khung báo", () => {
  expect(validateBeforeSend(draft(), "2030-01-15")).toEqual({ errors: {}, banner: undefined });
});

test("kiểm trước khi gửi: đơn giá trống, 0, quá 10.000.000 lỗi theo itemId kèm khung báo gói", () => {
  const r = validateBeforeSend(draft({ prices: [
    { itemId: 1, unitPrice: null }, { itemId: 2, unitPrice: 0 }, { itemId: 3, unitPrice: 10_000_001 }, { itemId: 4, unitPrice: 10_000_000 },
  ] }), "2030-01-01");
  expect(r.errors).toEqual({ "packages.1": SEND_MSG.price, "packages.2": SEND_MSG.price, "packages.3": SEND_MSG.price });
  expect(r.banner).toBe(SEND_MSG.checkPackages);
});

test("kiểm trước khi gửi: không còn gói nào", () => {
  const r = validateBeforeSend(draft({ prices: [] }), "2030-01-01");
  expect(r.errors).toEqual({ packages: SEND_MSG.noPackage });
  expect(r.banner).toBe(SEND_MSG.checkPackages);
});

test("kiểm trước khi gửi: ngày trống, ngày quá khứ; hôm nay hợp lệ", () => {
  expect(validateBeforeSend(draft({ proposedEffectiveDate: null }), "2030-01-01").errors).toEqual({ proposedEffectiveDate: SEND_MSG.dateRequired });
  expect(validateBeforeSend(draft({ proposedEffectiveDate: "2029-12-31" }), "2030-01-01").errors).toEqual({ proposedEffectiveDate: SEND_MSG.datePast });
  expect(validateBeforeSend(draft({ proposedEffectiveDate: "2030-01-01" }), "2030-01-01").errors).toEqual({});
});

test("kiểm trước khi gửi: lý do chỉ bắt buộc khi requiresReason, khoảng trắng coi như trống", () => {
  expect(validateBeforeSend(draft({ requiresReason: true, adjustmentReason: "  " }), "2030-01-01").errors).toEqual({ adjustmentReason: SEND_MSG.reason });
  expect(validateBeforeSend(draft({ requiresReason: true, adjustmentReason: "Giảm giá" }), "2030-01-01").errors).toEqual({});
  expect(validateBeforeSend(draft({ requiresReason: false }), "2030-01-01").errors).toEqual({});
});

test("kiểm trước khi gửi: lỗi ngày, lý do không bật khung báo gói", () => {
  const r = validateBeforeSend(draft({ proposedEffectiveDate: null, requiresReason: true }), "2030-01-01");
  expect(Object.keys(r.errors)).toEqual(["proposedEffectiveDate", "adjustmentReason"]);
  expect(r.banner).toBeUndefined();
});
