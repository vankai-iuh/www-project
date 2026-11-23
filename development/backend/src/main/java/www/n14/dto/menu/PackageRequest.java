package www.n14.dto.menu;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import www.n14.entity.menu.DishGroupRole;

/**
 * UC-28 bước 3 đến 11, luồng 3a: cả cây của gói trong một lần lưu. Ở đây chỉ kiểm từng ô (thiết kế mục 4);
 * ràng buộc cơ cấu (12.1 đến 12.3, BR-28.3) kiểm ở PackageStructureValidator.
 */
public record PackageRequest(
        @NotBlank(message = "Vui lòng nhập mã gói.")
        @Pattern(regexp = DishRequest.CODE_PATTERN, message = DishRequest.CODE_INVALID) String code,
        @NotBlank(message = "Vui lòng nhập tên gói.") @Size(max = 255, message = DishRequest.INVALID) String name,
        @Size(max = MAX_CHILDREN, message = DishRequest.INVALID) List<@NotNull @Valid PortionRequest> portions) {

    static final int MAX_CHILDREN = 50;

    public PackageRequest {
        code = DishRequest.normalizeCode(code);
        name = name == null ? null : name.strip();
        portions = portions == null ? List.of() : portions;
    }

    public record PortionRequest(
            @NotBlank(message = "Vui lòng nhập tên phần.") @Size(max = 100, message = DishRequest.INVALID) String name,
            @Size(max = MAX_CHILDREN, message = DishRequest.INVALID) List<@NotNull @Valid GroupRequest> groups) {

        public PortionRequest {
            name = name == null ? null : name.strip();
            groups = groups == null ? List.of() : groups;
        }
    }

    /** selectionQuantity không gửi thì mặc định 1 (BR-28.4). */
    public record GroupRequest(
            @NotNull(message = "Vui lòng chọn nhóm món.") Long dishCategoryId,
            @NotNull(message = DishRequest.INVALID) DishGroupRole role,
            Integer selectionQuantity,
            @Size(max = MAX_CHILDREN, message = DishRequest.INVALID) List<@NotNull Long> structureItemIds) {

        public GroupRequest {
            selectionQuantity = selectionQuantity == null ? 1 : selectionQuantity;
            structureItemIds = structureItemIds == null ? List.of() : structureItemIds;
        }
    }
}
