# UC-19 Xác nhận hợp đồng

> Giai đoạn 4, module `contract`, mức Must. Cần có trước: UC-18, 0.7 (tác vụ 00:00), 0.8 (bản scan). Đặc tả: UC-19.

## 1. Mục tiêu

Admin doanh nghiệp xem hợp đồng nhà cung cấp đã gửi, tải lên bản scan đã ký (tùy chọn) và xác nhận để hợp đồng có hiệu lực trên hệ thống, hoặc từ chối kèm lý do. Hợp đồng tự chuyển hiệu lực lúc 00:00 ngày bắt đầu.

## 2. Tổng quan

| Thao tác | Điều kiện | Kết quả |
|---|---|---|
| Xác nhận, ngày bắt đầu ở tương lai | Hợp đồng `SENT`, chưa quá ngày kết thúc | `CONFIRMED`; nhà cung cấp thiết lập được khung thực đơn ngay (BR-19.4) |
| Xác nhận, ngày bắt đầu là hôm nay hoặc đã qua | Như trên | `ACTIVE` ngay, thông báo hai bên (5a.1) |
| Từ chối | Hợp đồng `SENT`, có lý do | `REJECTED`; nhà cung cấp sửa và gửi lại (UC-18 luồng 1a) |
| Tác vụ 00:00 | Hợp đồng `CONFIRMED` có ngày bắt đầu là hôm nay | `ACTIVE`, thông báo hai bên (BR-19.3) |

Từ `CONFIRMED`, các UC chuẩn bị vận hành (UC-26 đến UC-29) mở cho hợp đồng; đặt món chỉ phát sinh cho ngày trong thời hạn.

## 3. Các vấn đề cần giải quyết

1. **Nhà cung cấp thu hồi, hủy, hoặc Admin khác phản hồi** trước (ngoại lệ 3.1).
2. **Hợp đồng đã quá ngày kết thúc** không xác nhận được (BR-19.8, câu 4.2).
3. **Bản scan tùy chọn** PDF, JPG, PNG, tối đa 5 MB (BR-19.2, câu 4.1).
4. **Chuyển trạng thái theo lịch** idempotent, chạy bù, đúng thứ tự trong tác vụ chuyển ngày (bước đầu tiên, NFR-06).
5. **Hợp đồng kế tiếp** xác nhận được khi hợp đồng cũ còn hiệu lực (BR-19.6): không có ràng buộc nào chặn, nhờ UC-18 đã bảo đảm thời hạn không giao nhau.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | `@Version` và điều kiện trạng thái `SENT`; không còn `SENT` thì câu 3.1 |
| 2 | So `end_date` với `LocalDate.now(clock)` |
| 3 | `FileStorage.save` với PDF, JPG, PNG; lưu file trước khi đổi trạng thái, trong cùng xử lý |
| 4 | Bước "chuyển trạng thái hợp đồng" trong tác vụ chuyển ngày, `runOnce` theo `contract:<id>` và ngày |
| 5 | Không cần xử lý thêm |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

`contract`: người xác nhận, thời điểm xác nhận, khóa file bản scan và tên gốc, lý do từ chối (bổ sung các cột còn thiếu qua `domain_model.py`).

### Bước 2. API xem

- `GET /api/contract/contracts?status=`: danh sách hợp đồng của doanh nghiệp.
- `GET /api/contract/contracts/{id}`: Phần A, Phần B, trạng thái; `GET /api/contract/contracts/{id}/sent-pdf`: tải PDF đã gửi.

### Bước 3. API xác nhận `POST /api/contract/contracts/{id}/confirm`

Nhận `multipart/form-data` với file scan tùy chọn. Thứ tự:

1. Không còn `SENT`: câu 3.1 "Hợp đồng không còn chờ xác nhận."
2. Ngày kết thúc đã qua: câu 4.2.
3. Có file: kiểm và lưu (câu 4.1 nếu sai).
4. Lưu người, thời điểm xác nhận.
5. Ngày bắt đầu ở tương lai: `CONFIRMED`, thông báo nhà cung cấp kèm câu "Bạn có thể thiết lập khung thực đơn ngay."; câu "Hợp đồng <số> đã được xác nhận, hiệu lực từ <ngày bắt đầu>."
6. Ngày bắt đầu là hôm nay hoặc đã qua: `ACTIVE`, thông báo hai bên (sự kiện "Hợp đồng chuyển Hiệu lực").

### Bước 4. API từ chối `POST /api/contract/contracts/{id}/reject`

Lý do bắt buộc (câu 3a.2.1); kiểm `SENT`; chuyển `REJECTED`; gửi lý do cho nhà cung cấp.

### Bước 5. Bước trong tác vụ chuyển ngày

Bước đầu tiên của tác vụ 00:00: mọi hợp đồng `CONFIRMED` có ngày bắt đầu không sau hôm nay chuyển `ACTIVE`, thông báo hai bên. Các chuyển khác của bước này (`ACTIVE`, `TERMINATING` sang `EXPIRED`, `TERMINATED`) do UC-21 thêm vào cùng bước.

### Bước 6. Hàm dùng chung cho các UC sau

`ContractRules`:

- `isSetupOpen(contract)`: trạng thái `CONFIRMED`, `ACTIVE` hoặc `TERMINATING` (BR-19.4), dùng ở UC-26 đến UC-29.
- `coversServiceDate(contract, date)`: ngày nằm trong thời hạn (đến ngày kết thúc hoặc ngày chấm dứt), dùng ở UC-29, UC-32, UC-34.

### Bước 7. Frontend

Trang hợp đồng phía doanh nghiệp: Phần A dạng thông tin có nhóm, Phần B dạng văn bản, nút tải PDF; ô tải bản scan; nút "Xác nhận hợp đồng", "Từ chối".

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Xác nhận, ngày bắt đầu sau 7 ngày | `CONFIRMED`; nhà cung cấp tạo được ca (UC-26) |
| Xác nhận, ngày bắt đầu hôm nay | `ACTIVE` ngay, hai bên nhận thông báo |
| Tác vụ 00:00 ở ngày bắt đầu, chạy hai lần | `ACTIVE`, một thông báo |
| Hợp đồng đã quá ngày kết thúc | Câu 4.2 |
| File scan 6 MB | Câu 4.1 |
| Nhà cung cấp thu hồi trước khi Admin bấm | Câu 3.1 |
| Từ chối không lý do | Câu 3a.2.1 |
| Doanh nghiệp B xem hợp đồng của A | 404 |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-18-tao-hop-dong.md`, `uc-21-ket-thuc-hop-dong.md`, `0-7-tac-vu-theo-lich.md`
- BR-19.1 đến BR-19.8; Q-09, Q-10, Q-67, Q-68; NFR-06, NFR-14
