package www.n14.dto.menu;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** UC-25 luồng 3e: mã chỉ dùng khi tạo (PUT chỉ sửa tên); mã trim và đổi chữ hoa trước khi kiểm. */
public record DishCategoryRequest(
        @NotBlank(message = "Vui lòng nhập mã nhóm món.", groups = OnCreate.class)
        @Pattern(regexp = DishRequest.CODE_PATTERN, message = DishRequest.CODE_INVALID, groups = OnCreate.class)
        String code,
        @NotBlank(message = "Vui lòng nhập tên nhóm món.")
        @Size(max = DishRequest.MAX_NAME, message = DishRequest.INVALID) String name) {

    public DishCategoryRequest {
        code = DishRequest.normalizeCode(code);
        name = name == null ? null : name.strip();
    }
}
