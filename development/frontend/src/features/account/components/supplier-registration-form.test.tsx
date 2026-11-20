import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import { ApiError } from "@/lib/api/client";
import { SupplierRegistrationForm } from "./supplier-registration-form";

// Select của Radix khó thao tác trong jsdom; thay bằng nút điền sẵn Tỉnh/Phường.
vi.mock("./registration-fields", async (orig) => ({
  ...(await orig<typeof import("./registration-fields")>()),
  ProvinceWardFields: ({ form }: { form: { setValue: (n: string, v: string) => void } }) => (
    <button type="button" onClick={() => { form.setValue("province", "HCM"); form.setValue("wardId", "5"); }}>Điền địa chỉ</button>
  ),
}));

beforeEach(() => {
  vi.stubGlobal("fetch", vi.fn(async () => new Response(JSON.stringify(["Thành phố Hồ Chí Minh"]), { status: 200 })));
});
afterEach(() => vi.unstubAllGlobals());

const user = userEvent.setup({ applyAccept: false }); // để thử cả file sai loại
const pdf = (name = "gp.pdf") => new File(["%PDF-1.4"], name, { type: "application/pdf" });
const FILE_ERROR = "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB.";

function setup(onSubmit = vi.fn()) {
  render(
    <QueryClientProvider client={new QueryClient()}>
      <SupplierRegistrationForm onSubmit={onSubmit} renderProblem={(p) => <p>{p.message}</p>} />
    </QueryClientProvider>,
  );
  return onSubmit;
}

const submit = () => user.click(screen.getByRole("button", { name: "Đăng ký" }));
const licence = () => screen.getByLabelText("Giấy chứng nhận đăng ký kinh doanh");
const cert = () => screen.getByLabelText(/Giấy chứng nhận an toàn thực phẩm/);

test("thiếu giấy chứng nhận đăng ký kinh doanh thì báo câu riêng và câu chung, không gửi", async () => {
  const onSubmit = setup();
  await submit();
  expect(await screen.findByText("Vui lòng đính kèm giấy chứng nhận đăng ký kinh doanh.")).toBeTruthy();
  expect(screen.getByText("Vui lòng kiểm tra lại các trường được đánh dấu.")).toBeTruthy();
  expect(screen.queryByLabelText("Quy mô nhân sự")).toBeNull();
  expect(onSubmit).not.toHaveBeenCalled();
});

test("file sai loại hoặc lớn hơn 5 MB báo câu 4.3 ngay khi chọn", async () => {
  setup();
  await user.upload(licence(), new File(["x"], "gp.exe"));
  expect(await screen.findByText(FILE_ERROR, { selector: '[role="alert"]' })).toBeTruthy();

  const big = pdf("lon.pdf");
  Object.defineProperty(big, "size", { value: 5 * 1024 * 1024 + 1 });
  await user.upload(cert(), big);
  expect(await screen.findAllByText(FILE_ERROR, { selector: '[role="alert"]' })).toHaveLength(2);

  await user.upload(licence(), pdf());
  expect(await screen.findByText(/gp\.pdf · 1 KB/)).toBeTruthy();
  expect(screen.getAllByText(FILE_ERROR, { selector: '[role="alert"]' })).toHaveLength(1);
});

test("ATTP: có file thiếu ngày thì báo hai ngày", async () => {
  setup();
  await user.upload(cert(), pdf("attp.pdf"));
  await submit();
  expect(await screen.findByText("Vui lòng nhập ngày cấp.")).toBeTruthy();
  expect(screen.getByText("Vui lòng nhập ngày hết hạn.")).toBeTruthy();
});

test("ATTP: có ngày thiếu file thì báo ở ô file", async () => {
  setup();
  await user.type(screen.getByLabelText("Ngày cấp"), "2026-01-10");
  await submit();
  expect(await screen.findByText("Vui lòng đính kèm giấy chứng nhận an toàn thực phẩm.")).toBeTruthy();
});

test("ATTP: hết hạn bằng hoặc trước ngày cấp thì báo 4.4", async () => {
  setup();
  await user.type(screen.getByLabelText("Ngày cấp"), "2026-01-10");
  await user.type(screen.getByLabelText("Ngày hết hạn"), "2026-01-10");
  await submit();
  expect(await screen.findByText("Ngày hết hạn phải sau ngày cấp.")).toBeTruthy();
});

test("nút Bỏ gỡ file đã chọn và hiện lại câu thiếu file khi gửi", async () => {
  setup();
  await user.upload(licence(), pdf());
  await screen.findByText(/gp\.pdf · 1 KB/);
  await user.click(screen.getByRole("button", { name: "Bỏ file Giấy chứng nhận đăng ký kinh doanh" }));
  expect(screen.queryByText(/gp\.pdf/)).toBeNull();
  expect((licence() as HTMLInputElement).value).toBe("");
});

async function fillValid() {
  await user.type(screen.getByLabelText("Tên pháp lý"), "Bếp A");
  await user.type(screen.getByLabelText("Mã số thuế"), "0312345678");
  await user.type(screen.getByLabelText("Số nhà và đường"), "1 A");
  await user.type(screen.getByLabelText("Họ tên"), "Nam");
  await user.type(screen.getByLabelText("Email"), "a@b.vn");
  await user.type(screen.getByLabelText("Số điện thoại"), "0909123456");
  await user.type(screen.getByLabelText("Mật khẩu"), "MatKhau123");
  await user.upload(licence(), pdf());
}

async function submitValid() {
  await fillValid();
  await user.click(screen.getByRole("button", { name: "Điền địa chỉ" }));
  await submit();
}

test("backend trả 400 có errors thì tô đúng ô và câu 4.1 chỉ hiện một lần", async () => {
  const problem = { status: 400, detail: "Vui lòng kiểm tra lại các trường được đánh dấu.",
    errors: { businessLicense: "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB.", foodSafetyExpiresOn: "Ngày hết hạn phải sau ngày cấp." } };
  setup(vi.fn().mockRejectedValue(new ApiError(problem)));
  await submitValid();
  expect(await screen.findByText("Ngày hết hạn phải sau ngày cấp.")).toBeTruthy();
  expect(screen.getByLabelText("Ngày hết hạn").getAttribute("aria-invalid")).toBe("true");
  expect(licence().getAttribute("aria-invalid")).toBe("true");
  expect(screen.getAllByText("Vui lòng kiểm tra lại các trường được đánh dấu.")).toHaveLength(1);
});

test("409 mã số thuế đang chờ kích hoạt: renderProblem nhận registrationId", async () => {
  const onSubmit = vi.fn().mockRejectedValue(new ApiError({ status: 409, detail: "Mã số thuế đang chờ kích hoạt.", registrationId: 7 }));
  const spy = vi.fn();
  render(
    <QueryClientProvider client={new QueryClient()}>
      <SupplierRegistrationForm onSubmit={onSubmit} renderProblem={(p) => { spy(p); return <p>{p.message}</p>; }} />
    </QueryClientProvider>,
  );
  await submitValid();
  expect(await screen.findByText("Mã số thuế đang chờ kích hoạt.")).toBeTruthy();
  expect(spy).toHaveBeenLastCalledWith({ message: "Mã số thuế đang chờ kích hoạt.", registrationId: 7 });
});

test("409 email đã dùng hiện dưới ô Email, không hiện khung lỗi chung", async () => {
  setup(vi.fn().mockRejectedValue(new ApiError({ status: 409, detail: "Email đã được sử dụng." })));
  await submitValid();
  expect(await screen.findByText("Email đã được sử dụng.")).toBeTruthy();
  expect(screen.getByLabelText("Email").getAttribute("aria-invalid")).toBe("true");
  expect(screen.getAllByText("Email đã được sử dụng.")).toHaveLength(1);
});
