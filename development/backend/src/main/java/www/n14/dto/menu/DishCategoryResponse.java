package www.n14.dto.menu;

import www.n14.entity.menu.DishCategory;
import www.n14.entity.menu.RecordStatus;

public record DishCategoryResponse(Long id, String name, RecordStatus status) {

    public static DishCategoryResponse from(DishCategory c) {
        return new DishCategoryResponse(c.getId(), c.getName(), c.getStatus());
    }
}
