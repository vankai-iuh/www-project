import { afterEach, expect, test, vi } from "vitest";
import { toast } from "sonner";
import { ApiError } from "@/lib/api/client";
import { runAction } from "./run-action";

afterEach(() => vi.restoreAllMocks());

test("thành công: toast câu của backend", async () => {
  const ok = vi.spyOn(toast, "success").mockReturnValue(1);
  await runAction(async () => ({ message: "Đã xác nhận." }));
  expect(ok).toHaveBeenCalledWith("Đã xác nhận.");
});

test("409: toast lỗi, không ném để hộp thoại đóng", async () => {
  const err = vi.spyOn(toast, "error").mockReturnValue(1);
  await expect(runAction(async () => { throw new ApiError({ status: 409, detail: "Trạng thái đã thay đổi, vui lòng tải lại." }); })).resolves.toBeUndefined();
  expect(err).toHaveBeenCalledWith("Trạng thái đã thay đổi, vui lòng tải lại.");
});

test("lỗi khác: ném tiếp để hộp thoại hiện câu lỗi", async () => {
  await expect(runAction(async () => { throw new ApiError({ status: 400, detail: "Vui lòng nhập lý do." }); })).rejects.toThrow("Vui lòng nhập lý do.");
});
