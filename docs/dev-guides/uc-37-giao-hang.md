# UC-37 Giao hàng

> Giai đoạn 6, module `order`, mức Must. Cần có trước: UC-34 (đơn `CLOSED`). Đặc tả: UC-37.

## 1. Mục tiêu

Người giao hàng (dùng tài khoản nhà cung cấp, trên điện thoại) mở phiếu giao nhận, bấm Xuất giao khi xe rời bếp, ghi số giao và bấm Đã giao tại điểm nhận; nhà cung cấp đánh dấu Hoàn thành khi doanh nghiệp quên xác nhận quá 2 giờ.

## 2. Tổng quan

Vòng đời đơn trong UC này:

| Từ | Thao tác | Sang | Ghi |
|---|---|---|---|
| `CLOSED` | Xuất giao | `DELIVERING` | Giờ xuất giao; báo doanh nghiệp "Đơn <loại bữa> <ngày> đang được giao." |
| `DELIVERING` | Đã giao | `DELIVERED` | Số giao theo gói và phần (mặc định bằng số suất, chỉ được giảm, giảm thì ghi lý do); giờ giao thực tế; báo doanh nghiệp xác nhận (UC-38) |
| `DELIVERED` | Đánh dấu hoàn thành (sau 2 giờ từ giờ giao) | `COMPLETED` | Số chấp nhận bằng số giao; báo doanh nghiệp |

Phiếu giao nhận là cách xem đơn dành cho giao hàng (BR-37.1): số suất theo gói và phần, bản sao địa chỉ, người nhận, ghi chú giao hàng.

Chu kỳ Ngày: sau khi doanh nghiệp xác nhận, phiếu ghi "Chờ doanh nghiệp thanh toán trước khi bàn giao" cho tới khi doanh nghiệp tạo phiếu thanh toán và nhà cung cấp xác nhận đã thu (BR-37.7, UC-22).

## 3. Các vấn đề cần giải quyết

1. **Chuyển trạng thái đúng thứ tự** và đồng thời với doanh nghiệp: doanh nghiệp có thể xác nhận khi đơn còn `DELIVERING` (UC-38 luồng 1a); nhà cung cấp bấm Đã giao sau đó phải nhận câu 6.2.
2. **Kiểm số giao** từng dòng suất: không lớn hơn số đặt; nhỏ hơn thì có lý do (câu 6.1).
3. **Mốc 2 giờ** theo giờ server (câu 3a.2.1 nêu giờ được phép).
4. **Thiếu cột:** giờ xuất giao chưa có trong mô hình (`Order` có `deliveredAt`, `deliveredTimeByCompany`).
5. **Nhắc đơn còn treo sau ngày phục vụ** (BR-37.9) là bước trong tác vụ 00:00 (NFR-06 (1)).
6. **Màn hình điện thoại** (BR-37.6).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | `@Version` trên `meal_order` và điều kiện trạng thái; trạng thái đã `COMPLETED` do doanh nghiệp xác nhận thì câu 6.2 |
| 2 | Kiểm từng dòng suất; lý do lưu ở `shortage_reason` của dòng |
| 3 | `now >= delivered_at + 2 giờ` |
| 4 | Thêm `dispatchedAt` vào `Order` trong `domain_model.py` (nguồn UC-37 bước 4) |
| 5 | Một bước "nhắc đơn treo" trong tác vụ chuyển ngày, cùng bước nhắc bảng kê quá hạn |
| 6 | Trang riêng bố cục một cột, nút lớn |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

`meal_order`: `dispatched_at`, `version`; các cột khác đã có.

### Bước 2. API

- `GET /api/order/delivery-slips/today`: đơn của nhà cung cấp có ngày phục vụ hôm nay, trạng thái `CLOSED`, `DELIVERING`, `DELIVERED` (BR-37.8): doanh nghiệp, địa chỉ giao, giờ giao dự kiến, số suất, trạng thái.
- `GET /api/order/delivery-slips/{orderId}`: phiếu đầy đủ; thêm cờ "chờ thanh toán trước khi bàn giao" khi chu kỳ Ngày, đơn `COMPLETED`, bảng kê chưa thu đủ.
- `POST /api/order/orders/{id}/dispatch`: chỉ `CLOSED`; sang `DELIVERING`, ghi `dispatched_at`, thông báo.
- `POST /api/order/orders/{id}/deliver`: nhận danh sách (dòng suất, số giao, lý do). Đơn đã `COMPLETED`: câu 6.2. Chỉ `DELIVERING`. Kiểm số giao (câu 6.1). Lưu `delivered_qty`, `shortage_reason`; sang `DELIVERED`, `delivered_at = now`; thông báo doanh nghiệp.
- `POST /api/order/orders/{id}/complete`: chỉ `DELIVERED`; chưa đủ 2 giờ: câu 3a.2.1 "Chỉ được đánh dấu hoàn thành sau <giờ>."; đặt `accepted_qty = delivered_qty` mọi dòng suất; sang `COMPLETED`; thông báo doanh nghiệp. Với chu kỳ Ngày, gọi tạo bảng kê như khi doanh nghiệp xác nhận (UC-22, BR-38.6).

### Bước 3. Bước nhắc trong tác vụ 00:00

Đơn có ngày phục vụ trước hôm nay mà còn `CLOSED`, `DELIVERING`, `DELIVERED`: nhắc nhà cung cấp và Admin doanh nghiệp. Không tự hoàn thành (BR-37.9).

### Bước 4. Frontend (điện thoại)

- Trang "Phiếu giao nhận hôm nay": danh sách thẻ.
- Trang phiếu: thông tin giao, bảng gói và phần; nút lớn "Xuất giao", "Đã giao" (mở bảng nhập số giao, ô lý do hiện khi giảm), "Đánh dấu hoàn thành" (tắt kèm giờ được phép khi chưa đủ 2 giờ).

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Xuất giao đơn `CLOSED` | `DELIVERING`, có giờ xuất giao |
| Đã giao với số giao lớn hơn số đặt | Câu 6.1 |
| Giảm số giao không lý do | Câu 6.1 |
| Doanh nghiệp xác nhận khi `DELIVERING`, rồi nhà cung cấp bấm Đã giao | Câu 6.2 |
| Hoàn thành sau 1 giờ 59 phút; sau 2 giờ | Câu 3a.2.1; `COMPLETED`, số nhận bằng số giao |
| Tác vụ 00:00, đơn hôm qua còn `DELIVERED` | Cả hai bên nhận nhắc; đơn giữ nguyên |
| Nhà cung cấp G mở phiếu của F | 404 |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-34-chot-don.md` (dòng suất), `uc-38-xac-nhan-nhan-hang.md`, `uc-22-bang-ke-thanh-toan.md`
- BR-37.1 đến BR-37.9; Q-14, Q-24, Q-40, Q-81; NFR-06
