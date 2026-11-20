import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { expect, test, vi } from "vitest";
import { LoginForm } from "./login-form";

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
