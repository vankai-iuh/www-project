import { expect, test } from "vitest";
import { CAPACITY_ORDER_ERROR, profileSchema, toFormValues, toRequest, type ProfileFormInput } from "./profile-schema";

const valid: ProfileFormInput = {
  displayName: "Bếp Phúc Lộc",
  deliveryWards: [{ id: 1, name: "Phường Tân Thuận", provinceId: 79, provinceName: "Thành phố Hồ Chí Minh" }],
  minCapacity: "50", maxCapacity: "500", servesSavory: true, servesVegetarian: false, mealTypeIds: [2],
  businessContact: "", dailyOutput: "", preparationLeadTimeHours: "",
  kitchen: { name: "", address: "12 Tân Thuận Đông", province: "79", wardId: "1" },
};

const messages = (v: ProfileFormInput) => {
  const r = profileSchema.safeParse(v);
  return r.success ? {} : Object.fromEntries(r.error.issues.map((i) => [i.path.join("."), i.message]));
};

test("hồ sơ đủ thông tin hợp lệ và đổi được thành yêu cầu gửi backend", () => {
  const r = profileSchema.safeParse(valid);
  expect(r.success).toBe(true);
  expect(toRequest(r.data!)).toMatchObject({ minCapacity: 50, deliveryWardIds: [1], mealTypeIds: [2], kitchen: { wardId: 1 } });
});

test.each([
  ["displayName", { displayName: " " }, "Vui lòng nhập tên hiển thị."],
  ["deliveryWards", { deliveryWards: [] }, "Vui lòng chọn khu vực giao."],
  ["minCapacity", { minCapacity: "" }, "Vui lòng nhập năng lực."],
  ["maxCapacity", { maxCapacity: "0" }, "Năng lực phải lớn hơn 0."],
  ["mealTypeIds", { mealTypeIds: [] }, "Vui lòng chọn ít nhất một ca phục vụ."],
  ["kitchen.address", { kitchen: { ...valid.kitchen, address: "" } }, "Vui lòng nhập số nhà và đường."],
  ["kitchen.wardId", { kitchen: { ...valid.kitchen, wardId: "" } }, "Vui lòng chọn Phường/Xã."],
])("thiếu %s hiện đúng câu", (key, patch, message) => {
  expect(messages({ ...valid, ...patch })[key]).toBe(message);
});

test("năng lực tối thiểu lớn hơn tối đa hiện câu 6.2 dưới ô tối thiểu", () => {
  expect(messages({ ...valid, minCapacity: "600" }).minCapacity).toBe(CAPACITY_ORDER_ERROR);
});

test("hồ sơ mới (chưa có dữ liệu) cho biểu mẫu trống", () => {
  expect(toFormValues({}).deliveryWards).toEqual([]);
});
