package www.n14.service.supplier;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import www.n14.config.AiProperties;
import www.n14.dto.supplier.EmbeddingDetail;
import www.n14.dto.supplier.EmbeddingStatus;
import www.n14.dto.supplier.EmbeddingStatus.FailedSupplier;
import www.n14.dto.supplier.EmbeddingStatus.SyncRun;
import www.n14.entity.account.Ward;
import www.n14.entity.menu.MealPackage;
import www.n14.entity.menu.MealType;
import www.n14.entity.supplier.Supplier;
import www.n14.exception.BusinessException;
import www.n14.repository.menu.MealPackageRepository;
import www.n14.repository.supplier.SupplierRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Đồng bộ vector nhà cung cấp sang Qdrant (hướng dẫn tìm kiếm ngữ nghĩa). Đọc và ghi cơ sở dữ liệu trong
 * giao dịch ngắn, gọi Ollama và Qdrant ngoài giao dịch, giống OutboxSender.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierEmbeddingService {
    /**
     * Số hồ sơ đã ghi, đã xóa, bỏ qua vì đã khớp, lỗi.
     */
    public record SyncResult(int embedded, int deleted, int skipped, int failed) {
        public static final SyncResult EMPTY = new SyncResult(0, 0, 0, 0);

        SyncResult plus(SyncResult o) {
            return new SyncResult(embedded + o.embedded, deleted + o.deleted, skipped + o.skipped, failed + o.failed);
        }
    }

    /**
     * Việc cần làm cho một lô, lập trong giao dịch đọc.
     */
    private record Plan(List<SupplierEmbeddingText> toEmbed, List<Long> toDelete, int skipped) {
    }

    private final SupplierRepository suppliers;
    private final MealPackageRepository packages;
    private final SupplierVectorIndex index;
    private final AiProperties ai;
    private final TransactionTemplate tx;
    private final Clock clock;
    private final SemanticResultCache resultCache;

    static final String NOT_FOUND = "Không tìm thấy nhà cung cấp.";

    /** shortcut: mất khi khởi động lại backend, cột trên bảng supplier vẫn đủ để đếm; cần lịch sử thì thêm bảng. */
    private final AtomicReference<SyncRun> lastRun = new AtomicReference<>();

    @Value("${spring.ai.vectorstore.qdrant.collection-name:none}")
    private String collection;

    /**
     * Đang có lượt quét toàn bộ; khởi tạo tại chỗ nên Lombok không đưa vào constructor.
     */
    private final AtomicBoolean running = new AtomicBoolean(false);

    /**
     * Có trong bản băm: đổi mô hình thì mọi hồ sơ tự lệch và được ghi lại.
     */
    @Value("${spring.ai.ollama.embedding.model:none}")
    private String model;

    /**
     * Quét toàn bộ: mọi nhà cung cấp đang công khai và mọi nhà cung cấp cần xóa, theo lô.
     */
    public SyncResult sync() {
        if (!index.available()) {
            return SyncResult.EMPTY;                          // Spring AI tắt (cấu hình mặc định, test)
        }
        if (!running.compareAndSet(false, true)) {
            log.info("Supplier embedding sync is already running, skip");
            return SyncResult.EMPTY;
        }
        try {
            Instant started = Instant.now(clock);
            List<Long> ids = new ArrayList<>(suppliers.findVisibleIds());
            ids.addAll(suppliers.findEmbeddedButHiddenIds());
            SyncResult total = SyncResult.EMPTY;
            for (int from = 0; from < ids.size(); from += ai.syncBatch()) {
                List<Long> batch = ids.subList(from, Math.min(from + ai.syncBatch(), ids.size()));
                try {
                    total = total.plus(syncIds(batch));
                } catch (RuntimeException e) {
                    log.warn("Supplier embedding batch failed: {}", batch, e);
                    total = total.plus(new SyncResult(0, 0, 0, batch.size()));
                }
            }
            if (total.embedded() + total.deleted() + total.failed() > 0) {
                log.info("Supplier embedding sync: {}", total);
            }
            lastRun.set(new SyncRun(started, Instant.now(clock), total.embedded(), total.deleted(),
                    total.skipped(), total.failed()));
            return total;
        } finally {
            running.set(false);
        }
    }

    /**
     * Xử lý các mã cho trước; ném lỗi khi Ollama hoặc Qdrant lỗi (lỗi đã được ghi vào cột embedding_error).
     */
    public SyncResult syncIds(List<Long> ids) {
        if (!index.available() || ids.isEmpty()) {
            return SyncResult.EMPTY;
        }
        // (a) Đọc: giao dịch đóng ngay sau khi lập kế hoạch, không giữ kết nối khi gọi Ollama.
        Plan plan = tx.execute(status -> plan(ids));

        // (b) và (c) cho nhóm cần xóa.
        if (!plan.toDelete().isEmpty()) {
            index.delete(plan.toDelete());
            tx.executeWithoutResult(status ->
                    suppliers.findAllById(plan.toDelete()).forEach(Supplier::clearEmbedding));
        }

        // (b) và (c) cho nhóm cần ghi.
        if (!plan.toEmbed().isEmpty()) {
            List<Long> embedIds = plan.toEmbed().stream().map(SupplierEmbeddingText::supplierId).toList();
            try {
                index.upsert(plan.toEmbed(), model);          // Spring AI gọi Ollama rồi ghi Qdrant
            } catch (RuntimeException e) {
                tx.executeWithoutResult(status ->
                        suppliers.findAllById(embedIds).forEach(s -> s.markEmbeddingFailed(e.getMessage())));
                throw e;
            }
            Map<Long, String> hashes = plan.toEmbed().stream()
                    .collect(Collectors.toMap(SupplierEmbeddingText::supplierId, t -> t.hash(model)));
            Instant now = Instant.now(clock);
            tx.executeWithoutResult(status -> suppliers.findAllById(embedIds)
                    .forEach(s -> s.markEmbedded(hashes.get(s.getId()), now)));
        }
        if (!plan.toEmbed().isEmpty() || !plan.toDelete().isEmpty()) {
            resultCache.clear();                           // kết quả tìm kiếm đã đệm có thể đã cũ
        }
        return new SyncResult(plan.toEmbed().size(), plan.toDelete().size(), plan.skipped(), 0);
    }

    public boolean enabled() {
        return index.available();
    }

    public boolean running() {
        return running.get();
    }

    /** Bước 8: tổng quan; đếm bằng cột trên bảng supplier nên vẫn trả lời khi Qdrant tắt. */
    public EmbeddingStatus status() {
        if (!index.available()) {
            return new EmbeddingStatus(false, model, collection, 0, 0, 0, 0, lastRun.get(), false, List.of());
        }
        return tx.execute(st -> {
            List<Long> visibleIds = suppliers.findVisibleIds();
            long upToDate = 0;
            long pending = 0;
            long failed = 0;
            for (Supplier s : suppliers.findAllById(visibleIds)) {
                if (s.getEmbeddingError() != null) {
                    failed++;
                } else if (textOf(s).hash(model).equals(s.getEmbeddingHash())) {
                    upToDate++;
                } else {
                    pending++;
                }
            }
            List<FailedSupplier> failures = suppliers.findTop50ByEmbeddingErrorIsNotNullOrderByIdAsc().stream()
                    .map(s -> new FailedSupplier(s.getId(), s.getDisplayName(), s.getEmbeddingError()))
                    .toList();
            return new EmbeddingStatus(true, model, collection, visibleIds.size(), upToDate, pending, failed,
                    lastRun.get(), running.get(), failures);
        });
    }

    /** Bước 8: một nhà cung cấp, kèm nguyên văn đoạn mô tả để dò vì sao không tìm ra. */
    public EmbeddingDetail detail(long supplierId) {
        return tx.execute(st -> {
            Supplier s = suppliers.findById(supplierId)
                    .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND));
            boolean visible = !suppliers.findVisibleIdsIn(List.of(supplierId)).isEmpty();
            SupplierEmbeddingText text = visible ? textOf(s) : null;
            boolean upToDate = text != null && s.getEmbeddingError() == null
                    && text.hash(model).equals(s.getEmbeddingHash());
            return new EmbeddingDetail(s.getId(), s.getDisplayName(), visible, upToDate, s.getEmbeddedAt(),
                    s.getEmbeddingError(), text == null ? null : text.text());
        });
    }

    /**
     * Bước 8: chuẩn bị dựng lại chỉ mục. Xóa điểm của mọi nhà cung cấp không hiện (sau khi quên bản băm, syncIds
     * không còn thấy họ), quên mọi bản băm; lượt sync() kế tiếp ghi lại toàn bộ.
     */
    public void resetForRebuild() {
        List<Long> hidden = suppliers.findHiddenIds();
        for (int from = 0; from < hidden.size(); from += ai.syncBatch()) {
            index.delete(hidden.subList(from, Math.min(from + ai.syncBatch(), hidden.size())));
        }
        tx.executeWithoutResult(st -> suppliers.clearAllEmbeddings());
        resultCache.clear();
    }

    /**
     * Chạy trong giao dịch: được đọc các collection lazy của Supplier và MealPackage.
     */
    private Plan plan(List<Long> ids) {
        Set<Long> visible = new HashSet<>(suppliers.findVisibleIdsIn(ids));
        List<SupplierEmbeddingText> toEmbed = new ArrayList<>();
        List<Long> toDelete = new ArrayList<>();
        int skipped = 0;
        for (Supplier s : suppliers.findAllById(ids)) {
            if (visible.contains(s.getId())) {
                SupplierEmbeddingText t = textOf(s);
                boolean upToDate = t.hash(model).equals(s.getEmbeddingHash()) && s.getEmbeddingError() == null;
                if (upToDate) {
                    skipped++;
                } else {
                    toEmbed.add(t);
                }
            } else if (s.getEmbeddingHash() != null) {
                toDelete.add(s.getId());
            } else {
                skipped++;
            }
        }
        return new Plan(toEmbed, toDelete, skipped);
    }

    /**
     * Chỉ dữ liệu công khai (bước 4). Sắp mọi danh sách theo thứ tự cố định để bản băm ổn định.
     */
    private SupplierEmbeddingText textOf(Supplier s) {
        List<String> wards = s.getDeliveryWards().stream()
                .sorted(Comparator.comparing((Ward w) -> w.getProvince().getName()).thenComparing(Ward::getName))
                .map(w -> w.getName() + ", " + w.getProvince().getName())
                .toList();
        List<String> mealTypes = s.getMealTypes().stream()
                .sorted(Comparator.comparing(MealType::getId))
                .map(MealType::getName)
                .toList();
        List<MealPackageRepository.SamplePriceRow> prices = packages.findSamplePrices(s.getId());   // đã sắp theo mã gói
        Map<Long, MealPackage> byId = packages.findAllById(prices.stream().map(MealPackageRepository.SamplePriceRow::getId).toList())
                .stream().collect(Collectors.toMap(MealPackage::getId, Function.identity()));
        List<String> samples = prices.stream()
                .map(r -> byId.get(r.getId()))
                .map(p -> p.getName() + ": " + String.join("; ", SupplierSearchService.summary(p)))
                .toList();
        return new SupplierEmbeddingText(s.getId(), s.getDisplayName(), s.getLegalName(), mealTypes,
                s.isServesSavory(), s.isServesVegetarian(), s.getMinCapacity(), s.getMaxCapacity(),
                s.getDailyOutput(), wards, samples);
    }
}
