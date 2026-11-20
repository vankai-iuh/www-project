package www.n14.dto.menu;

import java.util.Comparator;
import java.util.List;
import www.n14.entity.menu.Dish;
import www.n14.entity.menu.DishCategory;
import www.n14.entity.menu.RecordStatus;

/** Ảnh lấy qua GET /api/menu/dishes/{id}/image; hasImage để frontend biết có gọi hay không. */
public record DishResponse(Long id, String code, String name, String description, boolean hasImage,
        RecordStatus status, List<DishCategoryResponse> categories) {

    public static DishResponse from(Dish d) {
        List<DishCategoryResponse> categories = d.getCategories().stream()
                .sorted(Comparator.comparing(DishCategory::getCode)).map(DishCategoryResponse::from).toList();
        return new DishResponse(d.getId(), d.getCode(), d.getName(), d.getDescription(), d.getImageFileKey() != null,
                d.getStatus(), categories);
    }
}
