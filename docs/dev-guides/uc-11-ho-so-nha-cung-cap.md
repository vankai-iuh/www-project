# UC-11 Quản lý hồ sơ công khai nhà cung cấp

> Giai đoạn 2, module `supplier`, mức Must. Cần có trước: UC-02, UC-06, 0.8. Đặc tả: UC-11.

## 1. Mục tiêu

Nhà cung cấp khai báo hồ sơ hiển thị trên trang tìm kiếm (thẻ kết quả và hồ sơ chi tiết), xem trước đúng như doanh nghiệp sẽ thấy, lưu; khi lần gửi xác minh bị từ chối thì sửa thông tin pháp lý, tải lại giấy tờ và gửi xác minh lại.

## 2. Tổng quan

Hồ sơ có ba nguồn dữ liệu:

| Nguồn | Nội dung | Ai nhập |
|---|---|---|
| Nhà cung cấp tự khai (BR-11.9) | Tên hiển thị, ảnh đại diện, khu vực giao (Phường/Xã), năng lực tối thiểu và tối đa, loại hình (có mặn, có chay), ca phục vụ được (loại bữa), liên hệ công việc, thông tin bếp B01, sản lượng, thời gian chuẩn bị đơn, ảnh thực đơn mẫu, giấy an toàn thực phẩm | Nhà cung cấp |
| Hệ thống tự lấy (BR-11.3, BR-11.6) | Nhãn "Đã xác minh" và ngày xác minh; khoảng giá tham khảo và gói mẫu kèm giá mẫu (từ bảng giá mẫu UC-16 và cơ cấu suất UC-28); nhãn "Có chứng nhận ATTP" | Hệ thống |
| Pháp lý (BR-11.7, BR-11.10) | Tên pháp lý, mã số thuế, giấy chứng nhận đăng ký kinh doanh | Chỉ sửa được khi lần gửi gần nhất ở `NEEDS_INFO` |

Hồ sơ chỉ hiện trên trang tìm kiếm khi nhà cung cấp `VERIFIED` **và** đủ bốn thông tin bắt buộc: tên hiển thị, khu vực giao, năng lực, ít nhất một ca phục vụ (BR-11.6, BR-11.9).

## 3. Các vấn đề cần giải quyết

1. **Mô hình thiếu nhiều trường của BR-11.9.** `Supplier` hiện có `displayName`, `minCapacity`, `maxCapacity`, `servesVegetarian`, `foodSafetyCertExpiry`, `status` và quan hệ khu vực giao với `Ward`. Chưa có: ca phục vụ được (quan hệ nhiều–nhiều với `MealType`), ảnh đại diện, liên hệ công việc, sản lượng, thời gian chuẩn bị, ảnh thực đơn mẫu, ngày cấp và file giấy an toàn thực phẩm, loại hình "có mặn".
2. **Biết hồ sơ đã đủ để hiển thị chưa** và liệt kê mục còn thiếu (BR-11.11).
3. **Nhãn ATTP tính lúc hiển thị** theo ngày hôm nay (BR-11.5): hiện khi ngày hết hạn từ hôm nay trở đi.
4. **Xem trước** phải giống hệt trang của UC-12.
5. **Gửi xác minh lại** chỉ khi lần gửi gần nhất ở `NEEDS_INFO`, kiểm như lúc đăng ký (mã số thuế duy nhất trong nhà cung cấp, file).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Bổ sung mô hình trong `domain_model.py` trước khi code, mỗi thuộc tính ghi nguồn BR-11.9 (CD-33: không thêm gì không có nguồn) |
| 2 | Một hàm `missingRequiredFields(supplier)` trả danh sách mục thiếu; dùng cho màn hình (BR-11.11) và cho truy vấn tìm kiếm (UC-12). Có thể lưu thêm cờ `listable` cập nhật mỗi lần lưu hồ sơ để truy vấn tìm kiếm nhanh |
| 3 | Không lưu nhãn; tính `!expiry.isBefore(LocalDate.now(clock))` khi tạo DTO |
| 4 | Một component React `SupplierProfileView` dùng chung cho xem trước (UC-11) và trang chi tiết (UC-12); xem trước dùng dữ liệu chưa lưu trong biểu mẫu |
| 5 | Dùng lại hàm kiểm của UC-02 (`RegistrationService`, `FileStorage`) |

## 5. Các bước thực hiện

### Bước 1. Bổ sung mô hình

Trong `domain_model.py`:

- `Supplier` thêm các thuộc tính BR-11.9 còn thiếu (ảnh đại diện, liên hệ công việc, sản lượng, thời gian chuẩn bị, có mặn, ngày cấp giấy ATTP, file giấy ATTP).
- Quan hệ `Supplier` 0..* với 1..* `MealType`, tên "serves" (ca phục vụ được, BR-11.2). Ràng buộc "ít nhất một" chỉ áp khi hiển thị, nên multiplicity phía `MealType` có thể để `0..*` và kiểm ở service; ghi rõ lựa chọn trong `design/class/giai-thich-class-diagram.md`.
- Ảnh thực đơn mẫu: một bảng con (khóa file, thứ tự).

Sinh lại sơ đồ, chạy kiểm tra, viết migration.

### Bước 2. API đọc hồ sơ `GET /api/supplier/profile`

Trả: phần tự khai, phần hệ thống lấy (nhãn xác minh, ngày xác minh, giá tham khảo nếu đã có UC-16, nhãn ATTP), `missingFields`, trạng thái xác minh và lý do của lần gửi gần nhất nếu `NEEDS_INFO`.

### Bước 3. API lưu `PUT /api/supplier/profile`

1. Kiểm bốn trường bắt buộc của thẻ kết quả: thiếu thì câu 6.1 "Vui lòng nhập đủ các thông tin bắt buộc của thẻ kết quả."
2. Năng lực tối thiểu lớn hơn tối đa: câu 6.2.
3. Khu vực giao là danh sách id Phường/Xã có trong danh mục; ca phục vụ là danh sách id loại bữa.
4. Lưu; cập nhật cờ hiển thị; trả câu "Đã cập nhật hồ sơ công khai."

Tên pháp lý và mã số thuế không có trong DTO này (BR-11.7).

### Bước 4. Giấy an toàn thực phẩm `POST /api/supplier/profile/food-safety-cert`

Multipart: file, ngày cấp, ngày hết hạn. Kiểm file (câu 3a.2.1, PDF, JPG, PNG, 5 MB) và ngày (câu 3a.2.2 "Ngày hết hạn phải sau ngày cấp.").

### Bước 5. Ảnh đại diện, ảnh thực đơn mẫu

API tải ảnh dùng `FileStorage.save` với loại JPG, PNG. Ảnh là dữ liệu công khai (đọc được ở UC-12 không cần đăng nhập).

### Bước 6. Gửi xác minh lại `POST /api/supplier/verification/resubmit`

1. Lần gửi gần nhất không ở `NEEDS_INFO`: 409.
2. Kiểm như đăng ký: thông tin pháp lý đủ, mã số thuế đúng định dạng và không thuộc nhà cung cấp khác đã kích hoạt, file hợp lệ; sai thì câu 1a.2.1.
3. Lưu tên pháp lý, mã số thuế mới; tạo `verification_submission` mới `RESUBMITTED`; thông báo quản trị; trả câu "Đã gửi lại hồ sơ xác minh."

### Bước 7. Frontend

- Trang "Hồ sơ công khai": khung cảnh báo liệt kê mục còn thiếu; nhóm "Thẻ kết quả", nhóm "Hồ sơ chi tiết", nhóm "Bếp"; phần hệ thống tự lấy hiển thị chỉ đọc.
- Nút "Xem trước" mở hộp thoại chứa `SupplierProfileView` với dữ liệu đang nhập.
- Trang "Thông tin pháp lý": khi `NEEDS_INFO` hiện lý do và biểu mẫu sửa, nút "Gửi xác minh lại".

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Lưu thiếu ca phục vụ | Câu 6.1 |
| Năng lực 500 tối thiểu, 100 tối đa | Câu 6.2 |
| `VERIFIED`, đủ bốn trường | Xuất hiện ở UC-12 ngay sau khi lưu |
| `VERIFIED`, thiếu ca phục vụ | Không xuất hiện ở UC-12; màn hình liệt kê "ca phục vụ" còn thiếu |
| Giấy ATTP hết hạn hôm qua; hết hạn hôm nay | Không có nhãn; có nhãn |
| Gửi lại khi lần gửi gần nhất `SUBMITTED` | 409 |
| Gửi lại với mã số thuế của nhà cung cấp khác | Câu 1a.2.1 |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-02-dang-ky-nha-cung-cap.md`, `uc-12-tim-kiem-nha-cung-cap.md`, `0-8-luu-file.md`
- BR-11.1 đến BR-11.11; Q-01, Q-26, Q-49, Q-63, Q-65, Q-76
