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
| 4 | UC-04 | `EmployeeService.java:227-229` | Hai Admin cùng thêm nhân viên với cùng một tên phòng ban mới: chỉ mục `ux_department_company_name` chặn yêu cầu sau, câu lỗi chưa kiểm (có thể 500) | Bắt vi phạm chỉ mục rồi đọc lại phòng ban vừa tạo | Chưa sửa |
| 4 | UC-04 | `src/features/account/**` (trang nhân viên, điện thoại) | Email dài bị ngắt giữa từ | `break-all` hoặc `truncate` kèm `title` | Chưa sửa |
| 4 | UC-13 | `sent-invitation-list` (điện thoại) | Tên nhà cung cấp dài sát nhãn trạng thái | Cho tên xuống dòng, nhãn và nút xuống hàng riêng | Chưa sửa |
| 4 | UC-12, UC-14 | `e2e/responsive.spec.ts` | Thiếu `/suppliers/:id`, `/supplier/invitations/:id` | Thêm hai trang | Chưa sửa |
| 4 | UC-12, UC-13, UC-04 | Test backend | Thiếu test: token hợp lệ của tài khoản bị vô hiệu hóa trên `/api/public/**` xem như khách; `q` chứa `_`, `\`; lọc `departmentId` của tổ chức khác; prefill và gửi tới nhà cung cấp chưa hiển thị 404; ảnh của nhà cung cấp ẩn với đối tác; token cũ sau hạ quyền nhận 403 | Thêm test | Chưa sửa |
| 5 | UC-17 | `PriceListService.activate`, `CompanyPriceListController` | Lệch đặc tả BR-17.4: phiên bản `CONFIRMED` chỉ sang `ACTIVE` khi Admin doanh nghiệp bấm "Áp dụng bảng giá" (thiết kế đợt 5 mục 8, đề xuất 1), chưa có tác vụ 00:00; giá vẫn tra theo ngày phục vụ (`PriceLookup`) | Thêm `@Scheduled` lúc 00:00 và lúc khởi động chạy hai câu `UPDATE` không trùng, giữ nút | Chưa sửa |
| 5 | UC-16, UC-17 | `e2e/responsive.spec.ts` bài "trang bảng giá đợt 5" | Sau khi đăng nhập nhà cung cấp chờ xác minh, trang ở lại `/login`, nút Đăng nhập khóa quá thời hạn 30 giây; lỗi ở cả desktop và mobile ngày 25/11 (máy chậm) | Chạy lại trên máy rảnh; nếu vẫn lỗi thì xem trace, cân nhắc đăng nhập qua API như `price-list.spec.ts` hoặc tăng `test.setTimeout` | Chưa sửa |
