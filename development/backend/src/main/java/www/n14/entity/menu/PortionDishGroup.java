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
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

/** Yêu cầu nhóm món trong phần: nhóm món, loại, số lượng chọn và các cơ cấu món (bảng nối portion_item). */
@Entity
@Table(name = "portion_dish_group")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PortionDishGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private DishGroupRole role;

    private Integer selectionQuantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "portion_id")
    private Portion portion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dish_category_id")
    private DishCategory dishCategory;

    /** portion_item không có cột thứ tự nên cơ cấu món sắp theo id. */
    @ManyToMany
    @JoinTable(name = "portion_item", joinColumns = @JoinColumn(name = "portion_dish_group_id"),
            inverseJoinColumns = @JoinColumn(name = "dish_structure_item_id"))
    @OrderBy("id")
    @BatchSize(size = 50)
    private List<DishStructureItem> items = new ArrayList<>();

    PortionDishGroup(Portion portion, DishCategory dishCategory, DishGroupRole role, int selectionQuantity,
            List<DishStructureItem> items) {
        this.portion = portion;
        this.dishCategory = dishCategory;
        this.role = role;
        this.selectionQuantity = selectionQuantity;
        this.items.addAll(items);
    }
}
