package www.n14.dto.menu;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import www.n14.entity.menu.DishGroupRole;
import www.n14.entity.menu.DishStructureItem;
import www.n14.entity.menu.MealPackage;
import www.n14.entity.menu.PortionDishGroup;
import www.n14.entity.menu.RecordStatus;

/** UC-28: cả cây của gói. usedInPriceList, samplePrice đọc từ bảng giá (UC-16). */
public record PackageResponse(Long id, String code, String name, RecordStatus status, boolean usedInPriceList,
        BigDecimal samplePrice, List<Portion> portions) {

    public record Portion(Long id, String name, List<Group> groups) {}

    public record Group(Long id, Long dishCategoryId, String categoryName, RecordStatus categoryStatus,
            DishGroupRole role, Integer selectionQuantity, List<Item> items) {}

    public record Item(Long id, String displayName, RecordStatus status) {}

    public static PackageResponse from(MealPackage p, boolean used, BigDecimal samplePrice) {
        return new PackageResponse(p.getId(), p.getCode(), p.getName(), p.getStatus(), used, samplePrice,
                p.getPortions().stream().map(o -> new Portion(o.getId(), o.getName(),
                        o.getGroups().stream().map(PackageResponse::group).toList())).toList());
    }

    private static Group group(PortionDishGroup g) {
        // portion_item không có cột thứ tự: sắp theo id để lần tạo và lần đọc lại trả cùng thứ tự.
        List<Item> items = g.getItems().stream().sorted(Comparator.comparing(DishStructureItem::getId))
                .map(i -> new Item(i.getId(), i.getDisplayName(), i.getStatus())).toList();
        return new Group(g.getId(), g.getDishCategory().getId(), g.getDishCategory().getName(),
                g.getDishCategory().getStatus(), g.getRole(), g.getSelectionQuantity(), items);
    }
}
