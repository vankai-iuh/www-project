package www.n14.dto.menu;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Một ca trên trang khung thực đơn (thiết kế đợt 6 mục 10.2). servingWeekdays là hợp các ngày áp dụng (BR-26.4). */
public record ShiftView(Long id, Long mealTypeId, String mealTypeName, int openDayOffset, LocalTime openTime,
        int closeDayOffset, LocalTime closeTime, LocalTime deliveryTime, List<String> servingWeekdays,
        List<ServingMenuRow> servingMenus) {

    /** currentPrice, effectiveFrom theo mục 8, đề xuất 5; packageName rỗng khi gói không còn trong bảng giá. */
    public record ServingMenuRow(Long id, String name, String packageCode, String packageName, BigDecimal currentPrice,
            LocalDate effectiveFrom, List<String> weekdays, int defaultCount, int itemCount) {}
}
