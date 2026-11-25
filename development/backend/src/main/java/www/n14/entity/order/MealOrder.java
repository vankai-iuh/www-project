package www.n14.entity.order;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.Map;
import www.n14.entity.account.UserAccount;
import www.n14.entity.contract.Contract;
import www.n14.entity.contract.DeliveryAddress;
import www.n14.entity.menu.ShiftDay;
import www.n14.entity.payment.Statement;

/**
 * Đơn hàng của một ngày của ca (UC-34): mã &lt;số hợp đồng&gt;-&lt;yyyyMMdd&gt;-&lt;nn&gt; (BR-34.9, Q-92), bản sao giao hàng lúc
 * chốt (BR-34.6). Giao nhận theo UC-37, UC-38: service kiểm trạng thái và số liệu, entity chỉ ghi.
 */
@Entity
@Table(name = "meal_order")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MealOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderCode;
    private LocalDate serviceDate;
    private int seqNo;

    @Enumerated(EnumType.STRING)
    private OrderType type;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private String deliveryAddressSnapshot;
    private String receiverName;
    private String receiverPhone;
    private String deliveryInstruction;
    private Instant expectedDeliveryAt;
    private BigDecimal totalAmount;
    private Instant dispatchedAt;
    private Instant deliveredAt;
    private Boolean deliveredTimeByCompany;
    private Instant completedAt;
    private String deliveryNote;
    private String receiptNote;

    @Enumerated(EnumType.STRING)
    @jakarta.persistence.Column(name = "completed_by_type")
    private OrderCompletedBy completedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "confirmed_by_id")
    private UserAccount confirmedBy;

    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id")
    private Contract contract;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shift_day_id")
    private ShiftDay shiftDay;

    /** UC-22: bảng kê chứa đơn; mỗi đơn chỉ thuộc một bảng kê (BR-22.9). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "statement_id")
    private Statement statement;

    @OneToMany(mappedBy = "mealOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<OrderLine> lines = new ArrayList<>();

    /** Đơn thường CLOSED của một ngày của ca; seqNo đếm theo hợp đồng và ngày phục vụ. */
    public MealOrder(ShiftDay day, Contract contract, int seqNo, String deliveryAddressText) {
        this.shiftDay = day;
        this.contract = contract;
        this.serviceDate = day.getServiceDate();
        this.seqNo = seqNo;
        this.orderCode = "%s-%s-%02d".formatted(contract.getContractNo(),
                serviceDate.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE), seqNo);
        this.type = OrderType.REGULAR;
        this.status = OrderStatus.CLOSED;
        DeliveryAddress d = contract.getDelivery();
        this.deliveryAddressSnapshot = deliveryAddressText;
        this.receiverName = d == null ? null : d.getReceiverName();
        this.receiverPhone = d == null ? null : d.getReceiverPhone();
        this.deliveryInstruction = d == null ? null : d.getNote();
        this.expectedDeliveryAt = day.getDeliveryAt();
    }

    /** Dòng suất (theo gói và phần) mang đơn giá, số giao, số nhận. */
    public List<OrderLine> portionLines() {
        return lines.stream().filter(l -> l.getLineType() == OrderLineType.PORTION).toList();
    }

    public int totalPortions() {
        return portionLines().stream().mapToInt(OrderLine::getOrderedQty).sum();
    }

    /** UC-37 bước 4. */
    public void dispatch(Instant now) {
        this.status = OrderStatus.DELIVERING;
        this.dispatchedAt = now;
    }

    /** UC-37 bước 6: số giao theo id dòng suất, đủ mọi dòng. */
    public void deliver(Map<Long, Integer> delivered, String note, Instant now, boolean byCompany) {
        portionLines().forEach(l -> l.setDeliveredQty(delivered.get(l.getId())));
        this.deliveryNote = note;
        this.deliveredAt = now;
        this.deliveredTimeByCompany = byCompany;
        this.status = OrderStatus.DELIVERED;
    }

    /** UC-37 luồng 3a, UC-38 bước 4, 5: số nhận theo id dòng suất; giá trị đơn bằng số nhận nhân đơn giá (BR-38.4). */
    public void complete(OrderCompletedBy by, UserAccount confirmedBy, Map<Long, Integer> accepted, String note,
            Instant now) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderLine l : portionLines()) {
            l.setAcceptedQty(accepted.get(l.getId()));
            total = total.add(l.getUnitPrice().multiply(BigDecimal.valueOf(l.getAcceptedQty())));
        }
        this.totalAmount = total;
        this.completedBy = by;
        this.confirmedBy = confirmedBy;
        this.receiptNote = note;
        this.completedAt = now;
        this.status = OrderStatus.COMPLETED;
    }

    public void assignTo(Statement statement) {
        this.statement = statement;
    }

    public int acceptedPortions() {
        return portionLines().stream().mapToInt(l -> l.getAcceptedQty() == null ? 0 : l.getAcceptedQty()).sum();
    }

    public OrderLine addLine(OrderLineType type, String packageCode, String packageName, String portionName,
            String dishCode, String dishName, BigDecimal unitPrice, int qty) {
        OrderLine line = new OrderLine(this, type, packageCode, packageName, portionName, dishCode, dishName, unitPrice, qty);
        lines.add(line);
        if (unitPrice != null) {
            totalAmount = (totalAmount == null ? BigDecimal.ZERO : totalAmount).add(unitPrice.multiply(BigDecimal.valueOf(qty)));
        }
        return line;
    }
}
