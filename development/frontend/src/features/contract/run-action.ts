import { toast } from "sonner";
import { ApiError } from "@/lib/api/client";

/**
 * Chạy một thao tác từ hộp thoại xác nhận của bảng giá và hợp đồng. Thành công: toast câu của backend.
 * 409 (trạng thái đã đổi): toast lỗi rồi đóng hộp thoại, hook ghi đã tải lại chi tiết. Lỗi khác ném tiếp để hộp thoại hiện câu lỗi.
 */
export async function runAction(call: () => Promise<{ message: string }>) {
  try {
    toast.success((await call()).message);
  } catch (e) {
    if (e instanceof ApiError && e.status === 409) toast.error(e.message);
    else throw e;
  }
}
