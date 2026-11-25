package www.n14.dto.payment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import www.n14.entity.payment.PaymentMethodStatus;
import www.n14.entity.payment.PaymentMethodType;

/** UC-22 luồng 5b (thiết kế đợt 8 mục 2, 11.2, 11.4). */
public final class PaymentMethodViews {

    private PaymentMethodViews() {}

    public record BankView(Long id, String bin, String shortName, String name) {}

    /** used: đã có phiếu trỏ tới, chỉ ngưng dùng hoặc dùng lại (BR-22.12). */
    public record PaymentMethodView(Long id, PaymentMethodType type, BankView bank, String accountNo, String accountHolder,
            PaymentMethodStatus status, boolean used) {}

    public record PaymentMethodRequest(@NotNull PaymentMethodType type, Long bankId, @Size(max = 30) String accountNo,
            @Size(max = 100) String accountHolder) {}

    public record PaymentMethodResult(PaymentMethodView method, String message) {}
}
