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
import www.n14.entity.contract.Contract;
import www.n14.entity.supplier.Supplier;

/**
 * Bảng kê (UC-22, Q-94): nhà cung cấp lập ở DRAFT, gửi thì có số và chuyển UNPAID; chu kỳ Ngày do hệ thống lập và gửi
 * luôn (createdBy, sentBy trống). Service kiểm trạng thái và hạn; entity chỉ ghi.
 */
@Entity
@Table(name = "statement")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Statement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String statementNo;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    private StatementStatus status;

    private boolean overdue;
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private UserAccount createdBy;

    private Instant sentAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sent_by_id")
    private UserAccount sentBy;

    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id")
    private Contract contract;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    public Statement(Contract contract, LocalDate periodStart, LocalDate periodEnd, BigDecimal totalAmount,
            LocalDate dueDate, UserAccount createdBy, Instant now) {
        this.contract = contract;
        this.supplier = contract.getPartnership().getSupplier();
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.totalAmount = totalAmount;
        this.paidAmount = BigDecimal.ZERO;
        this.dueDate = dueDate;
        this.status = StatementStatus.DRAFT;
        this.createdBy = createdBy;
        this.createdAt = now;
    }

    public void changeDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    /** Bước 4: cấp số, chuyển UNPAID; sentBy trống là hệ thống (luồng 1a). */
    public void send(String statementNo, UserAccount by, Instant now) {
        this.statementNo = statementNo;
        this.sentBy = by;
        this.sentAt = now;
        settle(BigDecimal.ZERO);
    }

    /** BR-22.7: đã thu là tổng lần thu RECORDED; thu đủ thì PAID và bỏ cờ quá hạn; bảng kê 0đ là đã thu đủ. */
    public void settle(BigDecimal paid) {
        this.paidAmount = paid;
        if (paid.compareTo(totalAmount) >= 0) {
            this.status = StatementStatus.PAID;
            this.overdue = false;
        } else {
            this.status = paid.signum() == 0 ? StatementStatus.UNPAID : StatementStatus.PARTIALLY_PAID;
        }
    }

    public void markOverdue() {
        this.overdue = true;
    }

    public BigDecimal remaining() {
        return totalAmount.subtract(paidAmount);
    }
}
