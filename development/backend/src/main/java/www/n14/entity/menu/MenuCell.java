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

/** Một ô của thực đơn tuần: (thực đơn phục vụ, cơ cấu món) trong một ngày của ca; dòng nhận diện bằng (mã gói, cơ cấu món). */
@Entity
@Table(name = "menu_cell")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MenuCell {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String packageCode;
    /** Tác vụ mở ca ẩn dòng còn trống không có món mặc định (BR-29.9, đợt 7). */
    private boolean hidden;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shift_day_id")
    private ShiftDay shiftDay;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "serving_menu_id")
    private ServingMenu servingMenu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dish_structure_item_id")
    private DishStructureItem structureItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dish_id")
    private Dish dish;

    public MenuCell(ShiftDay shiftDay, ServingMenu servingMenu, DishStructureItem structureItem, Dish dish) {
        this.shiftDay = shiftDay;
        this.servingMenu = servingMenu;
        this.packageCode = servingMenu.getPackageCode();
        this.structureItem = structureItem;
        this.dish = dish;
    }

    public void setDish(Dish dish) {
        this.dish = dish;
    }

    /** BR-29.9: ô còn trống lúc mở ca mà không có món mặc định thì dòng bị ẩn trong ngày đó. */
    public void hide() {
        this.hidden = true;
    }
}
