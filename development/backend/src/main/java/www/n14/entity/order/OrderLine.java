package www.n14.entity.order;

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
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Dòng đơn lưu bản sao lúc chốt: mã gói, tên gói, tên phần, mã món, tên món, đơn giá (BR-34.8, Q-81). */
@Entity
@Table(name = "order_line")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private OrderLineType lineType;

    private String packageCode;
    private String packageName;
    private String portionName;
    private String dishCode;
    private String dishName;
    private BigDecimal unitPrice;
    private int orderedQty;
    private Integer deliveredQty;
    private Integer acceptedQty;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meal_order_id")
    private MealOrder mealOrder;

    OrderLine(MealOrder mealOrder, OrderLineType lineType, String packageCode, String packageName, String portionName,
            String dishCode, String dishName, BigDecimal unitPrice, int orderedQty) {
        this.mealOrder = mealOrder;
        this.lineType = lineType;
        this.packageCode = packageCode;
        this.packageName = packageName;
        this.portionName = portionName;
        this.dishCode = dishCode;
        this.dishName = dishName;
        this.unitPrice = unitPrice;
        this.orderedQty = orderedQty;
    }

    void setDeliveredQty(Integer deliveredQty) {
        this.deliveredQty = deliveredQty;
    }

    void setAcceptedQty(Integer acceptedQty) {
        this.acceptedQty = acceptedQty;
    }
}
