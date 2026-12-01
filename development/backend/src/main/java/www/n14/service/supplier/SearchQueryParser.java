package www.n14.service.supplier;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import www.n14.dto.supplier.SearchInterpretation;
import www.n14.entity.menu.MealType;

/**
 * Dùng model chat tách số suất, giá, suất chay, ca ăn khỏi câu tìm kiếm (hướng dẫn tìm kiếm ngữ nghĩa, bước 11).
 * Không có bean ChatModel (model chat tắt) thì available() là false và tìm kiếm chạy như cũ. Không inject
 * ChatClient.Builder: Spring AI luôn khai báo bean này, nên khi model chat tắt, getIfAvailable() ném lỗi thay vì trả null.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SearchQueryParser {

    /** Ngoài khoảng này coi là model hiểu sai (vd "35 nghìn" thành 35000 suất) và bỏ. */
    static final int MIN_CAPACITY = 1;
    static final int MAX_CAPACITY = 10_000;
    static final int MIN_PRICE = 10_000;
    static final int MAX_PRICE = 200_000;
    private static final int CACHE_SIZE = 500;

    /** Không dùng dấu ngoặc nhọn: Spring AI có thể coi đó là biến của mẫu. */
    private static final String SYSTEM = """
            Bạn tách câu tìm nhà cung cấp suất ăn công nghiệp thành các trường của một đối tượng JSON.
            minCapacity: số suất cần mỗi ca, ví dụ "300 công nhân" là 300.
            maxPrice: giá tối đa một suất, đơn vị đồng; "40k", "40 nghìn", "40.000đ" đều là 40000.
            vegetarian: true nếu cần suất chay, ngược lại null.
            mealType: một trong các ca %s nếu câu nhắc tới ca ăn, ngược lại null.
            keywords: phần mô tả còn lại sau khi bỏ số suất, giá, ca ăn và chữ chay đã tách; rỗng nếu không còn gì.
            Không đoán: câu không nhắc tới trường nào thì để null.
            """;

    private final ObjectProvider<ChatModel> chatModel;

    private final Map<String, ParsedQuery> cache = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, ParsedQuery> eldest) {
            return size() > CACHE_SIZE;
        }
    };

    public boolean available() {
        return chatModel.getIfAvailable() != null;
    }

    /** Null khi model tắt, lỗi hoặc quá hạn: người gọi tìm như chưa có bước này. */
    public ParsedQuery parse(String query, List<String> mealTypeNames) {
        synchronized (cache) {
            ParsedQuery hit = cache.get(query);
            if (hit != null) {
                return hit;
            }
        }
        try {
            ParsedQuery parsed = ChatClient.create(chatModel.getObject()).prompt()
                    .system(SYSTEM.formatted(String.join(", ", mealTypeNames)))
                    .user(query)
                    .call()
                    .entity(ParsedQuery.class);
            if (parsed != null) {
                synchronized (cache) {
                    cache.put(query, parsed);
                }
            }
            return parsed;
        } catch (RuntimeException e) {
            log.warn("Search query parsing unavailable, searching with the raw keyword", e);
            return null;
        }
    }

    /** Nạp model vào bộ nhớ ngay khi backend chạy xong, để người tìm đầu tiên không phải chờ (đo khoảng 8,6 giây). */
    @EventListener(ApplicationReadyEvent.class)
    void warmUp() {
        if (available()) {
            Thread.ofVirtual().start(() -> parse("suất chay ca trưa", List.of("Trưa")));
        }
    }

    /**
     * Giữ giá trị hợp lý, bỏ giá trị vô lý; ca ăn phải trùng tên một ca có thật. Null khi không tách được bộ lọc nào:
     * khi đó tìm bằng câu gốc như cũ.
     */
    public static SearchInterpretation interpret(ParsedQuery p, List<MealType> mealTypes) {
        Integer capacity = p.minCapacity() != null && p.minCapacity() >= MIN_CAPACITY
                && p.minCapacity() <= MAX_CAPACITY ? p.minCapacity() : null;
        BigDecimal price = p.maxPrice() != null && p.maxPrice() >= MIN_PRICE && p.maxPrice() <= MAX_PRICE
                ? BigDecimal.valueOf(p.maxPrice()) : null;
        Boolean vegetarian = Boolean.TRUE.equals(p.vegetarian()) ? Boolean.TRUE : null;
        MealType meal = p.mealType() == null ? null : mealTypes.stream()
                .filter(t -> t.getName().equalsIgnoreCase(p.mealType().strip()))
                .findFirst().orElse(null);
        if (capacity == null && price == null && vegetarian == null && meal == null) {
            return null;
        }
        String keywords = p.keywords() == null || p.keywords().isBlank() ? null : p.keywords().strip();
        return new SearchInterpretation(capacity, price, vegetarian, meal == null ? null : meal.getId(),
                meal == null ? null : meal.getName(), keywords);
    }
}
