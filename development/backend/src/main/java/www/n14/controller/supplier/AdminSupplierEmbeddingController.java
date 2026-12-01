package www.n14.controller.supplier;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.supplier.EmbeddingDetail;
import www.n14.dto.supplier.EmbeddingStatus;
import www.n14.exception.BusinessException;
import www.n14.service.supplier.SupplierEmbeddingService;
import www.n14.service.supplier.SupplierEmbeddingService.SyncResult;
import www.n14.service.supplier.SupplierEmbeddingWorker;

/** Hướng dẫn tìm kiếm ngữ nghĩa, bước 8; /api/admin/** chỉ cho PLATFORM_ADMIN (SecurityConfig). */
@Tag(name = "supplier")
@RestController
@RequestMapping("/api/admin/supplier-embeddings")
@RequiredArgsConstructor
public class AdminSupplierEmbeddingController {

    static final String DISABLED = "Tìm kiếm ngữ nghĩa đang tắt.";
    static final String BUSY = "Đang có lượt đồng bộ chạy. Vui lòng thử lại sau.";
    static final String STARTED = "Đã bắt đầu đồng bộ. Xem tiến độ ở trang tổng quan.";
    static final String UNAVAILABLE = "Không ghi được vector. Kiểm tra Ollama và Qdrant.";

    private final SupplierEmbeddingService embeddings;
    private final SupplierEmbeddingWorker worker;

    @Operation(summary = "Tổng quan đồng bộ vector nhà cung cấp")
    @GetMapping
    public EmbeddingStatus status() {
        return embeddings.status();
    }

    @Operation(summary = "Trạng thái vector của một nhà cung cấp, kèm đoạn mô tả đem đi embedding")
    @GetMapping("/{supplierId}")
    public EmbeddingDetail detail(@PathVariable long supplierId) {
        return embeddings.detail(supplierId);
    }

    @Operation(summary = "Đồng bộ ngay một nhà cung cấp (có supplierId) hoặc toàn bộ (chạy nền)")
    @PostMapping("/sync")
    public ResponseEntity<?> sync(@RequestParam(required = false) Long supplierId) {
        requireEnabled();
        if (supplierId != null) {
            try {
                SyncResult result = embeddings.syncIds(List.of(supplierId));
                return ResponseEntity.ok(result);
            } catch (RuntimeException e) {
                throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, UNAVAILABLE);
            }
        }
        requireIdle();
        worker.submitFullSync();
        return ResponseEntity.accepted().body(new MessageResponse(STARTED));
    }

    @Operation(summary = "Dựng lại chỉ mục: quên mọi vector đã ghi rồi đồng bộ toàn bộ (chạy nền)")
    @PostMapping("/rebuild")
    public ResponseEntity<MessageResponse> rebuild() {
        requireEnabled();
        requireIdle();
        try {
            embeddings.resetForRebuild();
        } catch (RuntimeException e) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, UNAVAILABLE);
        }
        worker.submitFullSync();
        return ResponseEntity.accepted().body(new MessageResponse(STARTED));
    }

    private void requireEnabled() {
        if (!embeddings.enabled()) {
            throw new BusinessException(HttpStatus.CONFLICT, DISABLED);
        }
    }

    private void requireIdle() {
        if (embeddings.running()) {
            throw new BusinessException(HttpStatus.CONFLICT, BUSY);
        }
    }
}
