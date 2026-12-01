package www.n14.dto.supplier;

import java.math.BigDecimal;

/**
 * Cách hệ thống hiểu câu tìm kiếm (hướng dẫn tìm kiếm ngữ nghĩa, bước 11), để giao diện hiện cho người dùng thấy.
 * keywords là phần mô tả còn lại, dùng thay câu gốc khi khớp tên và tìm theo nghĩa.
 */
public record SearchInterpretation(Integer minCapacity, BigDecimal maxPrice, Boolean vegetarian, Long mealTypeId,
        String mealTypeName, String keywords) {
}
