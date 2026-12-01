# Handoff 2026-11-30, Mai Văn Khai: tìm kiếm nhà cung cấp theo ngữ nghĩa (mở rộng UC-12)

## Đã làm

- Phân tích luồng xác thực UC-03 (đăng nhập đến khi trả JWT) để Mai Văn Khai đọc hiểu mã; ghi nhận dòng `passwordEncoder.matches(password, dummyHash)` ở `AuthService.login` đang bị comment (BR-03.6 chống dò email theo thời gian phản hồi), chưa sửa.
- Dựng lại đồ thị kiến thức `.ua/knowledge-graph.json` (Understand Anything, 720 file, 2.321 nút, 8 tầng, tour 14 bước, bài giảng cho 48 file); thư mục `.ua/` không đưa lên git.
- Viết hướng dẫn mở rộng `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md` cho UC-12, qua nhiều vòng: Voyage AI, sau đó Ollama chạy cục bộ (`bge-m3`), sau đó Spring AI `VectorStore`; thêm cập nhật ngay bằng sự kiện sau commit, API quản trị theo dõi và đồng bộ thủ công; cuối cùng viết lại toàn bộ cho người biết Java nhưng chưa dùng Spring Boot (mục 5.0 khái niệm Spring, mỗi bước có mã đầy đủ).
- Kiểm chứng mã của hướng dẫn trên một bản sao backend lấy từ commit `9cbddb4` (trong scratchpad, không phải repo): biên dịch được, 389/389 test qua (gồm 9 test mới), chạy thử với Ollama và Qdrant trên dữ liệu demo: 11 vector ghi trong khoảng 3 giây, tìm kiếm khoảng 0,05 giây. Cơ sở dữ liệu tạm và collection thử đã xóa.
- Kết quả đo dẫn tới hai sửa đổi quan trọng trong hướng dẫn: `min-score` 0,45 (với 0 mọi nhà cung cấp đều thành kết quả; truy vấn đúng lĩnh vực 0,46 đến 0,61, không liên quan tối đa 0,437); bước 7 dùng `ThreadPoolExecutor` riêng thay cho `@Async` (bean `Executor` riêng làm Spring Boot không tạo `applicationTaskExecutor`).
- Thêm mục "Hướng mở rộng sau giai đoạn 1" vào `docs/dev-guides/README.md`.

## File thay đổi

- `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md`: mới, hướng dẫn 10 bước và mục kiểm thử.
- `docs/dev-guides/README.md`: thêm mục lục hướng mở rộng.
- `docs/progress.md`: các mục ngày 30/11 cho từng vòng sửa hướng dẫn.
- `docs/STATUS.md`, file handoff này.
- Mã trong `development/backend` đang sửa dở (pom, `Supplier`, `SupplierRepository`, `ScheduledJobs`, bốn service phát sự kiện, `AiProperties`, `SupplierEmbeddingService`, `SupplierEmbeddingText`, `SupplierSearchDataChanged`, migration V28...) là Mai Văn Khai tự làm theo hướng dẫn, chưa biên dịch thử trong phiên, chưa commit.

## Quyết định mới (nếu có)

- ADR-009 `docs/decisions/009-tim-kiem-vector-qdrant.md` (Đã chốt 30/11, Mai Văn Khai): Spring AI, Ollama `bge-m3`, Qdrant thay hướng pgvector của ADR-004, chạy thêm hai dịch vụ; phạm vi là bài tập riêng và đưa vào demo, không vào đặc tả, báo cáo giai đoạn 1. ADR-004 thêm câu trỏ sang ADR-009.

## Vấn đề còn mở

- Câu hỏi nghiệp vụ mới (đề xuất Q-95, chưa ghi vào `analysis/scenario.md`): khi có từ khóa, mặc định sắp kết quả theo độ phù hợp thay cho giá tăng dần (BR-12.4)? Hướng dẫn giả định có, thêm giá trị sắp xếp "Phù hợp nhất".
- Với 11 nhà cung cấp demo, tìm theo nghĩa chủ yếu sắp lại thứ tự; ngưỡng điểm cần đo lại trên dữ liệu thật.
- `AuthService.login` bỏ so mật khẩu giả khi email không tồn tại (BR-03.6), cần xác nhận là cố ý hay sót.

## Bước tiếp theo (cho người kế tiếp)

1. Chốt câu hỏi thứ tự kết quả; ghi Q-95 vào `analysis/scenario.md` mục 5 nếu đồng ý. Chuẩn bị máy demo: cài Ollama, tải `bge-m3`, chạy Qdrant, tạo collection (hướng dẫn bước 1).
2. Mai Văn Khai làm tiếp mã theo hướng dẫn: đổi migration thành `V28__supplier_embedding.sql` đủ ba cột (cơ sở dữ liệu cục bộ chưa chạy V28), chuyển `SupplierVectorIndex` sang `www.n14.service.supplier`, hoàn tác thay đổi định dạng comment do IDE tự sinh trong `Supplier.java`, `SupplierRepository.java`; so với bản cài đặt đã chạy được ở mục 5 và mục 6 của hướng dẫn; chạy `./mvnw test` (không đặt `SPRING_DATASOURCE_URL`).
3. Làm trên nhánh riêng (vd `khai/semantic-search`), không lẫn với các thay đổi giao diện và dữ liệu demo đang có trong working tree.
4. Sau khi sửa mã, chạy `graphify update .`.
