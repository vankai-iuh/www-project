import { z } from "zod";
import { formatDate } from "@/lib/format";
import type { StatementStatus } from "./api/statements";

export const STATUS_LABEL: Record<StatementStatus, string> = {
  DRAFT: "Nháp", UNPAID: "Chờ thanh toán", PARTIALLY_PAID: "Thanh toán một phần", PAID: "Đã thanh toán",
};
export const STATUS_BADGE = { DRAFT: "pending", UNPAID: "warning", PARTIALLY_PAID: "info", PAID: "success" } as const;
export const METHOD_LABEL = { CASH: "Tiền mặt", BANK_TRANSFER: "Chuyển khoản" } as const;

// Cùng câu với backend (StatementService, PaymentMethodService).
export const NO_PERIOD = "Không có kỳ thanh toán nào cần lập bảng kê.";                 // UC-22 2.1
export const DUE_BEFORE_CREATED = "Hạn thanh toán không được trước ngày lập bảng kê."; // UC-22 4.1
export const DUE_BEFORE_SENT = "Hạn thanh toán không được trước ngày gửi bảng kê.";    // UC-22 4.3
export const DUE_REQUIRED = "Vui lòng chọn hạn thanh toán.";                          // đề xuất
export const MISSING = "Vui lòng nhập ngân hàng, số tài khoản và chủ tài khoản.";      // UC-22 5b.2.1
export const ACCOUNT_FORMAT = "Số tài khoản chỉ gồm 6 đến 19 chữ số.";                // đề xuất
export const DRAFT_NOTE = "Doanh nghiệp chưa thấy bảng kê này cho tới khi bạn gửi.";  // thiết kế 3.3

export const periodLabel = (start: string, end: string) => `${formatDate(start)} đến ${formatDate(end)}`;

/**
 * BR-22.5 phía giao diện: hạn không trống, không trước ngày lập (min) và, khi gửi, không trước hôm nay. Mốc trần do
 * backend kiểm (câu cần số ngày thanh toán của hợp đồng). Ngày dạng yyyy-MM-dd nên so chuỗi được.
 */
export function checkDue(due: string, min: string | null, today: string, sending: boolean): string | null {
  if (!due) return DUE_REQUIRED;
  if (min && due < min) return DUE_BEFORE_CREATED;
  if (sending && due < today) return DUE_BEFORE_SENT;
  return null;
}

/** Biểu mẫu phương thức thanh toán (UC-22 luồng 5b, BR-22.12). */
export const methodSchema = z.object({
  type: z.enum(["CASH", "BANK_TRANSFER"]),
  bankId: z.string(),
  accountNo: z.string(),
  accountHolder: z.string(),
}).superRefine((v, ctx) => {
  if (v.type === "CASH") return;
  if (!v.bankId || !v.accountNo.trim() || !v.accountHolder.trim()) {
    ctx.addIssue({ code: "custom", path: ["accountNo"], message: MISSING });
  } else if (!/^\d{6,19}$/.test(v.accountNo.trim())) {
    ctx.addIssue({ code: "custom", path: ["accountNo"], message: ACCOUNT_FORMAT });
  }
});
export type MethodFormValues = z.infer<typeof methodSchema>;
