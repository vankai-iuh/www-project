package www.n14.entity.menu;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

/** Cơ cấu phần của gói suất (vd Phần mặn). */
@Entity
@Table(name = "portion")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Portion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meal_package_id")
    private MealPackage mealPackage;

    @OneToMany(mappedBy = "portion", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    @BatchSize(size = 50)
    private List<PortionDishGroup> groups = new ArrayList<>();

    Portion(MealPackage mealPackage, String name) {
        this.mealPackage = mealPackage;
        this.name = name;
    }

    public void addGroup(DishCategory category, DishGroupRole role, int selectionQuantity,
            List<DishStructureItem> items) {
        groups.add(new PortionDishGroup(this, category, role, selectionQuantity, items));
    }
}
