# UC-06 Xác minh tài khoản nhà cung cấp

> Giai đoạn 1, module `account`, mức Must. Cần có trước: UC-02 (có lần gửi xác minh), 0.5 (màn hình quản trị), 0.8 (đọc file). Đặc tả: UC-06; Activity: `design/activity/UC-06-xac-minh-tai-khoan-nha-cung-cap.md`.

## 1. Mục tiêu

Quản trị nền tảng xem các nhà cung cấp đang chờ xét, đối chiếu giấy tờ, rồi xác minh (nhà cung cấp hiện trên trang tìm kiếm) hoặc từ chối kèm lý do (nhà cung cấp bổ sung và gửi lại ở UC-11). Mọi lần xử lý được lưu lịch sử: người xử lý, thời điểm, kết quả, lý do (BR-06.4).

## 2. Tổng quan

Hai đối tượng có trạng thái:

| Đối tượng | Trạng thái | Chuyển khi |
|---|---|---|
| Nhà cung cấp (`supplier.status`) | `PENDING_VERIFICATION` sang `VERIFIED` | Quản trị bấm "Xác minh" |
| Lần gửi xác minh (`verification_submission.status`) | `SUBMITTED` hoặc `RESUBMITTED` sang `VERIFIED` (Q-85) hoặc `NEEDS_INFO` | Quản trị xác minh hoặc từ chối |

Mỗi lần nhà cung cấp gửi là một dòng `verification_submission` mới; các dòng cũ là lịch sử. Người xử lý là quan hệ "reviews" từ `PlatformAdminAccount` (cột `user_account_id`, kèm `reviewed_at`).

## 3. Các vấn đề cần giải quyết

1. **Danh sách chờ đúng điều kiện** (BR-06.5): chỉ nhà cung cấp `PENDING_VERIFICATION` có lần gửi gần nhất ở `SUBMITTED` hoặc `RESUBMITTED`, sắp theo ngày của lần gửi gần nhất, cũ nhất lên trước.
2. **Hai quản trị cùng xử lý một lần gửi** (một xác minh, một từ chối cùng lúc).
3. **Người xử lý phải là quản trị nền tảng** (ràng buộc kiểm tay ở `design/database/erd.md`).
4. **Xem file giấy tờ** của tổ chức khác trong khi quy tắc tenant (0.5) chặn đọc chéo.
5. **Từ chối phải có lý do** (BR-06.3, ngoại lệ 5a.2.1).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Một truy vấn lấy lần gửi mới nhất của mỗi nhà cung cấp rồi lọc trạng thái |
| 2 | `@Version` trên `verification_submission`; thêm điều kiện "trạng thái hiện tại là SUBMITTED hoặc RESUBMITTED" khi chuyển. Người xử lý sau nhận 409 |
| 3 | API nằm dưới `/api/admin/…` với `hasRole('PLATFORM_ADMIN')`; service gán người xử lý từ `CurrentUser`, không nhận từ yêu cầu |
| 4 | API tải file riêng dưới `/api/admin/…` (0.5 bước 3) |
| 5 | DTO từ chối có `@NotBlank` với câu "Vui lòng nhập lý do từ chối." |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

Thêm cột `version` cho `verification_submission` (NFR-14). Các cột người xử lý và `reviewed_at` đã có trong ERD.

### Bước 2. API danh sách `GET /api/admin/verifications`

```sql
-- ý tưởng truy vấn: lần gửi mới nhất của mỗi nhà cung cấp
select vs.* from verification_submission vs
join supplier s on s.id = vs.supplier_id
where s.status = 'PENDING_VERIFICATION'
  and vs.submitted_at = (select max(v2.submitted_at) from verification_submission v2 where v2.supplier_id = s.id)
  and vs.status in ('SUBMITTED', 'RESUBMITTED')
order by vs.submitted_at asc
```

Danh sách rỗng: frontend hiện câu 2.1 "Không có nhà cung cấp nào đang chờ xác minh."

### Bước 3. API chi tiết `GET /api/admin/verifications/{supplierId}`

Trả: tên pháp lý, mã số thuế, địa chỉ bếp, người liên hệ, file giấy chứng nhận đăng ký kinh doanh, giấy an toàn thực phẩm nếu có, lịch sử các lần gửi (thời điểm gửi, trạng thái, lý do, người xử lý, thời điểm xử lý). API tải file kèm theo.

### Bước 4. API xác minh `POST /api/admin/verifications/{submissionId}/verify`

Trong một giao dịch:

1. Đọc lần gửi; trạng thái không còn `SUBMITTED`, `RESUBMITTED`: 409.
2. Lần gửi sang `VERIFIED`, ghi người xử lý và `reviewed_at`.
3. Nhà cung cấp sang `VERIFIED`.
4. Thông báo nhà cung cấp: "Tài khoản đã được xác minh và hiện trên trang tìm kiếm."

### Bước 5. API từ chối `POST /api/admin/verifications/{submissionId}/reject`

Nhận lý do (bắt buộc). Lần gửi sang `NEEDS_INFO`, lưu lý do, người xử lý, `reviewed_at`; nhà cung cấp giữ `PENDING_VERIFICATION`; thông báo "Hồ sơ cần bổ sung: <lý do>."

### Bước 6. Frontend (bố cục quản trị)

- Trang danh sách: bảng tên pháp lý, mã số thuế, ngày gửi gần nhất, loại lần gửi (lần đầu hay gửi lại).
- Trang chi tiết: thông tin, nút xem file (mở trong tab mới), bảng lịch sử, hai nút "Xác minh" (có hộp xác nhận) và "Từ chối" (hộp nhập lý do).

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Có hai nhà cung cấp chờ, một gửi lại | Danh sách đúng hai dòng, cũ nhất trên cùng |
| Nhà cung cấp có lần gửi `NEEDS_INFO` chưa gửi lại | Không có trong danh sách |
| Xác minh | Nhà cung cấp và lần gửi cùng `VERIFIED`; có người xử lý, thời điểm; nhà cung cấp nhận thông báo; xuất hiện ở UC-12 |
| Từ chối không lý do | Câu 5a.2.1 |
| Hai quản trị xử lý cùng lúc | Một thành công, một nhận 409 |
| Tài khoản không phải quản trị gọi API | 403 |

## 7. Tài liệu liên quan

- `design/class/giai-thich-class-diagram.md` (quan hệ "reviews"), `design/database/erd.md` (ràng buộc kiểm tay)
- BR-06.1 đến BR-06.5; Q-65, Q-85; NFR-09
