package www.n14.dto.order;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import www.n14.entity.menu.DishGroupRole;
import www.n14.entity.order.RegistrationStatus;

/** UC-32 bước 2, 4: thực đơn của nhân viên trong 7 ngày, không có trường giá (BR-32.2; thiết kế đợt 7 mục 10.2). */
public record EmployeeMenu(LocalDate from, LocalDate to, List<MenuDay> days) {

    public record MenuDay(LocalDate date, String weekday, List<MenuShift> shifts) {}

    /** state: NOT_OPEN, OPEN, CLOSED (mục 3.2). */
    public record MenuShift(Long shiftDayId, String mealTypeName, String supplierName, String deliveryAddress,
            Instant openAt, Instant closeAt, String state, BookingView booking, List<MenuPackage> menus) {}

    public record MenuPackage(Long servingMenuId, String packageName, List<MenuPortion> portions) {}

    /** selectable: phần còn ít nhất một nhóm Món chính có món (Q-74). */
    public record MenuPortion(String name, boolean selectable, List<MenuGroup> groups) {}

    /** choose: số lượng chọn trong ngày; fixed: nhóm đi kèm (mục 2.3). */
    public record MenuGroup(String categoryName, DishGroupRole role, int choose, boolean fixed, List<DishRef> dishes) {}

    public record DishRef(Long id, String name, boolean hasImage) {}

    public record BookingView(Long id, RegistrationStatus status, Long servingMenuId, String packageName,
            String portionName, List<DishRef> dishes) {}
}
