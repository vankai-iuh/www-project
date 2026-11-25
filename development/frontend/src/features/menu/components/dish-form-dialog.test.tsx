import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import type { Dish, DishCategory } from "../api/dishes";
import { DishFormDialog } from "./dish-form-dialog";

const user = userEvent.setup();
const cats: DishCategory[] = [
  { id: 1, name: "Món mặn", status: "ACTIVE" },
  { id: 2, name: "Món chay", status: "INACTIVE" },
];
const dish: Dish = { id: 5, code: "M00001", name: "Gà kho gừng", description: "", hasImage: false, status: "ACTIVE", categories: [cats[0], cats[1]] };
const requests: Request[] = [];
let reply: () => Response;

beforeEach(() => {
  requests.length = 0;
  vi.stubGlobal("ResizeObserver", class { observe() {} unobserve() {} disconnect() {} });
  vi.stubGlobal("fetch", vi.fn(async (req: Request) => { requests.push(req); return reply(); }));
  reply = () => new Response(JSON.stringify({ ...dish, id: 9 }), { status: 201, headers: { "Content-Type": "application/json" } });
});
afterEach(() => vi.unstubAllGlobals());

const open = (d?: Dish) => render(
  <QueryClientProvider client={new QueryClient()}>
    <DishFormDialog dish={d} categories={cats} onClose={() => undefined} onImageChanged={() => undefined} />
  </QueryClientProvider>,
);
const save = () => user.click(screen.getByRole("button", { name: "Lưu" }));

test("món mới: không có ô nhập mã; thiếu tên hiện đúng câu và không gửi", async () => {
  open();
  expect(screen.getByText("Mã món được cấp khi lưu.")).toBeTruthy();
  expect(screen.queryByRole("textbox", { name: "Mã món" })).toBeNull();
  await save();
  expect(await screen.findByText("Vui lòng nhập tên món.")).toBeTruthy();
  expect(requests).toHaveLength(0);
});

test("sửa món: mã hiện chỉ đọc và không gửi lên (Q-91)", async () => {
  reply = () => new Response(JSON.stringify(dish), { status: 200, headers: { "Content-Type": "application/json" } });
  open(dish);
  const code = screen.getByLabelText("Mã món") as HTMLInputElement;
  expect(code.readOnly).toBe(true);
  expect(code.value).toBe("M00001");
  await save();
  await vi.waitFor(() => expect(requests).toHaveLength(1));
  expect(await requests[0].json()).not.toHaveProperty("code");
});

test("không chọn nhóm: hiện hộp xác nhận, Vẫn lưu mới gửi kèm confirmNoCategory", async () => {
  open();
  await user.type(screen.getByLabelText("Tên món"), "Canh chua");
  await save();
  expect(await screen.findByText("Món chưa thuộc nhóm món nào nên sẽ không chọn được khi điền thực đơn.")).toBeTruthy();
  expect(requests).toHaveLength(0);
  await user.click(screen.getByRole("button", { name: "Vẫn lưu" }));
  await vi.waitFor(() => expect(requests).toHaveLength(1));
  const body = await requests[0].json();
  expect(body).toMatchObject({ categoryIds: [], confirmNoCategory: true });
  expect(body).not.toHaveProperty("code");
});

test("lỗi 409 khi bỏ nhóm: hiện câu 3a.2.1 và danh sách chỗ đang dùng, giữ dữ liệu", async () => {
  const detail = "Món đang được dùng ở 1 ô và 1 món mặc định thuộc nhóm Món mặn. Vui lòng đổi món ở các chỗ này trước.";
  reply = () => new Response(JSON.stringify({
    status: 409, detail,
    usage: {
      cells: [{ serviceDate: "2026-11-25", mealTypeName: "Trưa", packageCode: "G01", structureItemName: "Món mặn 1" }],
      defaults: [{ servingMenuName: "Suất thường", packageCode: "G01", structureItemName: "Món mặn 1" }],
    },
  }), { status: 409, headers: { "Content-Type": "application/json" } });
  open(dish);
  await user.click(screen.getByRole("checkbox", { name: "Món mặn" }));
  await save();
  expect(await screen.findByText(detail)).toBeTruthy();
  expect(screen.getByText("Ô thực đơn tuần từ hôm nay")).toBeTruthy();
  expect(screen.getByText(/Suất thường, gói G01/)).toBeTruthy();
  expect((screen.getByLabelText("Tên món") as HTMLInputElement).value).toBe("Gà kho gừng");
});

test("nhóm ngừng dùng: bỏ đánh dấu được nhưng không đánh dấu lại được; món mới không thấy nhóm này", async () => {
  const { unmount } = open(dish);
  const box = screen.getByRole("checkbox", { name: "Món chay (ngừng dùng)" });
  expect(box.getAttribute("aria-checked")).toBe("true");
  await user.click(box);
  expect(box.getAttribute("aria-checked")).toBe("false");
  expect((box as HTMLButtonElement).disabled).toBe(true);
  unmount();
  open();
  expect(screen.queryByRole("checkbox", { name: /ngừng dùng/ })).toBeNull();
});

test("thêm món, ảnh lỗi: chuyển sang sửa, câu lỗi dưới ô Ảnh; tải lại ảnh thành công thì câu lỗi biến mất", async () => {
  const imageError = "Chỉ chấp nhận ảnh JPG, PNG, tối đa 5 MB.";
  let imagePosts = 0;
  const json = (b: unknown, status: number) => new Response(JSON.stringify(b), { status, headers: { "Content-Type": "application/json" } });
  reply = () => {
    const last = requests[requests.length - 1];
    if (!last.url.endsWith("/image")) return json({ ...dish, id: 9 }, 201);
    if (last.method === "GET") return new Response(null, { status: 404 });
    return ++imagePosts === 1 ? json({ status: 400, detail: imageError }, 400) : json({ ...dish, id: 9, hasImage: true }, 200);
  };
  open();
  await user.type(screen.getByLabelText("Tên món"), "Cá kho");
  await user.click(screen.getByRole("checkbox", { name: "Món mặn" }));
  await user.upload(screen.getByLabelText("Chọn ảnh"), new File(["x"], "a.png", { type: "image/png" }));
  await save();
  expect(await screen.findByText(imageError)).toBeTruthy();
  expect((screen.getByLabelText("Mã món") as HTMLInputElement).readOnly).toBe(true); // đã chuyển sang sửa món vừa tạo
  await user.upload(screen.getByLabelText("Đổi ảnh"), new File(["x"], "b.png", { type: "image/png" }));
  await vi.waitFor(() => expect(screen.queryByText(imageError)).toBeNull());
});
