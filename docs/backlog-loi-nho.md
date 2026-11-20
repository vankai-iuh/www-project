# Backlog lỗi nhỏ và rủi ro hoãn lại

> Theo chế độ theo đợt của `/orchestrate` (ADR-008, cập nhật 20/11/2026): lỗi Minor của QA và rủi ro chưa xác nhận của Security không sửa ngay mà ghi ở đây, làm trong đợt dọn cuối. Mỗi lỗi một dòng; sửa xong thì chuyển cột Trạng thái sang "Đã sửa" kèm ngày.

| Đợt | UC | Vị trí | Mô tả | Đề xuất | Trạng thái |
|---|---|---|---|---|---|
| 3 | UC-25 | `DishService.usageFrom`, `DishRepository` | Món mặc định của hợp đồng đã kết thúc vẫn được đếm, nên chặn mãi việc bỏ nhóm và xóa món | Quyết khi làm UC-27: lọc theo trạng thái hợp đồng hoặc thực đơn phục vụ | Chưa sửa |
| 3 | UC-25 | `file/FileStorage.java`, GET ảnh món | Ảnh chỉ kiểm chữ ký đầu file, phản hồi không có CSP | Trước khi mở ảnh món cho doanh nghiệp, nhân viên (UC-29, UC-32): thêm `Content-Security-Policy: default-src 'none'; sandbox` hoặc mã hóa lại ảnh | Chưa sửa |
| 3 | UC-25 | `DishService` (ảnh) | Hai lần tải ảnh cùng lúc có thể để lại một file không còn được tham chiếu | Dọn file mồ côi định kỳ hoặc khóa dòng khi đổi ảnh | Chưa sửa |
| 3 | UC-03 | `e2e/responsive.spec.ts`, refresh token | Tải lại trang hai lần thật nhanh có thể làm mất phiên (refresh token xoay vòng); E2E đôi khi hỏng | Chờ trang tải xong sau mỗi `goto` trong các spec cũ; cân nhắc cho phép dùng lại refresh token cũ trong vài giây | Chưa sửa |
| 3 | UC-28 | `MealPackageService.java:141-152`, `PackageRequest.java` | Gói 50 phần x 50 nhóm x 50 cơ cấu món (khoảng 125.000 id) vượt giới hạn 65.535 tham số của câu `IN`, trả 500 thay vì 400 | Giới hạn tổng số id cơ cấu món trong gói (ví dụ 500) ở đầu `check()`, trả 400; thêm test vượt giới hạn 50 phần tử | Chưa sửa |
| 3 | UC-28 | `MealPackageService.java:84-107` | Hai người sửa cùng một gói cùng lúc: không có khóa dòng hay cột phiên bản, người sau ghi đè | Thêm `@Version` cho `MealPackage` nếu áp NFR-14 cho gói | Chưa sửa |
| 3 | UC-28 | `MealPackageTests.java` | Thiếu test `PUT`, `deactivate`, `activate` vào gói đã xóa ra 404 (mã đã chặn qua `own()`) | Thêm test | Chưa sửa |
| 3 | UC-28 | `package-editor.tsx` | Hộp thoại rời trang chỉ chặn điều hướng trong ứng dụng, chưa có `beforeunload` khi đóng tab | Thêm `beforeunload` khi biểu mẫu có thay đổi | Chưa sửa |
| Refactor địa chỉ | UC-01, UC-02, UC-11 | `SupplierProfileTests`, `RegistrationTests`, `SupplierRegistrationTests` | Chưa có test chặn hồi quy: sửa hồ sơ bếp không tạo thêm dòng `address`; kích hoạt tạo đúng một dòng `address` | Thêm assert đếm bảng `address` trước và sau | Chưa sửa |
| Refactor địa chỉ | UC-18 | `AddressMigrationTests` | Test V11 chưa phủ `delivery_address` (bảng chưa có dữ liệu ở giai đoạn này) | Thêm khi làm UC-18, cùng entity `DeliveryAddress` với `@OneToOne Address` | Chưa sửa |
| Refactor địa chỉ | UC-34 | `Address.fullText()` | Hàm dựng địa chỉ đầy đủ chưa có test, chưa nơi nào gọi | Thêm test khi UC-34 dùng cho `delivery_address_snapshot` | Chưa sửa |
