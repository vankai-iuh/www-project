import { fireEvent, render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { expect, test } from "vitest";
import { SessionContext, type Session } from "@/lib/auth/session";
import { PublicHeader } from "./public-shell";

const session = (s: Partial<Session>): Session =>
  ({ status: "anonymous", user: null, notice: null, login: async () => ({}), logout: async () => {}, setUser: () => {}, ...s }) as Session;

function renderHeader(s: Session, path = "/") {
  return render(
    <SessionContext.Provider value={s}>
      <MemoryRouter initialEntries={[path]}><PublicHeader /></MemoryRouter>
    </SessionContext.Provider>,
  );
}

test("khách thấy Đăng nhập, Đăng ký; liên kết trang đang mở có aria-current", () => {
  renderHeader(session({}), "/for-companies");
  expect(screen.getByRole("link", { name: "Đăng nhập" }).getAttribute("href")).toBe("/login");
  expect(screen.getByRole("link", { name: "Đăng ký" }).getAttribute("href")).toBe("/register");
  expect(screen.getByRole("link", { name: "Doanh nghiệp" }).getAttribute("aria-current")).toBe("page");
});

test("đã đăng nhập: nút Vào trang của tôi tới trang chủ theo vai trò, không có Đăng nhập", () => {
  renderHeader(session({ status: "authenticated", user: { roles: ["PLATFORM_ADMIN"] } as Session["user"] }));
  expect(screen.getByRole("link", { name: "Vào trang của tôi" }).getAttribute("href")).toBe("/admin");
  expect(screen.queryByRole("link", { name: "Đăng nhập" })).toBeNull();
});

test("điện thoại: nút menu mở, đóng danh sách liên kết", () => {
  renderHeader(session({}));
  const button = screen.getByRole("button", { name: "Mở menu" });
  fireEvent.click(button);
  expect(button.getAttribute("aria-expanded")).toBe("true");
  expect(document.getElementById("public-menu")).toBeTruthy();
  fireEvent.click(screen.getByRole("button", { name: "Đóng menu" }));
  expect(document.getElementById("public-menu")).toBeNull();
});
