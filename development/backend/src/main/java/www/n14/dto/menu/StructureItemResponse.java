package www.n14.dto.menu;

import www.n14.entity.menu.DishStructureItem;
import www.n14.entity.menu.RecordStatus;

public record StructureItemResponse(Long id, Long dishCategoryId, String categoryName, String displayName,
        RecordStatus status) {

    public static StructureItemResponse from(DishStructureItem i) {
        return new StructureItemResponse(i.getId(), i.getDishCategory().getId(), i.getDishCategory().getName(),
                i.getDisplayName(), i.getStatus());
    }
}
