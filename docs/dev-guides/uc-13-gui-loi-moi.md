# UC-13 Gửi lời mời hợp tác

> Ghi chú 20/11/2026: bản tham khảo đợt 4 dùng đường dẫn API theo `design/ui/dot-4-hop-tac-nhan-vien.md` mục 9 (`/api/company/**`, `/api/supplier/**`, `/api/public/**`), khác các đường dẫn bên dưới; hướng dẫn này sẽ viết lại theo mã sau khi xong hết tính năng.

> Giai đoạn 2, module `supplier`, mức Must. Cần có trước: UC-12 (trang hồ sơ), 0.2 (ràng buộc `ux_invitation_pending`), 0.6. Đặc tả: UC-13.

## 1. Mục tiêu

Admin doanh nghiệp gửi một lời mời liên hệ ngắn tới nhà cung cấp đã xác minh ngay trên trang hồ sơ; nhà cung cấp nhận thông báo; Admin hủy được lời mời khi nhà cung cấp chưa phản hồi. Mỗi cặp chỉ có một lời mời đang chờ, kể cả khi hai yêu cầu gửi cùng lúc.

## 2. Tổng quan

Lời mời là một biểu mẫu liên hệ (BR-13.1); trao đổi chi tiết diễn ra ngoài hệ thống. Trạng thái của lời mời: `SENT`, `VIEWED`, `ACCEPTED`, `DECLINED`, `CANCELLED`. UC này tạo `SENT` và chuyển sang `CANCELLED`; UC-14 làm các chuyển còn lại.

Điều kiện gửi (bước 2): nhà cung cấp `VERIFIED` (BR-13.4); chưa có lời mời đang chờ (`SENT`, `VIEWED`) giữa hai bên (BR-13.2); hai bên không có quan hệ hợp tác `ACTIVE` (BR-13.3).

## 3. Các vấn đề cần giải quyết

1. **Hai Admin của cùng doanh nghiệp bấm gửi cùng lúc:** cả hai kiểm "chưa có lời mời đang chờ" đều đúng, cả hai cùng lưu (BR-13.2, NFR-07).
2. **Kiểm điều kiện hai lần:** khi mở biểu mẫu (để báo sớm, bước 2) và khi lưu (vì trạng thái có thể đổi trong lúc nhập).
3. **Điền sẵn** thông tin doanh nghiệp từ hồ sơ và người liên hệ từ tài khoản đang đăng nhập.
4. **Câu 2.1 kèm liên kết** tới lời mời đang chờ.
5. **Hủy** chỉ khi `SENT` hoặc `VIEWED`, đồng thời có thể nhà cung cấp đang chấp nhận.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Chỉ mục duy nhất có điều kiện `ux_invitation_pending` (0.2); lỗi vi phạm đổi thành câu 2.1 qua bảng ràng buộc của 0.3 |
| 2 | Hai API: `GET .../invitation-eligibility` (kiểm trước, trả dữ liệu điền sẵn) và `POST` (kiểm lại rồi lưu) |
| 3 | API kiểm trước trả kèm thông tin điền sẵn |
| 4 | Phản hồi lỗi 2.1 có thêm thuộc tính `invitationId` trong `ProblemDetail` |
| 5 | `@Version` trên `invitation`; chuyển trạng thái kèm điều kiện trạng thái hiện tại; đến sau thì 409 |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

Cột `version` cho `invitation`. Cột thời điểm gửi nếu chưa có (để hiển thị "ngày gửi" ở UC-14). Ràng buộc `ux_invitation_pending` đã có từ 0.2.

### Bước 2. API kiểm trước `GET /api/supplier/suppliers/{supplierId}/invitation-eligibility`

Kiểm theo thứ tự, trả lỗi đầu tiên gặp:

1. Nhà cung cấp không `VERIFIED` hoặc không tồn tại: 404.
2. Có lời mời `SENT`, `VIEWED` giữa doanh nghiệp và nhà cung cấp: 409 câu 2.1 "Đã có lời mời đang chờ giữa hai bên." kèm `invitationId`.
3. Có `partnership` `ACTIVE`: 409 câu 2.2 "Doanh nghiệp đang hợp tác với nhà cung cấp này."
4. Hợp lệ: trả thông tin doanh nghiệp (tên, địa chỉ, quy mô) và người liên hệ (họ tên, số điện thoại, email của tài khoản).

### Bước 3. API gửi `POST /api/supplier/invitations`

DTO: `supplierId`, người liên hệ (họ tên, số điện thoại, email: thiếu thì câu 4.1), `requestSampleMenu`, `requestPriceList`, lời nhắn.

Trong một giao dịch: kiểm lại bước 2; lưu `invitation` `SENT` với `company_id` của người dùng hiện tại; thông báo nhà cung cấp (sự kiện "Lời mời hợp tác mới"). Bắt vi phạm `ux_invitation_pending`: trả câu 2.1. Trả câu "Đã gửi lời mời hợp tác tới <tên NCC>."

Yêu cầu kèm theo chỉ lưu và hiển thị, không tạo việc cần làm (BR-13.8).

### Bước 4. API danh sách và hủy

- `GET /api/supplier/invitations/sent`: lời mời của doanh nghiệp, mới nhất trên cùng.
- `POST /api/supplier/invitations/{id}/cancel`: lời mời thuộc doanh nghiệp (0.5); trạng thái phải `SENT` hoặc `VIEWED`, không thì 409; chuyển `CANCELLED`; thông báo nhà cung cấp.

### Bước 5. Hàm cho UC-42

`cancelPendingByCompany(companyId)`: chuyển mọi lời mời `SENT`, `VIEWED` của doanh nghiệp sang `CANCELLED` (BR-13.7). Đặt ở service này để UC-42 gọi.

### Bước 6. Frontend

- Trên hồ sơ nhà cung cấp, nút "Gửi lời mời hợp tác" gọi API kiểm trước; lỗi 2.1 hiện câu kèm liên kết tới lời mời; hợp lệ thì mở biểu mẫu điền sẵn.
- Trang "Lời mời đã gửi": bảng nhà cung cấp, ngày gửi, trạng thái; nút "Hủy" (hộp xác nhận) ở dòng `SENT`, `VIEWED`.

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Gửi hợp lệ | `SENT`; nhà cung cấp nhận email và thông báo |
| Gửi lần hai khi lần một còn `VIEWED` | Câu 2.1 kèm `invitationId` |
| Hai yêu cầu gửi song song | Một thành công, một nhận câu 2.1 |
| Đang có quan hệ `ACTIVE` | Câu 2.2 |
| Quan hệ đã `ENDED` | Gửi được (BR-13.3) |
| Nhà cung cấp chưa xác minh | 404 |
| Thiếu email người liên hệ | Câu 4.1 |
| Hủy lời mời đã `ACCEPTED` | 409 |
| Doanh nghiệp B hủy lời mời của A | 404 |

## 7. Tài liệu liên quan

- `docs/dev-guides/0-2-co-so-du-lieu.md` (chỉ mục có điều kiện), `0-3-khuon-ma-backend.md` (đổi lỗi ràng buộc thành câu nghiệp vụ)
- BR-13.1 đến BR-13.8; Q-05, Q-27, Q-49, Q-61, Q-66, Q-73; NFR-07
