package www.n14.dto.supplier;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * UC-11 bước 5, BR-11.9: phần nhà cung cấp tự khai. Không có tên pháp lý, mã số thuế (BR-11.7).
 * Bốn trường bắt buộc của thẻ kết quả: displayName, deliveryWardIds, minCapacity và maxCapacity, mealTypeIds.
 */
public record SupplierProfileRequest(
        @NotBlank(message = "Vui lòng nhập tên hiển thị.") @Size(max = 255, message = INVALID) String displayName,
        @Size(max = 255, message = INVALID) String businessContact,
        @NotNull(message = CAPACITY_REQUIRED) @Positive(message = CAPACITY_POSITIVE) Integer minCapacity,
        @NotNull(message = CAPACITY_REQUIRED) @Positive(message = CAPACITY_POSITIVE) Integer maxCapacity,
        boolean servesSavory,
        boolean servesVegetarian,
        @Positive(message = INVALID) Integer dailyOutput,
        @Positive(message = INVALID) Integer preparationLeadTimeHours,
        @NotEmpty(message = "Vui lòng chọn khu vực giao.") @Size(max = MAX_WARDS, message = INVALID)
        List<Long> deliveryWardIds,
        @NotEmpty(message = "Vui lòng chọn ít nhất một ca phục vụ.") @Size(max = MAX_MEAL_TYPES, message = INVALID)
        List<Long> mealTypeIds,
        @Valid KitchenInput kitchen) {

    /** UC-11 ngoại lệ 6.1: câu chung khi thiếu một trong bốn trường bắt buộc. */
    public static final String REQUIRED_MISSING = "Vui lòng nhập đủ các thông tin bắt buộc của thẻ kết quả.";
    static final String INVALID = "Giá trị không hợp lệ.";
    static final String CAPACITY_REQUIRED = "Vui lòng nhập năng lực.";
    static final String CAPACITY_POSITIVE = "Năng lực phải lớn hơn 0.";
    // Chặn danh sách quá dài trước khi thành câu IN vượt giới hạn tham số của PostgreSQL (lỗi 500).
    static final int MAX_WARDS = 3500;       // đủ toàn bộ danh mục 3.321 Phường/Xã
    static final int MAX_MEAL_TYPES = 20;

    public SupplierProfileRequest {
        displayName = strip(displayName);
        businessContact = strip(businessContact);
        // Không gửi khối bếp: kiểm như khối rỗng để báo lỗi ở kitchen.address, kitchen.wardId.
        kitchen = kitchen == null ? new KitchenInput(null, null, null) : kitchen;
    }

    /** Bếp B01 (BR-11.8). */
    public record KitchenInput(
            @Size(max = 255, message = INVALID) String name,
            @NotBlank(message = "Vui lòng nhập số nhà và đường.") @Size(max = 255, message = INVALID) String address,
            @NotNull(message = "Vui lòng chọn Phường/Xã.") Long wardId) {

        public KitchenInput {
            name = strip(name);
            address = strip(address);
        }
    }

    /** GlobalExceptionHandler dùng để chọn câu 6.1 thay cho câu chung khi có lỗi kiểm dữ liệu. */
    public boolean requiredFieldMissing() {
        return displayName == null || displayName.isEmpty() || minCapacity == null || maxCapacity == null
                || deliveryWardIds == null || deliveryWardIds.isEmpty() || mealTypeIds == null || mealTypeIds.isEmpty();
    }

    /** Chữ rỗng sau khi bỏ khoảng trắng coi như không nhập. */
    private static String strip(String s) {
        return s == null || s.isBlank() ? null : s.strip();
    }
}
