import { z } from "zod";
import type { SupplierProfile, SupplierProfileInput } from "./api/profile";

/** Câu thông báo trùng với design/ui/UC-11 mục 4 và SupplierProfileRequest ở backend. */
export const REQUIRED_CARD_ERROR = "Vui lòng nhập đủ các thông tin bắt buộc của thẻ kết quả."; // 6.1
export const CAPACITY_ORDER_ERROR = "Năng lực tối thiểu không được lớn hơn năng lực tối đa."; // 6.2
export const GENERAL_ERROR = "Vui lòng kiểm tra lại các trường được đánh dấu.";
/** Các câu "để trống" của bốn mục bắt buộc của thẻ kết quả: có một trong số này thì hiện câu 6.1. */
export const REQUIRED_CARD_MESSAGES = [
  "Vui lòng nhập tên hiển thị.", "Vui lòng chọn khu vực giao.", "Vui lòng nhập năng lực.", "Vui lòng chọn ít nhất một ca phục vụ.",
];

const isPositiveInt = (s: string) => /^\d+$/.test(s) && Number(s) > 0;
const capacity = z.string().trim().min(1, "Vui lòng nhập năng lực.").refine((s) => s === "" || isPositiveInt(s), "Năng lực phải lớn hơn 0.");
const optionalInt = (label: string) =>
  z.string().trim().refine((s) => s === "" || isPositiveInt(s), `${label} phải là số nguyên lớn hơn 0.`);

export const profileSchema = z
  .object({
    displayName: z.string().trim().min(1, "Vui lòng nhập tên hiển thị.").max(255, "Tên hiển thị tối đa 255 ký tự."),
    deliveryWards: z
      .array(z.object({ id: z.number(), name: z.string(), provinceId: z.number(), provinceName: z.string() }))
      .min(1, "Vui lòng chọn khu vực giao."),
    minCapacity: capacity,
    maxCapacity: capacity,
    servesSavory: z.boolean(),
    servesVegetarian: z.boolean(),
    mealTypeIds: z.array(z.number()).min(1, "Vui lòng chọn ít nhất một ca phục vụ."),
    businessContact: z.string().trim().max(255, "Liên hệ công việc tối đa 255 ký tự."),
    dailyOutput: optionalInt("Sản lượng"),
    preparationLeadTimeHours: optionalInt("Thời gian chuẩn bị"),
    kitchen: z.object({
      name: z.string().trim().max(255, "Tên bếp tối đa 255 ký tự."),
      address: z.string().trim().min(1, "Vui lòng nhập số nhà và đường."),
      province: z.string().min(1, "Vui lòng chọn Tỉnh/Thành phố."),
      wardId: z.string().min(1, "Vui lòng chọn Phường/Xã."),
    }),
  })
  .superRefine((v, ctx) => {
    if (isPositiveInt(v.minCapacity) && isPositiveInt(v.maxCapacity) && Number(v.minCapacity) > Number(v.maxCapacity)) {
      ctx.addIssue({ code: "custom", path: ["minCapacity"], message: CAPACITY_ORDER_ERROR });
    }
  });

export type ProfileFormInput = z.input<typeof profileSchema>;
export type ProfileFormValues = z.output<typeof profileSchema>;

const str = (n: number | undefined) => (n == null ? "" : String(n));

/** Giá trị ban đầu của biểu mẫu từ hồ sơ đã lưu. */
export function toFormValues(p: SupplierProfile): ProfileFormInput {
  return {
    displayName: p.displayName ?? "",
    deliveryWards: (p.deliveryWards ?? []).map((w) => ({ id: w.id!, name: w.name ?? "", provinceId: w.provinceId!, provinceName: w.provinceName ?? "" })),
    minCapacity: str(p.minCapacity),
    maxCapacity: str(p.maxCapacity),
    servesSavory: p.servesSavory ?? false,
    servesVegetarian: p.servesVegetarian ?? false,
    mealTypeIds: (p.mealTypes ?? []).map((m) => m.id!),
    businessContact: p.businessContact ?? "",
    dailyOutput: str(p.dailyOutput),
    preparationLeadTimeHours: str(p.preparationLeadTimeHours),
    kitchen: {
      name: p.kitchen?.name ?? "",
      address: p.kitchen?.address ?? "",
      province: str(p.kitchen?.provinceId),
      wardId: str(p.kitchen?.wardId),
    },
  };
}

const optional = (s: string) => (s === "" ? undefined : Number(s));

export function toRequest(v: ProfileFormValues): SupplierProfileInput {
  return {
    displayName: v.displayName,
    businessContact: v.businessContact,
    minCapacity: Number(v.minCapacity),
    maxCapacity: Number(v.maxCapacity),
    servesSavory: v.servesSavory,
    servesVegetarian: v.servesVegetarian,
    dailyOutput: optional(v.dailyOutput),
    preparationLeadTimeHours: optional(v.preparationLeadTimeHours),
    deliveryWardIds: v.deliveryWards.map((w) => w.id),
    mealTypeIds: v.mealTypeIds,
    kitchen: { name: v.kitchen.name, address: v.kitchen.address, wardId: Number(v.kitchen.wardId) },
  };
}
