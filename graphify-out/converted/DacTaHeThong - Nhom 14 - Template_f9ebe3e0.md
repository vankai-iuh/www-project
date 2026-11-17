<!-- converted from DacTaHeThong - Nhom 14 - Template.docx -->




BỘ CÔNG THƯƠNG
TRƯỜNG ĐẠI HỌC CÔNG NGHIỆP TP. HỒ CHÍ MINH
KHOA CÔNG NGHỆ THÔNG TIN
----□&□---

BÁO CÁO ĐỀ TÀI
MÔN:  LẬP TRÌNH WWW JAVA
Đề tài:  Website Quản Lý Suất Ăn Doanh Nghiệp & Menu NCC
Giảng viên hướng dẫn: Ths. Đặng Thị Thu Hà
Lớp học phần : DHKTPM19A - 420300362101
Thành viên thực hiện : Nhóm 14

| STT | HỌ VÀ TÊN | MSSV |
| --- | --- | --- |
| 1 | Mai Văn Khai | 23727341 |
| 2 | Lê Chuẩn | 23695731 |
| 3 | Hà Chí Thanh | 23702221 |
| 4 | Đặng Hoàng Ngọc Huệ | 23681361 |
| 5 | Lê Hồng Nhung | 23652131 |

TP.HCM, ngày 03 tháng 10 năm 2026


# CHƯƠNG 1: GIỚI THIỆU ĐỀ TÀI
## 1.1. Tổng quan đề tài
//
## 1.2. Mục tiêu đề tài
//
## 1.3. Phạm vi
//
## 1.4. Đối tượng sử dụng

## 1.5. Công nghệ sử dụng
Kiến trúc phần mềm: Multi-tenant Software as a Service (SAAS): một ứng dụng cung cấp cho nhiều tổ chức, khách hàng khác nhau.

## 1.6. Ý nghĩa thực tiễn
//

# CHƯƠNG 2: CƠ SỞ LÝ THUYẾT VÀ CÔNG NGHỆ
## 2.1. Kiến trúc phần mềm
//
## 2.2. Công nghệ front-end
//
## 2.3. Công nghệ back-end

## 2.4. Cơ sở dữ liệu
//

# CHƯƠNG 3: PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG
## 3.1. Khảo sát nghiệp vụ
// Kịch bản
## 3.2. Phân tích yêu cầu hệ thống
//
### 3.2.1. Yêu cầu chức năng
Các chức năng được phân tách trên vai trò của các tác nhân tham gia vào hệ thống
bao gồm:
- Người dùng không có tài khoản (Guess):
- A
- B
- C
- XXX
- YYY
- ZZZ


### 3.2.2. Yêu cầu phi chức năg

## 3.3. Đặc tả Use Case
### 3.3.1. Sơ đồ Use Case tổng quát
// Image Use Case draw by Visual Pradigm
### 3.3.2. Danh sách Use Case theo Actor
- Gues
- Use Case 1
//
- Use Case 2
Quy trình abcd… :
- B1: Truy cập vào màn hình ….
- B2: Chọn …
- B3: Hệ thống …
- B4: Hệ thống hiển thị ….
- B5: ABC …
Quy tắc nghiệp vụ:
Chỉ …
Mỗi …
Hỗ trợ ..
Trạng thái “còn trống”, “đã đặt”,  hay “bảo trì” hoặc theo loại phòng. ..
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
| Luồng sự kiện thay thế (Alternative Flows) | Luồng sự kiện thay thế (Alternative Flows) |
|  |  |
| NCC | Hệ thống |
| Luồng sự kiện ngoại lệ (Exception Flows) | Luồng sự kiện ngoại lệ (Exception Flows) |
|  | 2.1 Nếu không có dữ liệu với các tiêu chí đã chọn. Hệ thống thông báo: "Không có dữ liệu cho khoảng thời gian này." và kết thúc use case. |

Các trạng thái:
| Trạng thái | Ý nghĩa |
| --- | --- |
| DRAFT |  |
| VALIDATED |  |
| PUBLISHED |  |
| EXPIRED |  |
| WITHDRAWN |  |

- Use case 3
//
- XXX
Quản lý doanh thu và báo cáo đặt phòng
Quy trình lập báo cáo doanh thu
- B1: Truy cập vào màn hình quản lý doanh thu
- B2: Chọn tiêu chí báo cáo. NCC chọn khoảng thời gian để xem báo cáo (Ngày, Tuần, Tháng, Quý, Năm) hoặc có thể lọc theo tiêu chí khác: loại phòng, phương thức thanh toán.
- B3: Hệ thống tổng hợp tất cả các đơn đặt phòng theo các tiêu chí đã chọn
- B4: Hệ thống hiển thị báo cáo
- B5: Xuất báo cáo
Quy tắc nghiệp vụ
- Chỉ đơn đặt phòng đã hoàn tất (done/complete) mới được tính vào doanh thu thực nhận
- Mỗi đơn đặt phòng chỉ được tính một lần duy nhất vào báo cáo doanh thu. Tránh tình trạng trùng lặp dữ liệu khi báo cáo theo nhiều tiêu chí
- Hỗ trợ thống kê theo: ngày/tuần/tháng/quý/năm. Giúp NCC đánh giá doanh thu từng giai đoạn
- Các thông tin trên đơn đặt phòng như: mã đơn, tên khách hàng, ngày đặt, trạng thái, số tiền thanh toán, phương thức thanh toán cần được lưu trữ. Giúp thống kê theo nhiều tiêu chí khác nhau
- Về báo cáo đặt phòng hiển thị các phòng có trạng thái “còn trống”, “đã đặt”,  hay “bảo trì” hoặc theo loại phòng.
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

- YYY
- ZZZ

## 3.4. Activity Diagram
//
## 3.5. Class Diagram
//
## 3.6. Entity-Relationship Diagram (ERD)
//
# CHƯƠNG 4: THỰC HIỆN VÀ TRIỂN KHAI
## 4.1. Cấu hình môi trường
//
## 4.2. Giao diện hệ thống
//

# CHƯƠNG 5: KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN
## 5.1. Kết quả đạt được
//
## 5.2. Hạn chế
//
### 5.3. Hướng phát triển
//




