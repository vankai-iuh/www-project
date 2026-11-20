import { z } from "zod";
import type { GroupRole, PackageRequest, PackageResponse } from "./api/packages";

// Câu thông báo trùng với design/ui/UC-28-goi-suat-mau.md mục 2, 4 và backend.
export const MSG = {
  noPortion: "Gói cần ít nhất một phần.",
  mainGroup: "Mỗi phần cần đúng một nhóm Món chính.",
  groupItems: "Mỗi nhóm món cần ít nhất một cơ cấu món; nhóm món và cơ cấu món không được lặp lại.",
  quantity: "Số lượng chọn phải từ 1 tới số cơ cấu món của nhóm.",
  codeLocked: "Mã gói đã được dùng trong bảng giá nên không sửa được.",
  leave: "Bạn có thay đổi chưa lưu. Rời trang?",
};

/** Nghĩa của số lượng chọn n trên nhóm có k cơ cấu món; rỗng khi n ngoài khoảng 1 tới k. */
export function quantityMeaning(n: number, k: number): string {
  if (!Number.isInteger(n) || n < 1 || n > k) return "";
  if (n < k) return `Chọn ${n} trong ${k}`;
  return k === 1 ? "Đi kèm" : `Đi kèm cả ${k}`;
}

export type GroupValues = {
  dishCategoryId: number; // 0 = chưa chọn
  role: GroupRole;
  selectionQuantity: number;
  structureItemIds: number[];
  savedItemCount?: number; // số cơ cấu món khi mở gói đã lưu, để báo khung 9a
};
export type PortionValues = { name: string; groups: GroupValues[] };
export type PackageFormValues = { code: string; name: string; portions: PortionValues[] };

export const emptyGroup = (first: boolean): GroupValues =>
  ({ dishCategoryId: 0, role: first ? "MAIN" : "SIDE", selectionQuantity: 1, structureItemIds: [] });
export const emptyPackage = (): PackageFormValues => ({ code: "", name: "", portions: [{ name: "", groups: [emptyGroup(true)] }] });

export const toFormValues = (p: PackageResponse): PackageFormValues => ({
  code: p.code, name: p.name,
  portions: p.portions.map((pt) => ({
    name: pt.name,
    groups: pt.groups.map((g) => ({
      dishCategoryId: g.dishCategoryId, role: g.role, selectionQuantity: g.selectionQuantity,
      structureItemIds: g.items.map((i) => i.id), savedItemCount: g.items.length,
    })),
  })),
});

const group = z.object({
  dishCategoryId: z.number().int().positive("Vui lòng chọn nhóm món."),
  role: z.enum(["MAIN", "SIDE"]),
  selectionQuantity: z.number(),
  structureItemIds: z.array(z.number()),
});

export const packageSchema = z.object({
  code: z.string().trim().toUpperCase().min(1, "Vui lòng nhập mã gói.")
    .regex(/^[A-Z0-9_]{1,20}$/, "Mã chỉ gồm chữ cái không dấu, chữ số, dấu gạch dưới, tối đa 20 ký tự."),
  name: z.string().trim().min(1, "Vui lòng nhập tên gói.").max(255),
  portions: z.array(z.object({ name: z.string().trim().min(1, "Vui lòng nhập tên phần.").max(100), groups: z.array(group) })).min(1, MSG.noPortion),
}).superRefine((v, ctx) => {
  const add = (path: (string | number)[], message: string) => ctx.addIssue({ code: "custom", path, message });
  const usedItems = new Set<number>();
  v.portions.forEach((p, i) => {
    if (p.groups.filter((g) => g.role === "MAIN").length !== 1) add(["portions", i], MSG.mainGroup);
    const categories = new Set<number>();
    p.groups.forEach((g, j) => {
      const k = g.structureItemIds.length;
      let repeated = k === 0 || (g.dishCategoryId > 0 && categories.has(g.dishCategoryId));
      categories.add(g.dishCategoryId);
      g.structureItemIds.forEach((id) => { repeated ||= usedItems.has(id); usedItems.add(id); });
      if (repeated) add(["portions", i, "groups", j], MSG.groupItems);
      if (k > 0 && !(Number.isInteger(g.selectionQuantity) && g.selectionQuantity >= 1 && g.selectionQuantity <= k)) {
        add(["portions", i, "groups", j, "selectionQuantity"], MSG.quantity);
      }
    });
  });
});

/** Đường dẫn zod hoặc backend về cùng dạng khóa phẳng, ví dụ portions[0].groups[1].selectionQuantity. */
export const pathKey = (path: PropertyKey[]) =>
  path.reduce<string>((s, p) => (typeof p === "number" ? `${s}[${p}]` : s ? `${s}.${String(p)}` : String(p)), "");

/** Kiểm trước khi gửi: trả lỗi theo khóa phẳng (câu đầu của mỗi ô) hoặc dữ liệu đã chuẩn hóa thành request. */
export function validatePackage(values: PackageFormValues): { errors: Record<string, string>; request?: PackageRequest } {
  const r = packageSchema.safeParse(values);
  if (r.success) return { errors: {}, request: r.data };
  const errors: Record<string, string> = {};
  r.error.issues.forEach((i) => { errors[pathKey(i.path)] ??= i.message; });
  return { errors };
}
