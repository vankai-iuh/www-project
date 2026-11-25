package www.n14.dto.menu;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * UC-25 bước 3, luồng 3a. Mã món do hệ thống cấp (BR-25.1, Q-91), không nhận từ request. Không có nhóm thì phải gửi
 * confirmNoCategory = true (luồng 4a).
 */
public record DishRequest(
        @NotBlank(message = "Vui lòng nhập tên món.") @Size(max = MAX_NAME, message = INVALID) String name,
        @Size(max = MAX_DESCRIPTION, message = INVALID) String description,
        @Size(max = MAX_CATEGORIES, message = INVALID) List<Long> categoryIds,
        Boolean confirmNoCategory) {

    static final String INVALID = "Giá trị không hợp lệ.";
    static final int MAX_NAME = 255;
    static final int MAX_DESCRIPTION = 1000;
    static final int MAX_CATEGORIES = 100;

    public DishRequest {
        name = name == null ? null : name.strip();
        description = description == null || description.isBlank() ? null : description.strip();
        categoryIds = categoryIds == null ? List.of() : categoryIds;
    }
}
