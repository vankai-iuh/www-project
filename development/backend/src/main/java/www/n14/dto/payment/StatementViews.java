package www.n14.dto.payment;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import www.n14.entity.contract.BillingCycle;
import www.n14.dto.payment.PaymentMethodViews.PaymentMethodView;
import www.n14.dto.payment.PaymentViews.PaymentView;
import www.n14.entity.payment.StatementStatus;

/** UC-22 bảng kê (thiết kế đợt 8 mục 3, 4, 11.2 đến 11.4). statementNo trống khi bảng kê còn nháp. */
public final class StatementViews {

    private StatementViews() {}

    public record BillablePeriod(LocalDate periodStart, LocalDate periodEnd, int orderCount, BigDecimal totalAmount) {}

    public record PendingPeriod(Long contractId, String contractNo, String partnerName, LocalDate periodStart,
            LocalDate periodEnd, int orderCount, BigDecimal totalAmount) {}

    public record StatementRow(Long id, String statementNo, String partnerName, Long contractId, String contractNo,
            LocalDate periodStart, LocalDate periodEnd, BigDecimal totalAmount, BigDecimal paidAmount,
            BigDecimal remainingAmount, LocalDate dueDate, StatementStatus status, boolean overdue) {}

    public record PendingStatements(List<PendingPeriod> periods, List<StatementRow> drafts) {}

    /** Một dòng theo đơn và gói: số suất là số nhận (BR-38.4). */
    public record StatementLine(LocalDate serviceDate, Long orderId, String orderCode, String mealTypeName,
            String packageCode, String packageName, int acceptedQty, BigDecimal unitPrice, BigDecimal amount) {}

    /**
     * dueDateMin, dueDateMax: khoảng hạn hợp lệ khi còn nháp (BR-22.5), trống khi đã gửi. activeMethods: phương thức
     * đang dùng của nhà cung cấp, chỉ trả cho doanh nghiệp (BR-22.13); pendingPaymentId: phiếu đang chờ (BR-22.14).
     */
    public record StatementDetail(StatementRow summary, BillingCycle billingCycle, Instant createdAt, String createdByName,
            Instant sentAt, String sentByName, LocalDate dueDateMin, LocalDate dueDateMax, List<StatementLine> lines,
            List<PaymentView> payments, List<PaymentMethodView> activeMethods, Long pendingPaymentId) {}

    public record StatementResult(StatementDetail statement, String message) {}

    public record CreateStatementRequest(@NotNull LocalDate periodStart) {}

    public record DueDateRequest(@NotNull LocalDate dueDate) {}
}
