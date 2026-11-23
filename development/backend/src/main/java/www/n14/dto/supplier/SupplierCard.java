package www.n14.dto.supplier;

import java.math.BigDecimal;
import java.util.List;

/** UC-12 bước 4: thẻ kết quả; minPrice, maxPrice null là "Chưa có giá tham khảo" (BR-12.6). */
public record SupplierCard(Long id, String displayName, boolean hasAvatar, boolean verified,
        List<String> deliveryWards, Integer minCapacity, Integer maxCapacity, boolean servesVegetarian,
        List<String> mealTypes, BigDecimal minPrice, BigDecimal maxPrice) {
}
