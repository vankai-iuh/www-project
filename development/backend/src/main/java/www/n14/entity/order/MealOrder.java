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
import www.n14.entity.contract.Contract;
import www.n14.entity.contract.DeliveryAddress;
import www.n14.entity.menu.ShiftDay;

/**
 * Đơn hàng của một ngày của ca (UC-34): mã &lt;số hợp đồng&gt;-&lt;yyyyMMdd&gt;-&lt;nn&gt; (BR-34.9, Q-92), bản sao giao hàng lúc
 * chốt (BR-34.6). Các cột giao nhận của UC-37, UC-38 có trong V18, ánh xạ ở lượt 7c.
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

    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id")
    private Contract contract;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shift_day_id")
    private ShiftDay shiftDay;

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
