package www.n14.dto.supplier;

import java.time.Instant;

/** Trạng thái vector của một nhà cung cấp (bước 8); text null khi nhà cung cấp không hiện trên trang tìm kiếm. */
public record EmbeddingDetail(long supplierId, String displayName, boolean visible, boolean upToDate,
        Instant embeddedAt, String embeddingError, String text) {
}
