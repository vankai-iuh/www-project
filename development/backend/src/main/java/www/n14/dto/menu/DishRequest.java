package www.n14.dto.menu;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Locale;

/**
 * UC-25 bước 3, luồng 3a. Mã chỉ kiểm khi tạo (nhóm OnCreate), PUT bỏ qua mã. Không có nhóm thì phải gửi
 * confirmNoCategory = true (luồng 4a).
 */
public record DishRequest(
        @NotBlank(message = "Vui lòng nhập mã món.", groups = OnCreate.class)
        @Pattern(regexp = CODE_PATTERN, message = CODE_INVALID, groups = OnCreate.class) String code,
        @NotBlank(message = "Vui lòng nhập tên món.") @Size(max = MAX_NAME, message = INVALID) String name,
        @Size(max = MAX_DESCRIPTION, message = INVALID) String description,
        @Size(max = MAX_CATEGORIES, message = INVALID) List<Long> categoryIds,
        Boolean confirmNoCategory) {

    /** Rỗng cho qua để @NotBlank báo câu bắt buộc thay vì câu định dạng. */
    static final String CODE_PATTERN = "^[A-Z0-9_]{0,20}$";
    static final String CODE_INVALID = "Mã chỉ gồm chữ cái không dấu, chữ số, dấu gạch dưới, tối đa 20 ký tự.";
    static final String INVALID = "Giá trị không hợp lệ.";
    static final int MAX_NAME = 255;
    static final int MAX_DESCRIPTION = 1000;
    static final int MAX_CATEGORIES = 100;

    public DishRequest {
        code = normalizeCode(code);
        name = name == null ? null : name.strip();
        description = description == null || description.isBlank() ? null : description.strip();
        categoryIds = categoryIds == null ? List.of() : categoryIds;
    }

    static String normalizeCode(String code) {
        return code == null ? null : code.strip().toUpperCase(Locale.ROOT);
    }
}
