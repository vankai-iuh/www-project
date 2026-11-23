# UC-14 Phản hồi lời mời hợp tác

> Ghi chú 20/11/2026: bản tham khảo đợt 4 dùng đường dẫn API theo `design/ui/dot-4-hop-tac-nhan-vien.md` mục 9 (`/api/company/**`, `/api/supplier/**`, `/api/public/**`), khác các đường dẫn bên dưới; hướng dẫn này sẽ viết lại theo mã sau khi xong hết tính năng.

> Giai đoạn 2, module `supplier`, mức Must. Cần có trước: UC-13. Đặc tả: UC-14.

## 1. Mục tiêu

Nhà cung cấp xem danh sách lời mời, mở chi tiết (lời mời chuyển `VIEWED`), rồi chấp nhận (tạo quan hệ hợp tác `ACTIVE`, mở bước gửi bảng giá) hoặc từ chối kèm lý do. Doanh nghiệp nhận thông báo kết quả.

## 2. Tổng quan

| Thao tác | Trạng thái lời mời | Việc kèm theo |
|---|---|---|
| Mở lần đầu | `SENT` sang `VIEWED` (BR-14.1) | |
| Chấp nhận | `SENT` hoặc `VIEWED` sang `ACCEPTED` | Tạo `partnership` `ACTIVE`, `startedAt = now` (BR-14.2); thông báo Admin doanh nghiệp |
| Từ chối | `SENT` hoặc `VIEWED` sang `DECLINED` | Lý do bắt buộc, gửi cho doanh nghiệp (BR-14.3) |

Quan hệ hợp tác là điều kiện để nhà cung cấp gửi bảng giá và hợp đồng. Một cặp có thể có nhiều quan hệ theo thời gian (hợp tác lại sau khi kết thúc, Q-66), nên mỗi lần chấp nhận tạo một `partnership` mới.

## 3. Các vấn đề cần giải quyết

1. **Doanh nghiệp hủy đúng lúc nhà cung cấp chấp nhận** (ngoại lệ 6.1): nhà cung cấp phải nhận câu "Lời mời đã bị hủy.", không được tạo quan hệ.
2. **Chấp nhận phải tạo quan hệ trong cùng giao dịch** với đổi trạng thái lời mời, để không có lời mời `ACCEPTED` mà thiếu quan hệ.
3. **Không tạo hai quan hệ `ACTIVE` cho một cặp.** Trường hợp hiếm: hai lời mời cùng cặp không thể cùng chờ (BR-13.2), nhưng nên có chốt chặn ở cơ sở dữ liệu.
4. **Đánh dấu `VIEWED` chỉ lần đầu** và chỉ khi người mở là nhà cung cấp nhận lời mời.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | `@Version` và điều kiện trạng thái `SENT`, `VIEWED`; trạng thái đã là `CANCELLED` thì trả câu 6.1; xung đột phiên bản thì đọc lại và trả câu phù hợp |
| 2 | Một phương thức service `@Transactional` làm cả hai việc |
| 3 | Chỉ mục duy nhất có điều kiện `partnership (company_id, supplier_id) WHERE status = 'ACTIVE'` |
| 4 | Trong API chi tiết: nếu `SENT` thì chuyển `VIEWED` |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

Migration: chỉ mục duy nhất có điều kiện cho `partnership`; lý do từ chối trên `invitation` nếu chưa có cột (kiểm ERD: hiện có `message`, chưa có cột lý do từ chối; bổ sung qua `domain_model.py`).

### Bước 2. API danh sách `GET /api/supplier/invitations/received`

Lời mời gửi tới nhà cung cấp hiện tại: doanh nghiệp, ngày gửi, trạng thái; mới nhất trên cùng.

### Bước 3. API chi tiết `GET /api/supplier/invitations/{id}`

Thuộc nhà cung cấp hiện tại (0.5). Trả thông tin doanh nghiệp, người liên hệ, yêu cầu kèm theo, lời nhắn. Nếu `SENT` thì chuyển `VIEWED` (giao dịch ghi).

### Bước 4. API chấp nhận `POST /api/supplier/invitations/{id}/accept`

Trong một giao dịch:

1. Đọc lời mời thuộc nhà cung cấp. `CANCELLED`: câu 6.1. Không phải `SENT`, `VIEWED`: 409.
2. Chuyển `ACCEPTED`.
3. Tạo `partnership` (`company_id`, `supplier_id`, `ACTIVE`, `started_at = now`).
4. Thông báo Admin doanh nghiệp (sự kiện "NCC chấp nhận hoặc từ chối lời mời").
5. Trả id quan hệ để frontend hiện nút "Gửi bảng giá" (UC-16).

### Bước 5. API từ chối `POST /api/supplier/invitations/{id}/decline`

Lý do bắt buộc (câu 5a.2.1 "Vui lòng nhập lý do từ chối."). Kiểm trạng thái như bước 4; chuyển `DECLINED`, lưu lý do, thông báo doanh nghiệp kèm lý do.

### Bước 6. Frontend

- Trang "Lời mời hợp tác" của nhà cung cấp: bảng có nhãn trạng thái, số lời mời mới ở menu.
- Trang chi tiết: thông tin, hai nút "Chấp nhận" (hộp xác nhận) và "Từ chối" (hộp nhập lý do); sau khi chấp nhận hiện nút "Gửi bảng giá".
- Phía doanh nghiệp, trang "Lời mời đã gửi" (UC-13) hiện trạng thái mới và lý do từ chối.

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Mở lời mời `SENT` | Chuyển `VIEWED`; mở lần hai không đổi |
| Chấp nhận | `ACCEPTED`; có `partnership` `ACTIVE`; doanh nghiệp nhận thông báo |
| Từ chối không lý do | Câu 5a.2.1 |
| Doanh nghiệp hủy rồi nhà cung cấp chấp nhận | Câu 6.1; không có quan hệ |
| Hủy và chấp nhận song song | Chỉ một thành công; nếu chấp nhận thắng thì hủy nhận 409 |
| Nhà cung cấp G mở lời mời gửi cho F | 404 |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-13-gui-loi-moi.md`, `uc-16-lap-bang-gia.md`
- BR-14.1 đến BR-14.4; Q-08, Q-27, Q-66
