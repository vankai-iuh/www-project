package www.n14.entity.menu;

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
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.supplier.Supplier;

/** Nhóm món của nhà cung cấp (BR-25.6); chỉ có tên, tên duy nhất trong một nhà cung cấp (Q-91). */
@Entity
@Table(name = "dish_category")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DishCategory {

    /** Bộ mặc định khởi tạo khi nhà cung cấp được tạo (BR-25.6). */
    private static final List<String> DEFAULTS = List.of(
            "Món mặn", "Món chay", "Cơm", "Canh", "Canh chay", "Xào", "Xào chay", "Tráng miệng");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private RecordStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    private DishCategory(String name, Supplier supplier) {
        this.name = name;
        this.status = RecordStatus.ACTIVE;
        this.supplier = supplier;
    }

    public static List<DishCategory> defaults(Supplier supplier) {
        return DEFAULTS.stream().map(name -> new DishCategory(name, supplier)).toList();
    }

    /** UC-25 luồng 3e: nhóm mới ở trạng thái ACTIVE. */
    public static DishCategory create(String name, Supplier supplier) {
        return new DishCategory(name, supplier);
    }

    /** Luồng 3e: sửa tên; cơ cấu và thực đơn tham chiếu nhóm theo id nên không đổi. */
    public void rename(String name) {
        this.name = name;
    }

    /** BR-25.6: chỉ chặn dùng mới; món, gói, thực đơn đang dùng nhóm giữ nguyên. */
    public void deactivate() {
        this.status = RecordStatus.INACTIVE;
    }

    public void activate() {
        this.status = RecordStatus.ACTIVE;
    }
}
