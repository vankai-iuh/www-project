package www.n14.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import www.n14.entity.contract.BillingCycle;
import www.n14.entity.order.OrderCompletedBy;
import www.n14.entity.order.OrderStatus;

/** Đơn hàng, phiếu giao nhận và yêu cầu giao nhận (UC-37, UC-38; thiết kế đợt 7 mục 10.3, 10.4). */
public final class OrderViews {

    private OrderViews() {}

    /** Số dòng suất tối đa của một đơn khi giao, nhận (giao diện gửi đủ mọi dòng). */
    static final int MAX_LINES = 500;

    public record OrderRow(Long id, String orderCode, LocalDate serviceDate, String mealTypeName, String companyName,
            String supplierName, String deliveryAddress, Instant expectedDeliveryAt, int totalPortions,
            OrderStatus status) {}

    public record SupplierOrders(List<OrderRow> orders, List<OrderRow> overdue) {}

    public record DishCount(String dishCode, String dishName, int qty) {}

    public record PortionLine(Long lineId, String packageCode, String packageName, String portionName, int orderedQty,
            Integer deliveredQty, Integer acceptedQty, BigDecimal unitPrice, List<DishCount> dishes) {}

    /** completeAfter: thời điểm nhà cung cấp được đánh dấu hoàn thành (BR-37.5); awaitingPayment: BR-37.7; statementId: UC-22. */
    public record OrderDetail(Long id, String orderCode, LocalDate serviceDate, String mealTypeName, String companyName,
            String supplierName, String deliveryAddress, Instant expectedDeliveryAt, int totalPortions,
            OrderStatus status, String receiverName, String receiverPhone, String deliveryInstruction,
            Instant dispatchedAt, Instant deliveredAt, boolean deliveredTimeByCompany, Instant completedAt,
            OrderCompletedBy completedBy, String confirmedByName, String deliveryNote, String receiptNote,
            BillingCycle billingCycle, boolean awaitingPayment, BigDecimal totalAmount, Instant completeAfter,
            List<PortionLine> portions, Long statementId) {}

    public record OrderResult(OrderDetail order, String message) {}

    /** BR-38.7: một nhân viên đã đặt trong đơn (chỉ Admin doanh nghiệp xem). */
    public record OrderRegistration(String employeeCode, String fullName, String departmentName, String packageCode,
            String packageName, String portionName, List<String> dishes) {}

    public record DeliverLine(@NotNull Long lineId, @NotNull @Min(0) Integer deliveredQty) {}

    public record DeliverRequest(@Size(max = MAX_LINES) List<@Valid @NotNull DeliverLine> lines, @Size(max = 1000) String note) {}

    public record ReceiveLine(@NotNull Long lineId, @NotNull @Min(0) Integer acceptedQty) {}

    public record ReceiveRequest(@Size(max = MAX_LINES) List<@Valid @NotNull ReceiveLine> lines, @Size(max = 1000) String note) {}
}
