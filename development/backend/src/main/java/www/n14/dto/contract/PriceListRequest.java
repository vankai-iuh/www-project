package www.n14.dto.contract;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import www.n14.exception.GlobalExceptionHandler;

/** UC-16 bước 5, luồng 5a: lưu nháp chỉ kiểm định dạng; kiểm đủ khi gửi (thiết kế đợt 5 mục 8, đề xuất 5). */
public record PriceListRequest(
        LocalDate proposedEffectiveDate,
        @Size(max = 2000, message = GlobalExceptionHandler.INVALID_VALUE) String note,
        @Size(max = 2000, message = GlobalExceptionHandler.INVALID_VALUE) String adjustmentReason,
        @Size(max = 500, message = GlobalExceptionHandler.INVALID_VALUE) List<@NotNull @Valid Price> prices) {

    public PriceListRequest {
        note = blankToNull(note);
        adjustmentReason = blankToNull(adjustmentReason);
        prices = prices == null ? List.of() : prices;
    }

    /** Đơn giá là số nguyên đồng từ 0 đến 10.000.000; trống được khi lưu nháp. */
    public record Price(
            @NotNull(message = GlobalExceptionHandler.INVALID_VALUE) Long itemId,
            @DecimalMin(value = "0", message = GlobalExceptionHandler.INVALID_VALUE)
            @DecimalMax(value = "10000000", message = GlobalExceptionHandler.INVALID_VALUE)
            @Digits(integer = 8, fraction = 0, message = GlobalExceptionHandler.INVALID_VALUE) BigDecimal unitPrice) {}

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.strip();
    }
}
