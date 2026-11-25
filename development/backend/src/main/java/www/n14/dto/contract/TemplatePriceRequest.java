package www.n14.dto.contract;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import www.n14.exception.GlobalExceptionHandler;

/** UC-16 luồng 1a.3: thay cả bảng giá mẫu; gói không gửi thì bỏ khỏi bảng giá mẫu. Giá kiểm ở service (1a.4.1). */
public record TemplatePriceRequest(
        @NotNull(message = GlobalExceptionHandler.INVALID_VALUE)
        @Size(max = 500, message = GlobalExceptionHandler.INVALID_VALUE) List<@NotNull @Valid TemplatePriceEntry> items) {

    public record TemplatePriceEntry(@NotNull(message = GlobalExceptionHandler.INVALID_VALUE) Long packageId, BigDecimal samplePrice) {}
}
