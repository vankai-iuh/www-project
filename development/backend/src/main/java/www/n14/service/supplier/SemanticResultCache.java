package www.n14.service.supplier;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import org.springframework.stereotype.Component;

/**
 * Kết quả gần nghĩa của 500 câu truy vấn gần nhất (hướng dẫn tìm kiếm ngữ nghĩa, bước 9): "Xem thêm" và câu lặp lại
 * không chạy lại mô hình. Đồng bộ vector có thay đổi thì xóa hết.
 */
@Component
public class SemanticResultCache {

    private static final int MAX_ENTRIES = 500;

    private final Map<String, Map<Long, Double>> entries = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Map<Long, Double>> eldest) {
            return size() > MAX_ENTRIES;
        }
    };

    /** Tính ngoài khóa: lời gọi Ollama chậm không chặn các yêu cầu tìm kiếm khác. */
    public Map<Long, Double> get(String query, Function<String, Map<Long, Double>> compute) {
        synchronized (entries) {
            Map<Long, Double> hit = entries.get(query);
            if (hit != null) {
                return hit;
            }
        }
        Map<Long, Double> value = compute.apply(query);
        synchronized (entries) {
            entries.put(query, value);
        }
        return value;
    }

    public void clear() {
        synchronized (entries) {
            entries.clear();
        }
    }
}
