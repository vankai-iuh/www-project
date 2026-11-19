import { expect, test } from "vitest";
import { formatMoney } from "./format";

test("định dạng tiền theo WR-41", () => {
  expect(formatMoney(35000)).toBe("35.000đ");
  expect(formatMoney(11034000)).toBe("11.034.000đ");
});
