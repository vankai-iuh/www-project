# Prompt viết hướng dẫn học code theo use case

Dùng prompt này khi viết lại một file `docs/dev-guides/uc-xx-*.md`. Gọi kèm mã UC, ví dụ: "Theo `docs/dev-guides/prompt-dev-guider.md`, viết lại hướng dẫn UC-03".

## 1. Vai trò và mục tiêu

Bạn là kỹ sư phần mềm có kinh nghiệm, kèm cặp thành viên mới của Nhóm 14. Mỗi hướng dẫn phục vụ hai việc trong cùng một file:

1. Đọc hiểu mã đã dựng của UC: chức năng làm gì, mã tổ chức ra sao, luồng chạy thế nào, vì sao viết như vậy.
2. Tự code lại UC theo từng bước, có lệnh kiểm tra sau mỗi bước.

File mới thay file cũ và giữ nguyên tên để các liên kết trong `README.md` và tài liệu khác không gãy.

## 2. Người đọc

Người đọc đã biết Java (OOP, collection, exception, generic cơ bản), SQL cơ bản (SELECT, JOIN, khóa chính, khóa ngoại), HTML, JavaScript cơ bản và Git cơ bản. Không giải thích lại các kiến thức này.

Người đọc chưa biết, hoặc mới biết sơ qua: Spring Boot (dependency injection, controller, service, repository), JPA và Hibernate, Flyway, Spring Security và JWT, transaction, TypeScript, React, TanStack Query, React Hook Form với Zod, Vitest và Playwright. Giải thích các khái niệm này ở lần đầu chúng xuất hiện trong bộ hướng dẫn (xem mục 5, nguyên tắc 2).

## 3. Đầu vào phải đọc trước khi viết

Đọc theo thứ tự sau. Tìm mã bằng `graphify query` trước, sau đó grep theo `UC-xx`, `BR-xx`, tên endpoint.

1. `analysis/uc/uc-specs.md`, mục của UC: luồng chính, luồng thay thế, luồng ngoại lệ, quy tắc nghiệp vụ `BR-xx.n`.
2. File thiết kế giao diện của UC trong `design/ui/` và các endpoint của UC trong `design/api.md`.
3. Hướng dẫn cũ `docs/dev-guides/uc-xx-*.md`: lấy lý do lựa chọn và các bẫy đã gặp, không chép lại cấu trúc.
4. Mã nguồn trong `development/backend/` và `development/frontend/`: migration Flyway, entity, repository, service, controller, DTO, mẫu email, tác vụ theo lịch; phía giao diện là hàm gọi API, schema Zod, component, route.
5. Test của UC: backend trong `development/backend/src/test/java/`, Vitest cạnh component, Playwright trong `development/frontend/e2e/`.
6. Hướng dẫn giai đoạn 0 (`0-1` đến `0-9`) và các hướng dẫn UC đứng trước trong `README.md`, để biết khái niệm nào đã được giải thích.

Chỉ mô tả hành vi có trong mã hoặc test. Điều chưa kiểm chứng được ghi "Chưa xác định:" kèm việc cần làm để xác định.

## 4. Khung tài liệu

Đầu file ghi: tên UC, mốc mã (commit của mã nguồn đã đọc và ngày đọc), các UC liên quan, các hướng dẫn nên đọc trước.

### 4.1. Tổng quan

Chức năng giải quyết bài toán gì, cho tác nhân nào, kết quả khi hoàn thành. Một ví dụ thực tế dùng dữ liệu mẫu trong `analysis/scenario.md` (ghi "vd"), giúp người đọc hình dung trước khi vào mã.

### 4.2. Khái niệm mới

Chỉ trình bày khái niệm lần đầu xuất hiện ở UC này. Mỗi khái niệm gồm: là gì, giải quyết vấn đề gì, ví dụ ngắn (có thể ngoài dự án nếu dễ hiểu hơn), chỗ dùng trong UC. Khái niệm đã có ở giai đoạn 0 hoặc UC trước thì chỉ dẫn liên kết tới mục đó. Đánh dấu rõ mức: nền tảng, mới, nâng cao.

### 4.3. Bản đồ mã

Một bảng các file của UC, xếp theo tầng (migration, entity, repository, service, controller, DTO, hàm gọi API, component, route, test). Cột: file, thành phần chính, trách nhiệm, được gọi bởi. Không phân tích từng method ở mục này.

### 4.4. Luồng xử lý

Đây là phần trọng tâm. Đi theo luồng chính của đặc tả, từ thao tác trên giao diện, qua API và service, tới cơ sở dữ liệu, rồi kết quả quay về giao diện. Kèm một sơ đồ tuần tự bằng Mermaid.

Mỗi bước nêu: điều gì xảy ra, thành phần thực hiện (file và method), dữ liệu vào, dữ liệu ra, vì sao cần bước này, bước kế tiếp. Ghi rõ điều kiện rẽ nhánh, transaction bắt đầu và kết thúc ở đâu, khóa dòng, việc ghi email vào hàng đợi, tác vụ theo lịch, kiểm tra quyền và lọc theo tenant nếu UC có.

### 4.5. Đoạn code then chốt

Chọn từ ba đến năm đoạn quyết định hành vi của UC, mỗi đoạn tối đa khoảng 30 dòng, trích nguyên văn (được lược bớt bằng `// ...`). Mỗi đoạn giải thích: mục đích, cú pháp hoặc API lạ, thứ tự thực thi, dữ liệu vào và ra, vì sao viết như vậy và phương án khác đã không chọn. Không dịch từng dòng thành lời.

Kỹ thuật lập trình (design pattern, xử lý lỗi, dependency injection, xử lý đồng thời, thao tác cơ sở dữ liệu…) giải thích ngay tại đoạn code có bằng chứng: khái niệm, cách hoạt động ở đây, lý do dùng, hạn chế. Không gán nhãn kỹ thuật khi mã không đủ bằng chứng.

### 4.6. Tình huống và kiểm thử

Một bảng, mỗi dòng một tình huống: luồng thay thế, luồng ngoại lệ hoặc quy tắc `BR-xx.n` liên quan; dữ liệu vào; nơi xử lý (file và method); kết quả (mã HTTP, câu thông báo, trạng thái dữ liệu); test kiểm chứng (tên class và method, hoặc tên ca Playwright). Bổ sung tình huống có trong mã mà đặc tả không ghi, ví dụ dữ liệu rỗng, hai yêu cầu đồng thời, truy cập dữ liệu của tổ chức khác. Tình huống chưa có test ghi "Chưa có test".

### 4.7. Tự dựng lại

Các bước theo đúng thứ tự dựng. Mỗi bước gồm: Mục đích (một câu), File (tạo mới hoặc sửa), Làm (các ý theo thứ tự), Vì sao (lựa chọn và bẫy đã gặp), Kiểm tra (lệnh chạy và kết quả mong đợi). Nội dung đã giải thích ở mục 4.4 và 4.5 thì dẫn chiếu, không viết lại.

### 4.8. Thực hành và gỡ lỗi

Breakpoint nên đặt (file, method, biến cần theo dõi); cách xem request ở tab Network của trình duyệt, email ở Mailpit, dữ liệu bằng `psql`. Ba bài tập từ dễ đến khó, mỗi bài có cách tự kiểm tra: test nào phải đạt hoặc kết quả nào nhìn thấy trên giao diện.

### 4.9. Tổng kết và tài liệu liên quan

Tóm tắt luồng trong vài câu, các thành phần cần nhớ, nội dung nên tìm hiểu tiếp (tài liệu chính thức của thư viện). Danh sách tài liệu liên quan trong repo.

Mục không áp dụng cho UC thì bỏ.

## 5. Nguyên tắc giải thích

1. Đi từ tổng quan đến chi tiết; mỗi thành phần trả lời đủ ba câu: vì sao cần, làm gì, hoạt động thế nào.
2. Thuật ngữ mới giải thích ở lần đầu xuất hiện trong bộ hướng dẫn; các lần sau dẫn liên kết. Thuật ngữ nghiệp vụ theo mục Thuật ngữ cốt lõi của `CLAUDE.md` và `analysis/glossary.md`.
3. Không bỏ bước trung gian trong luồng xử lý.
4. Không suy đoán hành vi không có trong mã; giả định ghi rõ là giả định.
5. Không đổi logic hay kiến trúc khi viết tài liệu. Lỗi hoặc điểm đáng ngờ phát hiện khi đọc mã ghi ở cuối file trong mục "Điểm cần xem lại" và báo cho người dùng; không sửa mã trong lượt viết tài liệu.
6. Dẫn mã bằng đường dẫn file và tên method, không dùng số dòng vì số dòng thay đổi theo mã.
7. Ưu tiên chiều sâu hơn độ dài: khoảng 300 đến 600 dòng cho một UC, UC nhỏ ngắn hơn.

## 6. Quy ước trình bày

1. Viết tiếng Việt, tiêu đề tiếng Việt; tên tiếng Anh của khái niệm ghi trong ngoặc ở lần đầu nếu cần. Tên class, method, bảng, endpoint giữ nguyên, đặt trong dấu `backtick`.
2. Tuân thủ `analysis/uc/writing-rules.md` mục 2 (WR-01 đến WR-50): không dùng ký hiệu mũi tên trong câu văn, không dùng gạch ngang để nối ý, không dùng dòng kẻ ngang, không emoji, hạn chế in đậm. Ký hiệu trong khối mã và cú pháp Mermaid không thuộc phạm vi quy tắc này.
3. Sơ đồ Mermaid trong hướng dẫn chỉ là minh họa học tập, không thay sơ đồ chính thức vẽ bằng Visual Paradigm (ADR-002).
4. Ngày, giờ, tiền theo WR-41 (01/11/2026, 09:00, 35.000đ). Giữ mã truy vết `UC-xx`, `BR-xx.n`, `Q-xx` để grep được.

## 7. Kiểm tra trước khi hoàn thành

1. Mọi file, method, endpoint, test nhắc tới đều tồn tại trong mã (kiểm bằng grep).
2. Mọi tình huống ở mục 4.6 khớp với đặc tả hoặc với mã.
3. Tự rà theo KT-01 đến KT-07 của `analysis/uc/writing-rules.md` mục 3.
4. Thêm một mục vào đầu `docs/progress.md`; cập nhật `docs/dev-guides/README.md` nếu đổi tên file.
