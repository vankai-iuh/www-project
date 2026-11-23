import { z } from "zod";

// Câu thông báo trùng với design/ui/UC-25-ngan-hang-mon.md mục 4 và backend.
const codeField = (empty: string) =>
  z.string().trim().toUpperCase().min(1, empty)
    .regex(/^[A-Z0-9_]{1,20}$/, "Mã chỉ gồm chữ cái không dấu, chữ số, dấu gạch dưới, tối đa 20 ký tự.");

export const dishSchema = z.object({
  code: codeField("Vui lòng nhập mã món."),
  name: z.string().trim().min(1, "Vui lòng nhập tên món.").max(255),
  description: z.string().max(1000),
  categoryIds: z.array(z.number()),
});
export type DishFormValues = z.infer<typeof dishSchema>;

export const categorySchema = z.object({
  code: codeField("Vui lòng nhập mã nhóm món."),
  name: z.string().trim().min(1, "Vui lòng nhập tên nhóm món.").max(255),
});
export type CategoryFormValues = z.infer<typeof categorySchema>;

export const NO_CATEGORY_CONFIRM = "Món chưa thuộc nhóm món nào nên sẽ không chọn được khi điền thực đơn.";
