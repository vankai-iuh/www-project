# UC-27 Thiết lập thực đơn phục vụ

> Giai đoạn 5, module `menu`, mức Must. Cần có trước: UC-26 (ca), UC-17 (`PriceLookup`), UC-25 (món). Đặc tả: UC-27.

## 1. Mục tiêu

Nhà cung cấp gắn các gói trong bảng giá đã xác nhận của hợp đồng vào một ca, đặt tên thực đơn phục vụ, chọn ngày áp dụng trong tuần và món mặc định cho từng cơ cấu món. Đây là khung để khởi tạo thực đơn tuần (UC-29).

## 2. Tổng quan

Thực đơn phục vụ (`serving_menu`) thuộc một ca, gồm: tên (ví dụ Suất thường), **mã gói** (không phải gói của một phiên bản, BR-27.1), các ngày áp dụng trong tuần, và món mặc định cho từng cơ cấu món (`default_dish`, Association Class giữa thực đơn phục vụ và cơ cấu món, BR-27.5).

Vì chỉ lưu mã gói, cơ cấu và giá của một ngày luôn tra theo **mã gói và ngày phục vụ** qua phiên bản bảng giá áp dụng ngày đó (`PriceLookup` của UC-17). Nhờ vậy khi bảng giá đổi phiên bản, thực đơn phục vụ không phải sửa.

Ngày phục vụ của ca là hợp các ngày áp dụng của các thực đơn phục vụ trong ca (BR-26.4).

## 3. Các vấn đề cần giải quyết

1. **Danh sách gói để chọn** (bước 2): gói trong phiên bản `ACTIVE` và `CONFIRMED` của hợp đồng; gói chỉ có ở phiên bản chưa hiệu lực thì ghi "Gói có hiệu lực từ <ngày>" (BR-27.7); ẩn gói đã gắn trong ca (BR-27.4).
2. **Cơ cấu để chọn món mặc định** (bước 4): lấy theo phiên bản nào? Gói có thể khác cơ cấu giữa phiên bản `ACTIVE` và `CONFIRMED` sắp tới.
3. **Ngày áp dụng** chỉ trong các ngày phục vụ của dòng phạm vi hợp đồng ứng với loại bữa của ca (BR-27.3).
4. **Món mặc định** phải `ACTIVE` và thuộc nhóm món của dòng.
5. **Một gói một thực đơn phục vụ trong một ca** (BR-27.4).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Hợp các gói (theo mã) của phiên bản `ACTIVE` và `CONFIRMED`; với mỗi mã ghi ngày hiệu lực sớm nhất có gói đó |
| 2 | Dùng cơ cấu của phiên bản mới nhất có gói (phiên bản `CONFIRMED` nếu có gói đó, không thì `ACTIVE`). Món mặc định gắn theo cơ cấu món (danh tính dòng là cặp mã gói, cơ cấu món), nên dòng nào không có ở phiên bản của một ngày thì UC-29 bỏ qua |
| 3 | Đọc `contract_scope.serving_weekdays` của loại bữa; kiểm tập ngày chọn là tập con |
| 4 | Kiểm ở service: món của nhà cung cấp, `ACTIVE`, thuộc nhóm món của cơ cấu món |
| 5 | Ràng buộc duy nhất `serving_menu (meal_shift_id, package_code)` |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

Ràng buộc duy nhất ở vấn đề 5; kiểu lưu ngày áp dụng (ERD có `applicable_weekdays` dạng chuỗi; thống nhất định dạng, ví dụ `MON,TUE,…` hoặc dãy số ISO 1 tới 7).

### Bước 2. API

- `GET /api/menu/shifts/{shiftId}/package-options`: mã gói, tên, giá hiện hành, ngày có hiệu lực nếu chưa hiệu lực; rỗng thì frontend hiện câu 2.1 "Tất cả các gói đã có thực đơn phục vụ trong ca này."
- `GET /api/menu/shifts/{shiftId}/package-options/{packageCode}/structure`: cây cơ cấu của gói (vấn đề 2), mỗi cơ cấu món kèm danh sách món `ACTIVE` thuộc nhóm của nó.
- `POST /api/menu/shifts/{shiftId}/serving-menus`: tên; mã gói (phải có trong phiên bản `ACTIVE` hoặc `CONFIRMED`); ngày áp dụng (rỗng: câu 6.1 "Vui lòng chọn ít nhất một ngày áp dụng."; ngoài phạm vi: từ chối); món mặc định (tùy chọn). Lưu `serving_menu` và các `default_dish`.
- `PUT /api/menu/serving-menus/{id}`: sửa tên, ngày áp dụng, món mặc định; không đổi mã gói. Thay đổi chỉ áp dụng cho tuần khởi tạo sau, hoặc khi dùng "Cập nhật cấu hình mới nhất" (UC-29).
- `DELETE /api/menu/serving-menus/{id}`.

### Bước 3. Hàm dùng chung

`ServingDays.of(shift)`: hợp các ngày áp dụng của các thực đơn phục vụ trong ca, dùng ở UC-29 khi khởi tạo tuần và ở màn hình ca (hiện "Thứ Hai đến Thứ Bảy").

### Bước 4. Frontend

Trong trang ca: danh sách thực đơn phục vụ (tên, mã gói, ngày áp dụng); biểu mẫu thêm: chọn gói (có nhãn "Gói có hiệu lực từ …"), nhập tên, chọn ngày trong tuần (chỉ bật các ngày trong phạm vi), cây cơ cấu với ô chọn món mặc định ở mỗi cơ cấu món.

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Ca Trưa, phạm vi Thứ Hai đến Thứ Bảy, chọn Chủ Nhật | Bị từ chối |
| Không chọn ngày | Câu 6.1 |
| Gắn G00001 lần hai vào cùng ca | Bị chặn; G00001 không còn trong danh sách chọn |
| Gói chỉ có ở phiên bản `CONFIRMED` chưa hiệu lực | Có nhãn "Gói có hiệu lực từ <ngày>" |
| Món mặc định thuộc nhóm khác hoặc `INACTIVE` | Bị từ chối |
| Mọi gói đã gắn | Câu 2.1 |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-17-xac-nhan-bang-gia.md` (`PriceLookup`), `uc-29-thuc-don-tuan.md`
- `design/class/giai-thich-class-diagram.md` mục 5.6, 5.8 (`DefaultDish`)
- BR-27.1 đến BR-27.7; Q-41, Q-52, Q-53, Q-55, Q-67, Q-77, Q-78, Q-80
