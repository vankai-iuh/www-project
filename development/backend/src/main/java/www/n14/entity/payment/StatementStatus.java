package www.n14.entity.payment;

/** UC-22 Các trạng thái (bảng kê); DRAFT theo Q-94, quá hạn là cờ riêng (BR-22.8). */
public enum StatementStatus {
    DRAFT, UNPAID, PARTIALLY_PAID, PAID
}
