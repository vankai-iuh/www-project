import { z } from "zod";

// Câu thông báo trùng với design/ui/UC-25-ngan-hang-mon.md mục 4 và backend. Mã món do hệ thống cấp (Q-91).
export const dishSchema = z.object({
  name: z.string().trim().min(1, "Vui lòng nhập tên món.").max(255),
  description: z.string().max(1000),
  categoryIds: z.array(z.number()),
});
export type DishFormValues = z.infer<typeof dishSchema>;

// Nhóm món chỉ có tên (BR-25.6, Q-91).
export const categorySchema = z.object({
  name: z.string().trim().min(1, "Vui lòng nhập tên nhóm món.").max(255),
});
export type CategoryFormValues = z.infer<typeof categorySchema>;

export const NO_CATEGORY_CONFIRM = "Món chưa thuộc nhóm món nào nên sẽ không chọn được khi điền thực đơn.";
