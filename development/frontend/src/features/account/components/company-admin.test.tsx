import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { expect, test, vi } from "vitest";
import { ApiError } from "@/lib/api/client";
import type { AdminCompanyDetail } from "../api/admin-companies";
import { CompanyDetailView } from "./company-detail-view";
import { CompanyFilters, CompanyList } from "./company-list";

const ACTIVE: AdminCompanyDetail = {
  company: { id: 4, legalName: "Công ty TNHH An Phát", taxCode: "0312345678", activatedAt: "2026-11-01T02:00:00Z", status: "ACTIVE" },
  address: "12 Nguyễn Văn Linh, Phường Tân Thuận, TP. Hồ Chí Minh",
  workforceSize: 80,
  admins: [
    { id: 1, fullName: "Nguyễn Thị Lan", email: "lan@anphat.vn", status: "ACTIVE" },
    { id: 2, fullName: "Lê Văn Bình", email: "binh@anphat.vn", status: "DISABLED" },
  ],
  openContracts: [{ id: 9, contractNo: "HĐ-2026-0001", supplierName: "Phúc Lộc", status: "ACTIVE" }],
  lockLog: [],
};

test("T9-50 danh sách: mỗi doanh nghiệp một dòng, link chi tiết, ngày kích hoạt, nhãn trạng thái; trống thì báo", () => {
  const { rerender } = render(
    <MemoryRouter>
      <CompanyList rows={[ACTIVE.company, { id: 5, legalName: "Công ty Sao Mai", taxCode: "0398765432", activatedAt: null as unknown as string, status: "DISABLED" }]} />
    </MemoryRouter>,
  );
  expect(screen.getByRole("link", { name: "Công ty TNHH An Phát" }).getAttribute("href")).toBe("/admin/companies/4");
  expect(screen.getByText("01/11/2026")).toBeTruthy();
  expect(screen.getByText("Chưa có")).toBeTruthy();
  expect(screen.getByText("Đã khóa")).toBeTruthy();
  rerender(<MemoryRouter><CompanyList rows={[]} /></MemoryRouter>);
  expect(screen.getByText("Không tìm thấy doanh nghiệp phù hợp.")).toBeTruthy();
});

test("T9-50 ô tìm gửi từ khóa đã bỏ khoảng trắng khi bấm Tìm", () => {
  const onChange = vi.fn();
  render(<CompanyFilters q="" onChange={onChange} />);
  fireEvent.change(screen.getByLabelText("Tên hoặc mã số thuế"), { target: { value: "  An Phát " } });
  fireEvent.click(screen.getByRole("button", { name: "Tìm" }));
  expect(onChange).toHaveBeenCalledWith("An Phát", undefined);
});

test("T9-52 khóa thiếu lý do báo câu 6.1, không gọi API; có lý do thì gửi lock", async () => {
  const onSubmit = vi.fn(async () => undefined);
  render(<CompanyDetailView detail={ACTIVE} onSubmit={onSubmit} contractBadge={(s) => <span>{s}</span>} />);
  expect(screen.getByText("HĐ-2026-0001")).toBeTruthy();
  expect(screen.getByText("Đã vô hiệu hóa")).toBeTruthy();
  fireEvent.click(screen.getByRole("button", { name: "Khóa doanh nghiệp" }));
  const dialog = screen.getByRole("dialog");
  fireEvent.click(dialog.querySelector("button[type=submit]")!);
  expect(await screen.findByText("Vui lòng nhập lý do khóa.")).toBeTruthy();
  expect(onSubmit).not.toHaveBeenCalled();
  fireEvent.change(screen.getByLabelText("Lý do"), { target: { value: "Đăng ký giả mạo" } });
  fireEvent.click(dialog.querySelector("button[type=submit]")!);
  await waitFor(() => expect(onSubmit).toHaveBeenCalledWith("lock", "Đăng ký giả mạo"));
});

test("T9-53 lỗi 409 câu 6.2 hiện trong hộp thoại và hộp thoại giữ mở", async () => {
  const message = "Doanh nghiệp còn 1 hợp đồng chưa kết thúc (HĐ-2026-0001). Giai đoạn 1 chỉ khóa được doanh nghiệp không có hợp đồng chưa kết thúc.";
  const onSubmit = vi.fn(async () => { throw new ApiError({ status: 409, detail: message }); });
  render(<CompanyDetailView detail={ACTIVE} onSubmit={onSubmit} contractBadge={(s) => <span>{s}</span>} />);
  fireEvent.click(screen.getByRole("button", { name: "Khóa doanh nghiệp" }));
  fireEvent.change(screen.getByLabelText("Lý do"), { target: { value: "Đăng ký giả mạo" } });
  fireEvent.click(screen.getByRole("dialog").querySelector("button[type=submit]")!);
  expect(await screen.findByText(message)).toBeTruthy();
  expect(screen.getByRole("dialog")).toBeTruthy();
});

test("T9-55 T9-56 doanh nghiệp đã khóa: nút Mở khóa, câu 3a.2.1 khi thiếu lý do, lịch sử khóa", async () => {
  const onSubmit = vi.fn(async () => undefined);
  const locked: AdminCompanyDetail = {
    ...ACTIVE,
    company: { ...ACTIVE.company, status: "DISABLED" },
    openContracts: [],
    lockLog: [{ id: 1, newStatus: "DISABLED", occurredAt: "2026-11-16T03:00:00Z", performedBy: "Quản trị nền tảng", reason: "Đăng ký giả mạo" }],
  };
  render(<CompanyDetailView detail={locked} onSubmit={onSubmit} contractBadge={(s) => <span>{s}</span>} />);
  expect(screen.getByText("Không có hợp đồng chưa kết thúc.")).toBeTruthy();
  expect(screen.getByText("Lý do: Đăng ký giả mạo")).toBeTruthy();
  expect(screen.getByText(/10:00 16\/11\/2026 · Quản trị nền tảng/)).toBeTruthy();
  fireEvent.click(screen.getByRole("button", { name: "Mở khóa" }));
  const dialog = screen.getByRole("dialog");
  fireEvent.click(dialog.querySelector("button[type=submit]")!);
  expect(await screen.findByText("Vui lòng nhập lý do mở khóa.")).toBeTruthy();
  fireEvent.change(screen.getByLabelText("Lý do"), { target: { value: "Đã xác minh lại" } });
  fireEvent.click(dialog.querySelector("button[type=submit]")!);
  await waitFor(() => expect(onSubmit).toHaveBeenCalledWith("unlock", "Đã xác minh lại"));
});
