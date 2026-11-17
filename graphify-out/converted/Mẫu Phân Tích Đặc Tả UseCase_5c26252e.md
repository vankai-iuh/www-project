<!-- converted from Mẫu Phân Tích Đặc Tả UseCase.docx -->

## Quản lý doanh thu và báo cáo đặt phòng
Quy trình lập báo cáo doanh thu
B1: Truy cập vào màn hình quản lý doanh thu
B2: Chọn tiêu chí báo cáo. NCC chọn khoảng thời gian để xem báo cáo (Ngày, Tuần, Tháng, Quý, Năm) hoặc có thể lọc theo tiêu chí khác: loại phòng, phương thức thanh toán.
B3: Hệ thống tổng hợp tất cả các đơn đặt phòng theo các tiêu chí đã chọn
B4: Hệ thống hiển thị báo cáo
B5: Xuất báo cáo
Quy tắc nghiệp vụ
Chỉ đơn đặt phòng đã hoàn tất (done/complete) mới được tính vào doanh thu thực nhận
Mỗi đơn đặt phòng chỉ được tính một lần duy nhất vào báo cáo doanh thu. Tránh tình trạng trùng lặp dữ liệu khi báo cáo theo nhiều tiêu chí
Hỗ trợ thống kê theo: ngày/tuần/tháng/quý/năm. Giúp NCC đánh giá doanh thu từng giai đoạn
Các thông tin trên đơn đặt phòng như: mã đơn, tên khách hàng, ngày đặt, trạng thái, số tiền thanh toán, phương thức thanh toán cần được lưu trữ. Giúp thống kê theo nhiều tiêu chí khác nhau
Về báo cáo đặt phòng hiển thị các phòng có trạng thái “còn trống”, “đã đặt”,  hay “bảo trì” hoặc theo loại phòng.
Đặc tả use case:
| Use case: Quản lý doanh thu và báo cáo đặt phòng | Use case: Quản lý doanh thu và báo cáo đặt phòng |
| --- | --- |
| Mô tả: | Chức năng “Quản lý doanh thu và báo cáo đặt phòng” cho phép nhà cung cấp hoặc admin xem báo cáo doanh thu của mình trong các khoảng thời gian cụ thể. |
| Actor: | NCC dịch vụ |
| Tiền điều kiện: | Người dùng (nhà cung cấp) đã đăng nhập vào hệ thống. Có dữ liệu doanh thu ( đơn đặt phòng ở trạng thái hoàn tất ) đã được ghi nhận trong hệ thống |
| Hậu điều kiện: | Báo cáo được hiển thị cho người dùng |
| Luồng sự kiện chính (Basic flows) | Luồng sự kiện chính (Basic flows) |
| NCC | Hệ thống |
| 1. NCC chọn "Báo cáo doanh thu" từ menu điều hướng. | 2. Hệ thống yêu cầu người dùng chọn thời gian báo cáo (Ngày, Tuần, Tháng, Quý, Năm) hoặc các tiêu chí báo cáo: Loại phòng (nếu có), Phương thức thanh toán, Trạng thái thanh toán |
| 3. NCC chọn thời gian và tiêu chí | 4. Hệ thống tổng hợp doanh thu dựa trên các đơn đặt phòng đã hoàn tất trong khoảng thời gian đã chọn. |
|  | 5. Hệ thống hiển thị báo cáo doanh thu bao gồm: Tổng doanh thu trong khoảng thời gian. Doanh thu theo từng loại phòng (nếu có). Doanh thu từ các chương trình khuyến mãi (nếu có). |
| 6. NCC chọn xuất báo cáo | 7. Hệ thống xuất báo cáo dưới dạng excel |
| Luồng sự kiện thay thế(Alternative Flows) | Luồng sự kiện thay thế(Alternative Flows) |
|  |  |
| NCC | Hệ thống |
| Luồng sự kiện ngoại lệ (Exception Flows) | Luồng sự kiện ngoại lệ (Exception Flows) |
|  | 2.1 Nếu không có dữ liệu với các tiêu chí đã chọn. Hệ thống thông báo: "Không có dữ liệu cho khoảng thời gian này." và kết thúc use case. |

Các trạng thái:
| Trạng thái | Ý nghĩa |
| --- | --- |
| DRAFT | Đang soạn; chỉ người có quyền mới xem hoặc sửa |
| VALIDATED | Đã đủ dữ liệu qua kiểm tra điều kiện |
| PUBLISHED | Đã công bố cho khách hàng hoặc người có quyền đặt |
| EXPIRED | Đã qua thời gian áp dụng |
| WITHDRAWN | Đã rút khỏi các lựa chọn mới |
