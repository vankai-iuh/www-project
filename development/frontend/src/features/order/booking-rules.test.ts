import { describe, expect, it } from "vitest";
import type { MenuPortion } from "./api/bookings";
import { addDays, checkSelection, choiceLabel, pickedOf, toggleDish } from "./booking-rules";

const portion: MenuPortion = {
  name: "Phần mặn",
  selectable: true,
  groups: [
    { categoryName: "Món mặn", role: "MAIN", choose: 1, fixed: false, dishes: [{ id: 1, name: "Gà kho gừng", hasImage: false }, { id: 2, name: "Cá basa sốt cà", hasImage: false }] },
    { categoryName: "Rau", role: "SIDE", choose: 2, fixed: false, dishes: [{ id: 3, name: "Rau muống", hasImage: false }, { id: 4, name: "Cải xào", hasImage: false }, { id: 5, name: "Su su", hasImage: false }] },
    { categoryName: "Canh", role: "SIDE", choose: 1, fixed: true, dishes: [{ id: 6, name: "Canh bí đỏ", hasImage: false }] },
  ],
};

describe("T7-28 T7-35 kiểm lựa chọn phía giao diện (UC-32 ngoại lệ 6.3)", () => {
  it("đủ mỗi nhóm từ 1 tới n món thì hợp lệ", () => {
    expect(checkSelection(portion, [2, 3])).toBeNull();
    expect(checkSelection(portion, [1, 3, 5])).toBeNull();
  });

  it("nhóm chưa chọn món nào", () => {
    expect(checkSelection(portion, [3])).toBe("Vui lòng chọn ít nhất 1 và tối đa 1 món ở nhóm Món mặn của Phần mặn.");
  });

  it("chọn quá n món", () => {
    expect(checkSelection(portion, [1, 3, 4, 5])).toBe("Vui lòng chọn ít nhất 1 và tối đa 2 món ở nhóm Rau của Phần mặn.");
    expect(checkSelection(portion, [1, 2, 3])).toBe("Vui lòng chọn ít nhất 1 và tối đa 1 món ở nhóm Món mặn của Phần mặn.");
  });

  it("nhóm chọn 1 thì bấm món khác là thay, nhóm chọn nhiều thì bật tắt", () => {
    expect(toggleDish(portion.groups[0], [1, 3], 2)).toEqual([3, 2]);
    expect(toggleDish(portion.groups[1], [1, 3], 4)).toEqual([1, 3, 4]);
    expect(toggleDish(portion.groups[1], [1, 3, 4], 3)).toEqual([1, 4]);
  });

  it("nhãn ô chọn, món đã chọn của lượt đặt, cộng ngày", () => {
    expect(choiceLabel(portion.groups[0])).toBe("Chọn 1 trong 2");
    expect(choiceLabel(portion.groups[1])).toBe("Chọn từ 1 tới 2 trong 3");
    const booking = { id: 9, status: "PLACED" as const, servingMenuId: 1, packageName: "Suất thường", portionName: "Phần mặn",
      dishes: [{ id: 2, name: "Cá basa sốt cà", hasImage: false }, { id: 6, name: "Canh bí đỏ", hasImage: false }] };
    expect(pickedOf(booking, portion)).toEqual([2]);
    expect(addDays("2026-12-28", 7)).toBe("2027-01-04");
  });
});
