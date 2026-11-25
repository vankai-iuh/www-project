package www.n14.dto.payment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import www.n14.dto.payment.PaymentMethodViews.PaymentMethodView;
import www.n14.entity.payment.PaymentMethodType;
import www.n14.entity.payment.PaymentSource;
import www.n14.entity.payment.PaymentStatus;

/** UC-22 phiếu thanh toán, VietQR, sổ đối soát (thiết kế đợt 8 mục 5, 7, 11.2 đến 11.4). */
public final class PaymentViews {

    private PaymentViews() {}

    /** late: ngày nhận sau hạn thanh toán của bảng kê (BR-22.8, Q-94). */
    public record PaymentView(Long id, String code, PaymentStatus status, PaymentSource source, boolean late,
            BigDecimal requestedAmount, PaymentMethodView method, BigDecimal amount, LocalDate paidDate,
            PaymentMethodView receivedMethod, String transactionRef, String voidReason, Instant createdAt,
            String createdByName, Instant recordedAt, String recordedByName, Instant voidedAt, String voidedByName) {}

    /** qrPayload trống với Tiền mặt; simulationEnabled: chế độ demo, phiếu Chuyển khoản còn chờ (BR-22.17). */
    public record PaymentInstruction(Long paymentId, String code, PaymentStatus status, BigDecimal amount,
            PaymentMethodType methodType, String bankShortName, String bankBin, String accountNo, String accountHolder,
            String transferContent, String qrPayload, boolean simulationEnabled) {}

    public record PaymentCreated(PaymentInstruction payment, String message) {}

    public record CreatePaymentRequest(@NotNull Long methodId) {}

    public record RecordRequest(@NotNull BigDecimal amount, @NotNull LocalDate paidDate, @NotNull Long methodId,
            @Size(max = 100) String transactionRef) {}

    public record VoidRequest(@Size(max = 1000) String reason) {}

    public record LedgerDay(LocalDate serviceDate, int orderedQty, int deliveredQty, int acceptedQty, BigDecimal amount,
            BigDecimal received, BigDecimal outstanding) {}

    /** totals: cộng trong khoảng ngày; outstanding của totals là còn nợ lũy kế tới hết ngày to. */
    public record Ledger(Long contractId, String contractNo, LocalDate from, LocalDate to, List<LedgerDay> days,
            LedgerDay totals) {}
}
