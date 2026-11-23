package www.n14.entity.contract;

import jakarta.persistence.Entity;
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
import lombok.Setter;

/** Gói trong một phiên bản bảng giá: đơn giá; cơ cấu nằm ở bản chép MealPackage trỏ tới dòng này (Q-84). */
@Entity
@Table(name = "price_list_package")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PriceListPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Bản nháp cho phép trống (BR-16.3); gửi thì phải lớn hơn 0. */
    @Setter
    private BigDecimal unitPrice;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "price_list_version_id")
    private PriceListVersion priceListVersion;

    public PriceListPackage(PriceListVersion priceListVersion, BigDecimal unitPrice) {
        this.priceListVersion = priceListVersion;
        this.unitPrice = unitPrice;
    }
}
