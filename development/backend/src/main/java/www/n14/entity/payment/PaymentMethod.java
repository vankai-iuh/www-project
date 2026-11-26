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
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.supplier.Supplier;

/** Phương thức thanh toán nhà cung cấp tự khai (UC-22 luồng 5b, BR-22.12, Q-87). Tiền mặt không có tài khoản. */
@Entity
@Table(name = "payment_method")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private PaymentMethodType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_id")
    private Bank bank;

    private String accountNo;
    private String accountHolder;

    @Enumerated(EnumType.STRING)
    private PaymentMethodStatus status;

    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    public PaymentMethod(Supplier supplier, Instant now) {
        this.supplier = supplier;
        this.status = PaymentMethodStatus.ACTIVE;
        this.createdAt = now;
    }

    public void edit(PaymentMethodType type, Bank bank, String accountNo, String accountHolder) {
        this.type = type;
        this.bank = type == PaymentMethodType.CASH ? null : bank;
        this.accountNo = type == PaymentMethodType.CASH ? null : accountNo;
        this.accountHolder = type == PaymentMethodType.CASH ? null : accountHolder;
    }

    public void setStatus(PaymentMethodStatus status) {
        this.status = status;
    }
}
