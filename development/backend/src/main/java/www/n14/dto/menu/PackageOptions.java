package www.n14.dto.menu;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** UC-27 bước 2: gói chọn được cho một ca, đã bỏ gói đã gắn trong ca. */
public record PackageOptions(OptionShift shift, List<PackageOption> packages) {

    public record OptionShift(Long id, String mealTypeName, Long contractId, String contractNo,
            List<String> allowedWeekdays) {}

    /** effectiveFrom có giá trị khi gói chỉ có ở phiên bản chưa tới ngày hiệu lực (BR-27.7). */
    public record PackageOption(String code, String name, BigDecimal currentPrice, LocalDate effectiveFrom,
            List<StructurePortion> portions) {}
}
