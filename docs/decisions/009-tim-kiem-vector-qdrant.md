# ADR-009: Tìm kiếm nhà cung cấp theo ngữ nghĩa bằng Spring AI, Ollama và Qdrant

- **Ngày**: 2026-11-30
- **Người quyết định**: Mai Văn Khai
- **Trạng thái**: Đã chốt

## Bối cảnh

Ô từ khóa của UC-12 chỉ khớp chuỗi với tên hiển thị và tên pháp lý (BR-12.7), nên người dùng phải biết trước tên nhà cung cấp. Nhóm muốn thử tìm kiếm theo mô tả nhu cầu (vd "suất chay ca tối") bằng vector. ADR-004 đã chọn PostgreSQL một phần để sau này dùng pgvector cho việc này và ghi "Chưa thêm (khi làm tính năng AI): `hibernate-vector` hoặc Spring AI". Tính năng nằm ngoài 26 UC của giai đoạn 1 (ADR-006).

## Quyết định

- Mô hình embedding chạy cục bộ bằng Ollama, mô hình `bge-m3` (đa ngôn ngữ, vector 1.024 chiều).
- Bổ sung 30/11/2026: mô hình chat `qwen3:8b` cũng chạy qua Ollama, dùng để tách số suất, giá, suất chay, ca ăn trong câu tìm kiếm thành bộ lọc; giao diện hiện cách hiểu và cho tìm đúng nguyên văn. Chỉ dùng mô hình chat, không có bộ tách bằng biểu thức chính quy.
- Vector lưu trong Qdrant, chạy thành một dịch vụ riêng cạnh PostgreSQL. Cùng Ollama, hệ thống chạy thêm hai dịch vụ khi bật tính năng.
- Backend gọi hai dịch vụ qua Spring AI 2.0.2 (`spring-ai-starter-model-ollama`, `spring-ai-starter-vector-store-qdrant`), chỉ phụ thuộc interface `VectorStore`.
- PostgreSQL vẫn là nguồn dữ liệu gốc; mọi quy tắc hiển thị và bộ lọc của UC-12 vẫn chạy bằng SQL, Qdrant chỉ trả mã nhà cung cấp kèm điểm.
- Phạm vi: bài tập riêng của nhóm và đưa vào buổi demo. Không đưa vào đặc tả, báo cáo giai đoạn 1 hay kế hoạch chuyển sang `enterprise-catering-platform`; tính năng tắt mặc định (`spring.ai.vectorstore.type: none`) và chỉ bật trên máy có hai dịch vụ.
- Cách làm chi tiết: `docs/dev-guides/ai-tim-kiem-ngu-nghia-qdrant.md`.

## Lý do và phương án đã loại

- pgvector trong PostgreSQL hiện có (hướng của ADR-004): không chọn. Mai Văn Khai chốt dùng Qdrant ngày 30/11/2026, chấp nhận chạy thêm một dịch vụ (cùng Ollama là hai). Vì mã chỉ phụ thuộc `VectorStore`, quay về pgvector sau này chỉ là đổi starter và cấu hình.
- Dịch vụ embedding bên ngoài (Voyage AI, gợi ý của tài liệu Anthropic): loại vì gửi dữ liệu hồ sơ ra ngoài, cần khóa API và tính phí theo lượt gọi; Ollama chạy cục bộ không có các vấn đề này.
- Tự viết client HTTP cho Ollama và gRPC cho Qdrant: loại vì Spring AI đã cung cấp, ít mã tự viết hơn và đổi được nơi lưu vector.

## Hệ quả

- UC-12: thêm nhánh tìm kiếm ngữ nghĩa khi có từ khóa; mỗi câu tìm mới chậm thêm khoảng 2 giây do mô hình chat (đo trên máy phát triển), câu đã gặp được đệm; phản hồi API có thêm trường `interpreted`, request thêm tham số `interpret`; khi Ollama hoặc Qdrant không chạy, tìm kiếm quay về khớp chuỗi như cũ. Thứ tự mặc định khi có từ khóa còn chờ câu hỏi Q-95 (đề xuất).
- Backend: thêm migration V28 (ba cột trạng thái vector trên `supplier`), tác vụ đồng bộ theo lịch, API quản trị `/api/admin/supplier-embeddings`.
- Bổ sung 30/11/2026: Qdrant chỉ cập nhật bằng tác vụ quét 5 phút một lần, không cập nhật theo từng thay đổi của nhà cung cấp; nhà cung cấp vừa đổi hồ sơ có vector mới sau tối đa 5 phút, quản trị cập nhật ngay được qua API quản trị. Cách cập nhật ngay bằng sự kiện sau commit ở năm phương thức của UC-06, UC-11, UC-16, UC-28 là phần mở rộng không bắt buộc của hướng dẫn.
- Máy chạy demo cần cài Ollama (tải `bge-m3` 1,2 GB và `qwen3:8b` 5,2 GB; khi nạp cả hai chiếm khoảng 7 GB bộ nhớ) và chạy Qdrant (Docker hoặc bản chạy sẵn), tạo collection trước khi bật backend.
- ADR-004 giữ nguyên; phần hướng pgvector được ghi chú trỏ sang ADR-009.
