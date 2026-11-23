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
import www.n14.entity.menu.MealPackage;
import www.n14.entity.supplier.Supplier;

/** Một gói trong bảng giá mẫu của nhà cung cấp kèm giá mẫu (BR-16.10). */
@Entity
@Table(name = "template_price_item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TemplatePriceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    private BigDecimal samplePrice;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meal_package_id")
    private MealPackage mealPackage;

    public TemplatePriceItem(Supplier supplier, MealPackage mealPackage, BigDecimal samplePrice) {
        this.supplier = supplier;
        this.mealPackage = mealPackage;
        this.samplePrice = samplePrice;
    }
}
