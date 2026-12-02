import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { expect, test } from "vitest";
import type { PriceListDetail, Side } from "../api/price-lists";
import { PriceListView } from "./price-list-view";

const DETAIL: PriceListDetail = {
  id: 5, partnershipId: 3, partnerName: "Công ty An Phát", versionNo: 2, status: "PENDING",
  proposedEffectiveDate: "2030-01-15", effectiveDate: null, note: null, adjustmentReason: null,
  rejectReason: null, previousRejectReason: null, requiresReason: false,
  sentAt: "2029-12-01T02:00:00Z", respondedAt: null, confirmedByName: null,
  packages: [{ itemId: 11, packageId: 1, code: "G00001", name: "Suất thường", unitPrice: 35000, portions: [] }], diff: null,
};
const renderView = (side: Side, d = DETAIL) =>
  render(<QueryClientProvider client={new QueryClient()}><MemoryRouter><PriceListView side={side} detail={d} /></MemoryRouter></QueryClientProvider>);

test("phía nhà cung cấp: đầu trang có nhãn phiên bản và nút Thu hồi khi chờ xác nhận", () => {
  renderView("supplier");
  expect(screen.getByText("Phiên bản 2")).toBeTruthy();
  expect(screen.getByRole("button", { name: "Thu hồi" })).toBeTruthy();
  expect(screen.queryByRole("button", { name: "Xác nhận" })).toBeNull();
});

test("phía doanh nghiệp: không lặp nhãn phiên bản (đã ở tiêu đề trang), có Từ chối và Xác nhận", () => {
  renderView("company");
  expect(screen.queryByText("Phiên bản 2")).toBeNull();
  expect(screen.getByRole("button", { name: "Từ chối" })).toBeTruthy();
  expect(screen.getByRole("button", { name: "Xác nhận" })).toBeTruthy();
});

test("đã xác nhận và tới ngày hiệu lực: có nút Áp dụng bảng giá", () => {
  renderView("company", { ...DETAIL, status: "CONFIRMED", effectiveDate: "2000-01-01" });
  expect(screen.getByRole("button", { name: "Áp dụng bảng giá" })).toBeTruthy();
});

test("chưa tới ngày hiệu lực: không có nút Áp dụng bảng giá", () => {
  renderView("company", { ...DETAIL, status: "CONFIRMED", effectiveDate: "2999-01-01" });
  expect(screen.queryByRole("button", { name: "Áp dụng bảng giá" })).toBeNull();
});
