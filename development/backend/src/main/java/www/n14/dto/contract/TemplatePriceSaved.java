package www.n14.dto.contract;

import java.util.List;

public record TemplatePriceSaved(List<TemplatePriceRow> rows, String message) {
}
