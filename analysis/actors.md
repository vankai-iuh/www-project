# Tác nhân

| Tác nhân | Vai trò (code) | Mô tả | UC chính |
|---|---|---|---|
| Khách (Guest — chưa có tài khoản) | `GUEST` | Xem trang giới thiệu, tìm kiếm & xem hồ sơ NCC công khai, đăng ký tài khoản | UC-01, 02, 12 |
| Doanh nghiệp (Admin/HR) | `COMPANY_ADMIN` | Đăng ký công ty, tìm NCC, kết nối, xác nhận bảng giá & hợp đồng & phụ lục, quản lý nhân viên & Admin khác, đặt hộ, nhận món, khiếu nại, phát suất, thanh toán, báo cáo. **Đồng thời có quyền `EMPLOYEE`**. Luôn còn ít nhất 1 Admin | UC-01, 03, 04, 07, 12, 13, 15, 17, 19, 20, 21, 22, 24, 30, 31, 33, 36, 38, 39, 40 |
| Trưởng bộ phận (Q-50 ✅) | `COMPANY_DEPT_LEAD` | Nhân viên được Admin gán; đặt hộ và xem danh sách phát suất cho phòng ban mình phụ trách. Đồng thời có quyền `EMPLOYEE` | UC-33, 40 |
| Nhân viên doanh nghiệp | `EMPLOYEE` | Xem thực đơn, đặt món trong thời gian mở ca, **xuất trình mã QR của lượt đặt để nhận suất**. Nhân viên không có email chỉ có hồ sơ, không đăng nhập; Admin hoặc trưởng bộ phận đặt hộ | UC-03, 32, 40 |
| NCC – Quản lý | `SUPPLIER_MANAGER` | Toàn quyền phía NCC: hồ sơ, tài khoản nhân viên NCC, kết nối, bảng giá, hợp đồng, phụ lục, thu tiền, khiếu nại, báo cáo. Luôn còn ít nhất 1 | UC-02, 05, 07, 11, 14, 15, 16, 18, 20, 21, 22, 23, 28, 31, 39 + quyền của Bếp và Giao hàng |
| NCC – Bếp | `SUPPLIER_KITCHEN` | Ngân hàng món, ca, thực đơn phục vụ & món mặc định, soạn giúp cơ cấu gói (UC-28), thực đơn tuần, lịch phục vụ, phiếu tổng hợp, danh sách phát suất (dán nhãn), đơn bổ sung | UC-25 → 30, 35, 36, 40 |
| NCC – Giao hàng | `SUPPLIER_DELIVERY` | Phiếu giao nhận, Xuất giao / Đã giao, đánh dấu hoàn thành (dùng điện thoại) | UC-37 |
| Quản trị nền tảng | `PLATFORM_ADMIN` | Xác minh NCC, hỗ trợ, xử lý vi phạm, danh mục hệ thống, dashboard | UC-06, 07, 08, 09, 10 |
| Hệ thống (tự động) | — | Chốt đơn khi đóng ca, chuyển trạng thái hợp đồng / bảng giá / phụ lục, tạo bảng kê, gửi thông báo. Trên sơ đồ Use Case vẽ thành actor ngoài **Bộ hẹn giờ** (`analysis/use-case-diagram.md`) | UC-21, 22, 34 |
