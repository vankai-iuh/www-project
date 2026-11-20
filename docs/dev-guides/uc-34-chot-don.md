# UC-34 Chốt đơn

> Giai đoạn 6, module `order`, mức Must. Cần có trước: UC-32, 0.7 (khuôn tác vụ), UC-17 (`PriceLookup`). Đặc tả: UC-34.

## 1. Mục tiêu

Đúng giờ đóng đặt món của mỗi ngày và ca, hệ thống tự khóa đặt món, gom lượt đặt của từng hợp đồng thành một đơn hàng, cố định đơn giá và bản sao tên, rồi báo kết quả cho nhà cung cấp và doanh nghiệp. Chạy lại không tạo trùng; lỡ giờ thì chạy bù; lỗi ở một ca không ảnh hưởng ca khác.

## 2. Tổng quan

Tác nhân là Bộ hẹn giờ. Đầu vào: một `shift_day` đã tới `close_at`, chưa `closed`. Đầu ra:

| Đối tượng | Nội dung |
|---|---|
| Lượt đặt | `PLACED` sang `LOCKED` |
| Đơn (`meal_order`) | Một đơn `REGULAR`, trạng thái `CLOSED`, mã `<số hợp đồng>-<yyyyMMdd>-<loại bữa>-01` (BR-34.9), bản sao địa chỉ giao hàng, giờ giao dự kiến (BR-34.6) |
| Dòng đơn (`order_line`) | Bản sao mã gói, tên gói, tên phần, mã món, tên món, đơn giá (BR-34.8); số suất đặt |
| Thông báo | "Đã chốt ca <loại bữa> <ngày>: <số suất> suất."; ca không ai đặt thì "Ca <loại bữa> <ngày>: 0 suất" và không tạo đơn (BR-34.4) |

Mỗi ngày và ca thuộc một hợp đồng (ca thuộc hợp đồng), nên mỗi `shift_day` cho tối đa một đơn thường (BR-34.2).

## 3. Các vấn đề cần giải quyết

1. **Hai dạng số liệu trong dòng đơn** (BR-34.6): số suất theo gói và phần; số phần theo từng món (một suất chọn nhiều món tính một phần cho mỗi món; món của nhóm đi kèm có số phần bằng số suất của phần). Mô hình `OrderLine` có một bảng cho cả hai.
2. **Đơn giá cố định** theo phiên bản áp dụng ngày phục vụ (BR-34.3).
3. **Không tạo trùng, chạy bù, lỗi một ca** (BR-34.1, BR-34.7).
4. **Không lọt lượt đặt** (BR-34.10).
5. **Mã đơn** gồm số hợp đồng, ngày, mã loại bữa (ví dụ `TRUA`), số thứ tự `01`.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Hai loại dòng trong `order_line`: dòng suất (mã gói, phần, món rỗng; `ordered_qty` là số suất; mang đơn giá; là nơi ghi số giao, số nhận ở UC-37, UC-38) và dòng món (có mã món, tên món; `ordered_qty` là số phần). Ghi rõ quy ước này trong `design/database/erd.md` |
| 2 | `PriceLookup.versionFor(partnership, serviceDate)`, lấy `unit_price` của gói theo mã |
| 3 | `JobRunner.runOnce("close-shift", date, "shift_day:<id>")` (0.7); mỗi ca một giao dịch; cộng ràng buộc duy nhất `meal_order (shift_day_id) WHERE type = 'REGULAR'` |
| 4 | Khóa `shift_day`, đặt `closed = true` trước khi đọc lượt đặt (cùng khóa với UC-32) |
| 5 | Mã loại bữa là cột của `meal_type` (thêm nếu chưa có, ví dụ `SANG`, `TRUA`, `CHIEU`, `TOI`) |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

- Ràng buộc duy nhất ở vấn đề 3; duy nhất `meal_order.order_code`.
- `meal_type.code` (seed ở 0.2).
- Quy ước hai loại dòng: CHECK `(dish_code IS NULL) OR (delivered_qty IS NULL AND accepted_qty IS NULL)` để số giao, số nhận chỉ nằm ở dòng suất.

### Bước 2. Quét ca tới giờ đóng

```java
@Scheduled(cron = "0 * * * * *", zone = "Asia/Ho_Chi_Minh")
void closeDueShifts() {
    for (Long id : shiftDays.findIdsDueForClosing(Instant.now(clock))) {   // close_at <= now and not closed
        ShiftDay sd = shiftDays.findById(id).orElseThrow();
        jobRunner.runOnce("close-shift", sd.getServiceDate(), "shift_day:" + id, () -> closing.close(id));
    }
}
```

Điều kiện hợp đồng (BR-34 tiền điều kiện): `ACTIVE` hoặc `TERMINATING`, ngày phục vụ trong thời hạn. Ca của ngày phục vụ đầu tiên mở theo giờ dù hợp đồng còn `CONFIRMED` (BR-19.4); tới giờ đóng của ngày đó, tác vụ 00:00 đã chuyển hợp đồng sang `ACTIVE` (ngày bắt đầu), nên điều kiện vẫn thỏa. Nhóm kiểm lại tình huống này bằng kiểm thử.

### Bước 3. Chốt một ca

`OrderClosingService.close(shiftDayId)` trong giao dịch của `runOnce`:

1. Đọc `shift_day` có khóa ghi; đã `closed` thì thoát.
2. Đặt `closed = true`.
3. Đọc lượt `PLACED` của ngày và ca; chuyển `LOCKED`.
4. Không có lượt nào: thông báo 0 suất; thoát.
5. Tạo `meal_order`: hợp đồng, ngày và ca, `REGULAR`, `CLOSED`, mã đơn, bản sao địa chỉ giao hàng của hợp đồng, giờ giao dự kiến (`delivery_at`).
6. Gom: theo (thực đơn phục vụ, phần): đếm số suất, tạo dòng suất với đơn giá; theo (thực đơn phục vụ, phần, món): đếm số phần, tạo dòng món. Bản sao tên lấy tại thời điểm này.
7. Gắn lượt đặt vào đơn (`meal_registration.meal_order_id`).
8. Thông báo nhà cung cấp và Admin doanh nghiệp.

Lỗi bất kỳ: giao dịch rollback (kể cả cờ `closed`), `runOnce` ghi lỗi, lần quét sau chạy lại. Trong lúc đó yêu cầu đặt món vẫn bị từ chối vì giờ server đã qua `close_at` (UC-32 kiểm giờ, không chỉ kiểm cờ).

### Bước 4. API xem đơn

- `GET /api/order/orders?date=&status=`: cho nhà cung cấp (đơn của mình) và Admin doanh nghiệp (đơn của doanh nghiệp).
- `GET /api/order/orders/{id}`: đơn kèm dòng suất và dòng món; giá chỉ trả cho Admin doanh nghiệp và nhà cung cấp.

### Bước 5. Frontend

Trang "Đơn hàng" cho hai bên: bảng theo ngày; chi tiết đơn gồm bảng số suất theo gói và phần, bảng số phần theo món (để bếp chuẩn bị).

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| 47 lượt Suất thường Phần mặn, 13 Phần chay | Một đơn; hai dòng suất 47, 13; dòng món đúng số phần |
| Nhóm "Chọn 2 trong 3", một suất chọn 2 món | Mỗi món được tính một phần |
| Ca không ai đặt | Không có đơn; thông báo "0 suất" |
| Chạy chốt hai lần | Một đơn |
| `Clock` đặt 09:20, ca đóng 09:00 chưa chốt (giả lập khởi động lại) | Chốt bù |
| Ném lỗi giữa bước 6 | Không có đơn, cờ `closed` vẫn sai, lượt vẫn `PLACED`; lần sau chạy được |
| Đặt món song song với chốt | Không còn lượt `PLACED` nào sau khi chốt |
| Đổi tên gói sau khi chốt | Đơn giữ tên cũ |
| Đơn giá | Theo phiên bản áp dụng ngày phục vụ, không theo phiên bản `ACTIVE` hôm nay |
| Mã đơn | `HĐ-2026-0015-20261026-TRUA-01` |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-32-dat-mon.md`, `uc-37-giao-hang.md`, `0-7-tac-vu-theo-lich.md`
- BR-34.1 đến BR-34.10; Q-18, Q-47, Q-58, Q-74, Q-81; NFR-06, NFR-07, NFR-08
