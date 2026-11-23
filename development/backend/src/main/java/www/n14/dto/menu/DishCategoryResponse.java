package www.n14.dto.menu;

import www.n14.entity.menu.DishCategory;
import www.n14.entity.menu.RecordStatus;

public record DishCategoryResponse(Long id, String code, String name, RecordStatus status) {

    public static DishCategoryResponse from(DishCategory c) {
        return new DishCategoryResponse(c.getId(), c.getCode(), c.getName(), c.getStatus());
    }
}
