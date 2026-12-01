package www.n14.service.supplier;


import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Chạy đồng bộ vector ngoài luồng của yêu cầu HTTP (hướng dẫn tìm kiếm ngữ nghĩa, bước 8). Một luồng riêng: các lần
 * embedding chạy lần lượt, không dồn tải lên Ollama. Phần mở rộng A thêm phương thức nhận sự kiện vào lớp này.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SupplierEmbeddingWorker {

    private final SupplierEmbeddingService embeddings;
    private final ThreadPoolExecutor executor = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(200), Thread.ofPlatform().name("embedding-", 1).factory(),
            new ThreadPoolExecutor.DiscardPolicy());

    /** Bước 7: chỉ chạy khi giao dịch phát sự kiện đã commit; giao dịch rollback thì không có gì xảy ra. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(SupplierSearchDataChanged e) {
        executor.execute(() -> {
            try {
                embeddings.syncIds(List.of(e.supplierId()));
            } catch (RuntimeException ex) {
                log.warn("Embedding supplier {} failed, scheduled scan will retry", e.supplierId(), ex);
            }
        });
    }

    /** Bước 8: quét toàn bộ theo yêu cầu của quản trị, xếp hàng sau các sự kiện đang chờ. */
    public void submitFullSync() {
        executor.execute(() -> {
            try {
                embeddings.sync();
            } catch (RuntimeException ex) {
                log.warn("Manual supplier embedding sync failed", ex);
            }
        });
    }

    @PreDestroy
    void shutdown() {
        executor.shutdown();
    }
}
