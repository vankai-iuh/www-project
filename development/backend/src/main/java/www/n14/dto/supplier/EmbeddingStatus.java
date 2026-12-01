package www.n14.dto.supplier;

import java.time.Instant;
import java.util.List;

/**
 * Tổng quan đồng bộ vector (hướng dẫn tìm kiếm ngữ nghĩa, bước 8). visible = upToDate + pending + failed.
 * lastRun null khi backend chưa chạy lượt quét toàn bộ nào từ lúc khởi động.
 */
public record EmbeddingStatus(boolean enabled, String model, String collection, long visible, long upToDate,
        long pending, long failed, SyncRun lastRun, boolean running, List<FailedSupplier> failures) {

    public record SyncRun(Instant startedAt, Instant finishedAt, int embedded, int deleted, int skipped,
            int failed) {
    }

    public record FailedSupplier(long supplierId, String displayName, String error) {
    }
}
