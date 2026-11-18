# UC-32 Đặt món

> Giai đoạn 6, module `order`, mức Must. Cần có trước: UC-29 (thực đơn đã công bố, ngày và ca đã mở), UC-04 (nhân viên), 0.2 (ràng buộc `ux_meal_registration_active`). Đặc tả: UC-32.

## 1. Mục tiêu

Nhân viên xem thực đơn đã công bố của mọi nhà cung cấp có hợp đồng đã xác nhận với doanh nghiệp, tự đặt suất cho từng ca đang mở đúng theo cơ cấu suất, đổi hoặc hủy trước giờ đóng. Không lượt đặt nào lọt qua giờ đóng, không ai có hai suất cùng loại bữa trong một ngày, kể cả khi yêu cầu tới cùng lúc.

## 2. Tổng quan

Lượt đặt (`meal_registration`) gồm: nhân viên, ngày và ca, thực đơn phục vụ (gói), phần, các món đã chọn (`meal_registration_dish`), thời điểm đặt, trạng thái `PLACED`, `CANCELLED`, `LOCKED`. Kèm hai cột chép lại `service_date`, `meal_type_id` để đặt ràng buộc một suất mỗi loại bữa mỗi ngày (0.2 bước 2).

Đây là chỗ đông người dùng nhất: cả công ty đặt trong khung giờ mở; màn hình phải phản hồi trong 2 giây với 100 người dùng đồng thời (BR-32.11, NFR-04).

Cơ chế chống lọt giờ đóng (NFR-07, BR-34.10):

| Bên | Làm gì |
|---|---|
| Giao dịch đặt món | Khóa bản ghi `shift_day` (`SELECT … FOR UPDATE`), kiểm cờ `opened`, chưa `closed`, giờ server `< close_at`, rồi mới ghi lượt đặt |
| Tác vụ chốt đơn (UC-34) | Khóa cùng bản ghi, đặt cờ `closed`, rồi mới đọc lượt đặt |

Vì cả hai cùng khóa một dòng, một lượt đặt đang ghi đúng lúc chốt hoặc nằm trong đơn, hoặc bị từ chối.

## 3. Các vấn đề cần giải quyết

1. **Khung giờ mở là khoảng nửa mở** `[open_at, close_at)`: đúng 14:00:00 là mở, đúng 09:00:00 là đóng; so bằng giờ server lúc ghi (BR-32.3).
2. **Lọt giờ đóng** khi đặt đúng lúc chốt (cơ chế ở mục 2).
3. **Một suất mỗi loại bữa mỗi ngày, tính chung mọi nhà cung cấp** (BR-32.4); hai yêu cầu cùng lúc (hai tab) phải chỉ lưu một; câu 6.2 nêu tên nhà cung cấp của suất đã có.
4. **Kiểm lựa chọn theo cơ cấu của ngày** (BR-32.5): nhóm có lựa chọn (n nhỏ hơn số dòng hiển thị trong ngày) chọn 1 tới n món; nhóm đi kèm tự thêm mọi món. Số lượng chọn trong ngày có thể đã giảm do lấp ô trống (UC-29).
5. **Hiển thị theo 7 ngày tới**, nhiều nhà cung cấp, kèm tình trạng ca và lượt đặt hiện có (BR-32.13); không có giá (BR-32.2).
6. **Hiệu năng** khi đông người.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1, 2 | `@Lock(PESSIMISTIC_WRITE)` khi đọc `shift_day` trong giao dịch đặt, đổi, hủy; kiểm `opened && !closed && !now.isBefore(open_at) && now.isBefore(close_at)` |
| 3 | Kiểm trước để có câu 6.2 đầy đủ; ràng buộc `ux_meal_registration_active` là chốt chặn, vi phạm thì đọc suất đã có và trả câu 6.2 |
| 4 | Hàm `DayStructure.of(shiftDay, servingMenu)` dựng cấu trúc của ngày từ các ô không ẩn (UC-29) và phiên bản bảng giá; hàm `validateSelection` thuần |
| 5 | Một API trả các ngày và ca trong 7 ngày tới của mọi hợp đồng đã xác nhận của doanh nghiệp, kèm lượt đặt của nhân viên |
| 6 | Truy vấn gom (không truy vấn từng ô), chỉ mục trên `shift_day (close_at)`, `menu_cell (shift_day_id)`; giao dịch đặt ngắn, chỉ khóa một dòng `shift_day` |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

Đã có từ 0.2: `service_date`, `meal_type_id` trên `meal_registration` và chỉ mục duy nhất có điều kiện. Kiểm `meal_registration` có `serving_menu_id`, `portion_id` (đã có trong ERD).

Lưu ý `portion_id`: phần thuộc bản chép gói trong phiên bản bảng giá áp dụng ngày phục vụ, nên lượt đặt trỏ tới phần của đúng phiên bản đó.

### Bước 2. API thực đơn của nhân viên `GET /api/order/menu?from=`

Mặc định từ hôm nay tới 7 ngày sau (BR-32.13). Trả theo ngày, mỗi ngày các ca của mọi hợp đồng đã xác nhận (`CONFIRMED`, `ACTIVE`, `TERMINATING`) của doanh nghiệp, chỉ ngày trong thời hạn và thuộc thực đơn tuần đã công bố:

- tên nhà cung cấp, "Giao tại: …" (địa chỉ giao hàng của hợp đồng, BR-32.1), loại bữa;
- tình trạng: chưa mở (kèm giờ mở), đang mở (kèm "Đặt trước <giờ đóng>"), đã đóng;
- các gói (tên thực đơn phục vụ, không giá), mỗi gói các phần, mỗi phần các nhóm (tên, loại, nghĩa số lượng chọn của ngày, danh sách món);
- lượt đặt hiện có của nhân viên ở ca đó.

Rỗng: câu 2.1 "Không có ca nào đang mở hoặc sắp mở."

### Bước 3. Kiểm lựa chọn

`validateSelection(dayStructure, servingMenuId, portionId, selectedDishIds)`:

1. Thực đơn phục vụ và phần thuộc ngày và ca.
2. Với mỗi nhóm của phần: `k` là số dòng không ẩn; `n` là `min(selectionQuantity, k)`. Nếu `n < k` (nhóm có lựa chọn): số món đã chọn thuộc nhóm phải từ 1 tới `n`, không thì câu 6.3 "Vui lòng chọn ít nhất 1 và tối đa <n> món ở nhóm <tên nhóm món> của <tên phần>." Nếu `n = k` (đi kèm): tự thêm mọi món của nhóm.
3. Mọi món đã chọn phải nằm trong các ô của phần đó ngày đó.

Kết quả là danh sách món đầy đủ để lưu (đã chọn cộng đi kèm).

### Bước 4. API đặt `POST /api/order/registrations`

Trong một giao dịch:

1. Đọc `shift_day` có khóa ghi; hợp đồng thuộc doanh nghiệp của nhân viên (0.5).
2. Kiểm ca đang mở (mục 4 hàng 1, 2); không thì câu 6.1 "Ca đã đóng đặt món lúc <giờ đóng>. Không thể đặt hoặc sửa." (chưa mở thì câu tương tự cho chưa mở, theo giao diện).
3. Tìm lượt `PLACED` hoặc `LOCKED` của nhân viên cùng `service_date`, `meal_type_id`: có thì câu 6.2 "Bạn đã có suất bữa <loại bữa> ngày <ngày> của <tên NCC>."
4. `validateSelection`.
5. Lưu lượt `PLACED`, `placed_at = now`, các món; câu ở bước 7 của đặc tả.
6. Bắt vi phạm `ux_meal_registration_active`: trả câu 6.2.

### Bước 5. Đổi và hủy

- `PUT /api/order/registrations/{id}`: lượt thuộc nhân viên, `PLACED`; khóa `shift_day`, kiểm ca mở; nếu đổi sang ca khác cùng loại bữa ngày khác thì xử lý như đặt mới; kiểm lựa chọn; cập nhật gói, phần, món.
- `POST /api/order/registrations/{id}/cancel`: khóa `shift_day`, kiểm ca mở (câu 6.1); chuyển `CANCELLED`. Đặt lại sau khi hủy tạo lượt mới (Q-83).

### Bước 6. Hàm cho UC khác

- `cancelPlacedForEmployee(employeeId)` (UC-04 BR-04.7): hủy lượt `PLACED` của các ngày và ca chưa đóng.
- `cancelPlacedOutsideTerm(contractId, lastServiceDate)` (UC-21 BR-32.12): hủy lượt `PLACED` của các ngày sau ngày phục vụ cuối, thông báo nhân viên.

### Bước 7. Frontend (ưu tiên điện thoại)

- Trang "Thực đơn": danh sách theo ngày, mỗi ngày các thẻ ca (nhà cung cấp, giao tại, tình trạng, nút đặt hoặc lượt đặt hiện có); nút chuyển tuần.
- Trang đặt: chọn gói, chọn phần; mỗi nhóm có lựa chọn là ô chọn một (n = 1) hoặc chọn nhiều có giới hạn n; nhóm đi kèm hiển thị danh sách món; nút "Đặt món" tắt khi chưa hợp lệ; Zod kiểm như backend.
- Lượt đặt hiện có: nút "Sửa", "Hủy đặt món" (hộp xác nhận).
- Hiển thị giờ theo giờ Việt Nam, đếm ngược tới giờ đóng là tùy chọn; backend vẫn là nơi quyết định.

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Đặt lúc `close_at - 1 giây`; lúc `close_at` đúng | Thành công; câu 6.1 |
| Đặt lúc `open_at` đúng | Thành công |
| Hai yêu cầu đặt cùng ca, cùng nhân viên, song song | Một lượt `PLACED` |
| Đã có suất Trưa của nhà cung cấp F, đặt Trưa cùng ngày của G | Câu 6.2 nêu F |
| Hủy rồi đặt lại | Lượt mới; lượt cũ `CANCELLED` |
| Nhóm "Chọn 1 trong 2", không chọn; chọn 2 | Câu 6.3 |
| Nhóm đi kèm | Món tự thêm vào lượt đặt |
| Nhóm n = 2 trên 3 dòng, một dòng bị ẩn (k = 2) | Thành nhóm đi kèm |
| Đặt song song với tác vụ chốt | Lượt hoặc nằm trong đơn, hoặc bị từ chối; không có lượt `PLACED` sau khi chốt |
| Phản hồi API thực đơn | Không có trường giá |
| Nhân viên doanh nghiệp B đặt ca của A | 404 |

Đo hiệu năng (giai đoạn 9): 100 người dùng đồng thời mở thực đơn và đặt, thời gian phản hồi dưới 2 giây.

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-29-thuc-don-tuan.md` (ô ẩn, số lượng chọn trong ngày), `uc-34-chot-don.md`, `0-2-co-so-du-lieu.md`
- BR-32.1 đến BR-32.13; Q-11, Q-23, Q-46, Q-58, Q-62, Q-67, Q-74, Q-80, Q-83; NFR-04, NFR-07
