# Tác nhân

> Phạm vi giai đoạn 1 theo ADR-006: 26 UC (gồm UC-42, Q-61), 6 tác nhân (kể cả Bộ hẹn giờ). Vai trò giai đoạn 2 ở bảng cuối.

## Giai đoạn 1

| Tác nhân | Vai trò (code) | Mô tả | UC chính |
|---|---|---|---|
| Khách (Guest — chưa có tài khoản) | `GUEST` | Xem trang giới thiệu, tìm kiếm & xem hồ sơ NCC công khai, đăng ký tài khoản | UC-01, 02, 12 |
| Admin doanh nghiệp (Admin/HR) | `COMPANY_ADMIN` | Đăng ký công ty, tìm NCC, gửi lời mời hợp tác, xác nhận bảng giá & hợp đồng, quản lý nhân viên (thêm từng người) & Admin khác, nhận hàng, thanh toán, chấm dứt hợp đồng. **Đồng thời có quyền `EMPLOYEE`**. Luôn còn ít nhất 1 Admin | UC-01, 03, 04, 12, 13, 17, 19, 21, 22, 38, 41 |
| Nhân viên doanh nghiệp | `EMPLOYEE` | Xem thực đơn, tự đặt món trong thời gian mở ca. Giai đoạn 1 mọi nhân viên đều có email và tài khoản đăng nhập | UC-03, 32, 41 |
| NCC (Admin NCC) | `SUPPLIER_ADMIN` | **Một tài khoản duy nhất** (người đăng ký NCC) làm mọi chức năng phía NCC: hồ sơ công khai, ngân hàng món & nhóm món, gói suất & cơ cấu, phản hồi lời mời, bảng giá, hợp đồng, ca, thực đơn phục vụ, thực đơn tuần, giao hàng, ghi nhận thanh toán, chấm dứt hợp đồng | UC-02, 03, 11, 14, 16, 18, 21, 22, 25, 26, 27, 28, 29, 37, 41 |
| Quản trị nền tảng (Admin hệ thống) | `PLATFORM_ADMIN` | Xác minh NCC; khóa / mở khóa doanh nghiệp khi doanh nghiệp không có hợp đồng chưa kết thúc (Q-61). Tài khoản quản trị tạo bằng dữ liệu khởi tạo (Q-64). Danh mục hệ thống (Phường/Xã, loại bữa, mẫu hợp đồng mặc định, bộ nhóm món mặc định) là dữ liệu khởi tạo sẵn | UC-03, 06, 41, 42 |
| Bộ hẹn giờ | — | Actor hệ thống «system»: chốt đơn khi đóng ca, chuyển trạng thái bảng giá và hợp đồng, đánh dấu bảng kê quá hạn, nhắc hạn (bảng kê do NCC lập, Q-94) | UC-21, 22, 34 |

Mọi actor trừ Khách và Bộ hẹn giờ đều dùng **UC-03 Đăng nhập** (mọi UC của họ «include» UC-03) và **UC-41 Tài khoản cá nhân và thông báo**. Trên sơ đồ Use Case, hai UC này nối với actor trừu tượng *Người dùng* (`analysis/use-case-diagram.md`).

## Vai trò giai đoạn 2

| Vai trò | Vai trò (code) dự kiến | Mô tả | UC liên quan |
|---|---|---|---|
| Trưởng bộ phận (Q-50) | `COMPANY_DEPT_LEAD` | Nhân viên được Admin gán; đặt hộ và xem danh sách phát suất cho phòng ban mình phụ trách | UC-33, 40 |
| NCC – Quản lý | `SUPPLIER_MANAGER` | Admin NCC tạo tài khoản và gắn quyền cho nhân viên của mình (Q-33) | UC-05 |
| NCC – Bếp | `SUPPLIER_KITCHEN` | Ngân hàng món, ca, thực đơn, phiếu tổng hợp, đơn bổ sung | UC-25 → 30, 35, 36 |
| NCC – Giao hàng | `SUPPLIER_DELIVERY` | Phiếu giao nhận trên điện thoại | UC-37 |
| Nhân viên quầy phát suất (Q-57) | — | Quét mã QR, tra cứu và tick nhận suất | UC-40 |
| Nhân viên không có tài khoản (Q-34) | — | Chỉ có hồ sơ, được đặt hộ | UC-33, 40 |
