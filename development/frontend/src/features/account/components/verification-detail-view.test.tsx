import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { expect, test, vi } from "vitest";
import type { VerificationDetail } from "../api/supplier-verification";
import { VerificationDetailView } from "./verification-detail-view";

const base: VerificationDetail = {
  supplierId: 7,
  legalName: "Công ty Suất ăn Phúc Lộc",
  taxCode: "0316789012",
  supplierStatus: "PENDING_VERIFICATION",
  kitchen: { address: "12 Tân Thuận Đông", wardName: "Phường Tân Thuận", provinceName: "Thành phố Hồ Chí Minh" },
  contact: { fullName: "Trần Văn Bếp", email: "bep@example.test", phone: "0909123456" },
  foodSafetyCert: undefined,
  submissions: [{ submissionId: 31, status: "SUBMITTED", submittedAt: "2026-11-15T02:10:00Z", businessLicenseFileName: "gpkd.pdf" }],
};

const props = { onVerify: vi.fn().mockResolvedValue(undefined), onReject: vi.fn().mockResolvedValue(undefined), onOpenLicense: vi.fn(), onOpenCert: vi.fn() };

test("lần gửi mới nhất chờ xét: có hai nút; bỏ trống hoặc toàn khoảng trắng thì báo câu 5a.2.1 và không gửi", async () => {
  render(<VerificationDetailView detail={base} {...props} />);
  await userEvent.click(screen.getByRole("button", { name: "Từ chối" }));
  const send = screen.getByRole("button", { name: "Gửi yêu cầu bổ sung" });
  await userEvent.click(send);
  expect(await screen.findByText("Vui lòng nhập lý do từ chối.")).toBeTruthy();
  await userEvent.type(screen.getByLabelText("Lý do"), "   ");
  await userEvent.click(send);
  expect(await screen.findByText("Vui lòng nhập lý do từ chối.")).toBeTruthy();
  expect(props.onReject).not.toHaveBeenCalled();
});

test("lý do quá 1000 ký tự báo câu giới hạn; lý do hợp lệ thì gửi", async () => {
  render(<VerificationDetailView detail={base} {...props} />);
  await userEvent.click(screen.getByRole("button", { name: "Từ chối" }));
  await userEvent.click(screen.getByLabelText("Lý do"));
  await userEvent.paste("a".repeat(1001));
  await userEvent.click(screen.getByRole("button", { name: "Gửi yêu cầu bổ sung" }));
  expect(await screen.findByText("Lý do tối đa 1000 ký tự.")).toBeTruthy();
  await userEvent.clear(screen.getByLabelText("Lý do"));
  await userEvent.type(screen.getByLabelText("Lý do"), "Thiếu trang 2");
  await userEvent.click(screen.getByRole("button", { name: "Gửi yêu cầu bổ sung" }));
  expect(props.onReject).toHaveBeenCalledWith(31, "Thiếu trang 2");
});

test("xác minh cần bấm xác nhận trong hộp thoại", async () => {
  render(<VerificationDetailView detail={base} {...props} />);
  await userEvent.click(screen.getByRole("button", { name: "Xác minh" }));
  expect(screen.getByText("Xác minh Công ty Suất ăn Phúc Lộc? Nhà cung cấp sẽ hiện trên trang tìm kiếm.")).toBeTruthy();
  expect(props.onVerify).not.toHaveBeenCalled();
  await userEvent.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Xác minh" }));
  expect(props.onVerify).toHaveBeenCalledWith(31);
});

test("lần gửi mới nhất cần bổ sung hoặc đã xác minh: ẩn hai nút, hiện dòng trạng thái", () => {
  const { rerender } = render(
    <VerificationDetailView detail={{ ...base, submissions: [{ ...base.submissions![0], status: "NEEDS_INFO", reason: "Thiếu trang 2" }] }} {...props} />,
  );
  expect(screen.queryByRole("button", { name: "Xác minh" })).toBeNull();
  expect(screen.queryByRole("button", { name: "Từ chối" })).toBeNull();
  expect(screen.getByText("Đang chờ nhà cung cấp bổ sung")).toBeTruthy();
  rerender(
    <VerificationDetailView detail={{ ...base, supplierStatus: "VERIFIED", submissions: [{ ...base.submissions![0], status: "VERIFIED" }] }} {...props} />,
  );
  expect(screen.queryByRole("button", { name: "Từ chối" })).toBeNull();
  expect(screen.getByText("Đã xác minh", { selector: "p" })).toBeTruthy();
});

test("từ chối lỗi (vd 409): hộp vẫn mở và giữ lý do đã nhập", async () => {
  const onReject = vi.fn().mockRejectedValue(new Error("Trạng thái đã thay đổi, vui lòng tải lại."));
  render(<VerificationDetailView detail={base} {...props} onReject={onReject} />);
  await userEvent.click(screen.getByRole("button", { name: "Từ chối" }));
  await userEvent.type(screen.getByLabelText("Lý do"), "Thiếu trang 2");
  await userEvent.click(screen.getByRole("button", { name: "Gửi yêu cầu bổ sung" }));
  expect(onReject).toHaveBeenCalled();
  expect((screen.getByLabelText("Lý do") as HTMLTextAreaElement).value).toBe("Thiếu trang 2");
  expect(screen.getByRole("dialog")).toBeTruthy();
});

test("xác minh lỗi: hộp xác nhận vẫn mở; đang gửi thì nút trong hộp bị khóa", async () => {
  const onVerify = vi.fn().mockRejectedValue(new Error("x"));
  const { rerender } = render(<VerificationDetailView detail={base} {...props} onVerify={onVerify} />);
  await userEvent.click(screen.getByRole("button", { name: "Xác minh" }));
  await userEvent.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Xác minh" }));
  expect(screen.getByRole("dialog")).toBeTruthy();
  rerender(<VerificationDetailView detail={base} {...props} onVerify={onVerify} busy />);
  expect((within(screen.getByRole("dialog")).getByRole("button", { name: "Xác minh" }) as HTMLButtonElement).disabled).toBe(true);
});

test("dữ liệu tải lại không còn chờ xét (vd sau 409): cả hai hộp thoại đóng", async () => {
  const { rerender } = render(<VerificationDetailView detail={base} {...props} />);
  await userEvent.click(screen.getByRole("button", { name: "Từ chối" }));
  expect(screen.getByRole("dialog")).toBeTruthy();
  rerender(<VerificationDetailView detail={{ ...base, supplierStatus: "VERIFIED", submissions: [{ ...base.submissions![0], status: "VERIFIED" }] }} {...props} />);
  expect(screen.queryByRole("dialog")).toBeNull();
});
