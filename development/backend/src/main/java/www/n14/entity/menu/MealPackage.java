package www.n14.entity.menu;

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
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import www.n14.entity.contract.PriceListPackage;
import www.n14.entity.supplier.Supplier;

/**
 * Gói suất mẫu của nhà cung cấp (UC-28): mã, tên và cơ cấu suất. Bản chép trong bảng giá (UC-16) dùng chung bảng,
 * không có supplier_id. Xóa chỉ ghi deletedAt để giữ mã (BR-28.7).
 */
@Entity
@Table(name = "meal_package")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MealPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String name;

    @Enumerated(EnumType.STRING)
    private RecordStatus status;

    private Instant deletedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    /** Chỉ bản chép trong phiên bản bảng giá có giá trị (Q-84); gói mẫu để trống. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "price_list_package_id")
    private PriceListPackage priceListPackage;

    /** Thứ tự nhập = id tăng dần (thiết kế UC-28 mục 8.7). */
    @OneToMany(mappedBy = "mealPackage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    @BatchSize(size = 50)
    private List<Portion> portions = new ArrayList<>();

    public MealPackage(String code, String name, Supplier supplier) {
        this.code = code;
        this.name = name;
        this.status = RecordStatus.ACTIVE;
        this.supplier = supplier;
    }

    /** Bản chép sâu của một gói (mã, tên, phần, nhóm, cơ cấu món) gắn vào gói trong phiên bản (BR-16.12). */
    public static MealPackage copyOf(MealPackage source, PriceListPackage item) {
        MealPackage copy = new MealPackage(source.code, source.name, null);
        copy.priceListPackage = item;
        for (Portion o : source.portions) {
            Portion portion = copy.addPortion(o.getName());
            for (PortionDishGroup g : o.getGroups()) {
                portion.addGroup(g.getDishCategory(), g.getRole(), g.getSelectionQuantity(), g.getItems());
            }
        }
        return copy;
    }

    public void rename(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public Portion addPortion(String name) {
        Portion p = new Portion(this, name);
        portions.add(p);
        return p;
    }

    /** Xóa gói: ẩn khỏi mọi danh sách, xóa cây cơ cấu, giữ dòng gói. */
    public void delete(Instant now) {
        this.deletedAt = now;
        portions.clear();
    }

    public void deactivate() {
        this.status = RecordStatus.INACTIVE;
    }

    public void activate() {
        this.status = RecordStatus.ACTIVE;
    }
}
