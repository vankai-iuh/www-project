import { expect, test } from "vitest";
import { formatDate, formatDateTime, formatMoney } from "./format";

test("định dạng tiền theo WR-41", () => {
  expect(formatMoney(35000)).toBe("35.000đ");
  expect(formatMoney(11034000)).toBe("11.034.000đ");
});

test("ngày, giờ theo WR-41 và giờ Việt Nam", () => {
  expect(formatDate("2026-11-05T17:30:00Z")).toBe("06/11/2026"); // 00:30 ngày 06/11 ở Việt Nam
  expect(formatDateTime("2026-11-05T02:05:00Z")).toBe("09:05 05/11/2026");
});
