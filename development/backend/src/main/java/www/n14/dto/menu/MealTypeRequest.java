package www.n14.dto.menu;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public record MealTypeRequest(
        @NotBlank(message = "Vui lòng nhập tên loại bữa.") String name,
        @NotNull(message = "Vui lòng nhập giờ mở đặt món.") LocalTime defaultOpenTime,
        @NotNull(message = "Vui lòng nhập giờ đóng đặt món.") LocalTime defaultCloseTime,
        @NotNull(message = "Vui lòng nhập giờ giao.") LocalTime defaultDeliveryTime) {
}
