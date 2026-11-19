# UC-22 Đối soát bảng kê và ghi nhận thanh toán

> Giai đoạn 7, module `payment`, mức Must. Cần có trước: UC-38 (đơn `COMPLETED`, giá trị đơn), 0.7 (tác vụ 00:00). Đặc tả: UC-22.

## 1. Mục tiêu

Hệ thống tự tổng hợp các đơn đã hoàn thành của mỗi kỳ thanh toán thành bảng kê, gửi cho hai bên; doanh nghiệp tạo phiếu thanh toán từ bảng kê, nhà cung cấp xác nhận phiếu khi nhận tiền (trả nhiều lần, hủy lần thu ghi nhầm); hệ thống theo dõi quá hạn và nhắc; hai bên xem sổ đối soát theo khoảng ngày. Việc trả tiền diễn ra ngoài hệ thống (BR-22.6).

## 2. Tổng quan

Thời điểm tạo bảng kê theo chu kỳ của hợp đồng (BR-22.1):

| Chu kỳ | Kỳ | Tạo lúc | Hạn thanh toán (BR-22.5) |
|---|---|---|---|
| Ngày | Một đơn | Khi đơn chuyển `COMPLETED` (UC-37, UC-38) | Trả khi nhận hàng |
| Tuần | Thứ Hai đến Chủ Nhật | 00:00 Thứ Ba tuần sau | Ngày cuối kỳ cộng số ngày theo hợp đồng |
| Tháng | Tháng dương lịch | 00:00 ngày 2 tháng sau | Như trên |
| Quý | Quý | 00:00 ngày 2 của quý sau | Như trên |

Kỳ đầu và kỳ cuối cắt theo ngày bắt đầu và ngày phục vụ cuối (BR-22.3). Kỳ không có đơn thì không tạo (BR-22.9). Đơn chưa hoàn thành khi tạo bảng kê thì vào kỳ sau, ghi chú "đơn chuyển kỳ" (BR-22.2). Hợp đồng đã kết thúc: bảng kê cuối đúng lịch; đơn hoàn thành sau đó vào một bảng kê bổ sung nhãn "Trễ" (BR-22.10, Q-70).

Trạng thái bảng kê: `UNPAID`, `PARTIALLY_PAID`, `PAID`; cờ riêng `overdue`. Lần thu (phiếu thanh toán): `PENDING`, `RECORDED`, `VOIDED` (Q-87).

## 3. Các vấn đề cần giải quyết

1. **Xác định kỳ vừa kết thúc** cho từng hợp đồng theo chu kỳ, kể cả kỳ đầu, kỳ cuối bị cắt.
2. **Mỗi đơn chỉ vào đúng một bảng kê**, kể cả đơn chuyển kỳ và đơn trễ.
3. **Không tạo trùng** khi tác vụ chạy lại; chạy bù khi lỡ ngày.
4. **Thu nhiều lần qua phiếu**: mỗi bảng kê tối đa một phiếu `PENDING` (BR-22.14); số tiền xác nhận không vượt số còn phải thu (BR-22.7); hai yêu cầu cùng lúc không tạo hai phiếu chờ, không xác nhận vượt.
5. **Hủy lần thu** và tính lại trạng thái (BR-22.11).
6. **Quá hạn và nhắc** ngày đầu quá hạn, sau đó mỗi 7 ngày (BR-22.8).
7. **Chu kỳ Ngày** tạo ngay khi đơn hoàn thành và phiếu giao nhận chờ thanh toán (BR-37.7).
8. **Bảng kê đã tạo không sửa** (BR-22.4).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Hàm thuần `periodEnding(cycle, date)` trả kỳ kết thúc trước ngày tạo; cắt bằng `max(start, contract.start)`, `min(end, lastServiceDate)` |
| 2 | Đơn có cột `statement_id`; bảng kê gom mọi đơn `COMPLETED` của hợp đồng có ngày phục vụ không sau cuối kỳ và chưa có `statement_id` (tự nhiên gom được đơn chuyển kỳ) |
| 3 | `runOnce("create-statement", ngày tạo, "contract:<id>")`; ràng buộc duy nhất `(contract_id, period_start, period_end, late_supplement)` |
| 4 | Khóa bản ghi bảng kê khi tạo và xác nhận phiếu; chỉ mục duy nhất một phần `UNIQUE (statement_id) WHERE status = 'PENDING'`; tính số đã thu từ các lần thu `RECORDED` |
| 5 | Hàm `recalculate(statement)` dùng chung cho ghi nhận và hủy |
| 6 | Cột ngày nhắc gần nhất; bước "đánh dấu quá hạn và nhắc" trong tác vụ 00:00 (NFR-06 (1), sau bước tạo bảng kê) |
| 7 | `createForDailyOrder(order)` gọi từ UC-37, UC-38 khi đơn `COMPLETED` |
| 8 | Không có API sửa bảng kê; tổng tiền tính một lần khi tạo |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

- `statement`: kỳ, tổng tiền, hạn, trạng thái, `overdue`, `late_supplement` đã có; thêm ngày nhắc gần nhất, khóa file chứng từ của doanh nghiệp (luồng 4a), `version`.
- `meal_order.statement_id` (quan hệ "covers", đã có), ghi chú đơn chuyển kỳ (cột hoặc tính khi hiển thị: ngày phục vụ trước kỳ).
- `payment` (Q-87): `requested_amount` (số tiền của phiếu), `code` (mã phiếu, duy nhất), `amount` và `paid_date` (thực nhận, có giá trị khi `RECORDED`), mã giao dịch, trạng thái `PENDING`, `RECORDED`, `VOIDED`, lý do hủy; `payment_method_id` là phương thức doanh nghiệp chọn, nhà cung cấp đổi thành phương thức thực tế khi xác nhận.
- `payment_method` (Q-87, BR-22.12): loại, ngân hàng, số tài khoản, chủ tài khoản, trạng thái, `supplier_id`. API CRUD cho NCC (luồng 4b); khi đã có `payment` trỏ tới thì không xóa được (chỉ chuyển `INACTIVE`) và không sửa được `bank_name`, `account_no`, `account_holder`; kiểm tra thiếu thông tin tài khoản với loại `BANK_TRANSFER` (ngoại lệ 4b.2.1).

### Bước 2. Tác vụ tạo bảng kê (bước trong tác vụ 00:00)

Với mỗi hợp đồng chu kỳ Tuần, Tháng, Quý có kỳ kết thúc mà hôm nay là ngày tạo của kỳ đó (và chạy bù cho các ngày bị lỡ, 0.7):

1. Tính kỳ (cắt theo hợp đồng).
2. Lấy đơn `COMPLETED` của hợp đồng, ngày phục vụ không sau cuối kỳ, chưa có bảng kê. Không có: bỏ qua (3.1).
3. Tổng tiền là tổng giá trị đơn (UC-38). Hạn là cuối kỳ cộng số ngày của hợp đồng.
4. Tạo `statement` `UNPAID`, gắn đơn; thông báo hai bên (email và trong hệ thống).

Hợp đồng `EXPIRED`, `TERMINATED`: bảng kê cuối tạo lúc 00:00 ngày thứ hai sau ngày phục vụ cuối (luồng 1b), cùng cách.

### Bước 2a. Nhà cung cấp lập bảng kê thủ công (luồng 1e, BR-22.15, Q-88)

- Tách các bước 1 đến 4 của Bước 2 thành hàm `createStatement(contract, period)` dùng chung cho tác vụ và cho thao tác thủ công.
- `GET /api/payment/contracts/{id}/pending-periods` (nhà cung cấp của hợp đồng): các kỳ đã kết thúc có đơn `COMPLETED` chưa có `statement_id`; rỗng thì câu 1e.2.1.
- `POST /api/payment/contracts/{id}/statements` (kèm kỳ): kỳ phải đã kết thúc và nằm trong danh sách trên; gọi `createStatement`; trùng ràng buộc duy nhất `(contract_id, period_start, period_end, late_supplement)` thì câu 1e.4.1 (tác vụ tự động và thao tác thủ công chạy cùng lúc chỉ một bên thành công); ghi nhật ký (NFR-09).

### Bước 3. Bảng kê chu kỳ Ngày và bảng kê "Trễ"

`onOrderCompleted(order)` gọi từ UC-37 (hoàn thành sau 2 giờ) và UC-38:

- Chu kỳ Ngày: tạo bảng kê cho riêng đơn đó; hạn là ngày hoàn thành.
- Hợp đồng đã kết thúc, bảng kê cuối đã tạo, và đây là đơn cuối cùng chưa hoàn thành của hợp đồng: tạo bảng kê `late_supplement = true` gồm các đơn hoàn thành sau bảng kê cuối; hạn là ngày tạo cộng số ngày (1c).

### Bước 4. API xem

- `GET /api/payment/statements?contractId=&status=`: cho hai bên.
- `GET /api/payment/statements/{id}`: chi tiết theo ngày phục vụ và gói (số suất, đơn giá, giá trị), tổng, hạn, đã thu, còn phải thu, các lần thu (4a.2).
- `GET /api/payment/ledger?contractId=&from=&to=`: sổ đối soát theo ngày: số đặt, số giao, số chấp nhận, đơn giá, giá trị, đã thu, còn nợ (4b.2).

### Bước 5. Doanh nghiệp tạo phiếu thanh toán

`POST /api/payment/statements/{id}/payments` (doanh nghiệp, kèm `payment_method_id`): khóa bảng kê; nhà cung cấp không có phương thức `ACTIVE`: câu 5.1; đã có phiếu `PENDING`: câu 7.1; bảng kê `PAID`: câu 7.2; `payment_method_id` phải là phương thức `ACTIVE` của nhà cung cấp của bảng kê; tạo `PENDING` với `requested_amount` bằng số còn phải thu và `code` ngẫu nhiên; trả thông tin trả tiền; thông báo nhà cung cấp.

### Bước 6. Nhà cung cấp xác nhận và hủy lần thu

- `POST /api/payment/payments/{id}/confirm` (nhà cung cấp): khóa bảng kê; phiếu phải `PENDING`; số tiền thực nhận không lớn hơn 0 hoặc vượt số còn phải thu: câu 9.1 kèm số còn phải thu; phương thức thực tế phải là phương thức của nhà cung cấp; chuyển `RECORDED`; `recalculate`; thông báo doanh nghiệp.
- `POST /api/payment/payments/{id}/void`: chỉ với `RECORDED`; lý do bắt buộc (câu 9a.2.1); `VOIDED`; `recalculate`; thông báo; ghi nhật ký (NFR-09); câu "Đã hủy lần thu <số tiền> ngày <ngày thu>."

`recalculate`: đã thu bằng 0 thì `UNPAID`; bằng tổng thì `PAID` và bỏ cờ `overdue`; còn lại `PARTIALLY_PAID`.

### Bước 7. Quá hạn và nhắc

Bước trong tác vụ 00:00: bảng kê chưa `PAID` có hạn trước hôm nay: đặt `overdue = true`; nhắc nếu chưa nhắc lần nào hoặc lần nhắc gần nhất cách hôm nay 7 ngày; ghi ngày nhắc.

### Bước 8. Frontend

- Trang "Bảng kê" cho hai bên: danh sách có nhãn trạng thái, nhãn "Quá hạn", nhãn "Trễ".
- Chi tiết bảng kê: bảng theo ngày và gói; khung số tiền; danh sách lần thu; chọn phương thức và nút "Thanh toán" (doanh nghiệp), thông tin trả tiền của phiếu; "Xác nhận đã thu", "Hủy lần thu" (nhà cung cấp).
- Trang "Sổ đối soát" chọn khoảng ngày.

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Hợp đồng chu kỳ Tháng bắt đầu 12/10; chạy 00:00 02/11 | Kỳ 12/10 tới 31/10; tổng bằng tổng giá trị đơn hoàn thành |
| Chạy lại cùng ngày | Không có bảng kê thứ hai |
| Tác vụ lỗi, nhà cung cấp lập thủ công kỳ tháng 10; tác vụ chạy bù sau đó | Một bảng kê, tổng tiền như bảng kê tự động; tác vụ bỏ qua |
| Lập thủ công kỳ chưa kết thúc; kỳ đã có bảng kê | Bị từ chối; câu 1e.4.1 |
| Kỳ không có đơn | Không tạo |
| Đơn 31/10 hoàn thành ngày 02/11 sau khi tạo bảng kê | Vào bảng kê tháng 11, ghi "đơn chuyển kỳ" |
| Phiếu 11.034.000, xác nhận 5.000.000; phiếu mới 6.034.000, xác nhận đủ | `PARTIALLY_PAID` rồi `PAID` |
| Xác nhận vượt số còn phải thu; xác nhận 0 | Câu 9.1 |
| Nhà cung cấp chưa có phương thức `ACTIVE` | Câu 5.1, không có nút "Thanh toán" |
| Tạo phiếu khi đã có phiếu `PENDING`; hai yêu cầu tạo phiếu cùng lúc | Câu 7.1; chỉ một phiếu được tạo |
| Phiếu chuyển khoản, nhà cung cấp xác nhận với phương thức Tiền mặt | `RECORDED`, phương thức là Tiền mặt |
| Hủy lần thu | `VOIDED`, trạng thái tính lại |
| Hạn 10/11, chưa thu đủ, tác vụ 11/11 | `overdue`, nhắc; nhắc lại 18/11 |
| Chu kỳ Ngày, đơn `COMPLETED` | Có bảng kê ngay; phiếu giao nhận ghi chờ thanh toán |
| Hợp đồng chấm dứt 31/03, đơn 31/03 hoàn thành 03/04 | Bảng kê cuối 02/04; bảng kê "Trễ" 03/04 |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-38-xac-nhan-nhan-hang.md`, `uc-37-giao-hang.md`, `uc-21-ket-thuc-hop-dong.md`, `0-7-tac-vu-theo-lich.md`
- BR-22.1 đến BR-22.11; Q-03, Q-24, Q-36, Q-54, Q-70, Q-82; NFR-03, NFR-06, NFR-09, NFR-14
