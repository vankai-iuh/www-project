package www.n14.dto.menu;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ServingMenuDetail(Long id, Long shiftId, Long contractId, String contractNo, String mealTypeName,
        String name, String packageCode, String packageName, BigDecimal currentPrice, LocalDate effectiveFrom,
        List<String> weekdays, List<String> allowedWeekdays, List<StructurePortion> portions) {}
