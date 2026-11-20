import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import { CompanyRegistrationForm } from "./company-registration-form";

beforeEach(() => {
  vi.stubGlobal("fetch", vi.fn(async () => new Response(JSON.stringify(["Thành phố Hồ Chí Minh"]), { status: 200 })));
});
afterEach(() => vi.unstubAllGlobals());

function setup() {
  const onSubmit = vi.fn();
  render(
    <QueryClientProvider client={new QueryClient()}>
      <CompanyRegistrationForm onSubmit={onSubmit} renderProblem={(p) => <p>{p.message}</p>} />
    </QueryClientProvider>,
  );
  return onSubmit;
}

test("bỏ trống thì báo câu chung 4.1 và câu của từng ô, không gửi", async () => {
  const onSubmit = setup();
  await userEvent.click(screen.getByRole("button", { name: "Đăng ký" }));
  expect(await screen.findByText("Vui lòng kiểm tra lại các trường được đánh dấu.")).toBeTruthy();
  for (const msg of ["Vui lòng nhập tên pháp lý.", "Vui lòng nhập mã số thuế.", "Vui lòng chọn Tỉnh/Thành phố.",
    "Vui lòng chọn Phường/Xã.", "Vui lòng nhập quy mô nhân sự.", "Vui lòng nhập email.", "Vui lòng nhập số điện thoại.", "Vui lòng nhập mật khẩu."]) {
    expect(screen.getByText(msg)).toBeTruthy();
  }
  expect(onSubmit).not.toHaveBeenCalled();
});

test("mã số thuế, số điện thoại có khoảng trắng, dấu chấm vẫn hợp lệ; sai số chữ số thì báo lỗi", async () => {
  setup();
  await userEvent.type(screen.getByLabelText("Mã số thuế"), "0312 345 678");
  await userEvent.type(screen.getByLabelText("Số điện thoại"), "0909.123.456");
  await userEvent.click(screen.getByRole("button", { name: "Đăng ký" }));
  await screen.findByText("Vui lòng nhập tên pháp lý.");
  expect(screen.queryByText(/Mã số thuế gồm 10 chữ số/)).toBeNull();
  expect(screen.queryByText(/Số điện thoại gồm 10 chữ số/)).toBeNull();

  await userEvent.clear(screen.getByLabelText("Mã số thuế"));
  await userEvent.type(screen.getByLabelText("Mã số thuế"), "031234567");
  await userEvent.click(screen.getByRole("button", { name: "Đăng ký" }));
  expect(await screen.findByText("Mã số thuế gồm 10 chữ số, hoặc 10 chữ số kèm 3 chữ số chi nhánh.")).toBeTruthy();
});

test("mật khẩu thiếu chữ số hoặc ngắn hơn 8 ký tự thì báo theo Q-89", async () => {
  setup();
  await userEvent.type(screen.getByLabelText("Mật khẩu"), "chiconchu");
  await userEvent.type(screen.getByLabelText("Quy mô nhân sự"), "0");
  await userEvent.click(screen.getByRole("button", { name: "Đăng ký" }));
  expect(await screen.findByText("Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số.")).toBeTruthy();
  expect(screen.getByText("Quy mô nhân sự phải lớn hơn 0.")).toBeTruthy();
});
