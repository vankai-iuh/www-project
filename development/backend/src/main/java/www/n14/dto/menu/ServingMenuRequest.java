package www.n14.dto.menu;

import java.util.List;

/** UC-27 bước 3, 5, luồng 3a. Khi sửa, packageCode phải trùng bản đã lưu. */
public record ServingMenuRequest(String packageCode, String name, List<String> weekdays, List<DefaultInput> defaults) {

    public record DefaultInput(Long structureItemId, Long dishId) {}
}
