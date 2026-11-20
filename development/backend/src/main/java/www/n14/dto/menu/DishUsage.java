package www.n14.dto.menu;

import java.time.LocalDate;
import java.util.List;

/**
 * Chỗ đang dùng một món (BR-25.5, BR-25.7): ô thực đơn tuần từ một ngày và thực đơn phục vụ dùng món làm món
 * mặc định. UC-27, UC-29 dùng lại qua DishService.usageFrom.
 */
public record DishUsage(List<Cell> cells, List<DefaultDish> defaults) {

    public record Cell(LocalDate serviceDate, String mealTypeName, String packageCode, String structureItemName) {
    }

    public record DefaultDish(String servingMenuName, String packageCode, String structureItemName) {
    }
}
