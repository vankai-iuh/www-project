# UC-29 Lập và công bố thực đơn tuần

> Giai đoạn 5, module `menu`, mức Must. Cần có trước: UC-26, UC-27, UC-17 (`PriceLookup`), 0.7 (tác vụ mở ca). Đặc tả: UC-29.

## 1. Mục tiêu

Nhà cung cấp khởi tạo thực đơn của một tuần cho một hợp đồng đúng theo cơ cấu suất đã xác nhận, điền món vào từng ô, công bố để nhân viên đặt món. Hệ thống tự lấp ô trống lúc mở đặt món, cập nhật cơ cấu khi bảng giá đổi, và đồng bộ khi khung thay đổi.

## 2. Tổng quan

```
Thực đơn tuần (weekly_menu): hợp đồng + ngày Thứ Hai, trạng thái DRAFT hoặc PUBLISHED
  Ngày và ca (shift_day): ngày phục vụ, ca, thời điểm mở, đóng, cờ đã mở, đã chốt
    Ô (menu_cell): mã gói, cơ cấu món, món, cờ ẩn
```

Mỗi ô là một cơ cấu món của một gói trong một ngày và ca (BR-28.3). Lưới hiển thị: cột là ngày, trong mỗi ngày là các thực đơn phục vụ áp dụng ngày đó, chia theo phần, nhóm món, cơ cấu món.

Các việc của UC:

| Việc | Khi nào | Quy tắc |
|---|---|---|
| Khởi tạo tuần | Nhà cung cấp bấm | BR-29.1, BR-29.12 |
| Điền, đổi món | Trước giờ mở đặt món của ngày | BR-29.2, BR-29.3, BR-29.6, BR-29.11 |
| Công bố | Mọi ô có món | BR-29.4, BR-29.5 |
| Lấp ô trống | Tác vụ mở ca, tại giờ mở | BR-29.9 |
| Cập nhật theo bảng giá mới | Khi doanh nghiệp xác nhận phiên bản đổi cơ cấu | BR-29.8, BR-17.5 |
| Cập nhật cấu hình mới nhất | Nhà cung cấp bấm, có xem trước | BR-29.10 |
| Nhắc hạn công bố | 17:00 Thứ Sáu tuần trước | BR-29.4 |

## 3. Các vấn đề cần giải quyết

1. **Sinh đúng các ô khi khởi tạo:** với mỗi ngày trong tuần thuộc thời hạn hợp đồng, mỗi ca, mỗi thực đơn phục vụ áp dụng ngày đó, lấy cơ cấu của gói theo phiên bản áp dụng ngày đó; ngày mà phiên bản không có gói thì bỏ qua và báo (BR-29.12).
2. **Thời điểm mở, đóng của từng ngày và ca** phải lưu cụ thể để tác vụ quét và UC-32 dùng (từ `ShiftSchedule` của UC-26).
3. **Khóa sửa theo giờ mở đặt món** của từng ngày và ca (BR-29.6, 4a.2.1), kiểm theo giờ server.
4. **Lấp ô trống tại giờ mở** (BR-29.9): ô trống lấy món mặc định (bỏ qua món đã ngừng); không có thì ẩn dòng; số lượng chọn trong ngày giảm theo số món còn lại; ghi lịch sử và thông báo.
5. **Đồng bộ dòng theo cặp (mã gói, cơ cấu món)** khi cơ cấu đổi (BR-29.8) và khi cập nhật cấu hình (BR-29.10): giữ món ở dòng còn tồn tại, dòng mới để trống, dòng bị bỏ thì biến mất; chỉ cho các ngày chưa mở.
6. **Công bố muộn** thì mở ngay các ca đã qua giờ mở chưa tới giờ đóng (BR-29.5).
7. **Lưới tuần nhiều ô** (ví dụ 6 ngày, 2 ca, 2 gói, 10 dòng là 240 ô) phải tải và lưu nhanh.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Hàm `buildDay(contract, date)` trả danh sách ô dự kiến; dùng cho khởi tạo, xem trước cập nhật cấu hình, và cập nhật theo bảng giá mới. Một chỗ sinh, ba chỗ dùng |
| 2 | `shift_day` thêm `open_at`, `close_at`, `delivery_at` (`timestamptz`) tính lúc tạo; sửa ca thì chỉ cập nhật khi dùng "Cập nhật cấu hình mới nhất" (BR-26.8) |
| 3 | Mỗi lần sửa ô: so `now(clock)` với `open_at` của `shift_day` |
| 4 | Bước lấp ô trống nằm trong tác vụ mở ca (0.7), chạy trước khi đặt cờ `opened` (NFR-06 (2)); số lượng chọn trong ngày không lưu mà tính lúc đọc: `min(n, số ô không ẩn của nhóm)` |
| 5 | Hàm `syncDay(existingCells, expectedCells)`: so theo khóa (mã gói, cơ cấu món), trả ba danh sách giữ, thêm, gỡ; dùng cho xem trước và áp dụng |
| 6 | Sau khi công bố, gọi ngay hàm mở ca cho các `shift_day` của tuần có `open_at <= now < close_at` |
| 7 | API trả cả tuần một lần; lưu từng ô một (mỗi lần chọn món là một yêu cầu nhỏ) |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

- `shift_day`: thêm `open_at`, `close_at`, `delivery_at`; ràng buộc duy nhất `(weekly_menu_id, meal_shift_id, service_date)`.
- `weekly_menu`: duy nhất `(contract_id, week_start_date)` (BR-29.1, G-14); `week_start_date` luôn là Thứ Hai.
- `menu_cell`: duy nhất `(shift_day_id, package_code, dish_structure_item_id)`; cột lịch sử nếu cần ghi ai đổi món lúc nào (BR-29.9 yêu cầu ghi lịch sử việc lấp ô; có thể dùng bảng nhật ký thao tác chung, NFR-09).

### Bước 2. Hàm sinh ô của một ngày

```
buildDay(contract, date):
  nếu date ngoài thời hạn hợp đồng (ContractRules.coversServiceDate): trả rỗng
  version = PriceLookup.versionFor(partnership, date)
  với mỗi ca của hợp đồng:
    với mỗi thực đơn phục vụ của ca có date thuộc ngày áp dụng:
      pkg = gói có mã = serving_menu.package_code trong version
      nếu không có: ghi "bỏ qua thực đơn phục vụ X ngày date" (báo nhà cung cấp)
      ngược lại: với mỗi cơ cấu món của pkg: ô (mã gói, cơ cấu món, món mặc định nếu ACTIVE)
```

### Bước 3. API khởi tạo `POST /api/menu/contracts/{id}/weeks`

Nhận ngày bất kỳ trong tuần, đổi về Thứ Hai.

1. Tuần không có ngày nào trong thời hạn hợp đồng: câu 2.1. Hợp đồng chưa có ca hoặc thực đơn phục vụ: câu 2.2.
2. Đã khởi tạo: trả tuần hiện có (1a).
3. Tạo `weekly_menu` `DRAFT`; với mỗi ngày: `buildDay`, tạo `shift_day` (tính `open_at`, `close_at`, `delivery_at`) và `menu_cell`.
4. Trả danh sách ngày bị bỏ qua để hiện cho nhà cung cấp.

### Bước 4. API lưới và điền món

- `GET /api/menu/weeks/{id}`: toàn bộ lưới: ngày, ca, thực đơn phục vụ, phần, nhóm (tên, loại, số lượng chọn và nghĩa), cơ cấu món, món, cờ trống, cờ ẩn, cờ đã mở (khóa sửa). Cơ cấu nhóm và phần lấy từ phiên bản áp dụng ngày đó.
- `PUT /api/menu/cells/{id}` nhận `dishId`:
  1. `now >= open_at` của ngày và ca: câu 4a.2.1 "Ca đã mở đặt món nên không đổi được món của ngày này."
  2. Món phải `ACTIVE`, thuộc nhóm của cơ cấu món (BR-29.3).
  3. Lưu; nếu tuần đã công bố thì ghi lịch sử (4a.2).
  4. Món trùng với dòng khác của cùng nhóm có lựa chọn trong ngày: vẫn lưu, trả cảnh báo 5a.1 (BR-29.11).
- `GET /api/menu/cells/{id}/dish-options`: món `ACTIVE` thuộc nhóm của dòng.

### Bước 5. Công bố `POST /api/menu/weeks/{id}/publish`

1. Đếm ô trống (không ẩn, chưa có món); có thì câu 7.1 "Còn <số ô> ô chưa có món." kèm danh sách.
2. Chuyển `PUBLISHED`; thông báo Admin doanh nghiệp và nhân viên (sự kiện "Thực đơn tuần được công bố"); câu ở bước 7.
3. Mở ngay các ngày và ca của tuần đã qua giờ mở, chưa tới giờ đóng (BR-29.5), bằng cùng hàm của tác vụ mở ca.

### Bước 6. Tác vụ mở ca (phần của UC này)

Trong khuôn 0.7, quét mỗi phút các `shift_day` có `open_at <= now`, chưa `opened`:

1. Tuần chưa công bố: không mở; thông báo ngay cho nhà cung cấp và Admin doanh nghiệp (BR-29.5), mỗi ngày và ca một lần.
2. Tuần đã công bố: lấp ô trống (BR-29.9): ô trống lấy món mặc định `ACTIVE`; không có thì đặt cờ ẩn; ghi lịch sử; thông báo (ví dụ "Suất thường 02/11 thiếu 1 món: Tráng miệng 3").
3. Đặt `opened = true`.

Mỗi ngày và ca dùng `runOnce("open-shift", date, "shift_day:<id>")`.

### Bước 7. Cập nhật theo bảng giá mới (gọi từ UC-17)

`reapplyStructure(contract, fromDate)`: với mỗi `shift_day` từ `fromDate` chưa mở: `expected = buildDay`, `syncDay`, áp dụng; trả danh sách ô mới cần điền để UC-17 gửi nhà cung cấp.

### Bước 8. Cập nhật cấu hình mới nhất

- `GET /api/menu/weeks/{id}/sync-preview`: với các ngày chưa mở: phần thêm, phần gỡ, số ô mất món (BR-29.10).
- `POST /api/menu/weeks/{id}/sync`: áp dụng đúng như xem trước (tính lại và áp dụng trong một giao dịch); cập nhật cả `open_at`, `close_at` nếu giờ ca đã đổi; trả các ô mới cần điền.

### Bước 9. Nhắc hạn công bố

Tác vụ 17:00 Thứ Sáu: tuần kế tiếp của mỗi hợp đồng đang thiết lập mà chưa có thực đơn tuần `PUBLISHED`: gửi email nhắc nhà cung cấp và báo Admin doanh nghiệp (BR-29.4).

### Bước 10. Frontend: lưới tuần

- Thanh chọn tuần hiển thị số tuần ISO kèm khoảng ngày (BR-29.1, ví dụ "Tuần 53/2026, từ 28/12/2026 đến 03/01/2027"; dùng `date-fns` `getISOWeek`).
- Lưới: cột ngày; nhóm theo ca, thực đơn phục vụ, phần, nhóm món (hiện nghĩa số lượng chọn); mỗi ô là ô chọn món (combobox có tìm kiếm). Ô trống tô màu; ngày đã mở khóa sửa.
- Nút "Công bố", "Cập nhật cấu hình mới nhất" (hộp xem trước).
- Lưu từng ô ngay khi chọn (TanStack Query mutation, cập nhật lạc quan).

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Khởi tạo tuần có ngày ngoài thời hạn hợp đồng | Chỉ sinh ngày trong thời hạn |
| Ngày mà phiên bản bảng giá không có gói của thực đơn phục vụ | Bỏ qua, có trong danh sách báo |
| Món mặc định `INACTIVE` | Ô để trống |
| Điền món thuộc nhóm khác | Bị từ chối |
| Đổi món ngày đã tới giờ mở (đặt `Clock`) | Câu 4a.2.1 |
| Công bố còn 3 ô trống | Câu 7.1 với 3 ô |
| Công bố lúc ca ngày mai đã qua giờ mở 14:00 | Ca đó mở ngay |
| Tới giờ mở, ô "Tráng miệng 3" trống, không có món mặc định, nhóm n = 1 trên 3 dòng | Dòng ẩn; nhóm còn 2 dòng; thông báo |
| Nhóm n = 2 trên 2 dòng, một dòng bị ẩn | Số lượng chọn trong ngày là 1, nghĩa "Đi kèm" |
| Xác nhận phiên bản thêm dòng "Canh 2" | Các ngày chưa mở từ ngày hiệu lực có ô mới trống; món ở dòng cũ giữ nguyên |
| Tác vụ mở ca chạy hai lần | Không lấp, không thông báo trùng |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-26-ca-an.md` (`ShiftSchedule`), `uc-27-thuc-don-phuc-vu.md`, `uc-17-xac-nhan-bang-gia.md`, `0-7-tac-vu-theo-lich.md`
- BR-29.1 đến BR-29.12, BR-25.5, BR-17.5; Q-12, Q-53, Q-55, Q-58, Q-73, Q-74, Q-77, Q-80; NFR-06
