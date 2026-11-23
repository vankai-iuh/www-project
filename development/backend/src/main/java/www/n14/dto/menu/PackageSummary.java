package www.n14.dto.menu;

import java.math.BigDecimal;
import java.util.List;
import www.n14.entity.menu.DishGroupRole;
import www.n14.entity.menu.MealPackage;
import www.n14.entity.menu.RecordStatus;

/** UC-28 bước 2: như PackageResponse nhưng mỗi nhóm chỉ có số cơ cấu món (frontend tự tính nghĩa số lượng chọn). */
public record PackageSummary(Long id, String code, String name, RecordStatus status, boolean usedInPriceList,
        BigDecimal samplePrice, List<SummaryPortion> portions) {

    public record SummaryPortion(Long id, String name, List<SummaryGroup> groups) {}

    public record SummaryGroup(Long id, Long dishCategoryId, String categoryName, RecordStatus categoryStatus,
            DishGroupRole role, Integer selectionQuantity, int itemCount) {}

    public static PackageSummary from(MealPackage p, boolean used, BigDecimal samplePrice) {
        return new PackageSummary(p.getId(), p.getCode(), p.getName(), p.getStatus(), used, samplePrice,
                p.getPortions().stream().map(o -> new SummaryPortion(o.getId(), o.getName(), o.getGroups().stream()
                        .map(g -> new SummaryGroup(g.getId(), g.getDishCategory().getId(), g.getDishCategory().getName(),
                                g.getDishCategory().getStatus(), g.getRole(), g.getSelectionQuantity(),
                                g.getItems().size()))
                        .toList())).toList());
    }
}
