package www.n14.entity.menu;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;
import www.n14.entity.supplier.Supplier;

/**
 * Món trong ngân hàng món của nhà cung cấp (UC-25); mã duy nhất trong một nhà cung cấp (BR-25.1). DynamicUpdate:
 * chỉ ghi cột đã đổi, để lần sửa thông tin chạy cùng lúc với lần tải ảnh không ghi đè image_file_key bằng khóa cũ.
 */
@DynamicUpdate
@Entity
@Table(name = "dish")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Dish {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String name;
    private String description;
    /** Khóa lưu trữ của FileStorage; null khi chưa có ảnh. */
    private String imageFileKey;

    @Enumerated(EnumType.STRING)
    private RecordStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    /** BR-25.2: một hoặc nhiều nhóm món; rỗng được khi nhà cung cấp đã xác nhận (luồng 4a). */
    @ManyToMany
    @JoinTable(name = "dish_dish_category", joinColumns = @JoinColumn(name = "dish_id"),
            inverseJoinColumns = @JoinColumn(name = "dish_category_id"))
    private Set<DishCategory> categories = new HashSet<>();

    public Dish(String code, String name, String description, Collection<DishCategory> categories, Supplier supplier) {
        this.code = code;
        this.status = RecordStatus.ACTIVE;
        this.supplier = supplier;
        update(name, description, categories);
    }

    /** Luồng 3a: mã không đổi sau khi tạo (thiết kế UC-25 mục 8). */
    public void update(String name, String description, Collection<DishCategory> categories) {
        this.name = name;
        this.description = description;
        this.categories.clear();
        this.categories.addAll(categories);
    }

    /** Thay ảnh; trả khóa ảnh cũ (null nếu chưa có) để xóa sau commit. */
    public String changeImage(String key) {
        String old = imageFileKey;
        this.imageFileKey = key;
        return old;
    }

    /** Luồng 3b: không gỡ món khỏi các ô đã điền (BR-25.5). */
    public void deactivate() {
        this.status = RecordStatus.INACTIVE;
    }

    public void activate() {
        this.status = RecordStatus.ACTIVE;
    }
}
