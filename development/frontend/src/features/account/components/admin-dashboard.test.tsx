import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { expect, test } from "vitest";
import { DEMO_ADMIN_DASHBOARD } from "../api/admin-dashboard";
import { LockHistory } from "./lock-history";
import { VerificationQueue } from "./verification-queue";

const inRouter = (ui: React.ReactNode) => render(<MemoryRouter>{ui}</MemoryRouter>);

test("hàng chờ xác minh: mỗi hồ sơ một dòng, huy hiệu theo lần gửi, link tới chi tiết", () => {
  inRouter(<VerificationQueue items={DEMO_ADMIN_DASHBOARD.verificationQueue} />);
  expect(screen.getAllByRole("link")).toHaveLength(3);
  expect(screen.getByRole("link", { name: /Phúc Lộc/ }).getAttribute("href")).toBe("/admin/supplier-verifications/31");
  expect(screen.getByText("Gửi lại")).toBeTruthy();
  expect(screen.getAllByText("Gửi lần đầu")).toHaveLength(2);
  expect(screen.getByText(/gửi ngày 15\/11\/2026/)).toBeTruthy();
});

test("hàng chờ rỗng và lịch sử khóa rỗng hiện câu trạng thái trống", () => {
  inRouter(<><VerificationQueue items={[]} /><LockHistory items={[]} /></>);
  expect(screen.getByText("Không có hồ sơ nào chờ xác minh.")).toBeTruthy();
  expect(screen.getByText("Chưa có doanh nghiệp nào bị khóa hoặc mở khóa.")).toBeTruthy();
});

test("lịch sử khóa: huy hiệu Khóa, Mở khóa và thời điểm giờ Việt Nam", () => {
  inRouter(<LockHistory items={DEMO_ADMIN_DASHBOARD.recentLockEvents} />);
  expect(screen.getByText("Khóa")).toBeTruthy();
  expect(screen.getByText("Mở khóa")).toBeTruthy();
  expect(screen.getByText(/10:00 16\/11\/2026/)).toBeTruthy();
});
