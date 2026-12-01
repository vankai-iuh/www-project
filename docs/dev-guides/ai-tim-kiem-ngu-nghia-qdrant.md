# Mở rộng UC-12: tìm kiếm nhà cung cấp theo ngữ nghĩa với Spring AI, Ollama và Qdrant

> Bài tập riêng của nhóm, đưa vào buổi demo; ngoài 26 UC của giai đoạn 1 (ADR-006), không đưa vào đặc tả và báo cáo (ADR-009). Viết theo khung chung của `docs/dev-guides/README.md`, dành cho người đã biết Java cơ bản nhưng chưa làm việc với Spring Boot: mục 5.0 tóm tắt các khái niệm Spring cần biết, mỗi bước ghi rõ làm gì, code ở file nào, code thế nào và vì sao.
>
> Mã trong hướng dẫn đã được kiểm chứng ngày 30/11/2026 trên một bản sao backend lấy từ commit `9cbddb4`: biên dịch được, toàn bộ 394 test của backend (gồm 14 test mới ở mục 6) qua, 153 test frontend qua, chạy thử với Ollama (`bge-m3`, `qwen3:8b`) và Qdrant trên dữ liệu demo. Khi thư viện khác ví dụ thì làm theo tài liệu chính thức của phiên bản đang dùng.
>
> Trạng thái: Đang làm. Công nghệ đã chốt ở ADR-009 (30/11/2026). Còn chờ câu hỏi về thứ tự kết quả mặc định khi có từ khóa (mục 3, vấn đề 5; đề xuất Q-95).
>
> Bản gọn cho người mới tiếp cận (ngày 01/12/2026): `ai-tim-kiem-ngu-nghia-qdrant-gon.md`. Muốn chạy demo thì nên làm bản gọn trước, sau đó mới thêm các phần của file này khi cần.

## 0. Thay đổi ngày 30/11/2026: chỉ cập nhật Qdrant bằng lượt quét 5 phút

Quyết định của Mai Văn Khai: Qdrant không cập nhật theo từng thay đổi của nhà cung cấp nữa, chỉ cập nhật khi tác vụ theo lịch quét, 5 phút một lần (`app.ai.semantic-search.sync-delay: PT5M`). Cách cập nhật ngay sau khi lưu (bước 7 cũ) chuyển xuống Phần mở rộng A cuối file. Các phần khác của hướng dẫn giữ nguyên.

Hệ quả và việc cần làm khác với nội dung cũ:

| Mục | Thay đổi |
|---|---|
| Thời gian cập nhật | Nhà cung cấp vừa được xác minh, sửa hồ sơ, đổi gói suất mẫu hay giá mẫu có vector mới sau tối đa 5 phút (lượt đầu sau khi backend khởi động chạy sau 20 giây). Trong lúc chờ, tìm theo tên vẫn thấy họ ngay; tìm theo nghĩa dùng vector cũ hoặc chưa có. Quản trị cần cập nhật ngay thì gọi `POST /api/admin/supplier-embeddings/sync?supplierId=` (bước 8) |
| Bước 6 | Làm như cũ; đây là cách cập nhật duy nhất. Giữ `sync-delay: PT5M`, không tăng lên như gợi ý cũ ở bước 7 |
| Bước 7 | Bỏ qua: không tạo `SupplierSearchDataChanged`, không sửa bốn service `SupplierVerificationService`, `SupplierProfileService`, `TemplatePriceService`, `MealPackageService` |
| Bước 8 | Tạo `SupplierEmbeddingWorker` bản rút gọn ở mục 8.0 (chỉ chạy nền đồng bộ thủ công, không nhận sự kiện) |
| Mục 6 | `SupplierSemanticSearchTests` không có test `deletingSamplePackagePublishesEventAfterCommit` (chuyển sang mục A.5) |
| Bước 9 đến 11 | Không đổi |

Kiểm chứng biến thể này trên bản sao backend ngày 30/11/2026: biên dịch được, 393 test backend qua (bản có phần mở rộng A là 394 test).

Lý do kỹ thuật làm phương án này gọn hơn: các module `account`, `contract`, `menu` không phải sửa; không có luồng nền chạy theo sự kiện nên ít chỗ có thể lỗi. Đổi lại là độ trễ cập nhật tối đa một chu kỳ quét.

## 1. Mục tiêu

Ô từ khóa trên form tìm kiếm nhà cung cấp (UC-12) hiểu được mô tả nhu cầu chứ không chỉ khớp tên. Ví dụ "suất chay ca tối" hay "suất ăn cho 1000 công nhân" đưa các nhà cung cấp phù hợp lên đầu dù tên của họ không chứa các chữ đó. Khi xong:

- Mỗi nhà cung cấp đang công khai có một vector trong Qdrant. Vector được ghi hoặc cập nhật ở lượt quét định kỳ kế tiếp (5 phút một lần) sau khi nhà cung cấp được xác minh, sửa hồ sơ, đổi gói suất mẫu hay giá mẫu (mục 0).
- Vector được tạo bằng mô hình embedding chạy cục bộ qua Ollama; dữ liệu không gửi ra dịch vụ bên ngoài và không phát sinh phí theo lượt gọi.
- Backend gọi Ollama và Qdrant qua `VectorStore` của Spring AI, không tự viết client.
- `GET /api/public/suppliers` giữ nguyên tham số và kiểu phản hồi, thêm một giá trị sắp xếp `relevance`. Khi có từ khóa, hệ thống ghép kết quả khớp tên (như hiện tại) với kết quả gần nghĩa, rồi áp các bộ lọc khu vực, quy mô, suất chay, ca ăn, giá như cũ.
- Câu có con số như "suất chay cho 300 công nhân ca tối, giá dưới 40k" được model chat tách thành bộ lọc (số suất, giá, suất chay, ca ăn) và hiện lại cho người dùng thấy (bước 11).
- Quản trị nền tảng xem được nhà cung cấp nào đã có vector, đang chờ hay lỗi, và chạy đồng bộ hoặc dựng lại chỉ mục qua API quản trị.
- Khi Ollama hoặc Qdrant không trả lời, backend vẫn khởi động và tìm kiếm tự quay về cách khớp chuỗi hiện tại, người dùng không thấy lỗi.

## 2. Tổng quan

Tìm kiếm hiện tại nằm ở `SupplierSearchService.search` và câu SQL `SupplierRepository.search`. Từ khóa được chuẩn hóa bằng `Supplier.searchKey` (bỏ dấu, chữ thường) rồi so `like '%...%'` với cột `search_text`, cột này chỉ gồm tên hiển thị và tên pháp lý (BR-12.7). Vì vậy người dùng phải biết trước tên nhà cung cấp.

### 2.1. Khái niệm về tìm kiếm ngữ nghĩa

| Khái niệm | Giải thích |
|---|---|
| Embedding (vector) | Một mảng số thực (với `bge-m3` là 1.024 số) do mô hình học máy tạo ra từ một đoạn văn. Hai đoạn văn có nghĩa gần nhau cho hai mảng gần nhau, dù dùng chữ khác nhau |
| Độ tương đồng cosine | Số đo hai vector gần nhau tới đâu, trong khoảng -1 đến 1; càng lớn càng giống nghĩa. Qdrant trả số này dưới tên điểm (score) |
| Ollama | Chương trình chạy mô hình học máy trên máy của mình, nhận văn bản qua HTTP (`localhost:11434`) và trả vector |
| Qdrant | Cơ sở dữ liệu chuyên lưu vector và tìm nhanh các vector gần một vector cho trước |
| Collection, point, payload | Trong Qdrant: collection giống một bảng, point giống một dòng (gồm id, vector và payload), payload là dữ liệu kèm theo dạng JSON (ở đây là mã nhà cung cấp và văn bản) |
| Spring AI | Thư viện của Spring gói các mô hình và cơ sở dữ liệu vector sau interface chung `EmbeddingModel`, `VectorStore`; đổi Qdrant sang pgvector chỉ là đổi thư viện và cấu hình |

### 2.2. Các thành phần

| Thành phần | Vai trò | Ghi chú |
|---|---|---|
| Spring AI 2.0.2 | Cung cấp `EmbeddingModel` (gọi Ollama) và `VectorStore` (gọi Qdrant), tự cấu hình qua starter | Tài liệu Spring AI ghi bản 2.0.x hỗ trợ Spring Boot 4.0.x và 4.1.x; backend đang dùng 4.1.2 |
| Ollama với mô hình `bge-m3` | Đổi đoạn mô tả nhà cung cấp và câu truy vấn thành vector | Hỗ trợ hơn 100 ngôn ngữ, ngữ cảnh 8.192 token, bản tải 1,2 GB; đo được vector 1.024 chiều, độ dài 1 |
| Ollama với mô hình chat `qwen3:8b` | Đọc câu tìm kiếm, tách số suất, giá, suất chay, ca ăn thành bộ lọc (bước 11) | Bản tải 5,2 GB, chiếm 5,6 GB khi nạp; khoảng 2 giây mỗi câu mới |
| Qdrant | Lưu vector của từng nhà cung cấp, tìm các vector gần vector câu truy vấn nhất | Chạy riêng; Spring AI gọi qua gRPC cổng 6334, trang quản trị ở cổng 6333 |
| PostgreSQL | Vẫn là nguồn dữ liệu gốc, giữ mọi quy tắc hiển thị và bộ lọc | Qdrant chỉ trả danh sách mã nhà cung cấp kèm điểm |

Luồng tìm kiếm: backend gọi `vectorStore.similaritySearch` với câu truy vấn; Spring AI tự gửi câu đó tới Ollama lấy vector rồi hỏi Qdrant, trả tối đa 100 kết quả gần nhất kèm điểm. Backend lấy mã nhà cung cấp, chạy câu SQL lọc hiện có giới hạn trong các mã đó và sắp theo điểm.

Luồng cập nhật: một tác vụ theo lịch quét toàn bộ 5 phút một lần (bước 6); cập nhật ngay theo sự kiện là phần mở rộng A. Đồng bộ dựng đoạn mô tả, so bản băm với lần trước, chỉ gửi hồ sơ đã đổi vào `vectorStore.add`; Spring AI tự gọi Ollama và ghi Qdrant.

### 2.3. Kết quả thử nghiệm

Thử ngày 30/11/2026 trên máy phát triển (project thử Spring Boot 4.1.2, Spring AI 2.0.2, `bge-m3`, Qdrant chạy bằng Docker):

- Hành vi của Spring AI mà hướng dẫn dựa vào: kết quả `similaritySearch` có điểm (`Document.getScore()`); metadata trả về đủ nhưng giá trị số thành chuỗi; id của `Document` bắt buộc là UUID; `add` lại với cùng id thì ghi đè; `delete` theo id xóa được điểm, xóa id không tồn tại không lỗi; `initialize-schema: true` làm backend không khởi động khi Qdrant tắt; `spring.http.clients.read-timeout` có tác dụng với lời gọi Ollama, còn `spring.http.client.read-timeout` thì không; `spring.ai.model.embedding: none` và `spring.ai.vectorstore.type: none` tắt hẳn hai bean.
- Trên dữ liệu demo (14 nhà cung cấp, 11 đang công khai): lượt đồng bộ đầu ghi 11 vector trong khoảng 3 giây; tìm kiếm có từ khóa phản hồi khoảng 0,05 giây khi mô hình đã nạp, 0,2 giây ở lần gọi đầu.
- Điểm đo được: các truy vấn đúng lĩnh vực ("suất chay ca tối", "suất ăn cho 1000 công nhân") cho mọi nhà cung cấp điểm từ 0,46 đến 0,61; truy vấn không liên quan ("công ty bảo hiểm nhân thọ") cao nhất 0,437; truy vấn theo tên ("Phúc Lộc") cho đúng nhà cung cấp 0,548, các nhà cung cấp khác dưới 0,35. Hướng dẫn vì vậy đặt `min-score: 0.45` (bước 2). Với 11 nhà cung cấp, tìm theo nghĩa chủ yếu sắp lại thứ tự chứ ít khi loại bớt, vì đoạn mô tả của mọi nhà cung cấp có chung phần khung; khác biệt rõ hơn khi số nhà cung cấp lớn và hồ sơ đa dạng hơn. Ngưỡng cần đo lại trên dữ liệu thật.

### 2.4. Quyết định công nghệ (ADR-009)

ADR-004 chọn PostgreSQL một phần để sau này dùng pgvector. ADR-009 (30/11/2026) chốt dùng Spring AI, Ollama và Qdrant cho tính năng này, chấp nhận chạy thêm hai dịch vụ, và giới hạn phạm vi ở bài tập riêng và buổi demo. Vì mã chỉ phụ thuộc interface `VectorStore`, quay về pgvector chỉ là đổi starter `spring-ai-starter-vector-store-qdrant` sang starter pgvector và cấu hình tương ứng.

## 3. Các vấn đề cần giải quyết

1. **Văn bản đem đi embedding.** Bảng `supplier` không có cột mô tả tự do. Nếu chỉ embedding tên thì tìm theo nghĩa không hơn gì khớp tên. Phải ghép các trường có ý nghĩa thành một đoạn văn, nhưng chỉ dùng dữ liệu đã công khai trên hồ sơ (UC-12 bước 6), vì kết quả tìm kiếm gián tiếp để lộ nội dung đã đưa vào vector. Spring AI còn lưu nguyên văn bản vào payload của Qdrant (trường `doc_content`).
2. **Khởi động và độ trễ.** Bật `initialize-schema: true` mà Qdrant không chạy thì backend không khởi động được. Tài liệu Spring AI cho Ollama không có thuộc tính thời hạn cho lời gọi embedding; lần gọi đầu sau khi mô hình bị giải phóng phải nạp lại mô hình (đo khoảng 1,7 giây). Tìm kiếm công khai không được treo theo thời gian này.
3. **Giữ đúng quy tắc hiển thị.** BR-12.1 và BR-12.8 đang nằm trong `SupplierRepository.VISIBLE`. Nếu chép điều kiện sang metadata của Qdrant thì hai nơi sẽ lệch nhau khi quy tắc đổi.
4. **Đồng bộ vector với dữ liệu.** Dữ liệu trong đoạn mô tả đổi ở năm chỗ: UC-06 xác minh, UC-11 sửa hồ sơ, UC-16 lưu giá mẫu, UC-28 sửa và xóa gói suất. Gọi Ollama ngay trong giao dịch thì lỗi hay độ trễ của mô hình làm hỏng thao tác lưu của người dùng; chỉ dựa vào tác vụ quét định kỳ thì nhà cung cấp vừa được xác minh phải chờ tới một chu kỳ mới tìm được theo nghĩa.
5. **Thứ tự kết quả.** BR-12.4 sắp theo giá mẫu thấp nhất. Kết quả theo nghĩa chỉ có giá trị khi sắp theo độ phù hợp. Đổi thứ tự mặc định là thay đổi quy tắc nghiệp vụ, cần ghi câu hỏi `Q-xx` trong `analysis/scenario.md` mục 5 và chốt trước khi làm. Hướng dẫn này giả định phương án: thêm giá trị sắp xếp "Phù hợp nhất" làm mặc định; có từ khóa thì sắp theo độ phù hợp, không có từ khóa thì như sắp theo giá tăng dần; người dùng vẫn chọn được sắp theo giá.
6. **Số liệu, tên riêng và chất lượng xếp hạng.** Vector không so được "tối thiểu 300 suất" hay giá; bước 11 dùng model chat tách các con số này thành bộ lọc, kèm rủi ro hiểu sai và chậm đo ở mục 11.0. Tên riêng ngắn có thể bị kết quả gần nghĩa đẩy xuống dưới. Điểm của các nhà cung cấp sát nhau (mục 2.3), nên ngưỡng điểm phải đo, không đoán.
7. **Lạm dụng API công khai.** Mỗi lần tìm có từ khóa tốn một lần chạy mô hình trên máy chủ. Nhiều yêu cầu cùng lúc làm chậm cả backend nếu Ollama chạy chung máy.
8. **Theo dõi và khắc phục.** Đồng bộ chỉ tin cột bản băm trong PostgreSQL. Collection bị xóa, mất volume Qdrant hay khôi phục cơ sở dữ liệu cũ làm hai bên lệch mà không ai biết.
9. **Kiểm thử không có Ollama.** Test tích hợp chạy với PostgreSQL cục bộ, không có Qdrant và không chắc máy nào cũng cài Ollama. Starter của Spring AI tự tạo bean khi có trên classpath.

## 4. Cách tiếp cận

1. **Văn bản mô tả** do record `SupplierEmbeddingText` dựng từ tên hiển thị, tên pháp lý, ca ăn phục vụ, suất mặn, suất chay, quy mô phục vụ, sản lượng mỗi ngày, Phường/Xã giao hàng kèm tỉnh, và tóm tắt cơ cấu các gói suất mẫu (cùng cách hồ sơ công khai hiển thị). Không đưa liên hệ, mã số thuế, ngân hàng món vào.
2. **Khởi động an toàn và có thời hạn:** `initialize-schema: false`, tạo collection một lần bằng lệnh REST (bước 1). Đặt `spring.http.clients.read-timeout` và `keep_alive` dài cho Ollama. Mọi lời gọi `VectorStore` từ luồng tìm kiếm bọc `try/catch`, lỗi thì quay về khớp tên.
3. **Qdrant chỉ giữ văn bản, vector và mã.** Id của điểm là `UUID.nameUUIDFromBytes("supplier:" + id)`; metadata chỉ có `supplierId` và `textHash`. Mọi điều kiện hiển thị và bộ lọc vẫn chạy bằng SQL, thêm điều kiện `s.id in (:ids)`.
4. **Đồng bộ so bản băm** (bước 6): cột `supplier.embedding_hash` lưu SHA-256 của tên mô hình cộng văn bản đã ghi. Văn bản đổi thì bản băm lệch, ghi lại; không còn công khai thì xóa điểm. Một tác vụ theo lịch quét toàn bộ mỗi 5 phút, nên dữ liệu có sẵn trước khi tích hợp được nạp tự động ở lượt đầu.
5. **Cập nhật ngay bằng sự kiện sau commit** (Phần mở rộng A, không thuộc luồng chính từ 30/11/2026): năm phương thức ở vấn đề 4 phát `SupplierSearchDataChanged(supplierId)`, một listener `@TransactionalEventListener(phase = AFTER_COMMIT)` đồng bộ nhà cung cấp đó trên một luồng riêng.
6. **Theo dõi và đồng bộ thủ công** (bước 8): cột `embedded_at`, `embedding_error` và API quản trị `/api/admin/supplier-embeddings` cho xem tổng quan, xem từng nhà cung cấp, đồng bộ ngay, dựng lại chỉ mục.
7. **Ghép kết quả** (bước 9): tối đa 100 mã khớp tên (thứ tự như tìm kiếm cũ) đứng trước, sau đó tối đa 100 mã gần nghĩa có điểm từ 0,45 trở lên theo điểm giảm dần; áp bộ lọc bằng SQL rồi phân trang trong bộ nhớ, mỗi trang 20 thẻ. Chọn sắp theo giá thì sắp tập ứng viên đó theo giá như BR-12.4. Đệm kết quả của 500 câu truy vấn gần nhất.
8. **Tách con số bằng model chat** (bước 11): `qwen3:8b` qua Spring AI trả JSON (số suất, giá, suất chay, ca ăn, từ khóa còn lại); backend kiểm khoảng giá trị, ghép với form (form được ưu tiên), trả cách hiểu cho giao diện hiện và cho phép tìm đúng nguyên văn.
9. **Bật tắt và kiểm thử:** `application.yaml` tắt Spring AI; `application-local.yaml` (hồ sơ mặc định khi chạy trên máy) bật lại. Mã nhận `ObjectProvider<VectorStore>`; không có bean thì chạy đúng nhánh khớp tên hiện tại. Test dùng `@MockitoBean VectorStore`.

## 5. Các bước thực hiện

### 5.0. Kiến thức Spring Boot cần biết

Đọc mục này trước khi làm. Mỗi khái niệm có ví dụ đang chạy trong dự án để mở ra xem.

| Khái niệm | Ý nghĩa | Ví dụ trong dự án |
|---|---|---|
| Bean, `@Service`, `@Component`, `@RestController` | Lớp gắn các annotation này được Spring tạo đúng một đối tượng khi khởi động và quản lý (gọi là bean). Không tự `new` các lớp này | `SupplierSearchService`, `ScheduledJobs`, `AdminCompanyController` |
| Tiêm phụ thuộc qua constructor | Khai báo field `private final X x;` và gắn `@RequiredArgsConstructor` của Lombok: Lombok sinh constructor nhận mọi field `final` chưa gán giá trị, Spring tự truyền bean tương ứng. Thêm một field `final` là thêm một phụ thuộc, không cần sửa chỗ nào khác | `ScheduledJobs` nhận `ContractService`, `PriceListService` |
| `application.yaml` và hồ sơ (profile) | Cấu hình đọc từ `src/main/resources/application.yaml`, rồi đè bằng `application-<hồ sơ>.yaml`. Dự án đặt `spring.profiles.default: local`, nên `./mvnw spring-boot:run` dùng thêm `application-local.yaml` (file riêng từng máy, không đưa lên git); test dùng hồ sơ `test` (`application-test.yaml`) | `application-local.example.yaml` |
| `@ConfigurationProperties` | Gắn một nhóm cấu hình vào một record Java; tên kiểu `candidate-limit` trong YAML tự ánh xạ sang `candidateLimit`. Dự án đã bật quét các record này bằng `@ConfigurationPropertiesScan` trong `BackendApplication` | `JwtProperties` |
| `@Value("${...}")` | Đọc một giá trị cấu hình lẻ; sau dấu `:` là giá trị mặc định | Đọc tên mô hình ở bước 6 |
| Repository | Interface kế thừa `JpaRepository<Entity, Long>`; Spring tự sinh lớp cài đặt. Có ba cách viết truy vấn: phương thức có sẵn (`findById`, `findAllById`), phương thức đặt tên theo quy ước (`findTop50ByEmbeddingErrorIsNotNullOrderByIdAsc` được Spring đọc tên để sinh SQL), và `@Query` viết câu truy vấn tay (`nativeQuery = true` là SQL thật của PostgreSQL) | `SupplierRepository.search` |
| Entity, dirty checking | Lớp `@Entity` ánh xạ một bảng. Trong một giao dịch, entity đọc từ repository được Hibernate theo dõi; đổi field rồi để giao dịch kết thúc là Hibernate tự sinh lệnh `update`, không cần gọi `save` | `OutboxSender` gọi `row.markSent(...)` rồi thôi |
| Lazy loading | Collection như `supplier.getDeliveryWards()` chỉ được đọc khi truy cập lần đầu, và lúc đó phải còn trong giao dịch; ngoài giao dịch sẽ lỗi `LazyInitializationException` | `Supplier.deliveryWards`, `mealTypes` |
| Giao dịch: `@Transactional`, `TransactionTemplate` | `@Transactional` bọc cả phương thức trong một giao dịch, nhưng chỉ có tác dụng khi phương thức được gọi từ lớp khác (Spring chèn một proxy đứng giữa; gọi nội bộ trong cùng lớp thì không qua proxy). `TransactionTemplate` mở giao dịch bằng mã, đúng đoạn cần: `tx.execute(status -> {...})` | `OutboxSender.sendPending` dùng `TransactionTemplate` |
| `ObjectProvider<T>` | Nhận một bean có thể không tồn tại: `getIfAvailable()` trả null thay vì làm backend không khởi động | `SupplierVectorIndex` ở bước 5 |
| `@Scheduled` | Spring tự gọi phương thức theo chu kỳ trên luồng riêng; đã bật bằng `@EnableScheduling` trong `config/SchedulingConfig.java` | Các phương thức trong `ScheduledJobs` |
| Sự kiện: `ApplicationEventPublisher`, `@TransactionalEventListener` (chỉ dùng ở Phần mở rộng A) | Một service phát sự kiện (một đối tượng Java bất kỳ) bằng `events.publishEvent(...)`; bean khác có phương thức gắn `@TransactionalEventListener` nhận sự kiện đó, mặc định sau khi giao dịch phát sự kiện đã commit. Hai bên không biết nhau | Bước 7 |
| Controller | `@RestController` cùng `@GetMapping`, `@PostMapping` gắn phương thức với một đường dẫn HTTP; `@PathVariable` đọc phần trong đường dẫn, `@RequestParam` đọc tham số sau dấu `?`; giá trị trả về tự chuyển thành JSON. `ResponseEntity` dùng khi cần chọn mã trạng thái (vd 202) | `AdminCompanyController` |
| Báo lỗi | Ném `BusinessException(HttpStatus, câu thông báo)`; `GlobalExceptionHandler` chuyển thành JSON có trường `detail` mà frontend hiển thị | `SupplierSearchService.notPublic()` |
| Phân quyền theo đường dẫn | `SecurityConfig` chỉ cho `PLATFORM_ADMIN` gọi `/api/admin/**`; controller đặt dưới tiền tố này không cần kiểm quyền thêm | `AdminCompanyController` |
| Test tích hợp | Lớp kế thừa `IntegrationTest` (`@SpringBootTest`, hồ sơ `test`) chạy cả ứng dụng trên PostgreSQL thật, dọn dữ liệu trước mỗi test, gọi API bằng `mvc.perform(...)`. `@MockitoBean` thay một bean bằng bản giả do test điều khiển | `SupplierSearchTests`, `ContractTests` |

Bản đồ file sẽ tạo hoặc sửa (gốc `development/backend/src/main/`):

| File | Bước | Vai trò |
|---|---|---|
| `resources/application.yaml`, `resources/application-local.yaml`, `java/www/n14/config/AiProperties.java`, `pom.xml` | 2 | Thư viện, cấu hình, bật tắt |
| `resources/db/migration/V28__supplier_embedding.sql`, `entity/supplier/Supplier.java` | 3 | Cột và phương thức trạng thái vector |
| `service/supplier/SupplierEmbeddingText.java` | 4 | Đoạn mô tả đem đi embedding |
| `service/supplier/SupplierVectorIndex.java` | 5 | Bọc `VectorStore` |
| `repository/supplier/SupplierRepository.java`, `service/supplier/SupplierEmbeddingService.java`, `scheduler/ScheduledJobs.java` | 6 | Đồng bộ và tác vụ theo lịch |
| `service/supplier/SupplierEmbeddingWorker.java` | 8 | Chạy nền đồng bộ thủ công |
| `service/supplier/SupplierSearchDataChanged.java`, năm service phát sự kiện | Phần mở rộng A | Cập nhật ngay sau khi lưu |
| `dto/supplier/EmbeddingStatus.java`, `dto/supplier/EmbeddingDetail.java`, `controller/supplier/AdminSupplierEmbeddingController.java` | 8 | API quản trị |
| `service/supplier/SemanticResultCache.java`, `service/supplier/SupplierSearchService.java` | 9 | Ghép vào tìm kiếm |
| `service/supplier/ParsedQuery.java`, `service/supplier/SearchQueryParser.java`, `dto/supplier/SearchInterpretation.java`, `dto/supplier/SupplierSearchResponse.java`, `controller/supplier/PublicSupplierController.java` | 11 | Tách bộ lọc bằng model chat |

### Bước 1. Cài Ollama, chạy Qdrant và tạo collection

Mục đích: có hai dịch vụ chạy trên máy và collection sẵn sàng trước khi backend khởi động.

File: không sửa mã; chạy lệnh trong terminal.

Làm:

```bash
# 1. Ollama: cài từ ollama.com (macOS, Windows, Linux), rồi tải mô hình embedding (1,2 GB)
ollama pull bge-m3
curl http://localhost:11434/api/embed -d '{"model": "bge-m3", "input": "suất chay ca tối"}'

# 2. Qdrant, khi máy có Docker; dữ liệu lưu ở thư mục ~/qdrant-data nên tắt container không mất
docker run -d --name qdrant -p 6333:6333 -p 6334:6334 \
  -v "$HOME/qdrant-data:/qdrant/storage" qdrant/qdrant
# Không Docker: tải bản chạy sẵn cho hệ điều hành ở trang Releases của github.com/qdrant/qdrant rồi chạy file qdrant

# 3. Tạo collection một lần; size bằng số chiều vector của mô hình (bge-m3: 1024)
curl -X PUT http://localhost:6333/collections/supplier_profile_bge_m3 \
  -H 'Content-Type: application/json' \
  -d '{"vectors": {"size": 1024, "distance": "Cosine"}}'
```

Vì sao:

- `ollama pull` tải mô hình về máy một lần; lệnh `curl` thứ nhất gọi thử API `/api/embed` mà Spring AI sẽ dùng.
- Qdrant mở hai cổng: 6333 cho REST và trang quản trị `http://localhost:6333/dashboard`, 6334 cho gRPC mà Spring AI dùng.
- Tạo collection bằng tay vì để Spring AI tự tạo (`initialize-schema: true`) thì backend không khởi động được khi Qdrant tắt (mục 3, vấn đề 2). `size` phải bằng đúng số phần tử của vector mà lệnh `curl` tới Ollama trả về. `Cosine` là cách đo độ giống nhau ở mục 2.1.
- Chọn `bge-m3` vì là mô hình đa ngôn ngữ, nhỏ và đã kiểm chạy tốt với tiếng Việt. Phương án thay thế là `qwen3-embedding` (bản `0.6b` 639 MB, bản `8b` 4,7 GB, đứng đầu bảng MTEB đa ngôn ngữ theo trang của Ollama). Đổi mô hình thì tạo collection mới với số chiều mới và đổi cấu hình ở bước 2.

Lưu ý phiên bản: Spring AI 2.0.2 dùng client Qdrant 1.18; với image `qdrant/qdrant` mới nhất (lúc thử là 1.20.2) log có cảnh báo `Qdrant client version 1.18.0 is incompatible with server version 1.20.2`. Phép thử vẫn chạy đúng; muốn hết cảnh báo thì chạy image có tag phiên bản 1.18 hoặc 1.19 (xem các tag trên Docker Hub) thay cho `qdrant/qdrant`.

Kiểm tra: lệnh `curl` tới Ollama trả JSON có mảng `embeddings` chứa một mảng 1.024 số; `curl http://localhost:6333/collections/supplier_profile_bge_m3` trả `"size":1024,"distance":"Cosine"`.

### Bước 2. Thư viện và cấu hình

Mục đích: thêm Spring AI vào backend, tắt theo mặc định, bật trên máy có Ollama và Qdrant.

File: `development/backend/pom.xml`, `development/backend/src/main/resources/application.yaml`, `development/backend/src/main/resources/application-local.yaml` (và chép cùng khối vào `application-local.example.yaml` để thành viên khác thấy), tạo `development/backend/src/main/java/www/n14/config/AiProperties.java`.

Làm:

1. Trong `pom.xml`, thêm khối `dependencyManagement` ngay trước thẻ `<dependencies>` hiện có, và hai dependency vào trong `<dependencies>`:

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

2. Trong `application.yaml`, thêm khối `ai` vào dưới `spring:` (cùng cấp với `jpa:`) và nhóm `semantic-search` vào dưới `app:`:

```yaml
spring:
  ai:                                # tắt mặc định: test và máy chưa cài không bị ảnh hưởng
    model:
      embedding: none
      chat: none
    vectorstore:
      type: none

app:
  ai:
    semantic-search:
      candidate-limit: 100           # tối đa số ứng viên khớp tên và số ứng viên gần nghĩa
      min-score: 0.45                # điểm tối thiểu của kết quả gần nghĩa (mục 2.3)
      sync-delay: PT5M               # chu kỳ quét toàn bộ, định dạng ISO 8601 (PT5M là 5 phút)
      sync-batch: 20                 # số nhà cung cấp mỗi lô khi quét
```

3. Trong `application-local.yaml` (máy có Ollama và Qdrant), bật lại:

```yaml
spring:
  http:
    clients:
      read-timeout: 5s               # thời hạn đọc cho RestClient, áp cả lời gọi Ollama
  ai:
    model:
      embedding: ollama
    ollama:
      base-url: http://localhost:11434
      embedding:
        model: bge-m3
        keep_alive: 24h              # giữ mô hình trong bộ nhớ, tránh nạp lại khi người dùng tìm
    vectorstore:
      type: qdrant
      qdrant:
        host: localhost
        port: 6334
        collection-name: supplier_profile_bge_m3
        initialize-schema: false
```

4. Tạo record đọc nhóm cấu hình `app.ai.semantic-search`:

```java
package www.n14.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Tham số tìm kiếm ngữ nghĩa (hướng dẫn tìm kiếm ngữ nghĩa, bước 2), nhóm app.ai.semantic-search. */
@ConfigurationProperties("app.ai.semantic-search")
public record AiProperties(int candidateLimit, double minScore, Duration syncDelay, int syncBatch) {
}
```

Vì sao:

- BOM (Bill of Materials) là danh sách phiên bản đã kiểm tương thích của cả bộ Spring AI; khai báo BOM một lần thì các dependency của Spring AI không cần ghi phiên bản. Chọn 2.0.2 vì là bản đã chạy thử với Spring Boot 4.1.2; trang dự án Spring AI còn có bản 2.1.0 nhưng tài liệu chỉ ghi dòng 2.0.x hỗ trợ Boot 4.1.
- Starter là gói dependency kèm cấu hình tự động: có `spring-ai-starter-vector-store-qdrant` trên classpath thì Spring tự tạo bean `VectorStore` theo thuộc tính `spring.ai.vectorstore.qdrant.*`, không phải viết lớp cấu hình. Vì tự tạo nên phải chủ động tắt bằng `type: none` và `embedding: none` cho môi trường không có dịch vụ.
- `chat: none` vì starter Ollama còn tạo bean chat mà hệ thống không dùng.
- Dự án đặt `spring.profiles.default: local`, nên chạy `./mvnw spring-boot:run` là dùng `application-local.yaml` và tìm kiếm ngữ nghĩa bật. Thành viên chưa cài Ollama chỉ việc không chép khối trên vào file local của mình. Test dùng hồ sơ `test`, không đọc file local, nên luôn tắt.
- `spring.http.clients.read-timeout` có chữ `clients`; phép thử cho thấy tên cũ `spring.http.client.read-timeout` không có tác dụng. Thuộc tính áp cho mọi `RestClient` của backend; hiện backend chưa có `RestClient` nào khác. Quá hạn thì Spring AI báo lỗi ngay, không thử lại kéo dài.
- Tên collection chứa tên mô hình để không trộn vector của hai mô hình.

Kiểm tra: `./mvnw -q compile` không lỗi. Chạy `./mvnw spring-boot:run` khi Qdrant đang tắt: backend vẫn khởi động. Xóa khối `spring.ai` trong `application-local.yaml` rồi chạy lại: log không còn dòng nhắc tới Qdrant.

### Bước 3. Migration và entity

Mục đích: lưu trạng thái đồng bộ vector của từng nhà cung cấp.

File: tạo `development/backend/src/main/resources/db/migration/V28__supplier_embedding.sql` (lấy số kế tiếp số lớn nhất đang có), sửa `development/backend/src/main/java/www/n14/entity/supplier/Supplier.java`.

Làm:

1. Migration:

```sql
-- Hướng dẫn tìm kiếm ngữ nghĩa, bước 3: trạng thái đồng bộ vector của từng nhà cung cấp.
alter table supplier
    add column embedding_hash varchar(64),
    add column embedded_at timestamptz,
    add column embedding_error varchar(500);
```

2. Trong `Supplier`, thêm ba field ngay dưới field `searchText`, và ba phương thức ở cuối lớp (lớp đã có `@Getter` nên getter tự sinh, đã import `java.time.Instant`):

```java
/** Bản băm văn bản đã ghi vào Qdrant (hướng dẫn tìm kiếm ngữ nghĩa, bước 3); null là chưa có vector. */
private String embeddingHash;
private Instant embeddedAt;
private String embeddingError;
```

```java
/** Đã ghi vector cho văn bản có bản băm này. */
public void markEmbedded(String hash, Instant at) {
    this.embeddingHash = hash;
    this.embeddedAt = at;
    this.embeddingError = null;
}

/** Ghi vector lỗi; giữ bản băm cũ để lượt sau thấy lệch và làm lại. */
public void markEmbeddingFailed(String error) {
    String e = error == null ? "Unknown error" : error;
    this.embeddingError = e.length() > 500 ? e.substring(0, 500) : e;
}

/** Không còn trong Qdrant. */
public void clearEmbedding() {
    this.embeddingHash = null;
    this.embeddedAt = null;
    this.embeddingError = null;
}
```

Vì sao:

- Flyway chạy các file `V<số>__<tên>.sql` theo thứ tự số khi backend khởi động và ghi lại vào bảng `flyway_schema_history`. Không sửa file đã chạy: Flyway so checksum và từ chối khởi động. Kiểm tra bằng `select version from flyway_schema_history order by installed_rank desc limit 1;`; nếu V28 đã chạy mà cần đổi thì tạo V29.
- Không lưu vector trong PostgreSQL, Qdrant giữ vector. `embedding_hash` cho biết hồ sơ nào cần embedding lại; `embedded_at` và `embedding_error` phục vụ theo dõi ở bước 8.
- Tên field camelCase (`embeddedAt`) được Hibernate tự ánh xạ sang cột snake_case (`embedded_at`) theo quy ước của Spring Boot; cấu hình `ddl-auto: validate` kiểm field khớp cột lúc khởi động.
- Đổi trạng thái qua phương thức có tên thay vì setter để mọi chỗ gọi đi qua cùng quy tắc: ghi lỗi giữ nguyên bản băm cũ (lượt sau vẫn thấy lệch và làm lại), cắt lỗi còn 500 ký tự cho vừa cột.

Kiểm tra: khởi động backend, log có dòng `Migrating schema "public" to version "28 - supplier embedding"`; `\d supplier` trong `psql` thấy ba cột mới.

### Bước 4. Dựng văn bản mô tả

Mục đích: một lớp dữ liệu quyết định nội dung đem đi embedding và lưu trong Qdrant, dễ kiểm thử riêng.

File: tạo `development/backend/src/main/java/www/n14/service/supplier/SupplierEmbeddingText.java`.

Làm:

```java
package www.n14.service.supplier;

import java.util.List;
import www.n14.security.SecureTokens;

/**
 * Đoạn mô tả một nhà cung cấp đem đi embedding (hướng dẫn tìm kiếm ngữ nghĩa, bước 4). Chỉ dữ liệu đã công khai trên
 * hồ sơ (UC-12 bước 6); không thêm liên hệ, mã số thuế, ngân hàng món.
 */
public record SupplierEmbeddingText(long supplierId, String displayName, String legalName, List<String> mealTypes,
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

    /** Có tên mô hình: đổi mô hình thì mọi bản băm cũ đều lệch và được ghi lại. */
    public String hash(String model) {
        return SecureTokens.sha256(model + "\n" + text());
    }
}
```

Vì sao:

- `record` (Java 16 trở lên) là lớp dữ liệu bất biến: khai báo các thành phần trong ngoặc là có sẵn constructor, getter (`supplierId()`, `text()`...), `equals` và `hashCode`.
- Câu văn có dấu cho kết quả tốt hơn danh sách từ khóa rời, vì mô hình được huấn luyện trên văn bản tự nhiên.
- Chỉ nhận các trường đã công khai, không nhận cả entity `Supplier`, để người sửa sau không vô tình đưa `businessContact` hay mã số thuế vào văn bản.
- `SecureTokens.sha256` đã có sẵn trong dự án, không viết hàm băm mới.
- Bước 6 dựng record này từ entity và sắp mọi danh sách theo thứ tự cố định, để cùng dữ liệu luôn ra cùng bản băm.

Kiểm tra: test `SupplierEmbeddingTextTests` ở mục 6.

### Bước 5. Lớp bọc `VectorStore` cho nhà cung cấp

Mục đích: gom ba thao tác hệ thống cần (ghi, xóa, tìm) vào một chỗ, giấu việc đổi mã nhà cung cấp sang UUID và việc Spring AI có thể đang tắt.

File: tạo `development/backend/src/main/java/www/n14/service/supplier/SupplierVectorIndex.java` (package `service`, không đặt trong `entity` vì package `entity` chỉ chứa lớp ánh xạ bảng).

Làm:

```java
package www.n14.service.supplier;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

/**
 * Ba thao tác trên Qdrant mà tìm kiếm ngữ nghĩa cần (hướng dẫn, bước 5). Đi qua VectorStore của Spring AI; không có
 * bean VectorStore (Spring AI tắt) thì available() là false.
 */
@Service
@RequiredArgsConstructor
public class SupplierVectorIndex {

    private final ObjectProvider<VectorStore> store;

    /** Spring AI chỉ nhận id dạng UUID; cùng nhà cung cấp luôn ra cùng UUID nên add lần sau ghi đè. */
    static String documentId(long supplierId) {
        return UUID.nameUUIDFromBytes(("supplier:" + supplierId).getBytes(StandardCharsets.UTF_8)).toString();
    }

    public boolean available() {
        return store.getIfAvailable() != null;
    }

    /** Spring AI gọi Ollama tạo vector cho từng văn bản rồi ghi vào Qdrant. */
    public void upsert(List<SupplierEmbeddingText> items, String model) {
        store.getObject().add(items.stream()
                .map(t -> new Document(documentId(t.supplierId()), t.text(),
                        Map.of("supplierId", t.supplierId(), "textHash", t.hash(model))))
                .toList());
    }

    public void delete(List<Long> supplierIds) {
        store.getObject().delete(supplierIds.stream().map(SupplierVectorIndex::documentId).toList());
    }

    /** Mã nhà cung cấp kèm điểm, điểm giảm dần. */
    public LinkedHashMap<Long, Double> nearest(String query, int limit, double minScore) {
        LinkedHashMap<Long, Double> result = new LinkedHashMap<>();
        List<Document> docs = store.getObject().similaritySearch(SearchRequest.builder()
                .query(query).topK(limit).similarityThreshold(minScore).build());
        for (Document d : docs) {
            // Ghi vào là Long nhưng Qdrant trả về chuỗi: đọc qua String để đúng cả hai kiểu.
            long supplierId = Long.parseLong(String.valueOf(d.getMetadata().get("supplierId")));
            result.put(supplierId, d.getScore());
        }
        return result;
    }
}
```

Vì sao:

- `ObjectProvider<VectorStore>` thay vì `VectorStore`: khi Spring AI tắt không có bean `VectorStore`, inject thẳng sẽ làm backend không khởi động (`NoSuchBeanDefinitionException`). `available()` cho các lớp khác biết có dùng được không.
- `Document` là kiểu của Spring AI cho một mục trong cơ sở dữ liệu vector: id, văn bản, metadata. `add` tự gọi Ollama để tạo vector cho văn bản rồi ghi Qdrant.
- Phép thử cho thấy id không phải UUID bị từ chối (`Invalid UUID string`), nên dùng `UUID.nameUUIDFromBytes`: cùng chuỗi đầu vào luôn ra cùng UUID, nhờ đó `add` lần sau ghi đè điểm cũ của cùng nhà cung cấp.
- `supplierId` ghi vào là `Long` nhưng Qdrant trả về chuỗi, nên đọc qua `String.valueOf` rồi `Long.parseLong`.
- `similarityThreshold` bỏ các kết quả có điểm dưới ngưỡng ngay trong Qdrant. Không dùng bộ lọc của Spring AI cho quy tắc hiển thị (mục 4, ý 3).

Kiểm tra: test tích hợp ở mục 6 dùng `VectorStore` giả để kiểm lớp này qua API tìm kiếm.

### Bước 6. Tác vụ đồng bộ

Mục đích: định kỳ đưa mọi nhà cung cấp đang công khai vào Qdrant, cập nhật hồ sơ đã đổi, xóa hồ sơ không còn công khai, mà không sửa luồng nghiệp vụ nào. Bước 8 (và Phần mở rộng A nếu làm) dùng lại chính phần mã viết ở bước này. Từ 30/11/2026 đây là cách duy nhất cập nhật Qdrant trong luồng chính (mục 0).

#### 6.0. Bức tranh chung

```text
ScheduledJobs.syncSupplierEmbeddings()          chạy mỗi 5 phút (Spring gọi)
  SupplierEmbeddingService.sync()               lấy danh sách mã cần xét, chia lô 20
    SupplierEmbeddingService.syncIds(lô)        xử lý một lô:
      (a) đọc PostgreSQL trong giao dịch        dựng văn bản, so bản băm, lập kế hoạch
      (b) gọi SupplierVectorIndex ngoài giao dịch   Ollama tạo vector, Qdrant lưu hoặc xóa
      (c) ghi kết quả trong giao dịch ngắn      cột embedding_hash, embedded_at, embedding_error
```

Mỗi nhà cung cấp rơi vào một trong ba trường hợp:

| Trạng thái | Điều kiện | Việc làm |
|---|---|---|
| Cần ghi | Đang công khai (`VISIBLE`) và (bản băm văn bản hiện tại khác `embedding_hash`, hoặc lần trước bị lỗi) | Gửi văn bản vào `index.upsert`, ghi bản băm mới |
| Cần xóa | Không còn công khai nhưng `embedding_hash` khác null (từng được ghi) | `index.delete`, đặt ba cột về null |
| Bỏ qua | Còn lại: đang công khai và đã khớp, hoặc chưa từng công khai | Không làm gì |

Lượt chạy đầu tiên sau migration V28, mọi `embedding_hash` đều null nên mọi nhà cung cấp đang công khai rơi vào "Cần ghi": dữ liệu có sẵn từ trước được nạp tự động.

Trước khi làm, đọc mục 5.0 (giao dịch, lazy loading, dirty checking) và làm xong bước 3: bước này dùng ba phương thức `markEmbedded`, `markEmbeddingFailed`, `clearEmbedding` của `Supplier`.

#### 6.1. Thêm truy vấn vào repository

Làm gì: ba câu truy vấn lấy mã nhà cung cấp theo điều kiện hiển thị.

Code ở đâu: `development/backend/src/main/java/www/n14/repository/supplier/SupplierRepository.java`, đặt dưới hằng `VISIBLE`.

```java
/** Bước 6: mọi nhà cung cấp đang hiện trên trang tìm kiếm (BR-12.1). */
@Query(value = "select s.id from supplier s where " + VISIBLE + " order by s.id", nativeQuery = true)
List<Long> findVisibleIds();

/** Bước 6: trong các mã cho trước, mã nào đang hiện trên trang tìm kiếm. */
@Query(value = "select s.id from supplier s where s.id in (:ids) and " + VISIBLE, nativeQuery = true)
List<Long> findVisibleIdsIn(Collection<Long> ids);

/** Bước 6: đã có vector nhưng không còn hiện, cần xóa khỏi Qdrant. */
@Query(value = "select s.id from supplier s where s.embedding_hash is not null and not (" + VISIBLE + ")",
        nativeQuery = true)
List<Long> findEmbeddedButHiddenIds();
```

Giải thích: ghép chuỗi với hằng `VISIBLE` để điều kiện hiển thị chỉ nằm một chỗ; quy tắc BR-12.1 đổi thì đồng bộ vector đổi theo. `nativeQuery = true` vì `VISIBLE` viết bằng SQL của PostgreSQL. `in (:ids)` nhận một `Collection`, Spring Data tự mở thành danh sách tham số. Không đặt tên tham số `:ids` trùng chữ khác trong `VISIBLE`.

Kiểm tra: `./mvnw -q compile`; Spring kiểm cú pháp `@Query` lúc khởi động, sai cú pháp thì backend không lên và log chỉ rõ phương thức lỗi.

#### 6.2. Cho phép dùng lại hàm tóm tắt gói suất

Làm gì: hàm `summary(MealPackage)` trong `SupplierSearchService` đang `private static`; đổi thành `static` (bỏ `private`) để lớp cùng package `www.n14.service.supplier` dùng được.

```java
/** Mỗi phần một dòng: ... ; dùng cho hồ sơ công khai và văn bản embedding (bước 6). */
static List<String> summary(MealPackage p) {
```

Giải thích: văn bản đem đi embedding nên mô tả gói suất giống hệt cách hồ sơ công khai hiển thị. Không chép hàm sang lớp mới, vì hai bản sẽ lệch nhau khi một bên được sửa.

#### 6.3. Viết `SupplierEmbeddingService`

Làm gì: lớp chứa toàn bộ logic đồng bộ; `sync()` cho tác vụ theo lịch, `syncIds()` cho một lô (bước 8 và Phần mở rộng A gọi trực tiếp).

Code ở đâu: tạo `development/backend/src/main/java/www/n14/service/supplier/SupplierEmbeddingService.java`. Lớp `SupplierVectorIndex` của bước 5 đặt cùng package `www.n14.service.supplier` (không đặt trong `entity`, vì package `entity` chỉ chứa lớp ánh xạ bảng).

```java
package www.n14.service.supplier;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import www.n14.config.AiProperties;
import www.n14.entity.account.Ward;
import www.n14.entity.menu.MealPackage;
import www.n14.entity.menu.MealType;
import www.n14.entity.supplier.Supplier;
import www.n14.repository.menu.MealPackageRepository;
import www.n14.repository.menu.MealPackageRepository.SamplePriceRow;
import www.n14.repository.supplier.SupplierRepository;

/**
 * Đồng bộ vector nhà cung cấp sang Qdrant (hướng dẫn tìm kiếm ngữ nghĩa, bước 6). Đọc và ghi cơ sở dữ liệu trong
 * giao dịch ngắn, gọi Ollama và Qdrant ngoài giao dịch, giống OutboxSender.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierEmbeddingService {

    /** Số hồ sơ đã ghi, đã xóa, bỏ qua vì đã khớp, lỗi. */
    public record SyncResult(int embedded, int deleted, int skipped, int failed) {
        public static final SyncResult EMPTY = new SyncResult(0, 0, 0, 0);

        SyncResult plus(SyncResult o) {
            return new SyncResult(embedded + o.embedded, deleted + o.deleted, skipped + o.skipped, failed + o.failed);
        }
    }

    /** Việc cần làm cho một lô, lập trong giao dịch đọc. */
    private record Plan(List<SupplierEmbeddingText> toEmbed, List<Long> toDelete, int skipped) { }

    private final SupplierRepository suppliers;
    private final MealPackageRepository packages;
    private final SupplierVectorIndex index;
    private final AiProperties ai;
    private final TransactionTemplate tx;
    private final Clock clock;
    /** Đang có lượt quét toàn bộ; khởi tạo tại chỗ nên Lombok không đưa vào constructor. */
    private final AtomicBoolean running = new AtomicBoolean(false);

    /** Có trong bản băm: đổi mô hình thì mọi hồ sơ tự lệch và được ghi lại. */
    @Value("${spring.ai.ollama.embedding.model:none}")
    private String model;

    /** Quét toàn bộ: mọi nhà cung cấp đang công khai và mọi nhà cung cấp cần xóa, theo lô. */
    public SyncResult sync() {
        if (!index.available()) {
            return SyncResult.EMPTY;                          // Spring AI tắt (cấu hình mặc định, test)
        }
        if (!running.compareAndSet(false, true)) {
            log.info("Supplier embedding sync is already running, skip");
            return SyncResult.EMPTY;
        }
        try {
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
            return total;
        } finally {
            running.set(false);
        }
    }

    /** Xử lý các mã cho trước; ném lỗi khi Ollama hoặc Qdrant lỗi (lỗi đã được ghi vào cột embedding_error). */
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
        return new SyncResult(plan.toEmbed().size(), plan.toDelete().size(), plan.skipped(), 0);
    }

    /** Chạy trong giao dịch: được đọc các collection lazy của Supplier và MealPackage. */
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

    /** Chỉ dữ liệu công khai (bước 4). Sắp mọi danh sách theo thứ tự cố định để bản băm ổn định. */
    private SupplierEmbeddingText textOf(Supplier s) {
        List<String> wards = s.getDeliveryWards().stream()
                .sorted(Comparator.comparing((Ward w) -> w.getProvince().getName()).thenComparing(Ward::getName))
                .map(w -> w.getName() + ", " + w.getProvince().getName())
                .toList();
        List<String> mealTypes = s.getMealTypes().stream()
                .sorted(Comparator.comparing(MealType::getId))
                .map(MealType::getName)
                .toList();
        List<SamplePriceRow> prices = packages.findSamplePrices(s.getId());   // đã sắp theo mã gói
        Map<Long, MealPackage> byId = packages.findAllById(prices.stream().map(SamplePriceRow::getId).toList())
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
```

Giải thích từng phần:

- `record SyncResult` là lớp dữ liệu bất biến của Java 16 trở lên; `plus` cộng kết quả các lô. `public` vì bước 8 trả nó ra API.
- `TransactionTemplate tx` và `Clock clock` là bean có sẵn (Spring Boot tự tạo `TransactionTemplate`; `Clock` khai báo trong cấu hình của dự án và đã được `OutboxSender` dùng). Dùng `Instant.now(clock)` thay vì `Instant.now()` để test cố định được thời gian.
- `running.compareAndSet(false, true)`: đổi cờ sang `true` chỉ khi đang `false`, làm trong một thao tác nguyên tử, nên hai luồng gọi `sync()` cùng lúc (lịch và nút đồng bộ thủ công ở bước 8) chỉ một luồng chạy. `finally` trả cờ về `false` kể cả khi lỗi.
- `ids.subList(...)` chia lô 20 mã (`app.ai.semantic-search.sync-batch`). `try/catch` quanh từng lô để một lô lỗi không chặn các lô sau.
- `tx.execute(status -> plan(ids))`: toàn bộ việc đọc, kể cả `getDeliveryWards()`, `getMealTypes()`, `getPortions()` bên trong `summary`, xảy ra trong giao dịch nên không gặp `LazyInitializationException`. Kết quả trả ra là các `SupplierEmbeddingText` đã dựng xong (chuỗi thuần), dùng tiếp ngoài giao dịch an toàn.
- Gọi `index.upsert` ngoài giao dịch: Ollama mất từ vài trăm mili giây tới vài giây, không giữ kết nối cơ sở dữ liệu trong lúc đó.
- Ghi kết quả bằng cách đọc lại entity theo mã (`findAllById`) trong giao dịch mới rồi gọi `markEmbedded` hay `markEmbeddingFailed`; không cần `save`, Hibernate tự `update` khi giao dịch commit (mục 5.0). Không dùng lại đối tượng `Supplier` đọc ở bước (a) vì giao dịch của nó đã đóng.
- `markEmbeddingFailed` rồi `throw e`: lỗi được lưu để bước 8 hiển thị, và người gọi (`sync()`, API quản trị ở bước 8, hay listener của Phần mở rộng A) vẫn biết lô đã lỗi.
- Điều kiện "đã khớp" gồm cả `getEmbeddingError() == null`: hồ sơ từng lỗi sẽ được thử lại ở lượt sau dù văn bản không đổi.
- Khi đến bước 9, thêm `resultCache.clear()` cuối `syncIds` nếu `toEmbed` hoặc `toDelete` khác rỗng, để kết quả tìm kiếm đã đệm không trỏ tới dữ liệu cũ. Bước 8 thêm một dòng lưu `total` của `sync()` làm bản tổng kết lượt gần nhất.

#### 6.4. Gắn vào tác vụ theo lịch

Làm gì: cho Spring gọi `sync()` theo chu kỳ.

Code ở đâu: `development/backend/src/main/java/www/n14/scheduler/ScheduledJobs.java`.

Code: thêm field cùng nhóm với các service khác (constructor do Lombok sinh sẽ tự nhận thêm tham số), và phương thức:

```java
private final SupplierEmbeddingService embeddings;

/**
 * Hướng dẫn tìm kiếm ngữ nghĩa, bước 6: đồng bộ vector nhà cung cấp; Spring AI tắt thì sync() thoát ngay.
 */
@Scheduled(fixedDelayString = "${app.ai.semantic-search.sync-delay:PT5M}",
        initialDelayString = "${app.jobs.initial-delay:PT20S}")
public void syncSupplierEmbeddings() {
    try {
        embeddings.sync();
    } catch (RuntimeException e) {
        log.warn("Supplier embedding sync failed, retry next scan", e);
    }
}
```

Giải thích: `fixedDelay` tính 5 phút từ lúc lượt trước kết thúc, nên lượt chạy lâu không bị chồng lượt sau. `initialDelay` 20 giây để backend khởi động xong mới quét. `try/catch` giữ đúng cách các tác vụ khác trong lớp này xử lý lỗi: chỉ ghi nhật ký, lần sau thử lại. Khi cấu hình mặc định tắt Spring AI, phương thức vẫn được gọi nhưng `sync()` trả `EMPTY` ngay ở `index.available()`, không truy vấn gì.

#### 6.5. Kiểm tra

1. `./mvnw -q compile` không lỗi; `./mvnw test` toàn bộ vẫn qua (cấu hình mặc định tắt Spring AI nên các test cũ không bị ảnh hưởng).
2. Chạy backend với hồ sơ `local` (Ollama và Qdrant đang chạy). Để thử nhanh, tạm đặt `app.ai.semantic-search.sync-delay: PT30S` trong `application-local.yaml`. Sau khoảng 20 giây, log có dòng `Supplier embedding sync: SyncResult[embedded=..., deleted=0, skipped=0, failed=0]`.
3. So hai bên:

```bash
# thêm -h, -p, -U theo máy của bạn (xem spring.datasource trong application-local.yaml)
psql -d mealplatform -c \
  "select id, display_name, embedding_hash is not null as has_vector, embedded_at, embedding_error from supplier order by id;"
curl -s http://localhost:6333/collections/supplier_profile_bge_m3 | grep -o '"points_count":[0-9]*'
```

`points_count` bằng số dòng `has_vector = true`, và bằng số nhà cung cấp hiện trên trang tìm kiếm khi không lọc gì.

4. Đổi tên hiển thị một nhà cung cấp bằng SQL (`update supplier set display_name = 'Bếp thử' where id = ...;`): lượt quét sau log `embedded=1`, các lượt tiếp theo `skipped` tăng, `embedded=0`.
5. Đổi `status` của nhà cung cấp đó về `PENDING_VERIFICATION`: lượt quét sau log `deleted=1`, `points_count` giảm 1, ba cột về null. Trả lại `VERIFIED` sau khi thử.
6. Thoát Ollama: lượt quét sau ghi `embedding_error` cho các hồ sơ cần ghi, log cảnh báo, backend vẫn chạy. Mở lại Ollama: lượt sau ghi thành công và `embedding_error` về null.

#### 6.6. Lỗi hay gặp

| Hiện tượng | Nguyên nhân | Cách sửa |
|---|---|---|
| `LazyInitializationException: could not initialize proxy - no Session` | Gọi `getDeliveryWards()`, `getMealTypes()` hay `summary(p)` ngoài `tx.execute` | Mọi chỗ đọc entity đặt trong khối `tx.execute` |
| Gọi `markEmbedded` nhưng cột không đổi | Gọi ngoài giao dịch, hoặc trên đối tượng đọc ở giao dịch đã đóng | Đọc lại bằng `findAllById` bên trong `tx.executeWithoutResult` |
| Thêm `@Transactional` lên `plan(...)` mà vẫn lỗi lazy | Gọi từ cùng lớp nên không qua proxy, annotation bị bỏ qua | Dùng `TransactionTemplate` như trên |
| Backend không khởi động, log `FlywayValidateException ... checksum mismatch` | Sửa file migration đã áp | Hoàn tác file đó, đưa thay đổi vào migration số mới |
| Mọi lượt đều `embedded` bằng tổng số, không bao giờ `skipped` | Văn bản không ổn định giữa hai lần dựng (danh sách lấy từ `Set` không sắp) | Sắp mọi danh sách trước khi ghép chuỗi như `textOf` |
| `NoSuchBeanDefinitionException` cho `VectorStore` | Inject `VectorStore` trực tiếp trong khi Spring AI đang tắt | Chỉ dùng qua `SupplierVectorIndex` với `ObjectProvider` |

Ghi chú trong mã (đặt ở đầu lớp): `shortcut: mỗi lượt quét dựng lại văn bản cho mọi nhà cung cấp đang công khai, đủ nhanh với vài trăm hồ sơ; nhiều hơn thì chỉ quét hồ sơ đổi sau lượt trước`.

### Bước 7. Cập nhật ngay sau khi lưu (đã chuyển sang Phần mở rộng A)

Từ 30/11/2026, luồng chính không cập nhật Qdrant theo từng thay đổi của nhà cung cấp; tác vụ quét 5 phút một lần ở bước 6 là cách cập nhật duy nhất (mục 0). Nội dung cũ của bước này (sự kiện sau commit, phát sự kiện ở năm phương thức, bộ chạy nền nhận sự kiện) nằm ở Phần mở rộng A cuối file. Bỏ qua bước này, làm tiếp bước 8.

### Bước 8. Theo dõi trạng thái và đồng bộ thủ công

Mục đích: quản trị nền tảng biết nhà cung cấp nào đã có vector, nhà cung cấp nào đang chờ hay lỗi, và chạy đồng bộ hoặc dựng lại chỉ mục khi cần mà không phải sửa cơ sở dữ liệu bằng tay.

File: tạo `development/backend/src/main/java/www/n14/service/supplier/SupplierEmbeddingWorker.java`, `development/backend/src/main/java/www/n14/dto/supplier/EmbeddingStatus.java`, `EmbeddingDetail.java`, `development/backend/src/main/java/www/n14/controller/supplier/AdminSupplierEmbeddingController.java`; sửa `SupplierRepository`, `SupplierEmbeddingService`.

API sẽ có:

| Phương thức, đường dẫn | Kết quả |
|---|---|
| `GET /api/admin/supplier-embeddings` | Tổng quan: bật hay tắt, tên mô hình và collection, số nhà cung cấp đang công khai chia thành đã khớp, đang chờ, lỗi; bản tổng kết lượt quét toàn bộ gần nhất; có đang chạy không; tối đa 50 nhà cung cấp lỗi |
| `GET /api/admin/supplier-embeddings/{supplierId}` | Một nhà cung cấp: có đang công khai không, đã khớp chưa, `embeddedAt`, `embeddingError`, nguyên văn đoạn mô tả đem đi embedding |
| `POST /api/admin/supplier-embeddings/sync?supplierId=` | Có `supplierId`: đồng bộ ngay nhà cung cấp đó, trả `SyncResult`. Không có: chạy nền toàn bộ, trả 202 |
| `POST /api/admin/supplier-embeddings/rebuild` | Quên mọi vector đã ghi rồi chạy nền toàn bộ, trả 202 |

Tính năng tắt thì `GET` trả `enabled = false`, các `POST` trả 409 "Tìm kiếm ngữ nghĩa đang tắt."; đang có lượt quét toàn bộ thì `POST` không có `supplierId` và `rebuild` trả 409.

#### 8.0. Bộ chạy nền cho đồng bộ thủ công

Làm gì: tạo `development/backend/src/main/java/www/n14/service/supplier/SupplierEmbeddingWorker.java`, để API ở 8.4 đưa việc quét toàn bộ ra khỏi luồng của yêu cầu HTTP.

```java
package www.n14.service.supplier;

import jakarta.annotation.PreDestroy;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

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

    /** Bước 8: quét toàn bộ theo yêu cầu của quản trị, chạy nền. */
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
```

Giải thích: `ThreadPoolExecutor(1, 1, ...)` là bộ chạy nền chuẩn của Java với đúng một luồng (tên `embedding-1` trong log), hàng đợi tối đa 200 việc, đầy thì bỏ việc mới (`DiscardPolicy`). Không dùng `@Async` của Spring vì muốn chạy trên luồng riêng phải khai báo một bean `Executor`, và bean đó làm Spring Boot không tạo bộ chạy nền mặc định `applicationTaskExecutor` của cả ứng dụng. `@PreDestroy` dừng bộ chạy nền khi backend tắt. Phần mở rộng A thêm vào lớp này phương thức nhận sự kiện.

#### 8.1. Truy vấn thêm cho repository

```java
/** Tìm kiếm ngữ nghĩa, bước 8: mọi nhà cung cấp không hiện, dùng khi dựng lại chỉ mục. */
@Query(value = "select s.id from supplier s where not (" + VISIBLE + ")", nativeQuery = true)
List<Long> findHiddenIds();

/** Tìm kiếm ngữ nghĩa, bước 8: tối đa 50 nhà cung cấp ghi vector lỗi. */
List<Supplier> findTop50ByEmbeddingErrorIsNotNullOrderByIdAsc();

/** Tìm kiếm ngữ nghĩa, bước 8: quên mọi vector đã ghi, lượt đồng bộ sau ghi lại toàn bộ. */
@Modifying
@Query("update Supplier s set s.embeddingHash = null, s.embeddedAt = null, s.embeddingError = null")
int clearAllEmbeddings();
```

Giải thích: `findTop50ByEmbeddingErrorIsNotNullOrderByIdAsc` là truy vấn đặt tên theo quy ước: Spring đọc tên (lấy 50 dòng đầu, điều kiện `embeddingError` khác null, sắp theo `id` tăng) để sinh SQL, không cần `@Query`. `clearAllEmbeddings` là lệnh `update` viết bằng JPQL (tên lớp và field Java, không phải tên bảng); lệnh sửa dữ liệu phải có `@Modifying` và phải chạy trong giao dịch.

#### 8.2. Hai DTO trả ra API

```java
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
```

```java
package www.n14.dto.supplier;

import java.time.Instant;

/** Trạng thái vector của một nhà cung cấp (bước 8); text null khi nhà cung cấp không hiện trên trang tìm kiếm. */
public record EmbeddingDetail(long supplierId, String displayName, boolean visible, boolean upToDate,
        Instant embeddedAt, String embeddingError, String text) {
}
```

Giải thích: DTO (Data Transfer Object) là record chỉ dùng để trả JSON; không trả entity ra API, theo quy ước của dự án (ADR-004). `failed` đếm nhà cung cấp đang công khai có lỗi; danh sách `failures` lấy theo cột lỗi nên có thể gồm cả nhà cung cấp không còn công khai.

#### 8.3. Bổ sung `SupplierEmbeddingService`

Làm gì: thêm hai field, sửa `sync()` để lưu bản tổng kết, và thêm năm phương thức. Import thêm `java.util.concurrent.atomic.AtomicReference`, `org.springframework.http.HttpStatus`, `www.n14.dto.supplier.EmbeddingDetail`, `www.n14.dto.supplier.EmbeddingStatus`, `www.n14.dto.supplier.EmbeddingStatus.FailedSupplier`, `www.n14.dto.supplier.EmbeddingStatus.SyncRun`, `www.n14.exception.BusinessException`.

```java
static final String NOT_FOUND = "Không tìm thấy nhà cung cấp.";

/** shortcut: mất khi khởi động lại backend, cột trên bảng supplier vẫn đủ để đếm; cần lịch sử thì thêm bảng. */
private final AtomicReference<SyncRun> lastRun = new AtomicReference<>();

@Value("${spring.ai.vectorstore.qdrant.collection-name:none}")
private String collection;
```

Trong `sync()`, ghi thời điểm bắt đầu ngay sau khi lấy được cờ `running`, và lưu bản tổng kết trước `return total;`:

```java
Instant started = Instant.now(clock);
// ... vòng lặp các lô giữ nguyên ...
lastRun.set(new SyncRun(started, Instant.now(clock), total.embedded(), total.deleted(),
        total.skipped(), total.failed()));
```

Các phương thức mới:

```java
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
```

Giải thích:

- `status()` đếm bằng cột trên bảng `supplier`, không hỏi Qdrant, nên trang theo dõi vẫn trả lời khi Qdrant tắt, đúng lúc cần nó nhất. Để biết hồ sơ nào đã khớp phải dựng lại văn bản và so bản băm, giống `plan(...)`; ghi chú `shortcut` ở đầu lớp đã nói giới hạn này.
- `detail()` trả nguyên văn đoạn mô tả: khi một nhà cung cấp không hiện trong kết quả, đọc văn bản là cách nhanh nhất để biết mô hình đã nhận gì.
- `resetForRebuild()` dùng khi đồng bộ không tự phát hiện được hai bên lệch, vì nó chỉ tin cột `embedding_hash`: collection bị xóa hoặc tạo lại, mất volume Docker của Qdrant, khôi phục cơ sở dữ liệu từ bản sao lưu cũ. Xóa điểm của mọi nhà cung cấp không hiện trước, vì sau khi bản băm về null thì nhánh xóa của `syncIds` không còn thấy họ; Qdrant xóa id không tồn tại vẫn báo thành công. Đổi mô hình thì không cần dựng lại: bản băm chứa tên mô hình nên mọi hồ sơ tự lệch.

#### 8.4. Controller

```java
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
```

Giải thích:

- `@RequestMapping` đặt tiền tố đường dẫn cho cả lớp; `/api/admin/` đã chỉ cho quản trị nền tảng trong `SecurityConfig`.
- `ResponseEntity<?>` vì phương thức `sync` trả hai kiểu khác nhau: `SyncResult` với mã 200 hoặc `MessageResponse` với mã 202 (Accepted, nghĩa là đã nhận việc và đang làm nền).
- Lỗi của Ollama hay Qdrant khi đồng bộ một nhà cung cấp được đổi thành 503 với câu dễ hiểu, thay vì để `GlobalExceptionHandler` trả lỗi chung 500.
- Kiểm `running()` trước khi đưa việc vào hàng đợi chỉ để báo sớm cho quản trị; nếu hai yêu cầu lọt qua cùng lúc thì `sync()` vẫn tự bỏ lượt thứ hai nhờ cờ `running`.
- Không làm giao diện trong bước này: quản trị gọi qua Swagger UI (`http://localhost:8080/swagger-ui.html`, nút Authorize dán token của tài khoản quản trị).

#### 8.5. Kiểm tra

- Gọi `GET /api/admin/supplier-embeddings` bằng tài khoản quản trị sau lượt quét đầu trên dữ liệu demo: `visible` bằng `upToDate`, `failed` bằng 0. Tài khoản doanh nghiệp gọi cùng API nhận 403.
- Thoát Ollama, sửa hồ sơ một nhà cung cấp: `GET` cho thấy nhà cung cấp đó trong `failures`. Mở lại Ollama, gọi `POST .../sync?supplierId=<mã>`: trả `embedded = 1`, nhà cung cấp rời danh sách lỗi.
- Xóa collection (`curl -X DELETE http://localhost:6333/collections/supplier_profile_bge_m3`), tạo lại theo bước 1, gọi `POST .../rebuild`, gọi `GET` vài lần tới khi `running = false` và `upToDate` bằng `visible`.
- Test `adminSeesStatusAndOthersAreForbidden` và `SupplierSemanticSearchDisabledTests` ở mục 6.

### Bước 9. Ghép vào API tìm kiếm

Mục đích: dùng kết quả gần nghĩa trong `GET /api/public/suppliers` mà không đổi tham số và kiểu phản hồi.

File: tạo `development/backend/src/main/java/www/n14/service/supplier/SemanticResultCache.java`; sửa `SupplierRepository`, `SupplierSearchService`, `SupplierEmbeddingService`.

#### 9.1. Truy vấn lọc trong tập ứng viên

Thêm vào `SupplierRepository`, dùng lại đúng phần `select` của `search` và hằng `SEARCH_WHERE`:

```java
/** Tìm kiếm ngữ nghĩa, bước 9: như search nhưng giới hạn trong các mã ứng viên, không phân trang. */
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

Giải thích: truyền `q` là null để bỏ điều kiện khớp tên (`cast(:q as text) is null` trong `SEARCH_WHERE`), các bộ lọc còn lại giữ nguyên, thêm `s.id in (:ids)`. Không phân trang ở đây vì thứ tự do Java quyết định (theo điểm).

#### 9.2. Bộ nhớ đệm kết quả

```java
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
```

Giải thích: `LinkedHashMap` với tham số thứ ba `true` sắp theo lần truy cập gần nhất; ghi đè `removeEldestEntry` để bỏ mục lâu nhất khi quá 500, tức bộ nhớ đệm LRU không cần thư viện. `synchronized` vì nhiều yêu cầu HTTP chạy song song. Lời gọi Ollama đặt ngoài khối `synchronized` để một truy vấn chậm không chặn các truy vấn khác; hai yêu cầu cùng câu đến cùng lúc thì cùng tính, chấp nhận được.

Trong `SupplierEmbeddingService`, thêm field `private final SemanticResultCache resultCache;` và ở cuối `syncIds`, ngay trước `return`:

```java
if (!plan.toEmbed().isEmpty() || !plan.toDelete().isEmpty()) {
    resultCache.clear();                           // kết quả tìm kiếm đã đệm có thể đã cũ
}
```

`resetForRebuild()` của bước 8 cũng gọi `resultCache.clear()` ở cuối.

#### 9.3. Sửa `SupplierSearchService`

Làm gì:

1. Gắn `@Slf4j` lên lớp (để có biến `log`), thêm ba field và hằng sắp xếp mới:

```java
static final String SORT_RELEVANCE = "relevance";   // không có từ khóa thì như price_asc

private final SupplierVectorIndex index;
private final SemanticResultCache resultCache;
private final AiProperties ai;
```

2. Trong `search(...)`, nhận thêm giá trị `relevance` khi kiểm tham số, và chọn nhánh:

```java
boolean badSort = sort != null && !sort.equals(SORT_ASC) && !sort.equals(SORT_DESC)
        && !sort.equals(SORT_RELEVANCE);
// ... giữ nguyên phần tính key, ward ...
Page<SearchRow> rows = key != null && index.available()
        ? semanticPage(key, q.strip(), ward, minCapacity, vegetarian, mealTypeId, maxPrice, sort, page)
        : suppliers.search(key, ward, minCapacity, vegetarian, mealTypeId, maxPrice,
                SORT_DESC.equals(sort), PageRequest.of(page, PAGE_SIZE));
// ... phần dựng thẻ kết quả từ rows giữ nguyên ...
```

3. Thêm ba phương thức (import `java.util.ArrayList`, `java.util.Objects`, `java.util.stream.Stream`, `org.springframework.data.domain.PageImpl`, `www.n14.config.AiProperties`, `lombok.extern.slf4j.Slf4j`):

```java
/**
 * Tìm kiếm ngữ nghĩa, bước 9: ứng viên là khớp tên (thứ tự như tìm kiếm cũ) rồi gần nghĩa (điểm giảm dần), lọc
 * bằng cùng SEARCH_WHERE, phân trang trong bộ nhớ. Tối đa 2 x candidateLimit ứng viên.
 */
private Page<SearchRow> semanticPage(String key, String query, Long ward, Integer minCapacity, Boolean vegetarian,
        Long mealTypeId, BigDecimal maxPrice, String sort, int page) {
    List<Long> byName = suppliers.search(key, ward, minCapacity, vegetarian, mealTypeId, maxPrice, false,
            PageRequest.of(0, ai.candidateLimit())).map(SearchRow::getId).toList();
    Map<Long, Double> byMeaning = semanticCandidates(query);
    List<Long> order = Stream.concat(byName.stream(), byMeaning.keySet().stream()).distinct().toList();
    Map<Long, SearchRow> found = order.isEmpty() ? Map.of()
            : suppliers.searchAmong(order, null, ward, minCapacity, vegetarian, mealTypeId, maxPrice).stream()
                    .collect(Collectors.toMap(SearchRow::getId, Function.identity()));
    List<SearchRow> ranked = new ArrayList<>(order.stream().map(found::get).filter(Objects::nonNull).toList());
    if (SORT_ASC.equals(sort) || SORT_DESC.equals(sort)) {
        ranked.sort(byPrice(SORT_DESC.equals(sort)));
    }
    int from = Math.min(page * PAGE_SIZE, ranked.size());
    List<SearchRow> slice = ranked.subList(from, Math.min(from + PAGE_SIZE, ranked.size()));
    return new PageImpl<>(slice, PageRequest.of(page, PAGE_SIZE), ranked.size());
}

/** Ollama hoặc Qdrant lỗi thì trả rỗng: chỉ còn kết quả khớp tên, người dùng không thấy lỗi. */
private Map<Long, Double> semanticCandidates(String query) {
    try {
        return resultCache.get(query, text -> index.nearest(text, ai.candidateLimit(), ai.minScore()));
    } catch (RuntimeException e) {
        log.warn("Semantic search unavailable, falling back to name match", e);
        return Map.of();
    }
}

/** Như ORDER BY của SupplierRepository.search: giá mẫu thấp nhất, chưa có giá xếp cuối, rồi tên, rồi mã. */
private static Comparator<SearchRow> byPrice(boolean desc) {
    Comparator<BigDecimal> price = desc ? Comparator.reverseOrder() : Comparator.naturalOrder();
    return Comparator.comparing(SearchRow::getMinPrice, Comparator.nullsLast(price))
            .thenComparing(SearchRow::getDisplayName)
            .thenComparing(SearchRow::getId);
}
```

Giải thích:

- Nhánh mới chỉ chạy khi có từ khóa và Spring AI bật; mọi trường hợp khác chạy đúng mã cũ, nên các test hiện có của UC-12 không đổi.
- Khớp tên đứng trước để người gõ đúng tên vẫn thấy nhà cung cấp đó đầu tiên (BR-12.7 vẫn đúng). `Stream.concat(...).distinct()` nối hai danh sách và bỏ mã trùng, giữ thứ tự xuất hiện đầu tiên.
- Mọi bộ lọc và quy tắc hiển thị vẫn qua SQL (`searchAmong`), nên một nhà cung cấp gần nghĩa nhưng chưa xác minh vẫn bị loại.
- `PageImpl` là cài đặt sẵn của interface `Page` trong Spring Data: gói trang đã cắt cùng tổng số phần tử, nên phần mã dựng thẻ kết quả phía sau dùng lại nguyên vẹn.
- `byPrice` mô phỏng `ORDER BY` của câu SQL cũ (giá thấp nhất, chưa có giá xếp cuối). So tên bằng `String.compareTo` có thể khác thứ tự đối chiếu tiếng Việt của PostgreSQL ở các tên bằng giá; chấp nhận được vì chỉ là tiêu chí phụ.
- `semanticCandidates` bắt mọi lỗi và trả rỗng: Ollama hay Qdrant tắt thì chỉ còn kết quả khớp tên, API vẫn trả 200.

#### 9.4. Kiểm tra

Chạy backend với Ollama và Qdrant. `curl -G http://localhost:8080/api/public/suppliers --data-urlencode "q=suất chay ca tối"` trả các nhà cung cấp có suất chay ở đầu dù tên không chứa các chữ đó; `--data-urlencode "q=Phúc Lộc"` vẫn đưa Bếp Phúc Lộc lên đầu. Dừng Qdrant (`docker stop qdrant`) rồi gọi lại: vẫn 200, chỉ còn kết quả khớp tên; chạy lại Qdrant bằng `docker start qdrant`. Test `nameMatchesComeFirstThenMeaningAndHiddenSuppliersAreDropped` và `vectorStoreFailureFallsBackToNameMatch` ở mục 6.

### Bước 10. Frontend

Mục đích: cho người dùng biết ô từ khóa nhận mô tả nhu cầu, và thêm lựa chọn sắp theo độ phù hợp.

File: `development/frontend/src/features/supplier/search-format.ts`, `development/frontend/src/features/supplier/components/supplier-search.tsx`, `development/frontend/src/features/supplier/search-format.test.ts`; thiết kế UC-12 trong `design/ui/`.

Làm:

1. Trong `search-format.ts`, thêm giá trị `relevance` vào kiểu và đặt làm mặc định:

```ts
export type SearchFilter = {
  q: string; province: string; wardId: string; minCapacity: string; vegetarian: boolean;
  mealTypeId: string; maxPrice: string; sort: "relevance" | "price_asc" | "price_desc";
};

export const EMPTY_FILTER: SearchFilter = {
  q: "", province: "", wardId: "", minCapacity: "", vegetarian: false, mealTypeId: ALL, maxPrice: "", sort: "relevance",
};
```

2. Trong `supplier-search.tsx`, đổi nhãn ô từ khóa và thêm lựa chọn sắp xếp:

```tsx
<FieldLabel htmlFor="q">Tên hoặc nhu cầu</FieldLabel>
<Input id="q" placeholder="vd suất chay cho 300 người ca tối" {...form.register("q")} />
```

```tsx
<SelectContent>
  <SelectItem value="relevance">Phù hợp nhất</SelectItem>
  <SelectItem value="price_asc">Giá tăng dần</SelectItem>
  <SelectItem value="price_desc">Giá giảm dần</SelectItem>
</SelectContent>
```

3. Trong `search-format.test.ts`, đổi giá trị mong đợi `sort: "price_asc"` của test `toSearchQuery(EMPTY_FILTER, ...)` thành `sort: "relevance"`.

Vì sao:

- TypeScript dùng kiểu hợp `"a" | "b"` để chỉ cho phép đúng các chuỗi đó, giống một enum; thêm `"relevance"` vào kiểu thì trình biên dịch nhận giá trị mới ở mọi chỗ dùng `SearchFilter`.
- `relevance` làm mặc định vì backend xử lý nó như sắp theo giá tăng dần khi không có từ khóa (BR-12.4 giữ nguyên), và theo độ phù hợp khi có từ khóa. Phụ thuộc câu hỏi nghiệp vụ ở mục 3, vấn đề 5.
- Tham số `sort` của API là chuỗi tự do, nên không phải chạy lại `npm run gen:api`; `useSupplierSearch` giữ nguyên.
- Theo quy tắc phát triển, sửa thiết kế trong `design/ui/` và được xác nhận trước khi code giao diện.

Kiểm tra: `npm run build` và `npm test -- --run` qua; trên trình duyệt, nhập mô tả nhu cầu thấy kết quả theo độ phù hợp, chọn "Giá tăng dần" thấy thứ tự đổi.

### Bước 11. Tách số suất, giá, ca ăn bằng model chat

Mục đích: người dùng gõ cả câu như "suất chay cho 300 công nhân ca tối, giá dưới 40k"; hệ thống tự hiểu thành bộ lọc (300 suất, suất chay, ca Tối, giá đến 40.000đ) và áp như khi chọn trên form. Vector ở bước 9 không so được con số, nên phần số cần một model chat đọc câu.

File: tạo `service/supplier/ParsedQuery.java`, `service/supplier/SearchQueryParser.java`, `dto/supplier/SearchInterpretation.java`; sửa `dto/supplier/SupplierSearchResponse.java`, `controller/supplier/PublicSupplierController.java`, `service/supplier/SupplierSearchService.java`, `application-local.yaml`; frontend `search-format.ts`, `search-format.test.ts`, `components/supplier-search.tsx`.

#### 11.0. Cách hoạt động và rủi ro đã đo

```text
q = "suất chay cho 300 công nhân ca tối, giá dưới 40k"
  SearchQueryParser.parse        model chat qwen3:8b trả JSON: 300, 40000, true, "Tối", ""
  SearchQueryParser.interpret    kiểm khoảng giá trị, đổi "Tối" thành mã ca; bỏ giá trị vô lý
  SupplierSearchService.search   ghép với bộ lọc trên form (form được ưu tiên), q còn lại dùng cho bước 9
  phản hồi có trường interpreted giao diện hiện "Đã hiểu: 300 suất, Suất chay, Ca tối, Giá đến 40.000đ"
```

Thử ngày 30/11/2026 với `qwen3:8b` (đã cài trong Ollama) qua Spring AI trên dữ liệu demo:

| Câu | Hệ thống hiểu | Kết quả |
|---|---|---|
| suất chay cho 300 công nhân ca tối, giá dưới 40k | 300 suất, chay, ca Tối, giá đến 40.000đ | 3 nhà cung cấp đúng điều kiện |
| cần 1000 suất trưa | 1000 suất, ca Trưa | 3 nhà cung cấp quy mô từ 1.200 suất |
| khoảng hai trăm suất chay buổi sáng | 200 suất, chay, ca Sáng | 2 nhà cung cấp |
| bếp Phúc Lộc | không tách được gì, tìm như bước 9 | Bếp Phúc Lộc |
| cơm văn phòng tầm 35 nghìn một phần | giá đến 35.000đ, từ khóa "văn phòng" | rỗng: nhà cung cấp khớp tên có giá 38.000đ |

Rủi ro và cách xử lý trong bước này:

| Rủi ro | Số đo | Xử lý |
|---|---|---|
| Model hiểu sai con số mà người dùng không biết | Lần thử thô đầu tiên hiểu "35 nghìn một phần" thành 35.000 suất | Kiểm khoảng giá trị ở backend (11.2); trả cách hiểu về giao diện để người dùng thấy và bấm "Tìm đúng nguyên văn" (11.5) |
| Chậm | Khoảng 2 đến 3,5 giây mỗi câu mới; 8,6 giây khi model phải nạp lại; câu đã gặp trả trong 0,017 giây | Bộ nhớ đệm 500 câu, `keep-alive` 24 giờ, gọi model một lần lúc backend khởi động, nới thời hạn đọc |
| Bộ nhớ | `qwen3:8b` chiếm 5,6 GB khi nạp, cộng `bge-m3` khoảng 1,2 GB | Máy chạy demo cần đủ bộ nhớ; tắt được bằng `spring.ai.model.chat: none` |
| Ollama xử lý từng yêu cầu một | Nhiều người tìm cùng lúc phải xếp hàng | Chấp nhận cho demo; bộ nhớ đệm giảm số lần gọi |
| Chữ người dùng gõ đi thẳng vào model | Ô tìm kiếm công khai | Model chỉ trả JSON theo record `ParsedQuery`; mọi giá trị qua kiểm tra trước khi thành bộ lọc SQL có tham số |

#### 11.1. Cấu hình

Làm gì: bật model chat trong `application-local.yaml`. `application.yaml` đã có `spring.ai.model.chat: none` từ bước 2 nên test và máy chưa cài không bị ảnh hưởng.

```yaml
spring:
  http:
    clients:
      read-timeout: 15s              # nâng từ 5s: lần nạp model chat đo được 8,6 giây
  ai:
    model:
      chat: ollama
    ollama:
      chat:
        model: qwen3:8b
        think: false                 # qwen3 mặc định suy luận trước khi trả lời, chậm hơn nhiều
        temperature: 0               # cùng câu luôn cho cùng cách hiểu
        keep-alive: 24h
```

Giải thích: `ollama pull qwen3:8b` nếu máy chưa có (`ollama list` để xem). Thời hạn đọc áp chung cho cả lời gọi embedding; 15 giây là trần chờ khi model vừa bị giải phóng, bình thường câu trả lời đến trong khoảng 2 giây nhờ `keep-alive` và bước làm nóng ở 11.3.

#### 11.2. Hai record

```java
package www.n14.service.supplier;

/**
 * Bộ lọc model chat tách được từ câu tìm kiếm (hướng dẫn tìm kiếm ngữ nghĩa, bước 11). Chưa kiểm tra: mọi giá trị
 * phải qua SearchQueryParser.interpret trước khi dùng.
 */
public record ParsedQuery(Integer minCapacity, Integer maxPrice, Boolean vegetarian, String mealType,
        String keywords) {
}
```

```java
package www.n14.dto.supplier;

import java.math.BigDecimal;

/**
 * Cách hệ thống hiểu câu tìm kiếm (hướng dẫn tìm kiếm ngữ nghĩa, bước 11), để giao diện hiện cho người dùng thấy.
 * keywords là phần mô tả còn lại, dùng thay câu gốc khi khớp tên và tìm theo nghĩa.
 */
public record SearchInterpretation(Integer minCapacity, BigDecimal maxPrice, Boolean vegetarian, Long mealTypeId,
        String mealTypeName, String keywords) {
}
```

Giải thích: `ParsedQuery` là đúng những gì model trả, chưa đáng tin; `SearchInterpretation` là kết quả đã kiểm, trả ra API cho giao diện. Tách hai kiểu để không có đường nào dùng thẳng đầu ra của model.

#### 11.3. `SearchQueryParser`

```java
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
```

Giải thích:

- `ChatClient.create(chatModel).prompt().system(...).user(query).call().entity(ParsedQuery.class)`: Spring AI gửi lời dặn (system) và câu người dùng (user) tới Ollama, tự thêm vào lời dặn một JSON schema sinh từ record `ParsedQuery`, rồi đọc câu trả lời thành đối tượng Java.
- Inject `ObjectProvider<ChatModel>`, không inject `ChatClient.Builder`. Phép thử cho thấy Spring AI luôn khai báo bean `chatClientBuilder`; khi model chat tắt, `getIfAvailable()` trên builder không trả null mà ném lỗi lúc tạo bean, làm cả ứng dụng (và mọi test) không khởi động.
- Lời dặn đưa sẵn tên các ca có thật (Sáng, Trưa, Chiều, Tối lấy từ bảng `meal_type`) để model chọn đúng tên. Không dùng dấu ngoặc nhọn trong lời dặn vì Spring AI có thể coi đó là biến của mẫu.
- `interpret` là hàm tĩnh, không gọi model, nên viết unit test được. Khoảng hợp lệ (1 đến 10.000 suất, 10.000 đến 200.000 đồng) là giới hạn đặt cho dữ liệu suất ăn công nghiệp, chỉnh trong mã nếu nghiệp vụ khác. Không tách được bộ lọc nào thì trả null để tìm bằng câu gốc, nên câu chỉ có tên như "bếp Phúc Lộc" chạy như bước 9.
- `warmUp` chạy khi backend vừa khởi động xong (`ApplicationReadyEvent`), trên một luồng ảo của Java 21 để không làm chậm việc khởi động; mục đích là nạp model vào bộ nhớ trước người dùng đầu tiên.
- Lỗi, quá hạn hay model tắt đều trả null: tìm kiếm chạy như chưa có bước này.

#### 11.4. Ghép vào API tìm kiếm

1. `SupplierSearchResponse` thêm thành phần cuối `SearchInterpretation interpreted` (null khi không dùng). Chỗ duy nhất tạo record này là cuối `SupplierSearchService.search`.
2. `PublicSupplierController.search` thêm tham số `@RequestParam(required = false) Boolean interpret` (đặt trước `page`) và truyền vào service. `interpret=false` là tìm đúng nguyên văn.
3. `SupplierSearchService`: thêm hai field `SearchQueryParser parser`, `MealTypeRepository mealTypes`, thêm tham số `Boolean interpret` vào `search(...)`, và sửa đầu phương thức (sau đoạn kiểm `badSort`):

```java
boolean typed = q != null && !q.isBlank();
// Bước 11: tách số suất, giá, suất chay, ca ăn bằng model chat; giá trị người dùng chọn trên form được ưu tiên.
SearchInterpretation interpreted = typed && !Boolean.FALSE.equals(interpret) && parser.available()
        ? interpret(q.strip()) : null;
if (interpreted != null) {
    minCapacity = minCapacity != null ? minCapacity : interpreted.minCapacity();
    maxPrice = maxPrice != null ? maxPrice : interpreted.maxPrice();
    vegetarian = Boolean.TRUE.equals(vegetarian) ? vegetarian : interpreted.vegetarian();
    mealTypeId = mealTypeId != null ? mealTypeId : interpreted.mealTypeId();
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

Và thêm phương thức:

```java
/** Bước 11: null khi model lỗi hoặc không tách được bộ lọc nào. */
private SearchInterpretation interpret(String query) {
    List<MealType> types = mealTypes.findAll();
    ParsedQuery parsed = parser.parse(query, types.stream().map(MealType::getName).toList());
    return parsed == null ? null : SearchQueryParser.interpret(parsed, types);
}
```

Giải thích:

- Gán lại các tham số `minCapacity`, `maxPrice`... ngay trong phương thức để phần còn lại (truy vấn SQL, bước 9) dùng nguyên, không phải sửa.
- Câu còn lại sau khi tách (`keywords`) thay cho câu gốc khi khớp tên và tìm theo nghĩa; câu gốc có con số sẽ không khớp tên nào. Không còn gì thì tìm chỉ bằng bộ lọc, theo thứ tự giá như BR-12.4.
- `!typed` thay cho `key == null`: nếu không, Admin doanh nghiệp gõ "suất chay 300 người" (sau khi tách không còn từ khóa) sẽ bị áp khu vực mặc định, trái BR-12.7 "có từ khóa thì bỏ khu vực mặc định".

#### 11.5. Frontend

Sau khi backend chạy với mã mới, chạy `npm run gen:api` (phản hồi có thêm trường `interpreted`, request có thêm `interpret`). Rồi:

1. `search-format.ts`: thêm `interpret: boolean` vào `SearchFilter`, `interpret: true` vào `EMPTY_FILTER`, dòng `interpret: f.interpret ? undefined : false,` vào kết quả của `toSearchQuery`, và hàm dựng nhãn:

```ts
/** Bước 11: các nhãn "Đã hiểu" từ cách backend hiểu câu tìm kiếm, theo thứ tự số suất, chay, ca, giá, từ khóa còn lại. */
export function formatInterpretation(i: {
  minCapacity?: number; maxPrice?: number; vegetarian?: boolean; mealTypeName?: string; keywords?: string;
}) {
  const parts: string[] = [];
  if (i.minCapacity) parts.push(`${number.format(i.minCapacity)} suất`);
  if (i.vegetarian) parts.push("Suất chay");
  if (i.mealTypeName) parts.push(`Ca ${i.mealTypeName.toLowerCase()}`);
  if (i.maxPrice) parts.push(`Giá đến ${number.format(i.maxPrice)}đ`);
  if (i.keywords) parts.push(`"${i.keywords}"`);
  return parts;
}
```

2. `supplier-search.tsx`: lấy `const interpreted = search.data?.pages[0]?.interpreted;` cạnh dòng `defaultWard`, import `Badge` từ `@/components/ui/badge` và `formatInterpretation`, rồi đặt khối sau ngay đầu `<section aria-label="Kết quả">`:

```tsx
{interpreted && (
  <div aria-label="Cách hiểu câu tìm kiếm" className="flex flex-wrap items-center gap-2 rounded-2xl bg-card p-3 text-[0.9375rem] shadow-card">
    <span>Đã hiểu:</span>
    {formatInterpretation(interpreted).map((t) => <Badge key={t} variant="secondary">{t}</Badge>)}
    <Button type="button" variant="ghost" size="sm"
      onClick={() => setApplied((a) => ({ ...a, filter: { ...a.filter, interpret: false } }))}>
      Tìm đúng nguyên văn
    </Button>
  </div>
)}
```

3. `search-format.test.ts`: mong đợi `interpret: undefined` cho `EMPTY_FILTER`, thêm một dòng kiểm `interpret: false` được gửi đi, và một test cho `formatInterpretation` (mã đầy đủ ở mục 6).

Giải thích: bấm "Tìm đúng nguyên văn" đặt `interpret: false` vào bộ lọc đang áp, React Query thấy khóa truy vấn đổi nên gọi lại API; lần bấm "Tìm" kế tiếp lấy giá trị trên form (luôn `interpret: true`) nên model lại được dùng.

#### 11.6. Kiểm tra

- `./mvnw test` qua, gồm `SearchQueryParserTests` và `SupplierQueryParsingTests` (mục 6); `npm run build`, `npm test -- --run` qua.
- Chạy backend với `qwen3:8b`: log không có cảnh báo `Search query parsing unavailable`; `curl -G http://localhost:8080/api/public/suppliers --data-urlencode "q=suất chay cho 300 công nhân ca tối, giá dưới 40k"` trả `interpreted` có `minCapacity` 300, `vegetarian` true, `mealTypeName` "Tối", `maxPrice` 40000, và chỉ các nhà cung cấp thỏa cả bốn điều kiện. Gọi lại cùng câu: phản hồi dưới 0,1 giây (bộ nhớ đệm). Thêm `--data-urlencode "interpret=false"`: `interpreted` là null.
- Thoát Ollama rồi tìm: API vẫn 200, `interpreted` null, log có cảnh báo.

## 6. Kiểm thử và điều kiện hoàn thành

Năm lớp test mới, đặt trong `development/backend/src/test/java/www/n14/supplier/`. Không test nào cần Ollama hay Qdrant: test unit chỉ kiểm record, test tích hợp thay `VectorStore` bằng bản giả.

| Lớp | Loại | Nội dung |
|---|---|---|
| `SupplierEmbeddingTextTests` | Unit (JUnit thuần, không khởi động Spring) | Văn bản có đủ dữ liệu công khai; bản băm ổn định, đổi khi văn bản hoặc mô hình đổi |
| `SupplierSemanticSearchTests` | Tích hợp, `@MockitoBean VectorStore` | Khớp tên đứng trước, nhà cung cấp chưa xác minh bị loại; `VectorStore` lỗi thì quay về khớp tên; `syncIds` ghi một lần rồi bỏ qua, xóa khi không còn công khai; lỗi được ghi và thử lại; API quản trị đếm đúng và chặn tài khoản doanh nghiệp |
| `SupplierSemanticSearchDisabledTests` | Tích hợp, cấu hình mặc định | Spring AI tắt: API quản trị trả `enabled = false` và 409 thay vì lỗi 500 |
| `SearchQueryParserTests` | Unit | Bước 11: giữ giá trị hợp lý, đổi tên ca thành mã, bỏ giá trị vô lý (35.000 suất), không tách được gì thì null |
| `SupplierQueryParsingTests` | Tích hợp, `@MockitoBean SearchQueryParser` | Bước 11: bộ lọc tách được áp và trả về trong `interpreted`; giá trị trên form được ưu tiên; `interpret=false` không gọi model; giá trị vô lý bị bỏ |

Một số kỹ thuật test dùng ở đây:

- `@MockitoBean VectorStore store;` tạo một bean `VectorStore` giả trong ứng dụng test. Vì có bean, `SupplierVectorIndex.available()` là true dù cấu hình test tắt Spring AI. `when(store.similaritySearch(any(SearchRequest.class))).thenReturn(...)` quy định kết quả trả về; `doThrow(...).when(store).add(anyList())` giả lập Ollama lỗi; `verify(store).delete(anyList())` khẳng định đã gọi xóa.
- Cấu hình `application-test.yaml` đặt `app.jobs.initial-delay: PT24H`, nên tác vụ quét của bước 6 không chạy chen vào test.
- Mỗi lớp test có bộ `@MockitoBean` khác nhau làm Spring tạo thêm một ApplicationContext với một pool kết nối riêng (giữ lại trong bộ nhớ đệm của Spring test). Khi chạy cả bộ test mà gặp `FATAL: sorry, too many clients already`, tắt các backend khác đang nối tới PostgreSQL rồi chạy lại.

```java
package www.n14.supplier;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import www.n14.service.supplier.SupplierEmbeddingText;

/** Tìm kiếm ngữ nghĩa, bước 4: văn bản chỉ có dữ liệu công khai, bản băm ổn định và đổi theo mô hình. */
class SupplierEmbeddingTextTests {

    static SupplierEmbeddingText sample(String displayName) {
        return new SupplierEmbeddingText(1L, displayName, "Công ty TNHH Bếp Xanh", List.of("Trưa", "Tối"),
                true, true, 100, 500, 2000, List.of("Phường Linh Trung, TP. Hồ Chí Minh"),
                List.of("Suất thường: Phần mặn: Món mặn (chọn 1/2), Canh"));
    }

    @Test
    void textDescribesPublicProfileInVietnamese() {
        String text = sample("Bếp Xanh").text();

        assertThat(text).contains("Bếp Xanh", "Có suất chay.", "Trưa, Tối", "từ 100 đến 500 suất",
                "Phường Linh Trung", "Gói suất mẫu Suất thường");
    }

    @Test
    void hashIsStableAndChangesWithTextOrModel() {
        assertThat(sample("Bếp Xanh").hash("bge-m3")).isEqualTo(sample("Bếp Xanh").hash("bge-m3")).hasSize(64);
        assertThat(sample("Bếp Xanh").hash("bge-m3")).isNotEqualTo(sample("Bếp Lá").hash("bge-m3"));
        assertThat(sample("Bếp Xanh").hash("bge-m3")).isNotEqualTo(sample("Bếp Xanh").hash("qwen3-embedding"));
    }
}
```

```java
package www.n14.supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import www.n14.entity.supplier.Supplier;
import www.n14.service.supplier.SemanticResultCache;
import www.n14.service.supplier.SupplierEmbeddingService;
import www.n14.service.supplier.SupplierEmbeddingService.SyncResult;
import www.n14.support.IntegrationTest;

/**
 * Tìm kiếm ngữ nghĩa (hướng dẫn, bước 6 đến 9) với VectorStore giả: không cần Ollama, Qdrant. @MockitoBean tạo một
 * bean VectorStore nên SupplierVectorIndex.available() là true dù cấu hình test tắt Spring AI.
 */
class SupplierSemanticSearchTests extends IntegrationTest {

    static final String SEARCH = "/api/public/suppliers";
    static final String ADMIN = "/api/admin/supplier-embeddings";

    @MockitoBean VectorStore store;
    @Autowired SupplierEmbeddingService embeddings;
    @Autowired SemanticResultCache resultCache;

    long ward;
    long dinner;

    @BeforeEach
    void setUp() {
        resultCache.clear();                          // bean dùng chung giữa các test
        ward = ward("Phường Linh Trung", "TP. Hồ Chí Minh");
        dinner = jdbc.queryForObject("insert into meal_type (name) values ('Tối') returning id", Long.class);
    }

    long supplier(String displayName, boolean vegetarian) {
        long id = jdbc.queryForObject("insert into supplier (legal_name, display_name, status, min_capacity, "
                + "max_capacity, serves_savory, serves_vegetarian, search_text) values (?, ?, 'VERIFIED', 10, 500, "
                + "true, ?, ?) returning id", Long.class, "Công ty " + displayName, displayName, vegetarian,
                Supplier.searchKey(displayName) + " " + Supplier.searchKey("Công ty " + displayName));
        jdbc.update("insert into supplier_ward (supplier_id, ward_id) values (?, ?)", id, ward);
        jdbc.update("insert into supplier_meal_type (supplier_id, meal_type_id) values (?, ?)", id, dinner);
        return id;
    }

    static Document hit(long supplierId, double score) {
        return Document.builder().id(UUID.randomUUID().toString()).text("x")
                .metadata(Map.of("supplierId", String.valueOf(supplierId))).score(score).build();
    }

    @Test
    void nameMatchesComeFirstThenMeaningAndHiddenSuppliersAreDropped() throws Exception {
        long byName = supplier("Bếp Chay Tối", true);
        long byMeaning = supplier("An Lạc", true);
        long hidden = supplier("Chờ Xác Minh", true);
        jdbc.update("update supplier set status = 'PENDING_VERIFICATION' where id = ?", hidden);
        when(store.similaritySearch(any(SearchRequest.class)))
                .thenReturn(List.of(hit(hidden, 0.9), hit(byMeaning, 0.8), hit(byName, 0.7)));

        mvc.perform(get(SEARCH).param("q", "chay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id").value(contains((int) byName, (int) byMeaning)))
                .andExpect(jsonPath("$.totalItems").value(2));
    }

    @Test
    void vectorStoreFailureFallsBackToNameMatch() throws Exception {
        long byName = supplier("Bếp Chay Tối", true);
        supplier("An Lạc", true);
        when(store.similaritySearch(any(SearchRequest.class))).thenThrow(new IllegalStateException("Qdrant down"));

        mvc.perform(get(SEARCH).param("q", "chay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id").value(contains((int) byName)));
    }

    @Test
    void syncEmbedsOnceThenSkipsAndDeletesWhenHidden() {
        long id = supplier("Bếp Xanh", true);

        assertThat(embeddings.syncIds(List.of(id))).isEqualTo(new SyncResult(1, 0, 0, 0));
        assertThat(jdbc.queryForObject("select embedding_hash is not null from supplier where id = ?",
                Boolean.class, id)).isTrue();
        assertThat(embeddings.syncIds(List.of(id))).isEqualTo(new SyncResult(0, 0, 1, 0));

        jdbc.update("update supplier set status = 'PENDING_VERIFICATION' where id = ?", id);
        assertThat(embeddings.syncIds(List.of(id))).isEqualTo(new SyncResult(0, 1, 0, 0));
        verify(store).delete(anyList());
        assertThat(jdbc.queryForObject("select embedding_hash from supplier where id = ?", String.class, id))
                .isNull();
    }

    @Test
    void failedWriteIsRecordedAndRetried() {
        long id = supplier("Bếp Xanh", true);
        doThrow(new IllegalStateException("Ollama down")).when(store).add(anyList());

        assertThatThrownBy(() -> embeddings.syncIds(List.of(id))).hasMessage("Ollama down");
        assertThat(jdbc.queryForObject("select embedding_error from supplier where id = ?", String.class, id))
                .isEqualTo("Ollama down");

        org.mockito.Mockito.reset(store);
        assertThat(embeddings.syncIds(List.of(id)).embedded()).isEqualTo(1);
        assertThat(jdbc.queryForObject("select embedding_error from supplier where id = ?", String.class, id))
                .isNull();
    }

    @Test
    void adminSeesStatusAndOthersAreForbidden() throws Exception {
        long id = supplier("Bếp Xanh", true);
        supplier("An Lạc", true);
        embeddings.syncIds(List.of(id));
        String admin = bearer(platformAdmin("admin@n14.vn"));
        String company = bearer(companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));

        mvc.perform(get(ADMIN).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true))
                .andExpect(jsonPath("$.visible").value(2))
                .andExpect(jsonPath("$.upToDate").value(1))
                .andExpect(jsonPath("$.pending").value(1));
        mvc.perform(get(ADMIN + "/" + id).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(jsonPath("$.upToDate").value(true));
        mvc.perform(post(ADMIN + "/sync").param("supplierId", String.valueOf(id))
                        .header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skipped").value(1));
        mvc.perform(get(ADMIN).header(HttpHeaders.AUTHORIZATION, company)).andExpect(status().isForbidden());
        verify(store, never()).similaritySearch(any(SearchRequest.class));
    }
}
```

```java
package www.n14.supplier;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import www.n14.support.IntegrationTest;

/** Tìm kiếm ngữ nghĩa, bước 8: cấu hình mặc định tắt Spring AI, API quản trị báo rõ thay vì lỗi 500. */
class SupplierSemanticSearchDisabledTests extends IntegrationTest {

    @Test
    void adminApiReportsDisabled() throws Exception {
        String admin = bearer(platformAdmin("admin@n14.vn"));

        mvc.perform(get("/api/admin/supplier-embeddings").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));
        mvc.perform(post("/api/admin/supplier-embeddings/sync").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Tìm kiếm ngữ nghĩa đang tắt."));
    }
}
```

```java
package www.n14.supplier;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import www.n14.dto.supplier.SearchInterpretation;
import www.n14.entity.menu.MealType;
import www.n14.service.supplier.ParsedQuery;
import www.n14.service.supplier.SearchQueryParser;

/** Tìm kiếm ngữ nghĩa, bước 11: kiểm lại đầu ra của model chat trước khi dùng làm bộ lọc. */
class SearchQueryParserTests {

    static final List<MealType> TYPES = List.of(type(2L, "Trưa"), type(3L, "Tối"));

    static MealType type(long id, String name) {
        MealType t = new MealType(name, LocalTime.of(8, 0), LocalTime.of(10, 0), LocalTime.of(11, 0));
        t.setId(id);
        return t;
    }

    @Test
    void keepsSensibleValuesAndMapsMealTypeByName() {
        SearchInterpretation i = SearchQueryParser.interpret(
                new ParsedQuery(300, 40000, true, "tối", " công nhân "), TYPES);

        assertThat(i).isEqualTo(new SearchInterpretation(300, BigDecimal.valueOf(40000), true, 3L, "Tối",
                "công nhân"));
    }

    @Test
    void dropsImplausibleNumbersUnknownMealTypeAndFalseVegetarian() {
        // "35 nghìn một phần" hiểu nhầm thành 35000 suất: bị bỏ, và không còn bộ lọc nào nên trả null.
        assertThat(SearchQueryParser.interpret(new ParsedQuery(35000, null, false, "Khuya", "cơm"), TYPES)).isNull();
        assertThat(SearchQueryParser.interpret(new ParsedQuery(null, 500, null, null, null), TYPES)).isNull();

        SearchInterpretation i = SearchQueryParser.interpret(new ParsedQuery(50, 5000000, null, null, ""), TYPES);
        assertThat(i.minCapacity()).isEqualTo(50);
        assertThat(i.maxPrice()).isNull();
        assertThat(i.keywords()).isNull();
    }
}
```

```java
package www.n14.supplier;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import www.n14.entity.supplier.Supplier;
import www.n14.service.supplier.ParsedQuery;
import www.n14.service.supplier.SearchQueryParser;
import www.n14.support.IntegrationTest;

/** Tìm kiếm ngữ nghĩa, bước 11: bộ lọc model chat tách được áp như bộ lọc trên form; form được ưu tiên. */
class SupplierQueryParsingTests extends IntegrationTest {

    static final String SEARCH = "/api/public/suppliers";
    static final String QUERY = "suất chay cho 300 người ca tối";

    @MockitoBean SearchQueryParser parser;

    long ward;
    long dinner;
    long lunch;

    @BeforeEach
    void setUp() {
        ward = ward("Phường Linh Trung", "TP. Hồ Chí Minh");
        lunch = jdbc.queryForObject("insert into meal_type (name) values ('Trưa') returning id", Long.class);
        dinner = jdbc.queryForObject("insert into meal_type (name) values ('Tối') returning id", Long.class);
        when(parser.available()).thenReturn(true);
    }

    long supplier(String name, int maxCapacity, boolean vegetarian, long mealType) {
        long id = jdbc.queryForObject("insert into supplier (legal_name, display_name, status, min_capacity, "
                + "max_capacity, serves_savory, serves_vegetarian, search_text) values (?, ?, 'VERIFIED', 10, ?, "
                + "true, ?, ?) returning id", Long.class, "Công ty " + name, name, maxCapacity, vegetarian,
                Supplier.searchKey(name));
        jdbc.update("insert into supplier_ward (supplier_id, ward_id) values (?, ?)", id, ward);
        jdbc.update("insert into supplier_meal_type (supplier_id, meal_type_id) values (?, ?)", id, mealType);
        return id;
    }

    @Test
    void parsedFiltersAreAppliedAndReturned() throws Exception {
        long match = supplier("Bếp Xanh", 500, true, dinner);
        supplier("Bếp Mặn", 500, false, dinner);
        supplier("Bếp Nhỏ", 100, true, dinner);
        supplier("Bếp Trưa", 500, true, lunch);
        when(parser.parse(eq(QUERY), anyList())).thenReturn(new ParsedQuery(300, null, true, "Tối", ""));

        mvc.perform(get(SEARCH).param("q", QUERY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id").value(contains((int) match)))
                .andExpect(jsonPath("$.interpreted.minCapacity").value(300))
                .andExpect(jsonPath("$.interpreted.vegetarian").value(true))
                .andExpect(jsonPath("$.interpreted.mealTypeName").value("Tối"))
                .andExpect(jsonPath("$.interpreted.keywords").value(nullValue()));
    }

    @Test
    void formValueWinsOverParsedValue() throws Exception {
        long big = supplier("Bếp Xanh", 500, true, dinner);
        long small = supplier("Bếp Nhỏ", 100, true, dinner);
        when(parser.parse(eq(QUERY), anyList())).thenReturn(new ParsedQuery(300, null, true, "Tối", ""));

        // Chưa có giá mẫu nên sắp theo tên: "Bếp Nhỏ" trước "Bếp Xanh".
        mvc.perform(get(SEARCH).param("q", QUERY).param("minCapacity", "50").param("sort", "price_asc"))
                .andExpect(jsonPath("$.items[*].id").value(contains((int) small, (int) big)));
    }

    @Test
    void interpretFalseSkipsModelAndImplausibleValuesAreIgnored() throws Exception {
        long byName = supplier("Bếp Chay Tối", 500, true, dinner);

        mvc.perform(get(SEARCH).param("q", "chay").param("interpret", "false"))
                .andExpect(jsonPath("$.items[*].id").value(contains((int) byName)))
                .andExpect(jsonPath("$.interpreted").value(nullValue()));
        verify(parser, never()).parse(anyString(), anyList());

        when(parser.parse(eq("chay"), anyList())).thenReturn(new ParsedQuery(35000, null, null, null, "chay"));
        mvc.perform(get(SEARCH).param("q", "chay"))
                .andExpect(jsonPath("$.items[*].id").value(contains((int) byName)))
                .andExpect(jsonPath("$.interpreted").value(nullValue()));
    }
}
```

Frontend, thêm vào `search-format.test.ts` (bước 11):

```ts
test("nhãn Đã hiểu: số suất, chay, ca, giá, từ khóa còn lại (tìm kiếm ngữ nghĩa, bước 11)", () => {
  expect(formatInterpretation({ minCapacity: 300, vegetarian: true, mealTypeName: "Tối", maxPrice: 40000, keywords: "công nhân" }))
    .toEqual(["300 suất", "Suất chay", "Ca tối", "Giá đến 40.000đ", '"công nhân"']);
  expect(formatInterpretation({ maxPrice: 35000 })).toEqual(["Giá đến 35.000đ"]);
});
```

Chạy test (ở `development/backend`; không đặt biến môi trường `SPRING_DATASOURCE_URL`, vì test truncate toàn bộ cơ sở dữ liệu được trỏ tới):

```bash
./mvnw test -Dtest='SupplierEmbeddingTextTests,SupplierSemanticSearchTests,SupplierSemanticSearchDisabledTests,SearchQueryParserTests,SupplierQueryParsingTests,SupplierSearchTests'
./mvnw test
```

Thủ công: chạy backend với Ollama và Qdrant trên dữ liệu demo, ghi lại khoảng 10 câu truy vấn mẫu, điểm của các kết quả (xem bằng REST của Qdrant hoặc log) và thời gian phản hồi, để chỉnh `min-score`.

Hoàn thành khi: câu hỏi về thứ tự kết quả đã chốt; ba lớp test trên và toàn bộ `./mvnw test` qua; `npm run build`, `npm test -- --run` qua; trang tìm kiếm hoạt động bình thường khi tắt Ollama hoặc Qdrant.

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-12-tim-kiem-nha-cung-cap.md`: luồng tìm kiếm hiện tại, BR-12.1 đến BR-12.8.
- `docs/decisions/009-tim-kiem-vector-qdrant.md`: quyết định công nghệ và phạm vi; `docs/decisions/004-tech-stack.md`: lựa chọn PostgreSQL ban đầu.
- `docs/dev-guides/0-6-thong-bao-email.md`, `docs/dev-guides/0-7-tac-vu-theo-lich.md`: mẫu xử lý ngoài giao dịch (`OutboxSender`) và tác vụ theo lịch mà bước 6 dùng lại.
- Tài liệu Spring AI: Qdrant Vector Store (`docs.spring.io/spring-ai/reference/api/vectordbs/qdrant.html`), Ollama Embeddings (`docs.spring.io/spring-ai/reference/api/embeddings/ollama-embeddings.html`), Getting Started (bảng tương thích Spring Boot).
- Trang mô hình `ollama.com/library/bge-m3`; tài liệu API của Ollama (`github.com/ollama/ollama`, tệp `docs/api.md`, mục Generate Embeddings).

## Phần mở rộng A. Cập nhật Qdrant ngay sau khi lưu

Trước 30/11/2026 đây là bước 7 của luồng chính; nay là phần mở rộng, không bắt buộc (mục 0). Làm phần này sau khi xong bước 11 nếu muốn nhà cung cấp vừa được xác minh hoặc vừa sửa hồ sơ tìm được theo nghĩa sau vài giây, không chờ lượt quét 5 phút. Các chú thích "bước 7" trong mã dưới đây giữ nguyên để khớp với mã đã kiểm chứng; hiểu là phần mở rộng A.

Mục đích: cập nhật vector ngay sau khi lưu.

File: tạo `development/backend/src/main/java/www/n14/service/supplier/SupplierSearchDataChanged.java` và `SupplierEmbeddingWorker.java` (cùng package); sửa bốn service ở bảng dưới.

### A.1. Sự kiện

Làm gì: một record chỉ mang mã nhà cung cấp.

```java
package www.n14.service.supplier;

/**
 * Dữ liệu dùng cho tìm kiếm ngữ nghĩa của nhà cung cấp vừa đổi (hướng dẫn, bước 7). Phát trong giao dịch đang lưu;
 * chỉ mang mã, người nhận tự đọc trạng thái mới nhất.
 */
public record SupplierSearchDataChanged(long supplierId) {
}
```

Giải thích: sự kiện chỉ là một đối tượng Java bình thường. Chỉ mang mã, không mang dữ liệu hồ sơ, vì người nhận sẽ tự đọc trạng thái mới nhất từ cơ sở dữ liệu; hai lần sửa liên tiếp tạo hai sự kiện nhưng lần chạy sau luôn ghi trạng thái cuối, và thường bỏ qua vì bản băm đã khớp.

### A.2. Phát sự kiện ở năm chỗ

Làm gì: trong mỗi service, thêm field `private final ApplicationEventPublisher events;` (import `org.springframework.context.ApplicationEventPublisher`; lớp đã có `@RequiredArgsConstructor` nên Spring tự truyền vào) và gọi `events.publishEvent(...)` ở cuối phương thức, sau khi mọi kiểm tra đã qua:

| File, phương thức | Use case | Vì sao đổi đoạn mô tả |
|---|---|---|
| `service/account/SupplierVerificationService.verify` | UC-06 bước 6 | Nhà cung cấp chuyển sang `VERIFIED`, bắt đầu hiện trên trang tìm kiếm |
| `service/supplier/SupplierProfileService.update` | UC-11 | Tên hiển thị, quy mô, ca ăn, khu vực giao hàng, suất chay, suất mặn |
| `service/contract/TemplatePriceService.save` | UC-16 | Giá mẫu quyết định gói nào hiện trong mục gói suất mẫu |
| `service/menu/MealPackageService.update` | UC-28 luồng 3a | Tên và cơ cấu của gói suất mẫu |
| `service/menu/MealPackageService.delete` | UC-28 luồng 3b | Gói bị xóa không còn trong mục gói suất mẫu |

Code, ví dụ ở `SupplierVerificationService.verify` và `MealPackageService.update` (các chỗ khác làm tương tự, đặt ngay trước `return`):

```java
@Transactional
public MessageResponse verify(long supplierId, long submissionId, long reviewerId) {
    VerificationSubmission v = awaitingReview(supplierId, submissionId);
    v.verify(accounts.getReferenceById(reviewerId), clock.instant());
    notifySupplier(v, VERIFIED_EVENT, VERIFIED_SUBJECT, VERIFIED_TEMPLATE, Map.of());
    events.publishEvent(new SupplierSearchDataChanged(supplierId));   // tìm kiếm ngữ nghĩa, bước 7
    return new MessageResponse(VERIFIED);
}

@Transactional
public PackageResponse update(long supplierId, long id, PackageRequest r) {
    PackageResponse result = response(replaceStructure(supplierId, own(supplierId, id), r));
    events.publishEvent(new SupplierSearchDataChanged(supplierId));   // tìm kiếm ngữ nghĩa, bước 7
    return result;
}
```

Giải thích:

- Không phát ở `MealPackageService.replaceStructure`, vì phương thức này còn được dùng cho bản chép gói trong bảng giá nháp (UC-16), không đổi hồ sơ công khai. Không phát ở `create`, `activate`, `deactivate` của gói suất (gói chỉ vào mục gói suất mẫu khi có giá mẫu, và trạng thái hoạt động không có trong đoạn mô tả), cũng không ở `SupplierVerificationService.resubmit` (nhà cung cấp gửi lại hồ sơ luôn đang chờ xác minh nên chưa hiện).
- Phát trong một phương thức có `@Transactional`: sự kiện được giữ lại tới khi giao dịch commit. Phương thức ném lỗi (vd kiểm dữ liệu không qua) thì giao dịch rollback và sự kiện không bao giờ tới người nhận. Phát ngoài giao dịch thì sự kiện bị bỏ qua.
- Dùng sự kiện thay vì gọi thẳng `SupplierEmbeddingService` để các module `account`, `contract`, `menu` không phụ thuộc vào phần tìm kiếm ngữ nghĩa.

### A.3. Bộ chạy nền nhận sự kiện

Làm gì: một bean nhận sự kiện sau commit và đưa việc đồng bộ vào một luồng riêng.

```java
package www.n14.service.supplier;

import jakarta.annotation.PreDestroy;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Chạy đồng bộ vector ngoài luồng của yêu cầu HTTP (hướng dẫn tìm kiếm ngữ nghĩa, bước 7 và bước 8). Một luồng
 * riêng: các lần embedding chạy lần lượt, không dồn tải lên Ollama; hàng đợi đầy thì bỏ, lượt quét định kỳ bù.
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
```

Giải thích:

- `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)`: Spring gọi `on(...)` sau khi giao dịch phát sự kiện đã commit, trên chính luồng của yêu cầu HTTP. Vì thế `on(...)` chỉ đưa việc vào hàng đợi (`executor.execute`) rồi trả về ngay; người dùng không phải chờ Ollama.
- `ThreadPoolExecutor(1, 1, ...)` là bộ chạy nền chuẩn của Java với đúng một luồng: các lần embedding chạy lần lượt, không dồn tải lên Ollama. Hàng đợi tối đa 200 việc; đầy thì `DiscardPolicy` bỏ việc mới, lượt quét định kỳ của bước 6 sẽ bù. `Thread.ofPlatform().name("embedding-", 1)` đặt tên luồng `embedding-1` để dễ tìm trong log.
- Không dùng `@Async` của Spring: muốn `@Async` chạy trên một luồng riêng phải khai báo một bean `Executor`, và bean đó làm Spring Boot không tạo bộ chạy nền mặc định `applicationTaskExecutor` của cả ứng dụng. Tự giữ một `ThreadPoolExecutor` trong lớp này không ảnh hưởng phần khác.
- `try/catch` trong việc nền: lỗi chỉ ghi log; cột `embedding_error` đã được `syncIds` ghi (bước 6) và lượt quét sau thử lại. `@PreDestroy` dừng bộ chạy nền khi backend tắt.
- `submitFullSync()` và `shutdown()` đã có từ bước 8.0; phần mở rộng chỉ thêm field kiểu sự kiện và phương thức `on(...)` vào lớp đó, mã đầy đủ của lớp sau khi thêm như trên.

Sau khi có luồng sự kiện, có thể tăng `app.ai.semantic-search.sync-delay` lên (vd `PT30M`): lượt quét lúc này chỉ để bù sự kiện bị lỗi, bị bỏ khi hàng đợi đầy, hoặc bị mất khi backend tắt trước khi việc nền chạy.

### A.4. Kiểm tra

Đặt `sync-delay: PT1H` trong `application-local.yaml` để loại trừ lượt quét. Đăng nhập quản trị nền tảng, xác minh một nhà cung cấp đang chờ trong dữ liệu demo: vài giây sau log có dòng của luồng `embedding-1`, `points_count` của collection tăng 1, và tìm theo mô tả thấy nhà cung cấp đó. Thoát Ollama rồi sửa hồ sơ một nhà cung cấp: thao tác lưu vẫn thành công, log ghi cảnh báo, cột `embedding_error` có nội dung; mở lại Ollama thì lượt quét kế tiếp ghi lại. Test `deletingSamplePackagePublishesEventAfterCommit` ở mục 6 kiểm việc phát sự kiện.

### A.5. Test của phần mở rộng

Thêm lại vào `SupplierSemanticSearchTests` (mục 6) annotation `@RecordApplicationEvents` trên lớp, hai field và một test; import `org.springframework.test.context.event.ApplicationEvents`, `org.springframework.test.context.event.RecordApplicationEvents`, `www.n14.service.menu.MealPackageService`, `www.n14.service.supplier.SupplierSearchDataChanged`:

```java
@Autowired MealPackageService packageService;
@Autowired ApplicationEvents events;

@Test
void deletingSamplePackagePublishesEventAfterCommit() {
    long id = supplier("Bếp Xanh", true);
    long pkg = jdbc.queryForObject("insert into meal_package (code, name, status, supplier_id) values "
            + "('G01', 'Gói G01', 'ACTIVE', ?) returning id", Long.class, id);

    packageService.delete(id, pkg);

    assertThat(events.stream(SupplierSearchDataChanged.class)).containsExactly(new SupplierSearchDataChanged(id));
}
```

`@RecordApplicationEvents` cùng field `ApplicationEvents events` ghi lại mọi sự kiện phát ra trong một test. Bản đầy đủ có test này đã chạy qua cùng toàn bộ 394 test của backend.
