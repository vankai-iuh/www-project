package www.n14.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import www.n14.dto.order.EmployeeMenu.BookingView;
import www.n14.entity.order.RegistrationStatus;

/** Yêu cầu và phản hồi đặt, đổi, hủy lượt đặt (UC-32; thiết kế đợt 7 mục 10.2). */
public final class BookingResults {

    private BookingResults() {}

    public record BookingRequest(@NotNull Long shiftDayId, @NotNull Long servingMenuId, @NotBlank String portionName,
            @Size(max = 50) List<Long> dishIds) {}

    public record BookingResult(BookingView booking, String message) {}

    /** BR-32.14: một dòng "Suất đã đặt" của nhân viên, không kèm giá (BR-32.2). */
    public record MyBooking(Long id, LocalDate serviceDate, String weekday, String mealTypeName, String supplierName,
            RegistrationStatus status, String packageName, String portionName, List<String> dishes) {}
}
