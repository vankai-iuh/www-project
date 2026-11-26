package www.n14.entity.payment;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.account.UserAccount;

/**
 * Phiếu thanh toán (lần thu) của một bảng kê (UC-22 bước 7 đến 10, BR-22.7, BR-22.14): doanh nghiệp tạo ở PENDING,
 * nhà cung cấp xác nhận thì RECORDED, ghi nhầm thì hủy sang VOIDED. Service kiểm trạng thái và số liệu; entity chỉ ghi.
 */
@Entity
@Table(name = "payment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private BigDecimal requestedAmount;
    private BigDecimal amount;
    private LocalDate paidDate;
    private String transactionRef;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @Enumerated(EnumType.STRING)
    private PaymentSource source;

    private String voidReason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "statement_id")
    private Statement statement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_method_id")
    private PaymentMethod method;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "received_method_id")
    private PaymentMethod receivedMethod;

    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private UserAccount createdBy;

    private Instant recordedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by_id")
    private UserAccount recordedBy;

    private Instant voidedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voided_by_id")
    private UserAccount voidedBy;

    @Version
    private long version;

    public Payment(Statement statement, PaymentMethod method, String code, BigDecimal requestedAmount, UserAccount by,
            Instant now) {
        this.statement = statement;
        this.method = method;
        this.code = code;
        this.requestedAmount = requestedAmount;
        this.status = PaymentStatus.PENDING;
        this.createdBy = by;
        this.createdAt = now;
    }

    public void record(BigDecimal amount, LocalDate paidDate, PaymentMethod receivedMethod, String transactionRef,
            PaymentSource source, UserAccount by, Instant now) {
        this.amount = amount;
        this.paidDate = paidDate;
        this.receivedMethod = receivedMethod;
        this.transactionRef = transactionRef;
        this.source = source;
        this.recordedBy = by;
        this.recordedAt = now;
        this.status = PaymentStatus.RECORDED;
    }

    public void voidWith(String reason, UserAccount by, Instant now) {
        this.voidReason = reason;
        this.voidedBy = by;
        this.voidedAt = now;
        this.status = PaymentStatus.VOIDED;
    }

    /** BR-22.8, Q-94: lần thu có ngày nhận sau hạn thanh toán của bảng kê. */
    public boolean late() {
        return paidDate != null && paidDate.isAfter(statement.getDueDate());
    }
}
