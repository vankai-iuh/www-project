# UC-26 Thiết lập ca ăn

> Giai đoạn 5, module `menu`, mức Must. Cần có trước: UC-19 (hợp đồng đã xác nhận), 0.2 (loại bữa kèm giờ mẫu). Đặc tả: UC-26.

## 1. Mục tiêu

Nhà cung cấp cấu hình các ca phục vụ của một hợp đồng: loại bữa (trong phạm vi hợp đồng), giờ mở và đóng đặt món, giờ giao dự kiến. Ca là khung thời gian cho đặt món (UC-32) và chốt đơn (UC-34).

## 2. Tổng quan

Ca (`meal_shift`) thuộc hợp đồng, mỗi loại bữa tối đa một ca (BR-26.2). Các mốc giờ tính **tương đối với ngày phục vụ D** (BR-26.3):

| Mốc | Ví dụ ca Trưa (giờ mẫu, BR-26.10) | Ràng buộc |
|---|---|---|
| Mở đặt món | 14:00 ngày D-1 | Từ 00:00 ngày D-1 |
| Đóng đặt món | 09:00 ngày D | Sau giờ mở |
| Giao dự kiến | 11:15 ngày D | Sau giờ đóng, nằm trong ngày D |

Ca không khai ngày phục vụ; ngày phục vụ của ca là hợp các ngày áp dụng của các thực đơn phục vụ trong ca (BR-26.4, UC-27). Sửa ca không làm đổi các tuần đã khởi tạo (BR-26.8).

## 3. Các vấn đề cần giải quyết

1. **Biểu diễn giờ tương đối.** Giờ mở và giờ đóng có thể rơi vào ngày D-1 hoặc ngày D. Mô hình hiện có `openDayOffset`, `openTime`, `closeTime`, `deliveryTime`; chưa có độ lệch ngày cho giờ đóng, trong khi BR-26.3 cho phép giờ đóng nằm ở ngày D-1.
2. **Kiểm thứ tự mốc giờ** (6.1) và khoảng hợp lệ (6.2) khi các mốc ở hai ngày khác nhau.
3. **Đổi giờ tương đối thành thời điểm cụ thể** cho từng ngày phục vụ, ở múi giờ Asia/Ho_Chi_Minh, để UC-29, UC-32, UC-34 dùng.
4. **Chỉ loại bữa trong phạm vi hợp đồng** (BR-26.2, Q-31) và chưa có ca (4.1).
5. **Xóa ca** chỉ khi chưa có trong thực đơn tuần đã khởi tạo (BR-26.9).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Thêm `closeDayOffset` (0 hoặc -1) vào `MealShift` qua `domain_model.py` (nguồn BR-26.3); giờ giao luôn ở ngày D |
| 2, 3 | Hàm thuần `ShiftTimes.at(LocalDate d)` trả ba thời điểm `ZonedDateTime` (mở, đóng, giao) của ngày D; kiểm tra bằng cách so ba thời điểm của một ngày bất kỳ |
| 4 | Danh sách loại bữa lấy từ `contract_scope` của hợp đồng; ràng buộc duy nhất `meal_shift (contract_id, meal_type_id)` |
| 5 | `exists` trên `shift_day` có `meal_shift_id` |

Giải thích vấn đề 3: lưu giờ dạng "ngày lệch + giờ" thay vì thời điểm tuyệt đối, vì ca áp dụng cho mọi ngày. Thời điểm cụ thể được tính khi khởi tạo từng ngày và ca (UC-29) và lưu vào `shift_day` để các tác vụ quét nhanh.

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

- `MealShift` thêm `closeDayOffset`; sinh lại sơ đồ, migration.
- Ràng buộc duy nhất `(contract_id, meal_type_id)`.

### Bước 2. Hàm tính giờ

```java
record ShiftSchedule(int openDayOffset, LocalTime open, int closeDayOffset, LocalTime close, LocalTime delivery) {
    static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");

    ZonedDateTime openAt(LocalDate d)     { return d.plusDays(openDayOffset).atTime(open).atZone(VN); }
    ZonedDateTime closeAt(LocalDate d)    { return d.plusDays(closeDayOffset).atTime(close).atZone(VN); }
    ZonedDateTime deliveryAt(LocalDate d) { return d.atTime(delivery).atZone(VN); }

    void validate() {
        LocalDate d = LocalDate.of(2026, 1, 15);   // ngày bất kỳ, chỉ để so thứ tự
        if (openDayOffset < -1 || openDayOffset > 0 || closeDayOffset < -1 || closeDayOffset > 0)
            throw BusinessException.badRequest(MSG_6_2);
        if (!openAt(d).isBefore(closeAt(d)) || !closeAt(d).isBefore(deliveryAt(d)))
            throw BusinessException.badRequest(MSG_6_1);
    }
}
```

`MSG_6_1`, `MSG_6_2` là câu 6.1, 6.2 của đặc tả. Giờ giao luôn trong ngày D nên chỉ cần kiểm độ lệch của giờ mở, giờ đóng nằm trong {-1, 0}.

### Bước 3. API

- `GET /api/menu/contracts/{contractId}/shifts`: hợp đồng thuộc nhà cung cấp và `isSetupOpen` (UC-19 `ContractRules`).
- `GET /api/menu/contracts/{contractId}/shift-options`: loại bữa trong phạm vi hợp đồng chưa có ca, kèm giờ mẫu từ `meal_type` để điền sẵn.
- `POST /api/menu/contracts/{contractId}/shifts`: loại bữa phải thuộc phạm vi; đã có ca: câu 4.1 "Hợp đồng đã có ca cho loại bữa này."; kiểm giờ; lưu; câu "Đã lưu ca <loại bữa>. Ca chưa có thực đơn phục vụ nên chưa mở đặt món."
- `PUT /api/menu/shifts/{id}`: kiểm giờ, lưu; không đụng tới các tuần đã khởi tạo (BR-26.8).
- `DELETE /api/menu/shifts/{id}`: đã có `shift_day`: câu 3b.2.1; không thì xóa ca cùng thực đơn phục vụ của ca.

### Bước 4. Frontend

Trang "Khung thực đơn" của hợp đồng, thẻ "Ca ăn": danh sách ca; biểu mẫu ca có ô chọn "ngày hôm trước" hoặc "ngày phục vụ" cho giờ mở và giờ đóng, ô giờ cho ba mốc; dòng diễn giải (ví dụ "Mở 14:00 hôm trước, đóng 09:00, giao 11:15").

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Ca Trưa theo giờ mẫu | Lưu được |
| Loại bữa Tối không có trong phạm vi hợp đồng | Không có trong danh sách chọn; gọi thẳng API bị từ chối |
| Thêm ca Trưa lần hai | Câu 4.1 |
| Mở 10:00 ngày D, đóng 09:00 ngày D | Câu 6.1 |
| Đóng 11:30, giao 11:15 | Câu 6.1 |
| Mở ngày D-2 | Câu 6.2 |
| Hợp đồng `SENT` (chưa xác nhận) | Không thiết lập được |
| Xóa ca đã có trong tuần khởi tạo | Câu 3b.2.1 |
| `ShiftSchedule.openAt(15/01)` ca Trưa | 14:00 ngày 14/01 giờ Việt Nam |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-27-thuc-don-phuc-vu.md`, `uc-29-thuc-don-tuan.md`, `0-7-tac-vu-theo-lich.md`
- BR-26.1 đến BR-26.10; Q-09, Q-31, Q-52, Q-67, Q-80; NFR-07, NFR-08
