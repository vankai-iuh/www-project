package www.n14.entity.menu;

import jakarta.persistence.Entity;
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

/** Món mặc định của một cơ cấu món trong thực đơn phục vụ (BR-27.5); Association Class của Class Diagram. */
@Entity
@Table(name = "default_dish")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DefaultDish {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "serving_menu_id")
    private ServingMenu servingMenu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dish_structure_item_id")
    private DishStructureItem structureItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dish_id")
    private Dish dish;

    public DefaultDish(ServingMenu servingMenu, DishStructureItem structureItem, Dish dish) {
        this.servingMenu = servingMenu;
        this.structureItem = structureItem;
        this.dish = dish;
    }
}
