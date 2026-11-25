import { describe, expect, it } from "vitest";
import { describeTime, describeWeekdays, inferOffset, SHIFT_MSG, shiftSchema } from "./shift-schema";

const base = { mealTypeId: "1", openDayOffset: "-1", openTime: "14:00", closeDayOffset: "0", closeTime: "09:00", deliveryTime: "11:15" } as const;

describe("shiftSchema", () => {
  it("nhận giờ mẫu ca Trưa", () => {
    expect(shiftSchema.safeParse(base).success).toBe(true);
  });

  it("T6-05 mốc giờ sai thứ tự", () => {
    for (const v of [{ ...base, openDayOffset: "0", openTime: "10:00" }, { ...base, closeTime: "11:30" }] as const) {
      const r = shiftSchema.safeParse(v);
      expect(r.success).toBe(false);
      expect(r.error?.issues[0].message).toBe(SHIFT_MSG.order);
    }
  });

  it("thiếu giờ và loại bữa", () => {
    const r = shiftSchema.safeParse({ ...base, mealTypeId: "", openTime: "" });
    expect(r.error?.issues.map((i) => i.message)).toEqual(["Vui lòng chọn loại bữa.", "Vui lòng nhập giờ mở đặt món."]);
  });
});

describe("giờ và ngày", () => {
  it("T6-10 suy ngày từ giờ mẫu Trưa 14:00, 09:00, 11:15", () => {
    expect(inferOffset("14:00:00", "11:15:00")).toBe("-1");
    expect(inferOffset("09:00", "11:15")).toBe("0");
    expect(inferOffset("11:15", "11:15")).toBe("-1");
  });

  it("mô tả giờ và ngày trong tuần", () => {
    expect(describeTime(-1, "14:00:00")).toBe("14:00 ngày hôm trước");
    expect(describeTime(0, "09:00:00")).toBe("09:00");
    expect(describeWeekdays(["SAT", "MON", "TUE", "WED", "THU", "FRI"])).toBe("Thứ Hai đến Thứ Bảy");
    expect(describeWeekdays(["MON", "WED"])).toBe("Thứ Hai, Thứ Tư");
  });
});
