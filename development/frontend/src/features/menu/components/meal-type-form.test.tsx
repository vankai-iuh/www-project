import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { expect, test, vi } from "vitest";
import { MealTypeForm } from "./meal-type-form";

test("thiếu tên thì hiện câu thông báo của đặc tả và không gửi", async () => {
  const onSubmit = vi.fn();
  render(<MealTypeForm onSubmit={onSubmit} />);
  await userEvent.click(screen.getByRole("button", { name: "Lưu" }));
  expect(await screen.findByText("Vui lòng nhập tên loại bữa.")).toBeTruthy();
  expect(onSubmit).not.toHaveBeenCalled();
});

test("đủ dữ liệu thì gửi giá trị đã nhập", async () => {
  const onSubmit = vi.fn();
  render(<MealTypeForm onSubmit={onSubmit} />);
  await userEvent.type(screen.getByLabelText("Tên loại bữa"), "Trưa");
  await userEvent.type(screen.getByLabelText("Giờ mở đặt món"), "14:00");
  await userEvent.type(screen.getByLabelText("Giờ đóng đặt món"), "09:00");
  await userEvent.type(screen.getByLabelText("Giờ giao"), "11:15");
  await userEvent.click(screen.getByRole("button", { name: "Lưu" }));
  expect(onSubmit).toHaveBeenCalledWith(
    { name: "Trưa", defaultOpenTime: "14:00", defaultCloseTime: "09:00", defaultDeliveryTime: "11:15" },
    expect.anything(),
  );
});
