import { describe, expect, it } from "vitest";
import { ACCEPTED_QTY, canComplete, checkDelivered, checkReceived, DELIVERED_QTY, orderValue, REASON } from "./order-rules";
import type { PortionLine } from "./api/orders";

describe("checkDelivered (T7-54)", () => {
  it("số giao bằng số suất thì hợp lệ", () => expect(checkDelivered([{ max: 2, qty: 2 }], "")).toBeNull());
  it("lớn hơn số suất, âm hoặc không phải số nguyên thì báo 6.1", () => {
    expect(checkDelivered([{ max: 2, qty: 3 }], "x")).toBe(DELIVERED_QTY);
    expect(checkDelivered([{ max: 2, qty: -1 }], "x")).toBe(DELIVERED_QTY);
    expect(checkDelivered([{ max: 2, qty: Number.NaN }], "x")).toBe(DELIVERED_QTY);
  });
  it("giảm mà không có lý do thì báo 6.1, có lý do thì hợp lệ", () => {
    expect(checkDelivered([{ max: 2, qty: 1 }], "  ")).toBe(DELIVERED_QTY);
    expect(checkDelivered([{ max: 2, qty: 1 }], "1 suất bị đổ")).toBeNull();
  });
});

describe("checkReceived (T7-59)", () => {
  it("lớn hơn số giao thì báo 4.1", () => expect(checkReceived([{ max: 2, qty: 3 }], "")).toBe(ACCEPTED_QTY));
  it("nhỏ hơn mà không lý do thì báo 4.2", () => expect(checkReceived([{ max: 2, qty: 1 }], "")).toBe(REASON));
  it("nhỏ hơn có lý do, hoặc bằng số giao, thì hợp lệ", () => {
    expect(checkReceived([{ max: 2, qty: 1 }], "Đổ vỡ")).toBeNull();
    expect(checkReceived([{ max: 2, qty: 2 }], "")).toBeNull();
  });
});

describe("canComplete (T7-56)", () => {
  const after = "2026-11-25T06:12:00Z";
  it("trước mốc 2 giờ thì chưa được", () => expect(canComplete(after, new Date("2026-11-25T06:11:59Z"))).toBe(false));
  it("từ mốc 2 giờ thì được", () => expect(canComplete(after, new Date(after))).toBe(true));
  it("chưa có giờ giao thì không được", () => expect(canComplete(null, new Date())).toBe(false));
});

it("orderValue: tổng số nhân đơn giá", () => {
  const p = (orderedQty: number, unitPrice: number) => ({ orderedQty, unitPrice }) as PortionLine;
  expect(orderValue([p(2, 35000), p(1, 45000)], (x) => x.orderedQty)).toBe(115000);
});
