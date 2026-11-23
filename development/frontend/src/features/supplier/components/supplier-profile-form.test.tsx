import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { useState } from "react";
import { MemoryRouter } from "react-router";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import { ApiError } from "@/lib/api/client";
import type { SupplierProfile } from "../api/profile";
import { DeliveryAreaField, type DeliveryWard } from "./delivery-area-field";
import { SupplierProfileForm } from "./supplier-profile-form";
import { SupplierProfileView, type SupplierProfileViewModel } from "./supplier-profile-view";
import { MissingFieldsNotice } from "./verification-notice";

const json = (body: unknown) => new Response(JSON.stringify(body), { status: 200, headers: { "Content-Type": "application/json" } });

beforeEach(() => {
  vi.stubGlobal("ResizeObserver", class { observe() {} unobserve() {} disconnect() {} }); // Checkbox của Radix cần
  vi.stubGlobal("fetch", vi.fn(async (req: Request) => {
    const path = new URL(req.url).pathname;
    if (path === "/api/public/provinces") return json([{ id: 79, name: "Thành phố Hồ Chí Minh" }]);
    if (path === "/api/public/wards") return json([{ id: 1, name: "Phường Tân Thuận" }, { id: 2, name: "Phường Bến Nghé" }]);
    if (path === "/api/public/meal-types") return json([{ id: 2, name: "Trưa" }]);
    if (path === "/api/supplier/profile") return new Response(null, { status: 404 });
    return new Response(null, { status: 404 });
  }));
});
afterEach(() => vi.unstubAllGlobals());

const user = userEvent.setup();
const wrap = (ui: React.ReactNode) => (
  <QueryClientProvider client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}>
    <MemoryRouter>{ui}</MemoryRouter>
  </QueryClientProvider>
);

const filled: SupplierProfile = {
  legalName: "Công ty Phúc Lộc", taxCode: "0316789012", status: "VERIFIED", displayName: "Bếp Phúc Lộc",
  minCapacity: 50, maxCapacity: 500, servesSavory: true, servesVegetarian: false,
  deliveryWards: [{ id: 1, name: "Phường Tân Thuận", provinceId: 79, provinceName: "Thành phố Hồ Chí Minh" }],
  mealTypes: [{ id: 2, name: "Trưa" }],
  kitchen: { code: "B01", address: "12 Tân Thuận Đông", wardId: 1, wardName: "Phường Tân Thuận", provinceId: 79, provinceName: "Thành phố Hồ Chí Minh" },
  menuPhotos: [], missingFields: [],
};

test("hồ sơ mới: bấm Lưu báo đủ câu của bốn mục bắt buộc và câu chung 6.1, không gửi", async () => {
  const onSave = vi.fn();
  render(wrap(<SupplierProfileForm profile={{ legalName: "A", missingFields: [] }} onSave={onSave} />));
  await user.click(screen.getAllByRole("button", { name: "Lưu" })[0]);
  for (const m of ["Vui lòng nhập tên hiển thị.", "Vui lòng chọn khu vực giao.", "Vui lòng chọn ít nhất một ca phục vụ."]) {
    expect(await screen.findByText(m)).toBeTruthy();
  }
  expect(screen.getAllByText("Vui lòng nhập năng lực.")).toHaveLength(2);
  expect(screen.getByText("Vui lòng nhập đủ các thông tin bắt buộc của thẻ kết quả.")).toBeTruthy();
  expect(onSave).not.toHaveBeenCalled();
});

test("năng lực tối thiểu lớn hơn tối đa: câu 6.2 dưới ô tối thiểu, không gửi", async () => {
  const onSave = vi.fn();
  render(wrap(<SupplierProfileForm profile={filled} onSave={onSave} />));
  const min = screen.getByLabelText(/Năng lực tối thiểu/);
  await user.clear(min);
  await user.type(min, "900");
  await user.click(screen.getAllByRole("button", { name: "Lưu" })[0]);
  expect(await screen.findByText("Năng lực tối thiểu không được lớn hơn năng lực tối đa.")).toBeTruthy();
  expect(onSave).not.toHaveBeenCalled();
});

test("lỗi backend theo key lồng kitchen.address tô đúng ô số nhà và đường", async () => {
  const onSave = vi.fn().mockRejectedValue(
    new ApiError({ status: 400, detail: "Vui lòng kiểm tra lại các trường được đánh dấu.", errors: { "kitchen.address": "Vui lòng nhập số nhà và đường." } }),
  );
  render(wrap(<SupplierProfileForm profile={filled} onSave={onSave} />));
  await user.click(screen.getAllByRole("button", { name: "Lưu" })[0]);
  expect(await screen.findByText("Vui lòng nhập số nhà và đường.")).toBeTruthy();
  expect(screen.getByLabelText("Số nhà và đường").getAttribute("aria-invalid")).toBe("true");
});

test("danh sách mục còn thiếu hiện đủ tên; đủ hồ sơ thì không hiện", () => {
  const { rerender } = render(<MissingFieldsNotice missing={["Khu vực giao", "Ca phục vụ"]} />);
  expect(screen.getByRole("status").textContent).toContain("Còn thiếu: Khu vực giao, Ca phục vụ.");
  rerender(<MissingFieldsNotice missing={[]} />);
  expect(screen.queryByRole("status")).toBeNull();
});

const model: SupplierProfileViewModel = {
  displayName: "Bếp Phúc Lộc", verified: true, hasValidCert: false, deliveryWards: [], servesSavory: true,
  servesVegetarian: false, mealTypeNames: ["Trưa"],
};

test("nhãn ATTP theo giá trị valid từ backend và luôn có ghi chú giá tham khảo", () => {
  const { rerender } = render(<SupplierProfileView model={model} />);
  expect(screen.queryByText("Có chứng nhận ATTP")).toBeNull();
  expect(screen.getAllByText("Giá tham khảo. Giá chính thức theo bảng giá hai bên xác nhận.").length).toBeGreaterThan(0);
  expect(screen.getByText("Chưa có giá tham khảo")).toBeTruthy();
  rerender(<SupplierProfileView model={{ ...model, hasValidCert: true }} />);
  expect(screen.getByText("Có chứng nhận ATTP")).toBeTruthy();
});

test("hộp chọn khu vực giao: thêm phường/xã hiện thẻ nhỏ, bỏ thẻ thì mất", async () => {
  function Host() {
    const [v, setV] = useState<DeliveryWard[]>([]);
    return <DeliveryAreaField value={v} onChange={setV} />;
  }
  render(wrap(<Host />));
  await user.click(screen.getByRole("button", { name: "Chọn khu vực giao" }));
  const dialog = await screen.findByRole("dialog");
  await user.selectOptions(await within(dialog).findByRole("combobox"), "Thành phố Hồ Chí Minh");
  await user.click(await within(dialog).findByRole("checkbox", { name: "Phường Bến Nghé" }));
  await user.click(within(dialog).getByRole("button", { name: "Xong" }));
  const chips = screen.getByRole("list", { name: "Khu vực giao đã chọn" });
  expect(within(chips).getByText(/Phường Bến Nghé/)).toBeTruthy();
  await user.click(screen.getByRole("button", { name: "Bỏ Phường Bến Nghé" }));
  expect(screen.queryByRole("list", { name: "Khu vực giao đã chọn" })).toBeNull();
});

test("năng lực bằng 0 dùng câu chung của backend, không dùng câu 6.1", async () => {
  render(wrap(<SupplierProfileForm profile={filled} onSave={vi.fn()} />));
  const min = screen.getByLabelText(/Năng lực tối thiểu/);
  await user.clear(min);
  await user.type(min, "0");
  await user.click(screen.getAllByRole("button", { name: "Lưu" })[0]);
  expect(await screen.findByText("Năng lực phải lớn hơn 0.")).toBeTruthy();
  expect(screen.getByText("Vui lòng kiểm tra lại các trường được đánh dấu.")).toBeTruthy();
  expect(screen.queryByText("Vui lòng nhập đủ các thông tin bắt buộc của thẻ kết quả.")).toBeNull();
});

test("hồ sơ chi tiết hiện tên pháp lý, mã số thuế, ngày xác minh, ngày cấp và hết hạn giấy ATTP", () => {
  render(
    <SupplierProfileView
      model={{
        ...model, legalName: "Công ty Phúc Lộc", taxCode: "0316789012", verifiedAt: "2026-11-20T03:00:00Z",
        hasValidCert: true, certIssuedOn: "2026-06-01", certExpiresOn: "2027-06-01", businessContact: "Anh Tâm",
      }}
    />,
  );
  expect(screen.getByText("Công ty Phúc Lộc")).toBeTruthy();
  expect(screen.getByText("0316789012")).toBeTruthy();
  expect(screen.getByText("Đã xác minh 20/11/2026")).toBeTruthy();
  expect(screen.getByText(/Cấp ngày 01\/06\/2026, hết hạn ngày 01\/06\/2027/)).toBeTruthy();
  expect(screen.getByText("Anh Tâm")).toBeTruthy();
});
