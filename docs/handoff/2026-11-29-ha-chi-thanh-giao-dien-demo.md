# Handoff 29/11/2026: làm mới giao diện cho demo, gói dữ liệu demo

Người thực hiện: Hà Chí Thanh và Claude. Nhánh: `thanh/ui-redesign` (tách từ `main` tại `fdd8bcf`).

## Đã làm

- Làm mới giao diện (28 đến 29/11): phông Be Vietnam Pro, thanh bên tối trên máy tính, trang tổng quan nhà cung cấp và doanh nghiệp, trang công khai và trang đăng nhập có ảnh, ngân hàng món dạng thẻ ảnh, thực đơn nhân viên có ảnh món, tiêu đề trang danh sách dùng chung `PageTitle`. Chi tiết ở `design/ui/he-thong-giao-dien.md` mục 9, điểm 1 đến 11 (chờ nhóm xác nhận).
- Sửa bố cục điện thoại: ô chọn file ẩn làm trang rộng hơn 375 điểm ảnh, lưới biểu mẫu thiếu `grid-cols-1`, thông báo nổi che nút, thanh chọn ngày đơn hàng và thanh lọc nhân viên vỡ hàng.
- Backend: API ảnh món cho nhân viên `GET /api/employee/dishes/{id}/image` (UC-32); `RegistrationService.resend` làm tròn số giây chờ; `SupplierVerificationTests` so thời điểm với sai số 1 micro giây.
- Gói dữ liệu demo dùng chung `development/demo-data`: `demo-data.sql`, 35 file ảnh và giấy tờ mẫu, `Load-DemoData.ps1`, `load-demo-data.sh`, `README.md` (hướng dẫn nạp, tài khoản demo, lưu ý khi demo, xử lý lỗi, cách tạo lại gói). Đã nạp thử vào cơ sở dữ liệu mới và đăng nhập được với cả bốn vai trò.

## Kết quả kiểm tra

Backend `mvn clean package` 380/380; frontend `tsc -b`, ESLint, Vitest 152/152, `vite build` đạt; Playwright 130 test: 127 đạt, 2 bỏ qua có chủ ý, 1 lỗi ở `navigation.spec.ts` đã sửa và chạy lại đạt.

## Vấn đề còn mở

- Chưa chạy `graphify update .` vì máy này chưa cài graphify; người có graphify chạy lại sau khi merge.
- Dữ liệu demo cố định theo ngày: thực đơn đã công bố tới tuần 30/11/2026. Demo sau tuần đó thì công bố thực đơn tuần 07/12/2026 trước.
- Ca đặt món chỉ mở từ 14:00 hôm trước tới 09:30 ngày phục vụ, thứ Hai đến thứ Sáu; chọn giờ demo phù hợp.
- Extension Java của VS Code có thể ghi đè `target/classes` khi Maven chạy; dùng `mvn clean package` trước khi kết luận test lỗi.

## Bước tiếp theo

1. Mở pull request `thanh/ui-redesign` vào `main`, nhóm review giao diện.
2. Sau khi merge, mỗi thành viên nạp dữ liệu demo theo `development/demo-data/README.md` mục 4.
3. Chạy thử luồng demo một lần trước buổi thuyết trình.
