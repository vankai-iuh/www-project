package www.n14.dto.menu;

import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

/** UC-26 bước 5, luồng 3a. mealTypeId chỉ dùng khi thêm ca; ngày tương đối -1 là ngày hôm trước, 0 là ngày phục vụ. */
public record ShiftRequest(
        Long mealTypeId,
        @NotNull(message = "Vui lòng chọn ngày mở đặt món.") Integer openDayOffset,
        @NotNull(message = "Vui lòng nhập giờ mở đặt món.") LocalTime openTime,
        @NotNull(message = "Vui lòng chọn ngày đóng đặt món.") Integer closeDayOffset,
        @NotNull(message = "Vui lòng nhập giờ đóng đặt món.") LocalTime closeTime,
        @NotNull(message = "Vui lòng nhập giờ giao dự kiến.") LocalTime deliveryTime) {}
