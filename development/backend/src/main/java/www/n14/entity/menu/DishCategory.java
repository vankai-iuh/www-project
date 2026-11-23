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

/** Nhóm món của nhà cung cấp (BR-25.6); mã duy nhất trong một nhà cung cấp. */
@Entity
@Table(name = "dish_category")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DishCategory {

    /** Bộ mặc định khởi tạo khi nhà cung cấp được tạo (BR-25.6): mã, tên. */
    private static final List<List<String>> DEFAULTS = List.of(
            List.of("MM", "Món mặn"), List.of("MCHAY", "Món chay"), List.of("COM", "Cơm"),
            List.of("MCANH", "Canh"), List.of("CANHCHAY", "Canh chay"), List.of("MX", "Xào"),
            List.of("XAOCHAY", "Xào chay"), List.of("TM", "Tráng miệng"));

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String name;

    @Enumerated(EnumType.STRING)
    private RecordStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    private DishCategory(String code, String name, Supplier supplier) {
        this.code = code;
        this.name = name;
        this.status = RecordStatus.ACTIVE;
        this.supplier = supplier;
    }

    public static List<DishCategory> defaults(Supplier supplier) {
        return DEFAULTS.stream().map(d -> new DishCategory(d.get(0), d.get(1), supplier)).toList();
    }

    /** UC-25 luồng 3e: nhóm mới ở trạng thái ACTIVE; mã đã chuẩn hóa ở DTO. */
    public static DishCategory create(String code, String name, Supplier supplier) {
        return new DishCategory(code, name, supplier);
    }

    /** Luồng 3e chỉ cho sửa tên; mã giữ nguyên để cơ cấu và thực đơn đang dùng không đổi. */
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
