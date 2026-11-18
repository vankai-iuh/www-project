# UC-38 Xác nhận nhận hàng

> Giai đoạn 6, module `order`, mức Must. Cần có trước: UC-37. Phần tạo bảng kê chu kỳ Ngày cần UC-22. Đặc tả: UC-38.

## 1. Mục tiêu

Admin doanh nghiệp xác nhận số suất thực nhận của một đơn đã giao, làm căn cứ tính tiền; đơn chuyển `COMPLETED` và có giá trị đơn. Xử lý được trường hợp người giao hàng quên bấm Đã giao.

## 2. Tổng quan

| Trạng thái đơn lúc xác nhận | Xử lý |
|---|---|
| `DELIVERED` | Ô số thực nhận mặc định bằng số giao |
| `DELIVERING` (người giao hàng quên bấm Đã giao, luồng 1a) | Ghi giờ giao thực tế bằng thời điểm xác nhận, đánh dấu "Giờ giao do doanh nghiệp ghi" (`delivered_time_by_company`), số giao bằng số suất của đơn (BR-38.2) |
| `COMPLETED` do nhà cung cấp đánh dấu | Câu 2.1, không xác nhận được nữa |

Giá trị đơn = tổng trên các dòng suất của (số chấp nhận nhân đơn giá đã lưu khi chốt) (BR-38.4).

Chu kỳ Ngày: tạo bảng kê của đơn ngay khi `COMPLETED`, hiện số tiền cần thanh toán (BR-38.6, 5a.1).

## 3. Các vấn đề cần giải quyết

1. **Kiểm số nhận** từng dòng suất: không vượt số giao (câu 4.1); nhỏ hơn thì có lý do (câu 4.2).
2. **Hai bên thao tác cùng lúc:** nhà cung cấp đánh dấu hoàn thành, hoặc bấm Đã giao, trong khi Admin đang nhập.
3. **Hai Admin cùng xác nhận** (NFR-14).
4. **Lưu người và thời điểm xác nhận**: mô hình `Order` chưa có hai cột này.
5. **Tiền**: dùng kiểu chính xác, không dùng số thực.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Kiểm từng dòng ở service, câu thông báo chỉ đúng dòng |
| 2, 3 | `@Version` trên `meal_order` và điều kiện trạng thái `DELIVERED` hoặc `DELIVERING`; đã `COMPLETED` thì câu 2.1 |
| 4 | Thêm `acceptedBy`, `acceptedAt` vào `Order` qua `domain_model.py` (nguồn UC-38 bước 4) |
| 5 | `BigDecimal`, cột `numeric(12,0)` |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

`meal_order`: người xác nhận, thời điểm xác nhận; giá trị đơn (lưu khi `COMPLETED` để bảng kê đọc nhanh, nguồn BR-38.4) nếu nhóm chọn lưu thay vì tính lại.

### Bước 2. API xem

`GET /api/order/orders/{id}/receipt`: dòng suất (gói, phần, số đặt, số giao, ô số nhận mặc định), giờ giao thực tế, cờ giờ do doanh nghiệp ghi. Đơn `DELIVERING`: số giao hiển thị bằng số đặt.

### Bước 3. API xác nhận `POST /api/order/orders/{id}/accept`

Nhận danh sách (dòng suất, số nhận, lý do). Trong một giao dịch:

1. Đơn thuộc doanh nghiệp (0.5). Đã `COMPLETED`: câu 2.1. Không phải `DELIVERED`, `DELIVERING`: 409.
2. Nếu `DELIVERING`: `delivered_at = now`, `delivered_time_by_company = true`, `delivered_qty = ordered_qty` mọi dòng suất.
3. Kiểm từng dòng: số nhận lớn hơn số giao: câu 4.1; nhỏ hơn mà không lý do: câu 4.2.
4. Lưu `accepted_qty`, lý do; người, thời điểm xác nhận; tính và lưu giá trị đơn; sang `COMPLETED`.
5. Thông báo nhà cung cấp: "Doanh nghiệp đã xác nhận nhận <số suất> suất của đơn <loại bữa> <ngày>."
6. Chu kỳ Ngày: gọi `StatementService.createForDailyOrder(order)` (UC-22), trả số tiền cần thanh toán.

### Bước 4. Frontend

Trang đơn phía doanh nghiệp: bảng dòng suất với ô nhập số nhận (mặc định số giao), ô lý do hiện khi giảm; nút "Xác nhận nhận hàng". Sau xác nhận với chu kỳ Ngày: khung số tiền cần thanh toán và liên kết tới bảng kê.

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Đơn `DELIVERED`, nhận đủ | `COMPLETED`; giá trị đơn đúng (ví dụ 47 suất nhân 35.000 cộng 12 suất nhân 30.000) |
| Số nhận lớn hơn số giao | Câu 4.1 |
| Nhận thiếu không lý do | Câu 4.2 |
| Đơn `DELIVERING` | Có giờ giao do doanh nghiệp ghi; số giao bằng số đặt |
| Nhà cung cấp đã đánh dấu hoàn thành | Câu 2.1 |
| Hai Admin xác nhận song song | Một thành công |
| Chu kỳ Ngày | Có bảng kê của đơn ngay sau khi xác nhận |
| Doanh nghiệp B xác nhận đơn của A | 404 |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-37-giao-hang.md`, `uc-22-bang-ke-thanh-toan.md`, `uc-34-chot-don.md` (dòng suất)
- BR-38.1 đến BR-38.6; Q-14, Q-17, Q-54, Q-81; NFR-14
