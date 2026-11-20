# Backlog lỗi nhỏ và rủi ro hoãn lại

> Theo chế độ theo đợt của `/orchestrate` (ADR-008, cập nhật 20/11/2026): lỗi Minor của QA và rủi ro chưa xác nhận của Security không sửa ngay mà ghi ở đây, làm trong đợt dọn cuối. Mỗi lỗi một dòng; sửa xong thì chuyển cột Trạng thái sang "Đã sửa" kèm ngày.

| Đợt | UC | Vị trí | Mô tả | Đề xuất | Trạng thái |
|---|---|---|---|---|---|
| 3 | UC-25 | `DishService.usageFrom`, `DishRepository` | Món mặc định của hợp đồng đã kết thúc vẫn được đếm, nên chặn mãi việc bỏ nhóm và xóa món | Quyết khi làm UC-27: lọc theo trạng thái hợp đồng hoặc thực đơn phục vụ | Chưa sửa |
| 3 | UC-25 | `file/FileStorage.java`, GET ảnh món | Ảnh chỉ kiểm chữ ký đầu file, phản hồi không có CSP | Trước khi mở ảnh món cho doanh nghiệp, nhân viên (UC-29, UC-32): thêm `Content-Security-Policy: default-src 'none'; sandbox` hoặc mã hóa lại ảnh | Chưa sửa |
| 3 | UC-25 | `DishService` (ảnh) | Hai lần tải ảnh cùng lúc có thể để lại một file không còn được tham chiếu | Dọn file mồ côi định kỳ hoặc khóa dòng khi đổi ảnh | Chưa sửa |
| 3 | UC-03 | `e2e/responsive.spec.ts`, refresh token | Tải lại trang hai lần thật nhanh có thể làm mất phiên (refresh token xoay vòng); E2E đôi khi hỏng | Chờ trang tải xong sau mỗi `goto` trong các spec cũ; cân nhắc cho phép dùng lại refresh token cũ trong vài giây | Chưa sửa |
