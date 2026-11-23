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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Mục trong danh mục cơ cấu món (BR-28.9), thuộc đúng một nhóm món; nhà cung cấp sở hữu lấy qua nhóm món
 * (bảng không có supplier_id).
 */
@Entity
@Table(name = "dish_structure_item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DishStructureItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String displayName;

    @Enumerated(EnumType.STRING)
    private RecordStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dish_category_id")
    private DishCategory dishCategory;

    public DishStructureItem(DishCategory dishCategory, String displayName) {
        this.dishCategory = dishCategory;
        this.displayName = displayName;
        this.status = RecordStatus.ACTIVE;
    }

    /** Đổi tên không ảnh hưởng việc khớp dòng (BR-28.9). */
    public void rename(String displayName) {
        this.displayName = displayName;
    }

    public void deactivate() {
        this.status = RecordStatus.INACTIVE;
    }

    public void activate() {
        this.status = RecordStatus.ACTIVE;
    }
}
