import { describe, expect, it } from "vitest";
import { addDays, isoWeek, mondayOf, weekLabel } from "@/lib/week";

describe("tuần ISO 8601", () => {
  it("T6-34 nhãn tuần ISO (Tuần 53/2026, 28/12/2026 đến 03/01/2027)", () => {
    expect(weekLabel("2026-12-28")).toBe("Tuần 53/2026 (28/12/2026 đến 03/01/2027)");
    expect(isoWeek("2027-01-03")).toEqual({ week: 53, year: 2026 });
    expect(isoWeek("2026-10-26")).toEqual({ week: 44, year: 2026 });
    expect(isoWeek("2027-01-04")).toEqual({ week: 1, year: 2027 });
  });

  it("Thứ Hai của tuần và cộng ngày", () => {
    expect(mondayOf("2026-11-25")).toBe("2026-11-23");
    expect(mondayOf("2026-11-29")).toBe("2026-11-23");
    expect(mondayOf("2026-11-23")).toBe("2026-11-23");
    expect(addDays("2026-12-31", 1)).toBe("2027-01-01");
  });
});
