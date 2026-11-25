package www.n14.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import www.n14.dto.order.EmployeeMenu.BookingView;

/** Yêu cầu và phản hồi đặt, đổi, hủy lượt đặt (UC-32; thiết kế đợt 7 mục 10.2). */
public final class BookingResults {

    private BookingResults() {}

    public record BookingRequest(@NotNull Long shiftDayId, @NotNull Long servingMenuId, @NotBlank String portionName,
            @Size(max = 50) List<Long> dishIds) {}

    public record BookingResult(BookingView booking, String message) {}
}
