# UC-02 Đăng ký tài khoản nhà cung cấp

> Giai đoạn 1, module `account`, mức Must. Cần có trước: UC-01 (dùng chung phần đăng ký và kích hoạt), 0.8 (lưu file). Đặc tả: UC-02; Activity: `design/activity/UC-02-dang-ky-tai-khoan-nha-cung-cap.md`.

## 1. Mục tiêu

Khách đăng ký cho đơn vị cung cấp suất ăn, đính kèm giấy chứng nhận đăng ký kinh doanh; sau khi kích hoạt, nhà cung cấp ở trạng thái `PENDING_VERIFICATION` kèm bếp B01 và lần gửi xác minh `SUBMITTED`, quản trị nền tảng nhận được yêu cầu xác minh. Nhà cung cấp đăng nhập và chuẩn bị dữ liệu được ngay, nhưng chưa hiện trên trang tìm kiếm (BR-02.4).

## 2. Tổng quan

Giống UC-01 về hai pha đăng ký và kích hoạt, mã số thuế, email, link 24 giờ, hủy sau 7 ngày (BR-02.1). Khác ở:

| Điểm khác | Quy tắc |
|---|---|
| File đính kèm | Giấy chứng nhận đăng ký kinh doanh bắt buộc (BR-02.2); giấy an toàn thực phẩm tùy chọn kèm ngày cấp, ngày hết hạn (BR-02.3); PDF, JPG, PNG, tối đa 5 MB (BR-02.7) |
| Địa chỉ | Địa chỉ bếp (không phải địa chỉ công ty), Phường/Xã từ danh mục (BR-02.6) |
| Lúc kích hoạt tạo | `supplier` (`PENDING_VERIFICATION`), `kitchen` mã B01 (BR-02.8), `verification_submission` `SUBMITTED` (BR-02.9), tài khoản `SupplierUserAccount` vai trò `MANAGER` (Admin nhà cung cấp, BR-02.5), bộ nhóm món mặc định (BR-25.6) |
| Thông báo | Báo quản trị nền tảng có yêu cầu xác minh mới (BR-02.11) |
| Câu sau kích hoạt | "Tài khoản đang chờ xác minh. Bạn có thể chuẩn bị hồ sơ, ngân hàng món và gói suất trong lúc chờ." |

## 3. Các vấn đề cần giải quyết

1. **Dùng lại UC-01 mà không sao chép mã.** Hai UC có cùng khung; chép hai lần thì sửa một chỗ quên chỗ kia.
2. **File tải lên trước khi tài khoản tồn tại.** Giấy tờ gửi lúc đăng ký, nhưng nhà cung cấp và lần gửi xác minh chỉ tạo lúc kích hoạt.
3. **Ngày hết hạn giấy an toàn thực phẩm trước ngày cấp** (ngoại lệ 4.4).
4. **Mã số thuế duy nhất theo loại tổ chức:** một pháp nhân vừa bán vừa mua thì có một doanh nghiệp và một nhà cung cấp cùng mã (BR-02.1). Kiểm trùng chỉ trong `supplier`.
5. **Bộ nhóm món mặc định** (BR-25.6): MM Món mặn, MCHAY Món chay, COM Cơm, MCANH Canh, CANHCHAY Canh chay, MX Xào, XAOCHAY Xào chay, TM Tráng miệng; tạo khi nhà cung cấp được tạo.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Một `RegistrationService` chung với hai "loại tổ chức"; phần riêng (kiểm trùng, tạo tổ chức khi kích hoạt) là hai lớp nhỏ cài cùng một interface |
| 2 | Lưu file ngay khi đăng ký (0.8), khóa lưu trữ ghi trong dữ liệu `jsonb` của `pending_registration`; lúc kích hoạt chép khóa sang `verification_submission`. Bản đăng ký bị hủy thì xóa file |
| 3 | Kiểm ở DTO (ràng buộc giữa hai trường) và ở service |
| 4 | Ràng buộc duy nhất `supplier.tax_code` (thêm ở migration của UC này) và tra `pending_registration` theo loại |
| 5 | Danh sách mặc định đặt trong một hằng số; tạo trong cùng giao dịch kích hoạt |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

- `verification_submission` cần cột lưu khóa file giấy chứng nhận đăng ký kinh doanh và tên gốc. Thông tin giấy an toàn thực phẩm (file, ngày cấp, ngày hết hạn): `supplier` đã có `foodSafetyCertExpiry`; bổ sung ngày cấp và file theo BR-02.3. Sửa qua `domain_model.py` và migration.
- Ràng buộc duy nhất `supplier.tax_code`.

### Bước 2. Tách phần chung từ UC-01

```java
interface OrganizationRegistrar {
    OrgType type();
    void checkDuplicate(String taxCode);          // ngoại lệ 4.2
    Long activate(PendingRegistration p, UserAccount account);  // tạo tổ chức và dữ liệu đi kèm
}
```

`CompanyRegistrar` (UC-01) và `SupplierRegistrar` (UC-02). Phần chung (chuẩn hóa mã số thuế, kiểm bản chờ, email, token, gửi lại, hủy sau 7 ngày) nằm ở `RegistrationService`.

### Bước 3. API đăng ký `POST /api/public/registrations/supplier`

Nhận `multipart/form-data`: phần dữ liệu (BR-02.10) và các file. Thứ tự kiểm theo đặc tả bước 4:

1. Trường bắt buộc, thiếu giấy chứng nhận đăng ký kinh doanh: câu 4.1.
2. File sai loại hoặc quá 5 MB: câu 4.3 "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB."
3. Ngày hết hạn trước ngày cấp: câu 4.4 "Ngày hết hạn phải sau ngày cấp."
4. Mã số thuế thuộc nhà cung cấp đã kích hoạt: câu 4.2. Đang có bản đăng ký nhà cung cấp chờ: câu 4.6 kèm email đã che.
5. Email đã dùng: câu 4.5.
6. Lưu file (0.8, nhóm `registration`), lưu tài khoản `PENDING_ACTIVATION`, bản đăng ký, token; gửi link.

Kiểm hết dữ liệu trước rồi mới lưu file, để không lưu file thừa khi dữ liệu sai.

### Bước 4. Kích hoạt (dùng API chung của UC-01)

`SupplierRegistrar.activate` trong cùng giao dịch:

1. Tra lại mã số thuế trong `supplier`; trùng: câu 7.2.
2. Tạo `supplier` (`PENDING_VERIFICATION`, tên pháp lý, mã số thuế).
3. Tạo `kitchen` mã `B01` từ địa chỉ bếp.
4. Tạo tám `dish_category` mặc định.
5. Tạo `verification_submission` `SUBMITTED`, `submitted_at = now`, gắn khóa file.
6. Gắn tài khoản với nhà cung cấp, vai trò `MANAGER`, trạng thái `ACTIVE`.
7. Thông báo quản trị nền tảng (sự kiện "NCC mới kích hoạt, chờ xác minh").

Frontend hiện câu của bước 8.

### Bước 5. Frontend

Biểu mẫu nhà cung cấp: thông tin pháp lý, địa chỉ bếp (Tỉnh/Thành phố, Phường/Xã), người liên hệ, ô tải file bắt buộc và nhóm tùy chọn cho giấy an toàn thực phẩm (file, ngày cấp, ngày hết hạn). Kiểm loại và kích thước file ngay ở trình duyệt để báo sớm, nhưng backend vẫn kiểm lại.

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Đăng ký đủ, kích hoạt | `supplier` `PENDING_VERIFICATION`, `kitchen` B01, 8 nhóm món, lần gửi `SUBMITTED`, quản trị nhận thông báo |
| Thiếu giấy chứng nhận | Câu 4.1 |
| File `.exe` đổi tên `.pdf`; file 6 MB | Câu 4.3 |
| Ngày hết hạn trước ngày cấp | Câu 4.4 |
| Mã số thuế đã có doanh nghiệp (khác loại) | Đăng ký được |
| Mã số thuế đã có nhà cung cấp kích hoạt | Câu 4.2 |
| Đăng nhập sau kích hoạt | Vào trang tổng quan nhà cung cấp; không xuất hiện ở tìm kiếm (UC-12) |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-01-dang-ky-doanh-nghiep.md`, `0-8-luu-file.md`
- BR-02.1 đến BR-02.11, BR-25.6; Q-07, Q-26, Q-44, Q-60, Q-63, Q-65
