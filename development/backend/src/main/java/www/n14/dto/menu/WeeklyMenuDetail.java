package www.n14.dto.menu;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import www.n14.entity.menu.DishGroupRole;
import www.n14.entity.menu.WeeklyMenuStatus;

/** UC-29 bước 3: lưới tuần theo ngày, ca, thực đơn phục vụ, phần, nhóm món, ô (thiết kế đợt 6 mục 10.4). */
public record WeeklyMenuDetail(Long id, Long contractId, String contractNo, String companyName, LocalDate weekStart,
        int weekNo, int weekYear, WeeklyMenuStatus status, Instant publishedAt, int emptyCount, List<WeekDay> days,
        Map<Long, List<StructurePortion.DishOption>> dishOptions) {

    public record WeekDay(LocalDate date, String weekday, int emptyCount, List<DayShift> shifts) {}

    /** locked: đã tới giờ mở đặt món, ô không sửa được (BR-29.6). */
    public record DayShift(Long shiftDayId, String mealTypeName, Instant openAt, Instant closeAt, Instant deliveryAt,
            boolean locked, List<DayMenu> menus) {}

    public record DayMenu(Long servingMenuId, String servingMenuName, String packageCode, List<DayPortion> portions) {}

    public record DayPortion(String name, List<DayGroup> groups) {}

    public record DayGroup(Long categoryId, String categoryName, DishGroupRole role, int selectionQuantity,
            List<CellView> cells) {}

    public record CellView(Long id, Long structureItemId, String displayName, Long dishId, String dishName) {}
}
