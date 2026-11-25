package www.n14.dto.menu;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** UC-25 luồng 3e: nhóm món chỉ có tên (BR-25.6, Q-91); tên trim trước khi kiểm. */
public record DishCategoryRequest(
        @NotBlank(message = "Vui lòng nhập tên nhóm món.")
        @Size(max = DishRequest.MAX_NAME, message = DishRequest.INVALID) String name) {

    public DishCategoryRequest {
        name = name == null ? null : name.strip();
    }
}
