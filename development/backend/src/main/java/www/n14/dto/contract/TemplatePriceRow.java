package www.n14.dto.contract;

import java.math.BigDecimal;
import java.util.List;
import www.n14.dto.menu.PackageSummary.SummaryPortion;
import www.n14.entity.menu.RecordStatus;

/** UC-16 luồng 1a.2: một gói mẫu kèm giá mẫu nếu đã có trong bảng giá mẫu. */
public record TemplatePriceRow(Long packageId, String code, String name, RecordStatus status,
        List<SummaryPortion> portions, BigDecimal samplePrice, boolean included) {
}
