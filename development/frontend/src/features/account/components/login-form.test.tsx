import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, expect, test, vi } from "vitest";
import { ApiError } from "@/lib/api/client";
import { LoginForm } from "./login-form";

afterEach(() => vi.unstubAllGlobals());

test("bỏ trống thì báo thiếu email và mật khẩu, không gửi", async () => {
  const onSubmit = vi.fn();
  render(<LoginForm onSubmit={onSubmit} />);
  await userEvent.click(screen.getByRole("button", { name: "Đăng nhập" }));
  expect(await screen.findByText("Vui lòng nhập email.")).toBeTruthy();
  expect(screen.getByText("Vui lòng nhập mật khẩu.")).toBeTruthy();
  expect(onSubmit).not.toHaveBeenCalled();
});

test("backend từ chối thì hiện đúng câu thông báo của backend", async () => {
  const onSubmit = vi.fn().mockRejectedValue(new Error("Email hoặc mật khẩu không đúng."));
  render(<LoginForm onSubmit={onSubmit} />);
  await userEvent.type(screen.getByLabelText("Email"), "lan@anphat.vn");
  await userEvent.type(screen.getByLabelText("Mật khẩu"), "sai");
  await userEvent.click(screen.getByRole("button", { name: "Đăng nhập" }));
  expect((await screen.findByRole("alert")).textContent).toBe("Email hoặc mật khẩu không đúng.");
});

test("chưa kích hoạt: hiện nút gửi lại link; gửi quá sớm thì nút đếm ngược theo backend", async () => {
  const fetchMock = vi.fn<(req: Request) => Promise<Response>>(async () =>
    new Response(JSON.stringify({ status: 429, detail: "Vui lòng đợi 42 giây rồi gửi lại.", retryAfterSeconds: 42 }), {
      status: 429,
      headers: { "Content-Type": "application/problem+json" },
    }));
  vi.stubGlobal("fetch", fetchMock);
  const onSubmit = vi.fn().mockRejectedValue(
    new ApiError({ status: 403, detail: "Tài khoản chưa được kích hoạt. Vui lòng kiểm tra email.", registrationId: 7 }));
  render(<QueryClientProvider client={new QueryClient()}><LoginForm onSubmit={onSubmit} /></QueryClientProvider>);
  await userEvent.type(screen.getByLabelText("Email"), "lan@anphat.vn");
  await userEvent.type(screen.getByLabelText("Mật khẩu"), "Matkhau@123");
  await userEvent.click(screen.getByRole("button", { name: "Đăng nhập" }));
  await userEvent.click(await screen.findByRole("button", { name: "Gửi lại email kích hoạt" }));
  const button = await screen.findByRole("button", { name: /Gửi lại email kích hoạt \(4[12] giây\)/ });
  expect((button as HTMLButtonElement).disabled).toBe(true);
  expect(fetchMock.mock.calls[0][0].url).toContain("/api/public/registrations/7/resend");
});
