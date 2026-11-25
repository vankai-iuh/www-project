import { z } from "zod";
import { formatDate } from "@/lib/format";
import type { PaymentMethod } from "./api/payment-methods";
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

export const PAYMENT_STATUS_LABEL = { PENDING: "Chờ xác nhận", RECORDED: "Đã thu", VOIDED: "Đã hủy" } as const;
export const PAYMENT_STATUS_BADGE = { PENDING: "warning", RECORDED: "success", VOIDED: "pending" } as const;
export const NO_METHOD = "Nhà cung cấp chưa khai phương thức thanh toán.";             // UC-22 6.1
export const REF_REQUIRED = "Vui lòng nhập mã giao dịch.";                           // đề xuất
export const VOID_REASON = "Vui lòng nhập lý do hủy lần thu.";                       // UC-22 10a.2.1
export const QR_HINT = "Quét mã bằng ứng dụng ngân hàng. Nhà cung cấp sẽ xác nhận khi nhận được tiền."; // thiết kế 5.1
export const amountError = (remaining: string) => `Số tiền ghi nhận không hợp lệ. Số còn phải thu là ${remaining}.`; // UC-22 10.1

/** BR-22.7, bước 9: số tiền nguyên lớn hơn 0 và không vượt số còn phải thu; Chuyển khoản cần mã giao dịch. */
export function checkRecord(amount: number, remaining: number, transfer: boolean, ref: string, formatted: string): string | null {
  if (!Number.isInteger(amount) || amount <= 0 || amount > remaining) return amountError(formatted);
  if (transfer && !ref.trim()) return REF_REQUIRED;
  return null;
}

export const methodLabel = (m: PaymentMethod) =>
  m.type === "CASH" ? METHOD_LABEL.CASH : `${m.bank?.shortName} · ${m.accountNo}`;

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
