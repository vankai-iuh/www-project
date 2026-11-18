# UC-42 Khóa và mở khóa doanh nghiệp

> Giai đoạn 8, module `account`, mức Should. Cần có trước: 0.4 (thu hồi token), UC-13 (hủy lời mời đang chờ), UC-19 (hợp đồng). Đặc tả: UC-42.

## 1. Mục tiêu

Quản trị nền tảng khóa một doanh nghiệp giả mạo hoặc đăng ký sai mã số thuế: mọi tài khoản của doanh nghiệp mất quyền truy cập ngay, lời mời đang chờ bị hủy, mọi Admin nhận email kèm lý do; mở khóa khi cần, tài khoản trở lại trạng thái như trước. Mỗi lần khóa, mở khóa được lưu lịch sử (BR-42.8).

## 2. Tổng quan

| Thao tác | Điều kiện | Việc hệ thống làm |
|---|---|---|
| Khóa | Có lý do; không còn hợp đồng chưa kết thúc (từ `DRAFT` tới `TERMINATING`, BR-42.2) | Doanh nghiệp `DISABLED`; thu hồi mọi phiên; lời mời `SENT`, `VIEWED` sang `CANCELLED`; ghi `CompanyLockLog`; email "chỉ email" cho mọi Admin |
| Mở khóa | Có lý do; mã số thuế chưa thuộc doanh nghiệp khác đang hoạt động (BR-42.7, Q-75) | Doanh nghiệp `ACTIVE`; ghi `CompanyLockLog`; email cho mọi Admin |

`CompanyLockLog` (đã có trong mô hình): trạng thái mới (`DISABLED` khi khóa, `ACTIVE` khi mở khóa), thời điểm, lý do, người thực hiện là `PlatformAdminAccount` (ràng buộc kiểm tay ở `design/database/erd.md`).

Khóa doanh nghiệp không đổi trạng thái từng tài khoản. Việc chặn đăng nhập nằm ở kiểm trạng thái tổ chức mỗi yêu cầu (0.4) và ở UC-03 (ngoại lệ 4.5). Nhờ vậy khi mở khóa, tài khoản tự trở lại đúng trạng thái trước đó; tài khoản đã bị vô hiệu hóa trước khi khóa vẫn `DISABLED` (BR-42.6).

## 3. Các vấn đề cần giải quyết

1. **Hiệu lực ngay** (BR-42.4): phiên đang mở bị thu hồi ngay.
2. **Không khóa khi còn hợp đồng chưa kết thúc**, câu 6.2 kèm số lượng và danh sách số hợp đồng.
3. **Mở khóa bị chặn** nếu mã số thuế đã có doanh nghiệp khác đang hoạt động (sau khi khóa, mã số thuế được giải phóng cho bên đúng đăng ký, Q-75).
4. **Email cho người không đăng nhập được**: sự kiện "chỉ email" (Q-71).
5. **Màn hình quản trị đọc dữ liệu nhiều tổ chức** (0.5 bước 3).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | `TokenRevocation.revokeCompany(companyId)` (0.4 bước 5); access token còn hạn bị chặn ở yêu cầu kế tiếp vì 0.4 kiểm trạng thái tổ chức |
| 2 | Truy vấn hợp đồng của mọi quan hệ của doanh nghiệp ở trạng thái chưa kết thúc |
| 3 | Kiểm tồn tại `company` khác cùng mã số thuế, `ACTIVE`; ràng buộc `ux_company_tax_code_active` (0.2) là chốt chặn, vi phạm thì trả câu 3a.2.2 |
| 4 | `NotificationService` với người nhận dạng email, cờ "chỉ email" |
| 5 | API dưới `/api/admin/companies`, quyền `PLATFORM_ADMIN` |

## 5. Các bước thực hiện

### Bước 1. API danh sách và chi tiết

- `GET /api/admin/companies?q=&page=`: tên pháp lý, mã số thuế, ngày kích hoạt, trạng thái; tìm theo tên hoặc mã số thuế.
- `GET /api/admin/companies/{id}`: thông tin, danh sách Admin, hợp đồng chưa kết thúc, lịch sử khóa và mở khóa (từ `company_lock_log`).

### Bước 2. API khóa `POST /api/admin/companies/{id}/lock`

Trong một giao dịch:

1. Thiếu lý do: câu 6.1 "Vui lòng nhập lý do khóa."
2. Còn hợp đồng chưa kết thúc: câu 6.2.
3. Doanh nghiệp sang `DISABLED`.
4. `revokeCompany`.
5. `InvitationService.cancelPendingByCompany` (UC-13 bước 5).
6. Ghi `company_lock_log` (`DISABLED`, thời điểm, lý do, quản trị hiện tại).
7. Email kèm lý do cho mọi Admin (kể cả Admin vừa bị khóa, vì gửi qua email).
8. Câu "Đã khóa doanh nghiệp <tên>."

### Bước 3. API mở khóa `POST /api/admin/companies/{id}/unlock`

1. Thiếu lý do: câu 3a.2.1 "Vui lòng nhập lý do mở khóa."
2. Mã số thuế đã thuộc doanh nghiệp khác đang hoạt động: câu 3a.2.2.
3. Doanh nghiệp sang `ACTIVE`; ghi log (`ACTIVE`); email cho mọi Admin; câu "Đã mở khóa doanh nghiệp <tên>."

Lời mời đã hủy khi khóa không được khôi phục (BR-42.5).

### Bước 4. Frontend (bố cục quản trị)

Trang "Doanh nghiệp": ô tìm, bảng; trang chi tiết: thông tin, danh sách Admin, hợp đồng chưa kết thúc, bảng lịch sử khóa; nút "Khóa doanh nghiệp" hoặc "Mở khóa" với hộp nhập lý do và xác nhận.

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Khóa không lý do | Câu 6.1 |
| Khóa khi còn hợp đồng `ACTIVE` | Câu 6.2 nêu số hợp đồng |
| Khóa doanh nghiệp có nhân viên đang đăng nhập | Yêu cầu kế tiếp nhận 401; đăng nhập lại nhận câu 4.5 của UC-03 |
| Lời mời `VIEWED` của doanh nghiệp | Sang `CANCELLED`; nhà cung cấp mở thì thấy câu 6.1 của UC-14 |
| Lịch sử | Có dòng `DISABLED` với người thực hiện là quản trị |
| Sau khi khóa, bên khác đăng ký cùng mã số thuế (UC-01) | Đăng ký được |
| Mở khóa doanh nghiệp cũ khi mã số thuế đã có doanh nghiệp mới | Câu 3a.2.2 |
| Mở khóa | Tài khoản `ACTIVE` đăng nhập lại được; tài khoản `DISABLED` từ trước vẫn không |
| Tài khoản không phải quản trị gọi API | 403 |

## 7. Tài liệu liên quan

- `docs/dev-guides/0-4-xac-thuc-phan-quyen.md`, `uc-13-gui-loi-moi.md`, `uc-03-dang-nhap.md`
- `design/class/giai-thich-class-diagram.md` (`CompanyLockLog`, quan hệ "performs")
- BR-42.1 đến BR-42.8; Q-61, Q-64, Q-71, Q-73, Q-75; G-26
