package www.n14.service.supplier;

/**
 * Bộ lọc model chat tách được từ câu tìm kiếm (hướng dẫn tìm kiếm ngữ nghĩa, bước 11). Chưa kiểm tra: mọi giá trị
 * phải qua SearchQueryParser.interpret trước khi dùng.
 */
public record ParsedQuery(Integer minCapacity, Integer maxPrice, Boolean vegetarian, String mealType,
        String keywords) {
}
