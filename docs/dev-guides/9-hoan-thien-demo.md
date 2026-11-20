# 9 Hoàn thiện và demo

> Giai đoạn 9. Cần có trước: các UC của giai đoạn 1 đến 8 đã xong theo điều kiện ở mục 1.2 của `docs/development-plan.md`.

## 1. Mục tiêu

Hệ thống chạy trọn vòng đời nghiệp vụ từ đăng ký tới thanh toán bằng dữ liệu mẫu của kịch bản; đạt các yêu cầu phi chức năng đo được; có dữ liệu và kịch bản demo; đóng gói chạy được trên một máy; tài liệu và báo cáo cập nhật theo phần đã làm.

## 2. Tổng quan

Đây là giai đoạn kiểm tra tổng thể, không thêm tính năng. Năm việc:

| Việc | Kết quả |
|---|---|
| Kiểm thử theo kịch bản | Danh sách lỗi đã sửa; kịch bản chạy trọn |
| Kiểm thử yêu cầu phi chức năng | Số đo thời gian phản hồi, chốt đơn |
| Dữ liệu demo | Cơ sở dữ liệu nạp sẵn tới giữa vòng đời |
| Đóng gói | Một file jar chứa cả frontend; sau đó Docker |
| Tài liệu | Cột Code của `use-cases.md`, Chương 4, Hạn chế ở Chương 5 |

## 3. Các vấn đề cần giải quyết

1. **Lỗi ở chỗ nối giữa các UC** mà kiểm thử từng UC không thấy (ví dụ bảng giá đổi cơ cấu khi thực đơn tuần đã khởi tạo; hợp đồng kết thúc khi còn lượt đặt).
2. **Thời gian** là trục chính của nghiệp vụ (giờ mở, đóng, 00:00, 17:00 Thứ Sáu): demo không thể chờ giờ thật.
3. **Đo hiệu năng** BR-32.11 (2 giây, 100 người dùng đồng thời) và tác vụ chốt đơn với vài trăm lượt đặt.
4. **Dữ liệu demo** phải nhất quán với ràng buộc và không lẫn vào dữ liệu thật.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Chạy tay theo thứ tự các giai đoạn của `analysis/scenario.md` với đúng dữ liệu mẫu (An Phát, Phúc Lộc, anh Minh, chị Hoa) |
| 2 | Profile `demo` có `Clock` điều khiển được (đặt giờ hệ thống qua một API chỉ bật ở profile này) và nút chạy ngay từng tác vụ theo lịch |
| 3 | Một công cụ tạo tải (ví dụ k6 hoặc JMeter) chạy kịch bản mở thực đơn và đặt món; dữ liệu 100 nhân viên tạo bằng script |
| 4 | Dữ liệu demo nạp bằng migration Flyway riêng chỉ chạy ở profile `demo` (thư mục migration riêng) |

## 5. Các bước thực hiện

### Bước 1. Kiểm thử theo kịch bản

Với mỗi giai đoạn nghiệp vụ trong mục 4 của `analysis/scenario.md`:

1. Làm đúng các thao tác của kịch bản trên giao diện.
2. Đối chiếu kết quả với mô tả (trạng thái, thông báo, email trong Mailpit, số liệu như tổng tiền bảng kê).
3. Mỗi chỗ sai ghi một issue, gắn UC liên quan; sửa và chạy lại giai đoạn đó.

Các điểm nối cần thử riêng: phiên bản bảng giá đổi cơ cấu khi đã có thực đơn tuần (UC-17 với UC-29); ô trống tới giờ mở (UC-29 với UC-32); đặt món đúng giờ chốt (UC-32 với UC-34); chu kỳ Ngày (UC-37, UC-38, UC-22); chấm dứt hợp đồng khi còn lượt đặt (UC-21 với UC-32); khóa doanh nghiệp (UC-42 với UC-03, UC-13).

### Bước 2. Điều khiển thời gian cho demo

- Bean `Clock` ở profile `demo` là một đồng hồ có thể đặt lại (lớp tự viết bọc `Clock.offset`).
- API `POST /api/admin/demo/clock` (chỉ có ở profile `demo`, chỉ quản trị gọi được) đặt giờ hệ thống.
- API `POST /api/admin/demo/jobs/{name}/run` chạy ngay một tác vụ theo lịch.

Giải thích: vì mọi chỗ lấy giờ đã đi qua `Clock` (0.7), đổi một bean là đổi giờ cho cả hệ thống.

### Bước 3. Hiệu năng

1. Script tạo 100 nhân viên cho doanh nghiệp mẫu và một ca đang mở.
2. Kịch bản tải: mỗi người dùng đăng nhập, mở thực đơn, đặt món.
3. Đo phân vị 95 thời gian phản hồi; mục tiêu dưới 2 giây (NFR-04).
4. Chạy tác vụ chốt đơn với các lượt vừa đặt; đo thời gian và kiểm số liệu đơn.
5. Chậm thì xem truy vấn (bật log SQL, `EXPLAIN ANALYZE`), thêm chỉ mục hoặc gom truy vấn.

### Bước 4. Dữ liệu demo

Thư mục `db/demo` với migration chỉ nạp ở profile `demo`: hai doanh nghiệp, hai nhà cung cấp (một đã xác minh), quan hệ hợp tác, bảng giá đã xác nhận, hợp đồng đang hiệu lực, khung thực đơn, một tuần đã công bố, vài đơn đã giao, một bảng kê. Không chèn `id` cố định (ADR-004); nếu cần tham chiếu thì tra theo mã (mã số thuế, số hợp đồng).

### Bước 5. Đóng gói

1. `npm run build` trong `development/frontend`; chép `dist/` vào `development/backend/src/main/resources/static` (một bước trong Maven, ví dụ `frontend-maven-plugin`, hoặc script).
2. Backend chuyển các đường dẫn không phải `/api` về `index.html` để React Router xử lý.
3. `./mvnw package` ra một file jar; chạy bằng `java -jar` với profile `demo`.
4. Sau đó làm Docker theo ADR-004: Dockerfile cho ứng dụng, Docker Compose với `pgvector/pgvector` và Mailpit, Testcontainers cho kiểm thử.

### Bước 6. Chống lạm dụng API công khai

Mai Văn Khai quyết ngày 20/11/2026: làm trước khi đưa lên môi trường thật, không làm trong lúc dựng bản tham khảo chạy cục bộ. Hai rủi ro do security-reviewer nêu ở UC-02:

- Giới hạn tần suất theo IP cho `/api/public/registrations/**` (vài lần mỗi giờ), trả 429 kèm câu tiếng Việt; có thể thêm hạn mức dung lượng cho thư mục lưu file `registration`. Không có giới hạn thì một script gửi được hàng nghìn bản đăng ký nhà cung cấp, mỗi bản tới 10 MB nằm trên đĩa 7 ngày, kèm email kích hoạt tới địa chỉ bất kỳ.
- Thời gian chờ giữa hai lần gửi lại link kích hoạt (`POST /api/public/registrations/{id}/resend`), ví dụ 60 giây kể từ token gần nhất; cần thêm câu thông báo vào đặc tả UC-01, UC-02 luồng 6a. Không có thì một người lặp qua mã bản đăng ký để dội email vào mọi người đang chờ kích hoạt và làm link cũ mất hiệu lực.

### Bước 7. Tài liệu

- `analysis/use-cases.md`: cột Code của từng UC.
- `development/README.md`: hoàn thiện (Chương 4.1 của báo cáo).
- `analysis/conclusion.md`: UC chưa làm hoặc làm thiếu ghi vào Hạn chế kèm cách thay thế tạm trong demo (ADR-003).
- `docs/STATUS.md`, `docs/progress.md`, handoff.

## 6. Kiểm thử và điều kiện hoàn thành

- Chạy trọn kịch bản không còn lỗi mức nghiêm trọng.
- Thời gian phản hồi phân vị 95 dưới 2 giây ở 100 người dùng đồng thời.
- File jar chạy được trên máy sạch chỉ có JDK 21 và PostgreSQL 17.
- Một thành viên không tham gia viết UC nào đó chạy được demo theo kịch bản demo.

## 7. Tài liệu liên quan

- `analysis/scenario.md`, `analysis/nfr.md` (NFR-04, NFR-05), `docs/decisions/003-moscow-development-scope.md`, `docs/decisions/004-tech-stack.md`
