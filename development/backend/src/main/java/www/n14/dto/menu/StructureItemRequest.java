package www.n14.dto.menu;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** UC-28 luồng 8a, BR-28.9. dishCategoryId chỉ dùng khi tạo (PUT chỉ đổi tên). */
public record StructureItemRequest(
        @NotNull(message = "Vui lòng chọn nhóm món.", groups = OnCreate.class) Long dishCategoryId,
        @NotBlank(message = "Vui lòng nhập tên cơ cấu món.") @Size(max = 100, message = DishRequest.INVALID)
        String displayName) {

    public StructureItemRequest {
        displayName = displayName == null ? null : displayName.strip();
    }
}
