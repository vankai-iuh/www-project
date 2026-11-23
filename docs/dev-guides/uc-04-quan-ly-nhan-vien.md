# UC-04 Quản lý nhân viên doanh nghiệp

> Ghi chú 20/11/2026: bản tham khảo đợt 4 dùng đường dẫn API theo `design/ui/dot-4-hop-tac-nhan-vien.md` mục 9 (`/api/company/**`, `/api/supplier/**`, `/api/public/**`), khác các đường dẫn bên dưới; hướng dẫn này sẽ viết lại theo mã sau khi xong hết tính năng.

> Giai đoạn 1, module `account`, mức Must. Cần có trước: UC-01 (doanh nghiệp, Admin đầu tiên), 0.4 (thu hồi token), 0.6 (email). Đặc tả: UC-04.

## 1. Mục tiêu

Admin doanh nghiệp thêm từng nhân viên (nhân viên nhận email đặt mật khẩu và tự đăng nhập), sửa thông tin, nâng hoặc hạ quyền Admin, vô hiệu hóa khi nghỉ việc và kích hoạt lại khi quay lại. Doanh nghiệp luôn còn ít nhất một Admin đang hoạt động.

## 2. Tổng quan

Hồ sơ nhân viên (`employee`: mã nhân viên, họ tên, số điện thoại, phòng ban) tách khỏi tài khoản đăng nhập (`user_account` loại doanh nghiệp: email, mật khẩu, vai trò, trạng thái). Giai đoạn 1 mỗi nhân viên có đúng một tài khoản vì email bắt buộc (BR-04.2); mô hình để `0..1` cho giai đoạn 2.

Vòng đời tài khoản nhân viên: `PENDING_ACTIVATION` (đã tạo, chưa đặt mật khẩu), `ACTIVE`, `DISABLED` (nghỉ việc, giữ lịch sử, kích hoạt lại được).

Vai trò: `COMPANY_ADMIN` hoặc `EMPLOYEE`; Admin đồng thời là nhân viên (đặt món được).

## 3. Các vấn đề cần giải quyết

1. **Không để doanh nghiệp mất hết Admin** (BR-04.4), kể cả khi hai Admin cùng lúc hạ quyền nhau hoặc vô hiệu hóa nhau: mỗi bên đếm thấy còn hai Admin, cùng làm, kết quả còn không.
2. **Hiệu lực ngay** khi đổi quyền hoặc vô hiệu hóa (BR-04.11), kể cả phiên đang mở.
3. **Hủy lượt đặt chưa chốt** khi vô hiệu hóa (BR-04.7): mọi lượt `PLACED` của những ca chưa đóng.
4. **Mã nhân viên duy nhất trong doanh nghiệp, tính cả người đã vô hiệu hóa** (BR-04.1); email duy nhất toàn nền tảng, không đổi được.
5. **Link đặt mật khẩu** 24 giờ, gửi lại được (BR-04.9); kích hoạt lại cũng gửi link mới (BR-04.13).
6. **Lọc theo phòng ban** (danh sách bước 2).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Đúng BR-04.4: khóa bản ghi `company` (`SELECT … FOR UPDATE`) trước khi đếm Admin đang hoạt động. Hai giao dịch xếp hàng ở khóa này, giao dịch sau đếm lại thấy chỉ còn một và bị chặn |
| 2 | 0.4 đã đọc lại vai trò, trạng thái mỗi yêu cầu; thêm thu hồi refresh token khi vô hiệu hóa |
| 3 | Gọi service của module `order` (khi UC-32 đã có) để hủy lượt `PLACED` của các ngày và ca chưa đóng; trước khi có UC-32 thì để hàm rỗng có ghi chú |
| 4 | Ràng buộc duy nhất `(company_id, employee_code)` không có điều kiện trạng thái; email dùng `ux_user_account_email` |
| 5 | `account_token` mục đích `SET_PASSWORD` (0.2) |
| 6 | Tham số `departmentId` của API danh sách |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

Migration: ràng buộc duy nhất `employee (company_id, employee_code)`; cột `version` cho `user_account` nếu cần (NFR-14).

### Bước 2. API danh sách `GET /api/account/employees?departmentId=&page=`

Lọc theo `companyId` của người dùng hiện tại (0.5). Trả: mã nhân viên, họ tên, phòng ban, email, vai trò, trạng thái.

### Bước 3. API thêm `POST /api/account/employees`

1. Kiểm trường bắt buộc (mã nhân viên, họ tên, phòng ban thuộc doanh nghiệp, email, số điện thoại).
2. Mã nhân viên trùng trong doanh nghiệp, hoặc email đã dùng: câu 4.1 "Mã NV đã tồn tại trong doanh nghiệp hoặc email đã được sử dụng." (đặc tả dùng một câu chung cho cả hai).
3. Tạo `employee` và `user_account` (`PENDING_ACTIVATION`, vai trò `EMPLOYEE`, gắn nhân viên); token đặt mật khẩu; email "chỉ email" có link.
4. Trả câu "Đã thêm nhân viên <họ tên> (<mã NV>)."

### Bước 4. Đặt mật khẩu (API công khai, dùng chung với UC-41)

`POST /api/public/password/set`: nhận token và mật khẩu mới; token hợp lệ thì lưu mật khẩu, tài khoản sang `ACTIVE`, đánh dấu token đã dùng.

### Bước 5. API sửa `PUT /api/account/employees/{id}`

Như bước 3 phần kiểm tra; cho đổi mã tạm sang mã chính thức (BR-04.8). Email không sửa được (không có trong DTO sửa).

### Bước 6. API phân quyền `POST /api/account/employees/{id}/role`

Trong một giao dịch:

1. Khóa `company` của người dùng hiện tại.
2. Nếu hạ quyền một Admin và số Admin `ACTIVE` sau thao tác bằng 0: câu 3b.2.1 "Doanh nghiệp phải còn ít nhất một Admin đang hoạt động."
3. Cập nhật vai trò; thông báo cho nhân viên đó (sự kiện "Nâng hoặc hạ quyền Admin").

### Bước 7. API vô hiệu hóa và kích hoạt lại

`POST /api/account/employees/{id}/disable`: khóa `company`, kiểm Admin cuối cùng (câu 3c.2.1); tài khoản sang `DISABLED`; thu hồi refresh token (0.4 bước 5); hủy lượt `PLACED` của các ca chưa đóng.

`POST /api/account/employees/{id}/enable`: tài khoản `DISABLED` sang `ACTIVE`; gửi link đặt mật khẩu mới; câu "Đã kích hoạt lại tài khoản <họ tên> (<mã NV>)."

### Bước 8. Frontend

- Bảng nhân viên (DataTable) có bộ lọc phòng ban, cột trạng thái dạng nhãn.
- Hộp thoại thêm, sửa.
- Menu thao tác mỗi dòng: Phân quyền, Vô hiệu hóa (hộp xác nhận), Kích hoạt lại.
- Phòng ban: nếu chưa có UC quản lý phòng ban riêng, cho chọn từ danh sách phòng ban của doanh nghiệp; nhóm xem đặc tả có cho thêm phòng ban ở đây không trước khi làm.

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Thêm nhân viên | Tài khoản `PENDING_ACTIVATION`, Mailpit nhận link; đặt mật khẩu xong đăng nhập được |
| Trùng mã với nhân viên đã vô hiệu hóa | Câu 4.1 |
| Hạ quyền Admin cuối cùng; vô hiệu hóa Admin cuối cùng | Câu "Doanh nghiệp phải còn ít nhất một Admin đang hoạt động." |
| Hai Admin cùng lúc hạ quyền nhau (hai luồng song song trong kiểm thử) | Một thành công, một bị chặn; còn đúng một Admin |
| Vô hiệu hóa nhân viên đang đăng nhập | Yêu cầu kế tiếp nhận 401; làm mới token thất bại |
| Hạ quyền Admin đang đăng nhập | Yêu cầu kế tiếp vào API Admin nhận 403 |
| Kích hoạt lại | `ACTIVE`, nhận link đặt mật khẩu mới |
| Admin doanh nghiệp B sửa nhân viên của A | 404 |

## 7. Tài liệu liên quan

- `docs/dev-guides/0-4-xac-thuc-phan-quyen.md` (bước 5 thu hồi), `0-5-tach-du-lieu-tenant.md`
- BR-04.1 đến BR-04.13; Q-33, Q-45, Q-62, Q-64, Q-72, Q-79; NFR-14
