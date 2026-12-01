# Mở rộng UC-12: tìm kiếm nhà cung cấp theo ngữ nghĩa với Qdrant (bản gọn)

> Bản rút gọn của `ai-tim-kiem-ngu-nghia-qdrant.md`, dành cho người mới tiếp cận Spring AI. Vẫn dùng Ollama (`bge-m3`) và Qdrant như ADR-009, nhưng làm theo đúng cách tài liệu chính thức của Spring AI hướng dẫn (https://docs.spring.io/spring-ai/reference/api/vectordbs/qdrant.html): khai báo starter, cấu hình, rồi gọi `vectorStore.add` để ghi và `vectorStore.similaritySearch` để tìm. Bước 8 thêm model chat `qwen3:8b` tách số suất, giá, suất chay, ca ăn trong câu tìm kiếm thành bộ lọc. Các phần dành cho vận hành thật (bản băm, API quản trị, bộ nhớ đệm) để ở bản đầy đủ.
>
> Trạng thái: Đang làm. Mã trong file này chưa được biên dịch thử; làm xong bước nào thì chạy phần Kiểm tra của bước đó.

## 1. Mục tiêu

Ô từ khóa trên trang tìm kiếm nhà cung cấp hiểu được mô tả nhu cầu. Gõ "suất chay ca tối" thì các nhà cung cấp có suất chay, phục vụ ca tối được đưa lên đầu dù tên của họ không chứa các chữ đó. Gõ đúng tên thì nhà cung cấp đó vẫn đứng đầu như hiện nay. Gõ "suất chay cho 300 công nhân ca tối, giá dưới 40k" thì hệ thống tự áp bộ lọc 300 suất, suất chay, ca Tối, giá đến 40.000đ và hiện cách hiểu cho người dùng thấy.

## 2. Cách hoạt động

| Thành phần | Vai trò |
|---|---|
| Ollama với mô hình `bge-m3` | Đổi một đoạn văn thành vector (mảng 1.024 số). Hai đoạn văn gần nghĩa cho hai vector gần nhau |
| Ollama với mô hình chat `qwen3:8b` | Đọc câu tìm kiếm, tách số suất, giá, suất chay, ca ăn thành bộ lọc (bước 8). Vector không so được con số nên cần bước này |
| Qdrant | Lưu vector của từng nhà cung cấp, tìm các vector gần vector của câu truy vấn nhất |
| Spring AI | Gói Ollama và Qdrant sau một interface `VectorStore`. Gọi `add` thì Spring AI tự gọi Ollama lấy vector rồi ghi Qdrant; gọi `similaritySearch` thì tự lấy vector của câu truy vấn rồi hỏi Qdrant |
| PostgreSQL | Vẫn là nguồn dữ liệu gốc. Mọi quy tắc hiển thị và bộ lọc vẫn chạy bằng SQL; Qdrant chỉ trả danh sách mã nhà cung cấp |

Hai luồng:

1. Ghi: 5 phút một lần, backend dựng một đoạn mô tả cho mỗi nhà cung cấp đang công khai và gọi `vectorStore.add`. Mỗi nhà cung cấp luôn có cùng một id, nên lần ghi sau đè lên lần trước.
2. Tìm: khi có từ khóa, backend lấy các nhà cung cấp khớp tên (như cũ) rồi nối thêm các nhà cung cấp gần nghĩa, chạy lại bộ lọc bằng SQL trên tập đó và trả về theo thứ tự đã nối.

## 3. Khác bản đầy đủ ở đâu

| Bản đầy đủ | Bản gọn | Hệ quả |
|---|---|---|
| Tạo collection bằng lệnh `curl` | `initialize-schema: true`, Spring AI tự tạo | Khi đã bật tính năng, backend cần Qdrant đang chạy mới khởi động được. Muốn chạy không có Qdrant thì xóa khối `spring.ai` trong `application-local.yaml` |
| Migration V28, ba cột trạng thái, so bản băm | Không có. Mỗi lượt ghi lại toàn bộ | Mỗi lượt gọi Ollama cho mọi nhà cung cấp (khoảng 3 giây với 11 nhà cung cấp demo) |
| Xóa vector khi nhà cung cấp bị ẩn | Không xóa | Vô hại: câu SQL ở bước 5 vẫn áp điều kiện hiển thị nên nhà cung cấp bị ẩn không bao giờ hiện ra |
| `AiProperties`, nhóm cấu hình `app.ai.semantic-search` | Hai hằng số trong mã | Đổi ngưỡng thì sửa mã |
| API quản trị, `SupplierEmbeddingWorker`, bộ nhớ đệm kết quả, Phần mở rộng A | Không có | Muốn cập nhật vector ngay thì khởi động lại backend |
| Bước 11 model chat: hai record, bộ nhớ đệm, làm nóng model, tham số `interpret` và nút "Tìm đúng nguyên văn" | Bước 8: một record kèm hàm kiểm, không đệm, không làm nóng; người dùng sửa câu hoặc chọn trên form khi model hiểu sai | Mỗi lần tìm có từ khóa gọi model khoảng 2 giây; câu đầu tiên sau khi khởi động khoảng 9 giây |

Số liệu đo ở bản đầy đủ (mục 2.3) vẫn đúng cho bản này, vì cùng mô hình và cùng đoạn mô tả.

## 4. Các file

| File | Việc |
|---|---|
| `pom.xml` | Hai starter và BOM của Spring AI (bước 2) |
| `application.yaml`, `application-local.yaml` | Tắt mặc định, bật trên máy có Ollama và Qdrant (bước 2) |
| `service/supplier/SupplierEmbeddingText.java` | Đoạn mô tả một nhà cung cấp (bước 3) |
| `service/supplier/SupplierEmbeddingService.java` | Ghi và tìm vector (bước 4) |
| `scheduler/ScheduledJobs.java` | Gọi ghi vector 5 phút một lần (bước 4) |
| `repository/supplier/SupplierRepository.java`, `service/supplier/SupplierSearchService.java` | Ghép vào API tìm kiếm (bước 5) |
| `frontend/src/features/supplier/search-format.ts`, `components/supplier-search.tsx` | Thêm lựa chọn "Phù hợp nhất" (bước 6) |
| `src/test/java/www/n14/supplier/SupplierSemanticSearchTests.java` | Test với `VectorStore` giả (bước 7) |
| `dto/supplier/SearchInterpretation.java`, `service/supplier/SearchQueryParser.java`, `dto/supplier/SupplierSearchResponse.java`, `SearchInterpretationTests.java` | Tách con số bằng model chat (bước 8) |

Đường dẫn backend tính từ `development/backend/src/main/java/www/n14/` (Java) và `development/backend/src/main/resources/` (cấu hình).

## 5. Các bước thực hiện

### Bước 0. Dọn phần đã làm theo bản đầy đủ

Nếu working tree đang có mã làm theo bản đầy đủ thì dọn trước, nếu không thì bỏ qua bước này.

1. Xem lại thay đổi của bốn service phát sự kiện bằng `git diff` (`SupplierVerificationService`, `SupplierProfileService`, `TemplatePriceService`, `MealPackageService`). Nếu chỉ có phần phát `SupplierSearchDataChanged` và định dạng lại comment thì hoàn tác bằng `git restore <file>`.
2. Xóa `SupplierSearchDataChanged.java`, `SupplierEmbeddingWorker.java`, `SupplierVectorIndex.java` (gộp vào bước 4), `config/AiProperties.java` và dòng đăng ký `AiProperties` nếu đã thêm.
3. Migration V28: nếu cơ sở dữ liệu cục bộ chưa chạy V28 (kiểm bằng `select version from flyway_schema_history order by installed_rank desc limit 1;`) thì xóa file `V28__supplier_embedding.sql` và ba field `embeddingHash`, `embeddedAt`, `embeddingError` cùng các phương thức liên quan trong `Supplier.java`. Nếu đã chạy thì giữ nguyên migration và field, không sửa file migration đã chạy.
4. Trong `SupplierRepository`, bỏ `findVisibleIdsIn` và `findEmbeddedButHiddenIds`, giữ `findVisibleIds`.

### Bước 1. Cài Ollama và chạy Qdrant

```bash
# Ollama: cài từ ollama.com, rồi tải mô hình embedding (1,2 GB)
ollama pull bge-m3

# Qdrant bằng Docker; dữ liệu lưu ở ~/qdrant-data nên tắt container không mất
docker run -d --name qdrant -p 6333:6333 -p 6334:6334 \
  -v "$HOME/qdrant-data:/qdrant/storage" qdrant/qdrant
```

Vì sao: Spring AI gọi Qdrant qua gRPC ở cổng 6334; cổng 6333 dành cho trang quản trị `http://localhost:6333/dashboard`, dùng để xem dữ liệu đã ghi. Không cần tạo collection, Spring AI tự tạo ở lần khởi động đầu.

Kiểm tra: `curl http://localhost:11434/api/embed -d '{"model": "bge-m3", "input": "suất chay"}'` trả JSON có mảng `embeddings`; mở trang quản trị Qdrant được.

### Bước 2. Thư viện và cấu hình

1. `pom.xml`: thêm BOM vào `<dependencyManagement>` và hai starter vào `<dependencies>`. BOM ghi sẵn phiên bản cho cả bộ Spring AI nên hai starter không cần ghi phiên bản.

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.springframework.ai</groupId>
      <artifactId>spring-ai-bom</artifactId>
      <version>2.0.2</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>

<!-- trong <dependencies> -->
<dependency>
  <groupId>org.springframework.ai</groupId>
  <artifactId>spring-ai-starter-model-ollama</artifactId>
</dependency>
<dependency>
  <groupId>org.springframework.ai</groupId>
  <artifactId>spring-ai-starter-vector-store-qdrant</artifactId>
</dependency>
```

2. `application.yaml`: tắt mặc định, dưới `spring:`. Test và máy chưa cài Ollama, Qdrant vẫn chạy như cũ.

```yaml
spring:
  ai:
    model:
      embedding: none
      chat: none        # starter Ollama còn tạo model chat, hệ thống không dùng
    vectorstore:
      type: none
```

3. `application-local.yaml` trên máy đã có Ollama và Qdrant: bật lại. Chép cùng khối vào `application-local.example.yaml` để thành viên khác thấy.

```yaml
spring:
  ai:
    model:
      embedding: ollama
    ollama:
      base-url: http://localhost:11434
      embedding:
        model: bge-m3
    vectorstore:
      type: qdrant
      qdrant:
        host: localhost
        port: 6334
        collection-name: supplier_profile
        initialize-schema: true   # Spring AI tự tạo collection với số chiều của bge-m3
```

Vì sao: có starter trên classpath thì Spring Boot tự tạo bean `EmbeddingModel` và `VectorStore` theo các thuộc tính trên, không phải viết lớp cấu hình. Chạy `./mvnw spring-boot:run` dùng hồ sơ `local` nên đọc `application-local.yaml`; test dùng hồ sơ `test` nên luôn tắt.

Kiểm tra: `./mvnw -q compile` không lỗi. Khởi động backend khi Qdrant đang chạy: trang quản trị Qdrant có collection `supplier_profile`.

### Bước 3. Đoạn mô tả nhà cung cấp

File: tạo `service/supplier/SupplierEmbeddingText.java`.

```java
package www.n14.service.supplier;

import java.util.List;

/**
 * Đoạn mô tả một nhà cung cấp đem đi embedding (mở rộng UC-12). Chỉ dữ liệu đã công khai trên hồ sơ
 * (UC-12 bước 6); không thêm liên hệ, mã số thuế, ngân hàng món.
 */
public record SupplierEmbeddingText(String displayName, String legalName, List<String> mealTypes,
        boolean servesSavory, boolean servesVegetarian, Integer minCapacity, Integer maxCapacity,
        Integer dailyOutput, List<String> deliveryWards, List<String> samplePackages) {

    public String text() {
        StringBuilder b = new StringBuilder();
        b.append("Nhà cung cấp suất ăn công nghiệp ").append(displayName).append('.');
        if (legalName != null) {
            b.append(" Tên pháp lý: ").append(legalName).append('.');
        }
        b.append(" Phục vụ các ca: ").append(String.join(", ", mealTypes)).append('.');
        b.append(servesVegetarian ? " Có suất chay." : " Không có suất chay.");
        if (servesSavory) {
            b.append(" Có suất mặn.");
        }
        b.append(" Quy mô phục vụ từ ").append(minCapacity).append(" đến ").append(maxCapacity).append(" suất.");
        if (dailyOutput != null) {
            b.append(" Sản lượng bếp ").append(dailyOutput).append(" suất mỗi ngày.");
        }
        b.append(" Giao hàng tới: ").append(String.join(", ", deliveryWards)).append('.');
        samplePackages.forEach(p -> b.append(" Gói suất mẫu ").append(p).append('.'));
        return b.toString();
    }
}
```

Vì sao:

- Bảng `supplier` không có cột mô tả tự do. Nếu chỉ đưa tên vào vector thì tìm theo nghĩa không hơn gì khớp tên, nên ghép các trường có ý nghĩa thành một đoạn văn. Mô hình hiểu câu văn tự nhiên tốt hơn danh sách từ khóa rời.
- Chỉ dùng dữ liệu đã công khai, vì kết quả tìm kiếm gián tiếp để lộ nội dung trong vector, và Spring AI còn lưu nguyên đoạn văn trong Qdrant.
- `record` là lớp dữ liệu bất biến của Java: khai báo các thành phần trong ngoặc là có sẵn constructor và getter.

Đổi trong `SupplierSearchService`: hàm `summary(MealPackage)` đang `private static`, bỏ chữ `private` để bước 4 dùng lại. Đoạn mô tả gói suất nhờ đó giống hệt cách hồ sơ công khai hiển thị.

### Bước 4. Ghi và tìm vector

File: tạo `service/supplier/SupplierEmbeddingService.java`.

```java
package www.n14.service.supplier;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.entity.account.Ward;
import www.n14.entity.menu.MealType;
import www.n14.entity.supplier.Supplier;
import www.n14.repository.menu.MealPackageRepository;
import www.n14.repository.menu.MealPackageRepository.SamplePriceRow;
import www.n14.repository.supplier.SupplierRepository;

/** Mở rộng UC-12: ghi vector nhà cung cấp vào Qdrant và tìm nhà cung cấp gần nghĩa, qua VectorStore của Spring AI. */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierEmbeddingService {

    static final int TOP_K = 100;           // số kết quả gần nghĩa tối đa
    static final double MIN_SCORE = 0.45;   // đo trên dữ liệu demo: đúng lĩnh vực 0,46 đến 0,61, không liên quan tối đa 0,437

    private final ObjectProvider<VectorStore> store;
    private final SupplierRepository suppliers;
    private final MealPackageRepository packages;

    /** Spring AI bật (có bean VectorStore). Cấu hình mặc định và test thì không. */
    public boolean enabled() {
        return store.getIfAvailable() != null;
    }

    /**
     * Ghi lại vector của mọi nhà cung cấp đang công khai; ScheduledJobs gọi 5 phút một lần.
     * shortcut: giữ giao dịch đọc trong lúc gọi Ollama và ghi lại toàn bộ mỗi lượt, ổn với vài trăm nhà cung cấp;
     * nhiều hơn thì làm theo bản đầy đủ (so bản băm, gọi Ollama ngoài giao dịch).
     */
    @Transactional(readOnly = true)
    public void reindex() {
        if (!enabled()) {
            return;
        }
        List<Document> docs = suppliers.findAllById(suppliers.findVisibleIds()).stream()
                .map(s -> new Document(documentId(s.getId()), textOf(s).text(), Map.of("supplierId", s.getId())))
                .toList();
        if (!docs.isEmpty()) {
            store.getObject().add(docs);    // Spring AI gọi Ollama lấy vector rồi ghi Qdrant
        }
        log.info("Supplier embeddings written: {}", docs.size());
    }

    /** Mã nhà cung cấp gần nghĩa, gần nhất trước. Ollama hoặc Qdrant lỗi thì trả rỗng để tìm kiếm quay về khớp tên. */
    public List<Long> nearest(String query) {
        try {
            return store.getObject().similaritySearch(SearchRequest.builder()
                            .query(query).topK(TOP_K).similarityThreshold(MIN_SCORE).build())
                    .stream()
                    // Ghi vào là Long nhưng Qdrant trả về chuỗi: đọc qua String để đúng cả hai kiểu.
                    .map(d -> Long.valueOf(String.valueOf(d.getMetadata().get("supplierId"))))
                    .toList();
        } catch (RuntimeException e) {
            log.warn("Semantic search unavailable, falling back to name match", e);
            return List.of();
        }
    }

    /** Spring AI chỉ nhận id dạng UUID; cùng nhà cung cấp luôn ra cùng UUID nên lần ghi sau đè lần trước. */
    static String documentId(long supplierId) {
        return UUID.nameUUIDFromBytes(("supplier:" + supplierId).getBytes(StandardCharsets.UTF_8)).toString();
    }

    private SupplierEmbeddingText textOf(Supplier s) {
        List<String> wards = s.getDeliveryWards().stream()
                .sorted(Comparator.comparing(Ward::getName))
                .map(w -> w.getName() + ", " + w.getProvince().getName())
                .toList();
        List<String> mealTypes = s.getMealTypes().stream()
                .sorted(Comparator.comparing(MealType::getId))
                .map(MealType::getName)
                .toList();
        List<String> samples = packages.findAllById(packages.findSamplePrices(s.getId()).stream()
                        .map(SamplePriceRow::getId).toList()).stream()
                .map(p -> p.getName() + ": " + String.join("; ", SupplierSearchService.summary(p)))
                .toList();
        return new SupplierEmbeddingText(s.getDisplayName(), s.getLegalName(), mealTypes, s.isServesSavory(),
                s.isServesVegetarian(), s.getMinCapacity(), s.getMaxCapacity(), s.getDailyOutput(), wards, samples);
    }
}
```

Thêm vào `SupplierRepository`, ngay dưới hằng `VISIBLE` (nếu chưa có):

```java
/** Mở rộng UC-12: mọi nhà cung cấp đang hiện trên trang tìm kiếm (BR-12.1). */
@Query(value = "select s.id from supplier s where " + VISIBLE + " order by s.id", nativeQuery = true)
List<Long> findVisibleIds();
```

Thêm vào `ScheduledJobs` một field và một phương thức:

```java
private final SupplierEmbeddingService embeddings;

/** Mở rộng UC-12: ghi lại vector nhà cung cấp; Spring AI tắt thì reindex() thoát ngay. */
@Scheduled(fixedDelayString = "PT5M", initialDelayString = "${app.jobs.initial-delay:PT20S}")
public void reindexSupplierEmbeddings() {
    try {
        embeddings.reindex();
    } catch (RuntimeException e) {
        log.warn("Supplier embedding reindex failed, retry next scan", e);
    }
}
```

Vì sao:

- `ObjectProvider<VectorStore>` thay vì `VectorStore`: khi Spring AI tắt thì không có bean `VectorStore`; tiêm thẳng sẽ làm backend không khởi động được. `getIfAvailable()` trả null khi không có bean.
- `Document` là kiểu của Spring AI cho một mục trong cơ sở dữ liệu vector, gồm id, văn bản và metadata. Metadata chỉ cần `supplierId` để biết kết quả là nhà cung cấp nào.
- `@Transactional(readOnly = true)` để đọc được các quan hệ lazy (`getDeliveryWards()`, `getMealTypes()`, các phần của gói suất) mà không gặp `LazyInitializationException`. Annotation chỉ có tác dụng khi gọi từ bean khác, ở đây là `ScheduledJobs`.
- `fixedDelay` đợi lượt trước xong mới đếm 5 phút, nên hai lượt không bao giờ chạy chồng nhau.
- `application-test.yaml` đặt `app.jobs.initial-delay: PT24H`, nên lượt ghi không chạy chen vào test.

Kiểm tra: khởi động backend, sau khoảng 20 giây log có `Supplier embeddings written: 11` (dữ liệu demo); trang quản trị Qdrant thấy 11 điểm trong collection `supplier_profile`.

### Bước 5. Ghép vào API tìm kiếm

1. Thêm vào `SupplierRepository` truy vấn lọc trong một tập mã cho trước. Dùng lại đúng phần `select` của `search` và hằng `SEARCH_WHERE`, nên mọi quy tắc hiển thị và bộ lọc giữ nguyên:

```java
/** Mở rộng UC-12: như search nhưng giới hạn trong các mã ứng viên, không phân trang. */
@Query(value = """
        select s.id as "id", s.display_name as "displayName", s.avatar_file_key is not null as "hasAvatar",
               s.min_capacity as "minCapacity", s.max_capacity as "maxCapacity",
               s.serves_vegetarian as "servesVegetarian", p.min_price as "minPrice", p.max_price as "maxPrice"
        from supplier s
        cross join lateral (select min(t.sample_price) as min_price, max(t.sample_price) as max_price
                            from template_price_item t join meal_package mp on mp.id = t.meal_package_id
                            where t.supplier_id = s.id and mp.deleted_at is null) p
        """ + SEARCH_WHERE + " and s.id in (:ids)", nativeQuery = true)
List<SearchRow> searchAmong(Collection<Long> ids, String q, Long wardId, Integer minCapacity, Boolean vegetarian,
        Long mealTypeId, BigDecimal maxPrice);
```

So phần `select` với câu `search` hiện có trong file; nếu khác thì chép theo câu `search`.

2. Trong `SupplierSearchService`:

```java
static final String SORT_RELEVANCE = "relevance";   // không có từ khóa thì như price_asc

private final SupplierEmbeddingService embeddings;
```

Trong `search(...)`, nhận thêm giá trị `relevance` và chọn nhánh:

```java
boolean badSort = sort != null && !sort.equals(SORT_ASC) && !sort.equals(SORT_DESC)
        && !sort.equals(SORT_RELEVANCE);
// ... giữ nguyên phần tính key, ward ...
Page<SearchRow> rows = key != null && embeddings.enabled()
        ? semanticPage(key, q.strip(), ward, minCapacity, vegetarian, mealTypeId, maxPrice, sort, page)
        : suppliers.search(key, ward, minCapacity, vegetarian, mealTypeId, maxPrice,
                SORT_DESC.equals(sort), PageRequest.of(page, PAGE_SIZE));
// ... phần dựng thẻ kết quả từ rows giữ nguyên ...
```

Thêm phương thức (import `java.util.ArrayList`, `java.util.Objects`, `java.util.stream.Stream`, `org.springframework.data.domain.PageImpl`):

```java
/** Mở rộng UC-12: khớp tên trước (như cũ), gần nghĩa sau; lọc bằng SQL rồi phân trang trong bộ nhớ. */
private Page<SearchRow> semanticPage(String key, String query, Long ward, Integer minCapacity, Boolean vegetarian,
        Long mealTypeId, BigDecimal maxPrice, String sort, int page) {
    List<Long> byName = suppliers.search(key, ward, minCapacity, vegetarian, mealTypeId, maxPrice, false,
            PageRequest.of(0, SupplierEmbeddingService.TOP_K)).map(SearchRow::getId).toList();
    List<Long> order = Stream.concat(byName.stream(), embeddings.nearest(query).stream()).distinct().toList();
    Map<Long, SearchRow> found = order.isEmpty() ? Map.of()
            : suppliers.searchAmong(order, null, ward, minCapacity, vegetarian, mealTypeId, maxPrice).stream()
                    .collect(Collectors.toMap(SearchRow::getId, Function.identity()));
    List<SearchRow> ranked = new ArrayList<>(order.stream().map(found::get).filter(Objects::nonNull).toList());
    if (SORT_ASC.equals(sort) || SORT_DESC.equals(sort)) {
        // BR-12.4: giá mẫu thấp nhất, chưa có giá xếp cuối
        Comparator<BigDecimal> price = SORT_DESC.equals(sort) ? Comparator.reverseOrder() : Comparator.naturalOrder();
        ranked.sort(Comparator.comparing(SearchRow::getMinPrice, Comparator.nullsLast(price)));
    }
    int from = Math.min(page * PAGE_SIZE, ranked.size());
    return new PageImpl<>(ranked.subList(from, Math.min(from + PAGE_SIZE, ranked.size())),
            PageRequest.of(page, PAGE_SIZE), ranked.size());
}
```

Vì sao:

- Nhánh mới chỉ chạy khi có từ khóa và Spring AI bật; mọi trường hợp khác chạy đúng mã cũ, nên các test hiện có của UC-12 không đổi.
- Khớp tên đứng trước để người gõ đúng tên vẫn thấy nhà cung cấp đó đầu tiên. `Stream.concat(...).distinct()` nối hai danh sách, bỏ mã trùng và giữ thứ tự xuất hiện đầu tiên.
- `searchAmong` nhận `q` là null để bỏ điều kiện khớp tên trong `SEARCH_WHERE`, các bộ lọc khác giữ nguyên. Nhà cung cấp gần nghĩa nhưng chưa xác minh hay đã bị ẩn vẫn bị loại ở đây, nên không cần xóa vector của họ.
- `PageImpl` là cài đặt sẵn của `Page` trong Spring Data, nên phần dựng thẻ kết quả phía sau dùng lại nguyên vẹn.

Kiểm tra: `curl -G http://localhost:8080/api/public/suppliers --data-urlencode "q=suất chay ca tối"` trả các nhà cung cấp có suất chay ở đầu; `--data-urlencode "q=Phúc Lộc"` vẫn đưa Bếp Phúc Lộc lên đầu. Chạy `docker stop qdrant` rồi gọi lại: vẫn trả 200, chỉ còn kết quả khớp tên; chạy lại bằng `docker start qdrant`.

Thứ tự theo độ phù hợp khi có từ khóa là thay đổi so với BR-12.4, còn chờ câu hỏi Q-95 (đề xuất).

### Bước 6. Frontend

Theo quy tắc phát triển, sửa thiết kế UC-12 trong `design/ui/` và được xác nhận trước khi code giao diện.

1. `development/frontend/src/features/supplier/search-format.ts`: thêm `relevance` vào kiểu và đặt làm mặc định.

```ts
export type SearchFilter = {
  q: string; province: string; wardId: string; minCapacity: string; vegetarian: boolean;
  mealTypeId: string; maxPrice: string; sort: "relevance" | "price_asc" | "price_desc";
};

export const EMPTY_FILTER: SearchFilter = {
  q: "", province: "", wardId: "", minCapacity: "", vegetarian: false, mealTypeId: ALL, maxPrice: "", sort: "relevance",
};
```

2. `development/frontend/src/features/supplier/components/supplier-search.tsx`: đổi nhãn ô từ khóa và thêm lựa chọn sắp xếp.

```tsx
<FieldLabel htmlFor="q">Tên hoặc nhu cầu</FieldLabel>
<Input id="q" placeholder="vd suất chay ca tối" {...form.register("q")} />
```

```tsx
<SelectItem value="relevance">Phù hợp nhất</SelectItem>
<SelectItem value="price_asc">Giá tăng dần</SelectItem>
<SelectItem value="price_desc">Giá giảm dần</SelectItem>
```

3. `search-format.test.ts`: đổi giá trị mong đợi `sort: "price_asc"` của test `toSearchQuery(EMPTY_FILTER, ...)` thành `sort: "relevance"`.

Tham số `sort` của API là chuỗi tự do nên không phải chạy lại `npm run gen:api`.

Kiểm tra: `npm run build` và `npm test -- --run` qua; trên trình duyệt, nhập mô tả nhu cầu thấy kết quả theo độ phù hợp, chọn "Giá tăng dần" thấy thứ tự đổi.

### Bước 7. Test

File: tạo `development/backend/src/test/java/www/n14/supplier/SupplierSemanticSearchTests.java`. Không cần Ollama hay Qdrant: `@MockitoBean VectorStore` tạo một bean giả, nhờ đó `enabled()` là true dù cấu hình test tắt Spring AI.

```java
package www.n14.supplier;

import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import www.n14.entity.supplier.Supplier;
import www.n14.service.supplier.SupplierEmbeddingService;
import www.n14.support.IntegrationTest;

/** Mở rộng UC-12 với VectorStore giả: không cần Ollama, Qdrant. */
class SupplierSemanticSearchTests extends IntegrationTest {

    static final String SEARCH = "/api/public/suppliers";

    @MockitoBean VectorStore store;
    @Autowired SupplierEmbeddingService embeddings;

    long ward;
    long dinner;

    @BeforeEach
    void setUp() {
        ward = ward("Phường Linh Trung", "TP. Hồ Chí Minh");
        dinner = jdbc.queryForObject("insert into meal_type (name) values ('Tối') returning id", Long.class);
    }

    long supplier(String displayName) {
        long id = jdbc.queryForObject("insert into supplier (legal_name, display_name, status, min_capacity, "
                + "max_capacity, serves_savory, serves_vegetarian, search_text) values (?, ?, 'VERIFIED', 10, 500, "
                + "true, true, ?) returning id", Long.class, "Công ty " + displayName, displayName,
                Supplier.searchKey(displayName) + " " + Supplier.searchKey("Công ty " + displayName));
        jdbc.update("insert into supplier_ward (supplier_id, ward_id) values (?, ?)", id, ward);
        jdbc.update("insert into supplier_meal_type (supplier_id, meal_type_id) values (?, ?)", id, dinner);
        return id;
    }

    static Document hit(long supplierId) {
        return Document.builder().id(UUID.randomUUID().toString()).text("x")
                .metadata(Map.of("supplierId", String.valueOf(supplierId))).build();
    }

    @Test
    void nameMatchesComeFirstThenMeaningAndHiddenSuppliersAreDropped() throws Exception {
        long byName = supplier("Bếp Chay Tối");
        long byMeaning = supplier("An Lạc");
        long hidden = supplier("Chờ Xác Minh");
        jdbc.update("update supplier set status = 'PENDING_VERIFICATION' where id = ?", hidden);
        when(store.similaritySearch(any(SearchRequest.class)))
                .thenReturn(List.of(hit(hidden), hit(byMeaning), hit(byName)));

        mvc.perform(get(SEARCH).param("q", "chay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id").value(contains((int) byName, (int) byMeaning)))
                .andExpect(jsonPath("$.totalItems").value(2));
    }

    @Test
    void vectorStoreFailureFallsBackToNameMatch() throws Exception {
        long byName = supplier("Bếp Chay Tối");
        supplier("An Lạc");
        when(store.similaritySearch(any(SearchRequest.class))).thenThrow(new IllegalStateException("Qdrant down"));

        mvc.perform(get(SEARCH).param("q", "chay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id").value(contains((int) byName)));
    }

    @Test
    void reindexWritesOnlyVisibleSuppliers() {
        supplier("Bếp Xanh");
        long hidden = supplier("Chờ Xác Minh");
        jdbc.update("update supplier set status = 'PENDING_VERIFICATION' where id = ?", hidden);

        embeddings.reindex();

        verify(store).add(argThat((List<Document> docs) -> docs.size() == 1
                && docs.get(0).getText().contains("Bếp Xanh")));
    }
}
```

Tên trường trong JSON (`items`, `totalItems`) và các hàm `ward(...)`, `jdbc`, `mvc` lấy theo `SupplierSearchTests` và `IntegrationTest` hiện có; khác thì sửa theo đó.

Chạy: `./mvnw test` trong `development/backend`, không đặt `SPRING_DATASOURCE_URL` (biến này làm test chạy và xóa dữ liệu trên cơ sở dữ liệu đó).

### Bước 8. Tách con số bằng model chat

Mục đích: người dùng gõ cả câu như "suất chay cho 300 công nhân ca tối, giá dưới 40k"; hệ thống hiểu thành bộ lọc (300 suất, suất chay, ca Tối, giá đến 40.000đ) và áp như khi chọn trên form. Vector ở bước 4 không so được con số, nên phần số cần một model chat đọc câu.

Cách hoạt động:

1. Có từ khóa thì backend gửi câu tới model chat `qwen3:8b` qua Spring AI, nhận về một record Java gồm số suất, giá, suất chay, ca ăn và phần chữ còn lại.
2. Backend kiểm từng giá trị, bỏ giá trị vô lý, rồi ghép với bộ lọc trên form. Giá trị người dùng đã chọn trên form được ưu tiên.
3. Phần chữ còn lại thay câu gốc khi khớp tên và tìm theo nghĩa ở bước 5.
4. Phản hồi có thêm trường `interpreted` để giao diện hiện "Đã hiểu: 300 suất, Suất chay, Ca tối, Giá đến 40.000đ". Người dùng thấy ngay khi model hiểu sai và sửa lại câu.

Số đo ở bản đầy đủ (bước 11.0): 5/5 câu thử hiểu đúng; khoảng 2 đến 3,5 giây mỗi câu, 8,6 giây ở câu đầu khi model phải nạp; model chiếm 5,6 GB bộ nhớ. Lần thử đầu khi chưa kiểm giá trị từng hiểu "35 nghìn một phần" thành 35.000 suất, vì vậy bước kiểm ở mục 8.2 là bắt buộc.

#### 8.1. Cài model và cấu hình

```bash
ollama pull qwen3:8b      # 5,2 GB
```

Thêm vào `application-local.yaml` (gộp vào khối `spring.ai` đã có ở bước 2). `application.yaml` đã có `spring.ai.model.chat: none` nên test và máy chưa cài không bị ảnh hưởng.

```yaml
spring:
  http:
    clients:
      read-timeout: 15s        # trần chờ Ollama; lần nạp model đo được 8,6 giây
  ai:
    model:
      chat: ollama
    ollama:
      chat:
        model: qwen3:8b
        think: false           # qwen3 mặc định suy luận trước khi trả lời, chậm hơn nhiều
        temperature: 0         # cùng câu luôn cho cùng cách hiểu
        keep-alive: 24h        # giữ model trong bộ nhớ giữa các lần tìm
```

Lưu ý: tên thuộc tính là `spring.http.clients` (có chữ s); phép thử ở bản đầy đủ cho thấy `spring.http.client.read-timeout` không có tác dụng.

#### 8.2. Record cách hiểu

File: tạo `dto/supplier/SearchInterpretation.java`.

```java
package www.n14.dto.supplier;

import java.util.List;

/**
 * Mở rộng UC-12: bộ lọc tách từ câu tìm kiếm bằng model chat. Model điền record này; checked() bỏ giá trị vô lý
 * trước khi dùng. Trả ra API để giao diện hiện cách hiểu.
 */
public record SearchInterpretation(Integer minCapacity, Integer maxPrice, Boolean vegetarian, String mealType,
        String keywords) {

    /**
     * Giữ giá trị hợp lý; ca ăn phải trùng tên một ca có thật. Null khi không còn bộ lọc nào: khi đó tìm bằng câu gốc.
     */
    public SearchInterpretation checked(List<String> mealTypeNames) {
        Integer capacity = minCapacity != null && minCapacity >= 1 && minCapacity <= 10_000 ? minCapacity : null;
        Integer price = maxPrice != null && maxPrice >= 10_000 && maxPrice <= 200_000 ? maxPrice : null;
        Boolean veg = Boolean.TRUE.equals(vegetarian) ? Boolean.TRUE : null;
        String meal = mealType == null ? null
                : mealTypeNames.stream().filter(n -> n.equalsIgnoreCase(mealType.strip())).findFirst().orElse(null);
        if (capacity == null && price == null && veg == null && meal == null) {
            return null;
        }
        String rest = keywords == null || keywords.isBlank() ? null : keywords.strip();
        return new SearchInterpretation(capacity, price, veg, meal, rest);
    }
}
```

Vì sao:

- Spring AI đọc câu trả lời của model thành đúng record này, nên chỉ cần một kiểu cho cả đầu ra của model lẫn dữ liệu trả về API.
- Đầu ra của model chưa đáng tin: `checked()` là chỗ duy nhất biến nó thành bộ lọc. Khoảng hợp lệ (1 đến 10.000 suất, 10.000 đến 200.000 đồng) là giới hạn cho suất ăn công nghiệp, chỉnh trong mã nếu nghiệp vụ khác.
- Không tách được bộ lọc nào thì trả null, nên câu chỉ có tên như "bếp Phúc Lộc" chạy như bước 5.

#### 8.3. Gọi model

File: tạo `service/supplier/SearchQueryParser.java`.

```java
package www.n14.service.supplier;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import www.n14.dto.supplier.SearchInterpretation;

/** Mở rộng UC-12: dùng model chat tách số suất, giá, suất chay, ca ăn khỏi câu tìm kiếm. */
@Slf4j
@Service
@RequiredArgsConstructor
public class SearchQueryParser {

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

    /**
     * Cách hiểu đã kiểm; null khi model tắt, lỗi, quá hạn hoặc không tách được gì: người gọi tìm như chưa có bước này.
     * shortcut: không đệm kết quả, mỗi lần tìm (kể cả "Xem thêm") gọi model khoảng 2 giây; cần nhanh hơn thì thêm
     * bộ nhớ đệm như bước 11.3 của bản đầy đủ.
     */
    public SearchInterpretation parse(String query, List<String> mealTypeNames) {
        ChatModel model = chatModel.getIfAvailable();
        if (model == null) {
            return null;
        }
        try {
            SearchInterpretation raw = ChatClient.create(model).prompt()
                    .system(SYSTEM.formatted(String.join(", ", mealTypeNames)))
                    .user(query)
                    .call()
                    .entity(SearchInterpretation.class);
            return raw == null ? null : raw.checked(mealTypeNames);
        } catch (RuntimeException e) {
            log.warn("Search query parsing unavailable, searching with the raw keyword", e);
            return null;
        }
    }
}
```

Vì sao:

- `ChatClient.create(model).prompt().system(...).user(query).call().entity(...)`: Spring AI gửi lời dặn (system) và câu người dùng (user) tới Ollama, tự thêm vào lời dặn một JSON schema sinh từ record, rồi đọc câu trả lời thành đối tượng Java.
- Nhận `ObjectProvider<ChatModel>`, không nhận `ChatClient.Builder`. Spring AI luôn khai báo bean builder; khi model chat tắt, xin builder sẽ ném lỗi lúc tạo bean và cả ứng dụng (kể cả test) không khởi động được.
- Lời dặn đưa sẵn tên các ca có thật (lấy từ bảng `meal_type`) để model chọn đúng tên.
- Mọi lỗi đều trả null: Ollama tắt thì tìm kiếm chạy như bước 5, người dùng không thấy lỗi.

#### 8.4. Ghép vào API tìm kiếm

1. `dto/supplier/SupplierSearchResponse.java`: thêm thành phần cuối `SearchInterpretation interpreted` (null khi không dùng).

2. `SupplierSearchService`: thêm hai field (import `www.n14.repository.menu.MealTypeRepository`, `www.n14.dto.supplier.SearchInterpretation`):

```java
private final SearchQueryParser parser;
private final MealTypeRepository mealTypes;
```

Trong `search(...)`, ngay sau đoạn kiểm `badSort`, thay dòng tính `key` bằng:

```java
boolean typed = q != null && !q.isBlank();
// Mở rộng UC-12: tách số suất, giá, suất chay, ca ăn bằng model chat; giá trị chọn trên form được ưu tiên.
List<MealType> types = typed ? mealTypes.findAll() : List.of();
SearchInterpretation interpreted = typed
        ? parser.parse(q.strip(), types.stream().map(MealType::getName).toList()) : null;
if (interpreted != null) {
    minCapacity = minCapacity != null ? minCapacity : interpreted.minCapacity();
    if (maxPrice == null && interpreted.maxPrice() != null) {
        maxPrice = BigDecimal.valueOf(interpreted.maxPrice());
    }
    vegetarian = Boolean.TRUE.equals(vegetarian) ? vegetarian : interpreted.vegetarian();
    if (mealTypeId == null && interpreted.mealType() != null) {
        mealTypeId = types.stream().filter(t -> t.getName().equals(interpreted.mealType()))
                .map(MealType::getId).findFirst().orElse(null);
    }
    q = interpreted.keywords();
}
String key = q == null || q.isBlank() ? null : likeEscape(Supplier.searchKey(q));
```

Đổi điều kiện khu vực mặc định từ `key == null` thành `!typed`:

```java
ward = defaultWard != null && !typed ? defaultWard.id() : null;   // BR-12.7: có từ khóa thì bỏ
```

Cuối phương thức trả thêm `interpreted`:

```java
return new SupplierSearchResponse(cards, page, rows.getTotalPages(), rows.getTotalElements(), defaultWard,
        interpreted);
```

Vì sao:

- Gán lại các tham số `minCapacity`, `maxPrice`... ngay trong phương thức để phần còn lại (câu SQL, nhánh tìm theo nghĩa ở bước 5) dùng nguyên, không phải sửa.
- Phần chữ còn lại thay câu gốc khi khớp tên và tìm theo nghĩa, vì câu gốc có con số sẽ không khớp tên nào. Không còn chữ nào thì chỉ lọc, theo thứ tự giá như BR-12.4.
- `!typed` thay cho `key == null`: nếu không, Admin doanh nghiệp gõ "suất chay 300 người" (sau khi tách không còn từ khóa) sẽ bị áp khu vực mặc định, trái BR-12.7.
- Đoạn mã trên phải nằm trước dòng chọn nhánh ở bước 5. Lời gọi `semanticPage(key, q.strip(), ...)` giữ nguyên và nhận giá trị `q` mới; khi không còn chữ nào thì `key` là null nên nhánh đó không chạy.

#### 8.5. Frontend

Sau khi backend chạy với mã mới, chạy `npm run gen:api` để kiểu phản hồi có trường `interpreted`.

1. `search-format.ts`: thêm hàm dựng nhãn.

```ts
/** Mở rộng UC-12: nhãn "Đã hiểu" từ cách backend hiểu câu tìm kiếm. */
export function formatInterpretation(i: {
  minCapacity?: number; maxPrice?: number; vegetarian?: boolean; mealType?: string; keywords?: string;
}) {
  const parts: string[] = [];
  if (i.minCapacity) parts.push(`${number.format(i.minCapacity)} suất`);
  if (i.vegetarian) parts.push("Suất chay");
  if (i.mealType) parts.push(`Ca ${i.mealType.toLowerCase()}`);
  if (i.maxPrice) parts.push(`Giá đến ${number.format(i.maxPrice)}đ`);
  if (i.keywords) parts.push(`"${i.keywords}"`);
  return parts;
}
```

2. `components/supplier-search.tsx`: lấy `const interpreted = search.data?.pages[0]?.interpreted;` cạnh dòng `defaultWard`, import `Badge` từ `@/components/ui/badge` và `formatInterpretation`, rồi đặt khối sau ngay đầu `<section aria-label="Kết quả">`:

```tsx
{interpreted && (
  <div aria-label="Cách hiểu câu tìm kiếm" className="flex flex-wrap items-center gap-2">
    <span>Đã hiểu:</span>
    {formatInterpretation(interpreted).map((t) => <Badge key={t} variant="secondary">{t}</Badge>)}
  </div>
)}
```

3. `search-format.test.ts`: thêm test

```ts
it("formatInterpretation lists understood filters in order", () => {
  expect(formatInterpretation({ minCapacity: 300, vegetarian: true, mealType: "Tối", maxPrice: 40000 }))
    .toEqual(["300 suất", "Suất chay", "Ca tối", "Giá đến 40.000đ"]);
});
```

Người dùng thấy model hiểu sai thì sửa câu hoặc chọn bộ lọc trên form (form được ưu tiên).

#### 8.6. Test

1. Unit test cho bước kiểm, không cần Spring: tạo `development/backend/src/test/java/www/n14/supplier/SearchInterpretationTests.java`.

```java
package www.n14.supplier;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import www.n14.dto.supplier.SearchInterpretation;

/** Mở rộng UC-12: giữ giá trị hợp lý, bỏ giá trị vô lý của model chat. */
class SearchInterpretationTests {

    static final List<String> MEALS = List.of("Sáng", "Trưa", "Tối");

    @Test
    void keepsSensibleValuesAndNormalizesMealType() {
        var i = new SearchInterpretation(300, 40_000, true, "tối", " công nhân ").checked(MEALS);

        assertThat(i).isEqualTo(new SearchInterpretation(300, 40_000, true, "Tối", "công nhân"));
    }

    @Test
    void dropsAbsurdValues() {
        var i = new SearchInterpretation(35_000, 500, false, "Khuya", "cơm").checked(MEALS);

        assertThat(i).isNull();       // 35.000 suất, giá 500đ, ca không tồn tại: không còn bộ lọc nào
    }
}
```

2. Test tích hợp: thêm vào `SupplierSemanticSearchTests` (bước 7) một bean giả và một test. Bean giả mặc định trả null, nên ba test cũ vẫn chạy như trước.

```java
@MockitoBean SearchQueryParser parser;

@Test
void parsedFiltersApplyAndAreReturned() throws Exception {
    long big = supplier("An Lạc");
    long small = supplier("Bếp Nhỏ");
    jdbc.update("update supplier set max_capacity = 100 where id = ?", small);
    when(parser.parse(any(), any())).thenReturn(new SearchInterpretation(300, null, null, null, null));

    mvc.perform(get(SEARCH).param("q", "cần 300 suất"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[*].id").value(contains((int) big)))
            .andExpect(jsonPath("$.interpreted.minCapacity").value(300));
}
```

Import thêm `www.n14.dto.supplier.SearchInterpretation` và `www.n14.service.supplier.SearchQueryParser`. `SEARCH_WHERE` lọc số suất bằng `max_capacity >= minCapacity`, nên nhà cung cấp tối đa 100 suất bị loại.

Kiểm tra bằng tay: chạy backend với `qwen3:8b`, `curl -G http://localhost:8080/api/public/suppliers --data-urlencode "q=suất chay cho 300 công nhân ca tối, giá dưới 40k"` trả `interpreted` có `minCapacity` 300, `vegetarian` true, `mealType` "Tối", `maxPrice` 40000, và chỉ các nhà cung cấp thỏa cả bốn điều kiện. Thoát Ollama rồi tìm lại: vẫn trả 200, `interpreted` null.

Trước buổi demo, tìm thử một câu có con số để model được nạp sẵn; nếu không, người tìm đầu tiên chờ khoảng 9 giây.

## 6. Điều kiện hoàn thành

- `./mvnw test` qua toàn bộ, gồm sáu test mới (bước 7 và 8); `npm run build` và `npm test -- --run` qua.
- Chạy với Ollama và Qdrant trên dữ liệu demo: log ghi 11 nhà cung cấp; tìm "suất chay ca tối" đưa nhà cung cấp có suất chay lên đầu; tìm theo tên vẫn đúng.
- Tắt Qdrant khi backend đang chạy: tìm kiếm vẫn trả kết quả khớp tên, không lỗi.
- Câu "suất chay cho 300 công nhân ca tối, giá dưới 40k" hiện "Đã hiểu: 300 suất, Suất chay, Ca tối, Giá đến 40.000đ" và chỉ các nhà cung cấp thỏa cả bốn điều kiện. Thoát Ollama: tìm kiếm vẫn chạy, không hiện dòng "Đã hiểu".
- Cập nhật ADR-009 (bỏ API quản trị, model chat không đệm kết quả, collection do Spring AI tạo) nếu nhóm chốt dùng bản gọn.

## 7. Giới hạn đã chấp nhận

| Giới hạn | Khi nào nâng cấp |
|---|---|
| Vector mới có sau tối đa 5 phút, hoặc khởi động lại backend | Cần cập nhật ngay: Phần mở rộng A của bản đầy đủ |
| Mỗi lượt gọi Ollama cho mọi nhà cung cấp | Vài trăm nhà cung cấp trở lên: so bản băm (bước 3 và 6 của bản đầy đủ) |
| Không biết nhà cung cấp nào đã có vector | Cần theo dõi: API quản trị (bước 8 của bản đầy đủ) |
| Mỗi lần tìm có từ khóa gọi model chat, kể cả "Xem thêm" và câu lặp lại | Nhiều người dùng hoặc cần nhanh: bộ nhớ đệm và làm nóng model ở bước 11.3 của bản đầy đủ |
| Ollama xử lý từng yêu cầu một, model chat chiếm 5,6 GB bộ nhớ | Máy demo cần đủ bộ nhớ; tắt bằng `spring.ai.model.chat: none` |
| Đã bật tính năng thì Qdrant phải chạy trước backend | Đặt `initialize-schema: false` và tạo collection bằng `curl` như bước 1 của bản đầy đủ |
