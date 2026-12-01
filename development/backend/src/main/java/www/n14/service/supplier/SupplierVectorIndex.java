package www.n14.service.supplier;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplierVectorIndex {
    private final ObjectProvider<VectorStore> store;

    /**
     * Spring AI chỉ nhận id dạng UUID; cùng nhà cung cấp luôn ra cùng UUID nên add lần sau ghi đè.
     */
    static String documentId(long supplierId) {
        return UUID.nameUUIDFromBytes(("supplier:" + supplierId).getBytes(StandardCharsets.UTF_8)).toString();
    }

    public boolean available() {
        return store.getIfAvailable() != null;
    }

    public void upsert(List<SupplierEmbeddingText> items, String model) {
        store.getObject().add(
                items.stream().map(t ->
                        new Document(
                                documentId(t.supplierId()),
                                t.text(),
                                Map.of("supplierId", t.supplierId(), "textHash", t.hash(model))
                        )
                ).toList()
        );
    }

    public void delete(List<Long> supplierIds) {
        store.getObject().delete(
                supplierIds.stream().map(SupplierVectorIndex::documentId).toList()
        );
    }

    /** Mã nhà cung cấp kèm điểm, điểm giảm dần. */
    public LinkedHashMap<Long, Double> nearest(String query, int limit, double minScore) {
        var result = new LinkedHashMap<Long, Double>();
        store.getObject().similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(limit) // cấu hình trong application
                        .similarityThreshold(minScore) // cấu hình trong application
                        .build()
                )
                .forEach(d -> result.put(
                        // Ghi vào là Long nhưng Qdrant trả về chuỗi: đọc qua String để đúng cả hai kiểu.
                        Long.valueOf(String.valueOf(d.getMetadata().get("supplierId"))),
                        d.getScore())
                );
        return result;
    }
}
