# Thiết kế đợt 7: Đặt món, chốt đơn, giao nhận và các tác vụ theo lịch

> Đầu ra của bước "Trước khi lập trình giao diện" (`docs/dev-guides/quy-tac-phat-trien.md` mục 3.1) cho đợt 7 của `sitemap-va-phan-quyen.md` mục 5.2, chế độ một phiên (ADR-008 cập nhật 25/11/2026), kiểm tra độc lập bằng `qa-reviewer` và `security-reviewer` sau lượt 7b và 7c. Viết ngày 25/11/2026 theo đặc tả UC-32, UC-34, UC-37, UC-38, phần UC-29 hoãn từ đợt 6 (`dot-6-ca-an-thuc-don.md` mục 7), BR-17.4, BR-19.3, BR-21.2, BR-26.10, Q-55, Q-74, Q-80, Q-81, Q-83, Q-92. Trạng thái: Đã xác nhận, Mai Văn Khai xác nhận ngày 25/11/2026 (mục 8 như đề xuất, riêng đề xuất 2 giữ nút dự phòng).

Đợt chia ba lượt nối tiếp, mỗi lượt một phiên, nối bằng `/handoff`:

| Lượt | Nội dung | Mục |
|---|---|---|
| 7a | Danh mục loại bữa nạp sẵn; tác vụ chuyển trạng thái hợp đồng và bảng giá; tác vụ mở ca (lấp ô trống, ẩn dòng), mở ca khi công bố muộn, nhắc công bố 17:00 Thứ Sáu, báo tới giờ mở mà chưa công bố | 2 |
| 7b | UC-32 đặt món (trang nhân viên), UC-34 chốt đơn, hủy lượt đặt khi vô hiệu hóa nhân viên | 3, 4 |
| 7c | UC-37 giao hàng (trang điện thoại của nhà cung cấp), UC-38 xác nhận nhận hàng, nhắc đơn tồn hằng ngày | 5, 6 |

Kiểm hiệu năng NFR-04 (BR-32.11) bỏ qua trong đợt này theo yêu cầu của Mai Văn Khai ngày 25/11/2026.

## 1. Các trang

| Trang | Đường dẫn | Ai vào được | Nguồn | Lượt |
|---|---|---|---|---|
| Thực đơn và đặt món | `/employee/menu` | `EMPLOYEE` (Admin doanh nghiệp có cả vai trò này) | UC-32 | 7b |
| Đơn hàng của nhà cung cấp (phiếu giao nhận) | `/supplier/orders` | `SUPPLIER_ADMIN` | UC-37 bước 1, 2 | 7c |
| Phiếu giao nhận | `/supplier/orders/:id` | `SUPPLIER_ADMIN` | UC-37 bước 3 đến 6, luồng 3a | 7c |
| Đơn hàng của doanh nghiệp | `/company/orders` | `COMPANY_ADMIN` | UC-38 bước 1 | 7c |
| Chi tiết đơn, xác nhận nhận hàng | `/company/orders/:id` | `COMPANY_ADMIN` | UC-38 bước 2 đến 5, luồng 1a | 7c |

Ba trang chờ `todo` trong `router.tsx` (`/employee/menu`, `/supplier/orders/*`, `/company/orders/*`) được thay bằng trang thật. Admin doanh nghiệp có thêm mục "Thực đơn" trỏ `/employee/menu` để tự đặt món (Admin kế thừa Nhân viên).

Nhãn trạng thái đơn: `CLOSED` "Đã chốt", `DELIVERING` "Đang giao", `DELIVERED` "Đã giao", `COMPLETED` "Hoàn thành". Nhãn lượt đặt: `PLACED` "Đã đặt", `LOCKED` "Đã chốt", `CANCELLED` "Đã hủy". Nhãn tình trạng ca: "Chưa mở" (kèm "Mở lúc <giờ, ngày>"), "Đang mở, đặt trước <giờ đóng>", "Đã đóng".

## 2. Lượt 7a: dữ liệu khởi tạo và tác vụ theo lịch

### 2.1. Danh mục loại bữa (BR-26.2, BR-26.10)

V17 nạp bốn loại bữa, bỏ qua dòng đã có tên trùng (không phân biệt hoa thường, theo chỉ mục `ux_meal_type_name`), nên không đè giờ mẫu mà Quản trị đã sửa:

| Loại bữa | Giờ mở mẫu | Giờ đóng mẫu | Giờ giao mẫu | Nguồn |
|---|---|---|---|---|
| Sáng | 14:00 (ngày hôm trước) | 20:00 (ngày hôm trước) | 06:30 | Đề xuất |
| Trưa | 14:00 (ngày hôm trước) | 09:00 | 11:15 | Q-80 (4) |
| Chiều | 08:00 | 11:00 | 15:00 | Đề xuất |
| Tối | 08:00 | 14:00 | 17:30 | Đề xuất |

Bảng chỉ lưu giờ; ngày của giờ mẫu do giao diện suy như đợt 6 (giờ mở hoặc đóng muộn hơn hoặc bằng giờ giao là ngày hôm trước).

### 2.2. Tác vụ chuyển trạng thái hợp đồng và bảng giá (BR-17.4, BR-19.3, BR-21.2)

Tác vụ `ContractStatusJob` quét mỗi phút, mỗi bản ghi một giao dịch, nên chạy lại không tạo trùng và tự chạy bù khi server khởi động lại (NFR-06):

| Điều kiện (ngày theo `Clock`, Asia/Ho_Chi_Minh) | Chuyển | Thông báo |
|---|---|---|
| Hợp đồng `CONFIRMED`, ngày bắt đầu không sau hôm nay | `ACTIVE` | Hai bên, như `notifyActivated` hiện có (BR-19.3) |
| Hợp đồng `ACTIVE`, ngày kết thúc trước hôm nay | `EXPIRED` | Không (email nhắc và thông báo kết thúc thuộc UC-21) |
| Bảng giá `CONFIRMED`, ngày hiệu lực không sau hôm nay | `ACTIVE`; các phiên bản trước của cặp sang `SUPERSEDED` (`supersedeBefore` hiện có) | Không |

`TERMINATING` sang `TERMINATED` cần ngày chấm dứt của UC-21, chưa có nên chưa làm. Hai nút của đợt 5 ("Chuyển hiệu lực" của hợp đồng, "Áp dụng bảng giá") và endpoint `POST /api/company/contracts/{id}/activate`, `POST /api/company/price-lists/{id}/activate` được giữ làm đường dự phòng khi tác vụ không chạy hoặc bị lỗi; chú thích `shortcut` trong mã đổi thành ghi chú dự phòng. Nút chỉ hiện khi đã tới ngày mà trạng thái vẫn là `CONFIRMED` (mục 8, đề xuất 2).

### 2.3. Tác vụ mở ca (BR-29.5, BR-29.9, Q-55, Q-74)

Tác vụ `ShiftOpenJob` quét mỗi phút các ngày của ca (`shift_day`) có `opened = false`, `open_at` không sau hiện tại, `close_at` sau hiện tại, thực đơn tuần `PUBLISHED`, ngày phục vụ nằm trong thời hạn hợp đồng (`ContractRules.coversServiceDate`) và hợp đồng thuộc `CONFIRMED_UNFINISHED`. Mỗi ngày của ca một giao dịch, khóa dòng `shift_day` (`SELECT ... FOR UPDATE`):

1. Mỗi ô trống: điền món mặc định của thực đơn phục vụ cho cơ cấu món đó nếu món còn `ACTIVE` và thuộc nhóm món của dòng (Q-80 (1)); không có thì đặt `hidden = true`.
2. Ghi `menu_cell_history` cho từng ô được điền hoặc bị ẩn, người đổi để trống (hệ thống).
3. Đặt `opened = true`.
4. Có ô bị ẩn hoặc được điền tự động: gửi email cho nhà cung cấp và Admin doanh nghiệp, mỗi thực đơn phục vụ một dòng, vd "Suất thường 02/11 thiếu 1 món: Tráng miệng 3".

Số lượng chọn trong ngày không lưu, tính lúc đọc thực đơn (mục 3.2): n trong ngày bằng số nhỏ hơn giữa n và số dòng còn hiện của nhóm; bằng số dòng còn hiện thì nhóm đi kèm; nhóm không còn dòng nào thì ẩn; phần không còn món chính nào thì không chọn được (Q-55, Q-74).

Ngày của ca thuộc thực đơn tuần chưa công bố khi tới giờ mở: không mở; gửi email ngay cho nhà cung cấp và Admin doanh nghiệp "Thực đơn tuần <số tuần> của hợp đồng <số> chưa công bố nên ca <loại bữa> <ngày> chưa mở đặt món." (đề xuất), mỗi thực đơn tuần một lần (khóa chống trùng của `notification_outbox`).

### 2.4. Mở ca khi công bố muộn (BR-29.5, UC-29 bước 7)

`WeeklyMenuService.publish` sau khi chuyển `PUBLISHED` gọi ngay phần mở ca của mục 2.3 cho các ngày của tuần có `open_at` không sau hiện tại và `close_at` sau hiện tại, trong cùng giao dịch. Giờ đóng giữ nguyên. Ngày đã qua giờ đóng thì không mở.

### 2.5. Nhắc công bố 17:00 Thứ Sáu (BR-29.4, Q-12)

Tác vụ `WeeklyMenuReminderJob` quét mỗi phút; từ 17:00 Thứ Sáu, với mỗi hợp đồng thuộc `CONFIRMED_UNFINISHED` có ít nhất một ca và tuần kế tiếp (Thứ Hai sau đó) giao với thời hạn hợp đồng, nếu thực đơn tuần kế tiếp chưa khởi tạo hoặc còn `DRAFT`: gửi email nhắc nhà cung cấp và báo Admin doanh nghiệp "Thực đơn tuần <số tuần> của hợp đồng <số> chưa được công bố." (đề xuất). Khóa chống trùng theo (hợp đồng, tuần, người nhận) nên mỗi tuần gửi một lần.

## 3. Lượt 7b: UC-32 Đặt món

### 3.1. Bố cục trang `/employee/menu` (ưu tiên điện thoại, BR-32.13)

- Đầu trang: tuần đang xem dạng "Tuần 49/2026 (30/11/2026 đến 06/12/2026)", mặc định tuần hiện tại, nút "Tuần trước", "Tuần sau" (lùi, tiến một tuần; không lùi trước tuần hiện tại; BR-32.13).
- Hàng thẻ ngày cuộn ngang; mỗi thẻ ghi thứ, ngày và số ca đang mở. Mặc định chọn ngày đầu tiên có ca đang mở, không có thì ngày đầu tiên có ca.
- Mỗi ca của ngày là một thẻ: loại bữa, tên nhà cung cấp, "Giao tại: <địa chỉ giao hàng>", tình trạng ca, lượt đặt hiện có ("Đã đặt Suất thường, Phần mặn: Cá basa sốt cà, ...").
- Ca đang mở: bấm thẻ mở khung chọn (trang con trên điện thoại, hộp thoại trên máy tính): chọn gói (chỉ tên, không giá, BR-32.2), chọn phần, mỗi nhóm có lựa chọn hiện ô chọn "Chọn 1 trong 2" (hoặc "Chọn từ 1 tới n trong m"), nhóm đi kèm hiện danh sách món. Nút "Đặt món"; với lượt `PLACED` thì nút "Lưu" và "Hủy đặt món" (`ConfirmDialog`).
- Không có ca nào trong khoảng: câu 2.1 "Không có ca nào đang mở hoặc sắp mở."
- Hiển thị giờ "Đặt trước 09:00" (BR-32.3). Giao diện kiểm số món chọn cùng câu với backend (6.3).
- Không hiện ảnh món trong đợt này (mục backlog số 3 về CSP của ảnh vẫn mở).

### 3.2. Quy tắc

- Nhân viên thấy các ngày của ca thuộc thực đơn tuần `PUBLISHED` của mọi hợp đồng `CONFIRMED_UNFINISHED` của doanh nghiệp mình, ngày phục vụ trong thời hạn (BR-32.1, BR-29.5).
- Tình trạng ca: "Đang mở" khi `opened = true`, `closed = false` và hiện tại trước `close_at`; "Chưa mở" khi `opened = false` và hiện tại trước `open_at`; còn lại "Đã đóng". Ngày chưa mở vẫn hiện thực đơn để xem trước.
- Gói của ca lấy từ các ô của ngày theo thực đơn phục vụ, cơ cấu theo bản chép của gói trong phiên bản áp dụng ngày phục vụ (`PriceLookup.versionFor`), bỏ dòng `hidden` và số lượng chọn trong ngày như mục 2.3.
- Giao dịch đặt, đổi, hủy: khóa `shift_day` (`FOR UPDATE`), kiểm `opened`, `closed = false` và giờ server trước `close_at` (đúng giờ đóng là đã đóng, BR-32.3, BR-34.10), kiểm cơ cấu (BR-32.5), rồi ghi. Ràng buộc một suất mỗi loại bữa mỗi ngày bảo đảm bằng chỉ mục duy nhất có điều kiện trên `meal_registration (employee_id, service_date, meal_type_id) WHERE status <> 'CANCELLED'` (BR-32.4, Q-83); vi phạm chỉ mục trả câu 6.2.
- Đổi lượt đặt (luồng 3a) giữ nguyên dòng, cập nhật gói, phần, món, `placed_at`. Hủy (luồng 3b) chuyển `CANCELLED`; đặt lại sau khi hủy tạo lượt mới (Q-83).
- Đổi sang ca khác (khác ngày hay khác loại bữa) không cho; muốn thì hủy rồi đặt mới.
- Nhân viên bị vô hiệu hóa (UC-04): các lượt `PLACED` của ca chưa chốt chuyển `CANCELLED` trong cùng giao dịch (`EmployeeService.cancelOpenBookings`, đang là hàm rỗng).

### 3.3. Trang `/employee/bookings` Suất đã đặt (luồng 1a, BR-32.14; bổ sung 01/12/2026)

- Vào từ mục "Suất đã đặt" trên thanh điều hướng của nhân viên và nút "Suất đã đặt" trên trang Thực đơn (Admin doanh nghiệp dùng nút này).
- Đầu trang: hai ô "Từ ngày", "Đến ngày", mặc định 30 ngày trước tới 13 ngày sau hôm nay; khoảng sai hoặc dài hơn 92 ngày thì hiện câu lỗi 1a.2.1.
- Mỗi thẻ, mới nhất trước: thứ, ngày phục vụ, loại bữa, huy hiệu trạng thái (Đã đặt, Đã chốt, Đã hủy), tên NCC, gói, phần và các món. Không có giá. Không có lượt nào thì hiện "Chưa có suất nào trong khoảng ngày này."

## 4. Lượt 7b: UC-34 Chốt đơn

Tác vụ `ShiftCloseJob` quét mỗi phút các `shift_day` có `opened = true`, `closed = false`, `close_at` không sau hiện tại. Mỗi ngày của ca một giao dịch riêng (`REQUIRES_NEW`); lỗi ở một ca thì giao dịch đó lùi lại, ghi nhật ký, ca được chạy lại ở lần quét sau (BR-34.7):

1. Khóa `shift_day`, đặt `closed = true` (BR-34.10).
2. Lượt `PLACED` sang `LOCKED`.
3. Không có lượt nào: không tạo đơn, gửi email "Ca <loại bữa> <dd/MM>: 0 suất" cho nhà cung cấp và Admin doanh nghiệp (BR-34.4).
4. Có lượt: một đơn `REGULAR` `CLOSED` cho hợp đồng (mỗi `shift_day` thuộc đúng một hợp đồng nên mỗi ca một đơn, BR-34.2). Mã đơn `<số hợp đồng>-<yyyyMMdd>-<nn>`, nn bằng số đơn đã có của hợp đồng trong ngày phục vụ cộng 1, hai chữ số, có chỉ mục duy nhất (hợp đồng, ngày phục vụ, số thứ tự) (BR-34.9, Q-92). Bản sao địa chỉ giao hàng (`Address.fullText` kèm tên điểm, người nhận, số điện thoại), giờ giao dự kiến bằng `delivery_at`.
5. Dòng đơn (BR-34.6, BR-34.8), lưu bản sao mã gói, tên gói, tên phần, mã món, tên món:
   - Dòng suất: một dòng cho mỗi (gói, phần) có lượt đặt, số suất, đơn giá của gói trong phiên bản áp dụng ngày phục vụ (BR-34.3). Số giao, số nhận ghi trên dòng này.
   - Dòng món: một dòng cho mỗi (gói, phần, món) của nhóm có lựa chọn, số phần bằng số lượt chọn món đó; món của nhóm đi kèm có số phần bằng số suất của phần. Không có đơn giá.
6. Gán `meal_order_id` cho các lượt `LOCKED`, gửi email "Đã chốt ca <loại bữa> <dd/MM>: <số suất> suất." cho nhà cung cấp và Admin doanh nghiệp.

Ngày của ca không bao giờ mở (thực đơn tuần chưa công bố tới giờ đóng) không có lượt đặt nên không có đơn; tác vụ bỏ qua.

## 5. Lượt 7c: UC-37 Giao hàng

### 5.1. Danh sách `/supplier/orders`

- Mặc định hôm nay; ô chọn ngày để xem ngày khác. Hôm nay hiện các đơn `CLOSED`, `DELIVERING`, `DELIVERED` (BR-37.8) và đơn `COMPLETED` ở cuối; ngày khác hiện mọi đơn của ngày đó.
- Mỗi thẻ: mã đơn kèm loại bữa, doanh nghiệp, địa chỉ giao, giờ giao dự kiến, tổng số suất, trạng thái. Có khung riêng "Đơn của ngày trước chưa hoàn thành" khi còn (BR-37.9).

### 5.2. Phiếu giao nhận `/supplier/orders/:id` (BR-37.1, BR-37.6, ưu tiên điện thoại)

- Đầu phiếu: mã đơn, loại bữa, ngày phục vụ, doanh nghiệp, địa chỉ giao (bản sao), người nhận, số điện thoại, ghi chú giao hàng, giờ giao dự kiến, trạng thái, giờ xuất giao, giờ giao thực tế.
- Bảng số suất theo gói và phần; dưới mỗi phần là số phần theo món.
- `CLOSED`: nút "Xuất giao" (bước 3).
- `DELIVERING`: mỗi dòng suất có ô "Số giao" (mặc định bằng số suất, chỉ được giảm), ô "Lý do giao thiếu" hiện khi có dòng giảm; nút "Đã giao" (bước 5).
- `DELIVERED`: hiện số giao; nút "Đánh dấu hoàn thành" chỉ bật khi đã qua 2 giờ kể từ giờ giao thực tế, trước đó ghi "Chỉ được đánh dấu hoàn thành sau <giờ>" (luồng 3a).
- `COMPLETED`: số giao, số nhận, lý do, người xác nhận; hợp đồng chu kỳ Ngày thì khung "Chờ doanh nghiệp thanh toán trước khi bàn giao" (BR-37.7; phần thanh toán làm ở đợt 8, nên đợt 7 luôn hiện khung này với đơn `COMPLETED` của hợp đồng chu kỳ Ngày).

## 6. Lượt 7c: UC-38 Xác nhận nhận hàng

- `/company/orders`: mặc định hôm nay, ô chọn ngày; mỗi thẻ mã đơn, loại bữa, nhà cung cấp, số suất, trạng thái; đơn `DELIVERED`, `DELIVERING` có nhãn "Chờ nhận hàng".
- `/company/orders/:id`: bảng gói và phần với số suất, số giao, ô "Số thực nhận" (mặc định bằng số giao); ô "Lý do chênh lệch" bắt buộc khi có dòng nhỏ hơn số giao; nút "Xác nhận nhận hàng". Đơn `DELIVERING` (luồng 1a) ghi chú "Nhà cung cấp chưa bấm Đã giao; giờ giao sẽ ghi bằng thời điểm xác nhận." và số giao lấy bằng số suất.
- `COMPLETED`: giá trị đơn bằng tổng (số nhận nhân đơn giá đã lưu) (BR-38.4), người và thời điểm xác nhận, hoặc "Nhà cung cấp đánh dấu hoàn thành". Chu kỳ Ngày: hiện số tiền cần thanh toán và câu 5a.1; tạo bảng kê làm ở đợt 8.
- Nhà cung cấp đánh dấu hoàn thành thì giá trị đơn tính bằng số giao (BR-37.5).
- Luồng 2a (BR-38.7, bổ sung 01/12/2026, sửa 02/12/2026): mỗi khối dòng suất (vd "Suất thường · Phần mặn", "30 suất, giao 30, nhận 30") có "30 suất" là liên kết và nút "Xem" bên dưới khối; bấm một trong hai thì mở hoặc ẩn bảng nhân viên đặt của đúng dòng đó: Mã NV, Họ tên, Phòng ban, Món, sắp theo mã nhân viên. Danh sách của đơn tải một lần khi mở dòng đầu tiên. Phiếu giao nhận của NCC không có phần này.

Tác vụ `OverdueOrderJob` lúc 08:00 hằng ngày (quét mỗi phút, khóa chống trùng theo ngày): đơn `CLOSED`, `DELIVERING`, `DELIVERED` có ngày phục vụ trước hôm nay thì gửi một email tổng hợp cho nhà cung cấp và Admin doanh nghiệp của hợp đồng "Còn <n> đơn chưa hoàn thành: <mã đơn, ...>." (đề xuất) (BR-37.9). Không tự hoàn thành đơn.

## 7. Ngoài phạm vi đợt 7

| Việc | Quy tắc | Làm ở |
|---|---|---|
| Hủy lượt đặt và thông báo khi hợp đồng bị hủy, chấm dứt; `TERMINATING` sang `TERMINATED`; nhắc 30 ngày trước hạn | BR-32.12, BR-21.1, BR-21.7 | UC-21 |
| Bảng kê của đơn chu kỳ Ngày, thanh toán trước bàn giao | BR-37.7, BR-38.6 | Đợt 8 (UC-22) |
| Kiểm hiệu năng 100 người đồng thời | NFR-04, BR-32.11 | Bỏ qua theo yêu cầu, ghi backlog |
| Số đếm "đơn hôm nay", "đơn chờ nhận hôm nay" trên trang tổng quan | Sitemap mục 6 | Ghi backlog (đợt dọn cuối) |
| Ảnh món trên trang nhân viên | Backlog số 3 | Chưa hiện ảnh |
| Chuông thông báo trong ứng dụng | UC-41 | Đợt 9; đợt 7 chỉ email |

## 8. Cần xác nhận

| Số | Vấn đề | Đề xuất |
|---|---|---|
| 1 | Chia lượt | Ba lượt 7a, 7b, 7c, mỗi lượt một phiên; `qa-reviewer` và `security-reviewer` chạy sau 7b và sau 7c |
| 2 | Hai nút chuyển trạng thái thủ công của đợt 5 | Đã chốt (Mai Văn Khai, 25/11/2026): giữ làm đường dự phòng khi tác vụ không chạy hoặc lỗi; tác vụ mục 2.2 là đường chính. Hai thao tác cùng khóa dòng và kiểm trạng thái nên chạy trùng không gây lỗi |
| 3 | Chu kỳ quét của tác vụ | Mọi tác vụ quét mỗi phút (`fixedDelay` 60 giây), điều kiện theo mốc thời gian đã lưu; vì vậy chạy đúng giờ trong vòng một phút và tự chạy bù khi khởi động lại, không cần biểu thức cron riêng |
| 4 | Giờ mẫu Sáng, Chiều, Tối | Như bảng mục 2.1 (đặc tả chỉ ghi Trưa) |
| 5 | Lịch sử lấp ô | `menu_cell_history.changed_by_id` cho phép để trống, nghĩa là hệ thống |
| 6 | Báo tới giờ mở mà chưa công bố, nhắc 17:00 Thứ Sáu | Chống trùng bằng `dedupe_key` của `notification_outbox`, không thêm cột |
| 7 | Cột phi chuẩn của lượt đặt | `meal_registration` thêm `service_date`, `meal_type_id` để làm chỉ mục duy nhất BR-32.4, `updated_at` |
| 8 | Dòng đơn | `order_line` thêm `line_type` (`PORTION`, `DISH`); số giao, số nhận, đơn giá chỉ có ở dòng `PORTION` |
| 9 | Lý do giao thiếu, lý do nhận thiếu | Một ô lý do cho cả đơn ở mỗi bước: `meal_order.delivery_note` (UC-37), `receipt_note` (UC-38); không dùng `order_line.shortage_reason` |
| 10 | Cột thêm của đơn | `meal_order`: `seq_no`, `expected_delivery_at`, `dispatched_at`, `completed_at`, `completed_by_type` (`COMPANY`, `SUPPLIER`), `confirmed_by_id`, `total_amount`, `version`; chỉ mục duy nhất (`contract_id`, `service_date`, `seq_no`) và (`shift_day_id`, `type`) |
| 11 | Khóa đồng thời giao nhận | Xuất giao, Đã giao, Hoàn thành, Xác nhận nhận hàng đều khóa dòng `meal_order`, kiểm trạng thái rồi ghi; trạng thái đã đổi thì 409 câu tương ứng (6.2 của UC-37, 2.1 của UC-38) |
| 12 | Câu thông báo đặc tả không ghi | Các câu có đánh dấu "(đề xuất)" ở mục 10 |
| 13 | Phân trang | Không phân trang (danh sách theo ngày) |

## 9. Ma trận kiểm thử

Mã ca `T7-xx` ghi trong `@DisplayName` của test backend hoặc tên test Vitest, Playwright. Loại: B tích hợp backend, V Vitest, E Playwright, R responsive. Test tác vụ gọi thẳng phương thức quét với `Clock` giả, không chờ lịch.

### 9.1. Lượt 7a

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T7-01 | Cơ sở dữ liệu mới sau V17 | B | Có đủ Sáng, Trưa, Chiều, Tối với giờ mẫu mục 2.1; loại bữa tên "trưa" có sẵn không bị nhân đôi |
| T7-02 | Hợp đồng `CONFIRMED` tới ngày bắt đầu | B | Sang `ACTIVE`, email hai bên; chạy lần hai không gửi thêm |
| T7-03 | Hợp đồng `CONFIRMED` chưa tới ngày bắt đầu; `ACTIVE` chưa quá ngày kết thúc | B | Giữ nguyên |
| T7-04 | Hợp đồng `ACTIVE` quá ngày kết thúc | B | Sang `EXPIRED` |
| T7-05 | Bảng giá `CONFIRMED` tới ngày hiệu lực | B | Sang `ACTIVE`, phiên bản trước `SUPERSEDED`; chạy lại không đổi gì |
| T7-06 | Bấm nút dự phòng sau khi tác vụ đã chuyển `ACTIVE`; tác vụ chạy sau khi đã bấm nút | B | 200 không đổi gì, không gửi email lần hai |
| T7-07 | Mở ca: ô trống có món mặc định còn `ACTIVE` | B | Ô được điền, có dòng lịch sử, `opened = true` |
| T7-08 | Mở ca: ô trống không có món mặc định, hoặc món mặc định đã ngừng | B | Ô `hidden`, email "<thực đơn phục vụ> <dd/MM> thiếu 1 món: <cơ cấu món>" cho nhà cung cấp và Admin doanh nghiệp |
| T7-09 | Mở ca khi tuần chưa công bố | B | Không mở; email báo một lần dù quét nhiều lần |
| T7-10 | Công bố muộn: ngày đã qua giờ mở, chưa tới giờ đóng | B | Ngày đó `opened = true` ngay sau công bố; ngày đã qua giờ đóng không mở |
| T7-11 | Ngày ngoài thời hạn hợp đồng hoặc hợp đồng `CANCELLED` | B | Không mở |
| T7-12 | 17:00 Thứ Sáu, tuần kế tiếp chưa khởi tạo hoặc `DRAFT` | B | Email nhắc nhà cung cấp và Admin doanh nghiệp một lần; tuần đã `PUBLISHED` không nhắc; trước 17:00 không nhắc |
| T7-13 | Số lượng chọn trong ngày khi nhóm còn ít dòng hơn n, nhóm hết dòng, phần hết món chính | B | n giảm, nhóm đi kèm, nhóm ẩn, phần không chọn được (kiểm qua API thực đơn của nhân viên ở 7b) |

### 9.2. Lượt 7b: UC-32

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T7-20 | Xem thực đơn: ca của hai nhà cung cấp, ca chưa mở, đang mở, đã đóng; không có trường giá | B, E | 200 đúng tình trạng; JSON không có giá (BR-32.2) |
| T7-21 | Không có ca nào trong tuần | B, E | Danh sách rỗng; trang hiện "Không có ca nào đang mở hoặc sắp mở." |
| T7-22 | Thực đơn tuần `DRAFT` hoặc hợp đồng của doanh nghiệp khác | B | Không xuất hiện |
| T7-23 | Đặt đúng cơ cấu | B, E | 201 `PLACED`, câu "Đã đặt <gói>, <phần>, <các món> cho bữa <loại bữa> <thứ, dd/MM/yyyy>." |
| T7-24 | Đặt khi ca đã đóng, kể cả đúng giờ đóng (09:00:00) | B | 409 "Ca đã đóng đặt món lúc <giờ đóng>. Không thể đặt hoặc sửa." |
| T7-25 | Đặt khi ca chưa mở | B | 409 cùng nhóm câu: "Ca chưa mở đặt món." (đề xuất) |
| T7-26 | Đã có suất cùng loại bữa trong ngày (cùng hoặc khác nhà cung cấp) | B, E | 409 "Bạn đã có suất bữa <loại bữa> ngày <dd/MM/yyyy> của <tên NCC>." |
| T7-27 | Hai yêu cầu đặt cùng lúc cho cùng loại bữa và ngày | B | Đúng một thành công, một 409 câu T7-26 |
| T7-28 | Nhóm có lựa chọn chưa chọn món, chọn quá n, chọn món không thuộc nhóm hoặc dòng bị ẩn | B, V | 400 "Vui lòng chọn ít nhất 1 và tối đa <n> món ở nhóm <tên nhóm món> của <tên phần>."; món lạ thì 400 cùng câu |
| T7-29 | Đổi lượt đặt khi ca mở (luồng 3a) | B, E | 200, gói, phần, món mới |
| T7-30 | Hủy (luồng 3b), rồi đặt lại | B, E | `CANCELLED`; đặt lại tạo lượt mới (Q-83) |
| T7-31 | Đổi hoặc hủy sau giờ đóng | B | 409 câu T7-24 |
| T7-32 | Sửa, hủy lượt đặt của nhân viên khác; đặt cho `shift_day` của doanh nghiệp khác | B | 404 |
| T7-33 | Vô hiệu hóa nhân viên có lượt `PLACED` | B | Lượt sang `CANCELLED`; lượt `LOCKED` giữ nguyên |
| T7-34 | Admin doanh nghiệp đặt món | B | 201 (vai trò `EMPLOYEE` kế thừa) |
| T7-35 | Hàm kiểm lựa chọn phía giao diện | V | Đúng câu 6.3 |

### 9.3. Lượt 7b: UC-34

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T7-40 | Chốt ca có lượt đặt của hai gói, một suất chọn hai món | B | Một đơn `CLOSED` mã `<số HĐ>-<yyyyMMdd>-01`; dòng suất đúng số suất, đơn giá theo phiên bản ngày phục vụ; dòng món đúng số phần (món chọn nhiều tính mỗi món một phần; món đi kèm bằng số suất của phần); lượt sang `LOCKED`; email "Đã chốt ca Trưa 26/10: <n> suất." |
| T7-41 | Hai ca cùng ngày cùng hợp đồng | B | Mã -01, -02 theo thứ tự chốt |
| T7-42 | Ca không có lượt đặt | B | Không tạo đơn, không giữ số; email "Ca Trưa 26/10: 0 suất" |
| T7-43 | Chạy tác vụ hai lần; chạy bù sau khi qua giờ đóng nhiều ca | B | Không đơn trùng; mọi ca quá giờ được chốt |
| T7-44 | Lỗi khi tạo đơn của một ca | B | Ca đó không có đơn, `closed` vẫn `false`, ca khác vẫn chốt; lần quét sau chốt được |
| T7-45 | Đặt món đồng thời với tác vụ chốt | B | Lượt đặt hoặc nằm trong đơn, hoặc bị 409; không có lượt `PLACED` sau khi chốt |
| T7-46 | Đổi tên gói, tên món sau khi chốt | B | Dòng đơn giữ tên cũ (BR-34.8) |
| T7-47 | Bảng giá mới hiệu lực sau ngày phục vụ | B | Đơn giữ đơn giá cũ (BR-34.3) |

### 9.4. Lượt 7c: UC-37, UC-38

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T7-50 | Danh sách hôm nay của nhà cung cấp | B, E | Đơn `CLOSED`, `DELIVERING`, `DELIVERED` và `COMPLETED`; đơn ngày trước chưa hoàn thành ở khung riêng |
| T7-51 | Xuất giao đơn `CLOSED` | B, E | `DELIVERING`, ghi giờ xuất giao, email Admin doanh nghiệp "Đơn <loại bữa> <dd/MM> đang được giao." |
| T7-52 | Xuất giao đơn không phải `CLOSED`; Đã giao đơn không phải `DELIVERING` | B | 409 "Trạng thái đã thay đổi, vui lòng tải lại." |
| T7-53 | Đã giao với số giao mặc định | B, E | `DELIVERED`, giờ giao thực tế, email Admin doanh nghiệp |
| T7-54 | Số giao lớn hơn số suất; nhỏ hơn mà không có lý do | B, V | 400 "Số giao không được lớn hơn số suất của đơn; giao thiếu thì ghi lý do." |
| T7-55 | Đã giao khi doanh nghiệp đã xác nhận lúc `DELIVERING` | B | 409 "Doanh nghiệp đã xác nhận nhận hàng cho đơn này." |
| T7-56 | Đánh dấu hoàn thành trước 2 giờ; sau 2 giờ | B, E | 409 "Chỉ được đánh dấu hoàn thành sau <HH:mm>."; sau đó `COMPLETED`, số nhận bằng số giao, giá trị đơn, email Admin doanh nghiệp "Đơn <loại bữa> <dd/MM> đã được đánh dấu hoàn thành." |
| T7-57 | Xác nhận nhận hàng đơn `DELIVERED` có thiếu kèm lý do | B, E | `COMPLETED`, giá trị đơn bằng tổng số nhận nhân đơn giá, email nhà cung cấp "Doanh nghiệp đã xác nhận nhận <n> suất của đơn <loại bữa> <dd/MM>." |
| T7-58 | Xác nhận đơn `DELIVERING` (luồng 1a) | B | Giờ giao bằng thời điểm xác nhận, đánh dấu "Giờ giao do doanh nghiệp ghi", số giao bằng số suất |
| T7-59 | Số nhận lớn hơn số giao; nhỏ hơn mà không lý do | B, V | 400 "Số suất thực nhận không được lớn hơn số suất đã giao."; 400 "Vui lòng ghi lý do chênh lệch." |
| T7-60 | Xác nhận đơn đã `COMPLETED` do nhà cung cấp đánh dấu | B | 409 "Đơn đã được nhà cung cấp đánh dấu hoàn thành; số suất đã giao được coi là số suất chấp nhận." |
| T7-61 | Hợp đồng chu kỳ Ngày, đơn `COMPLETED` | B, E | Phiếu và trang đơn hiện "Chờ doanh nghiệp thanh toán trước khi bàn giao" |
| T7-62 | Nhắc đơn tồn lúc 08:00 | B | Một email tổng hợp mỗi người nhận mỗi ngày; không tự hoàn thành đơn |

### 9.5. Phân quyền và responsive (mọi endpoint mới)

| Mã | Tình huống | Loại | Kết quả mong đợi |
|---|---|---|---|
| T7-70 | Không có token | B | 401 ở mọi endpoint `/api/employee/**`, `/api/supplier/orders/**`, `/api/company/orders/**` |
| T7-71 | Sai vai trò: nhà cung cấp gọi `/api/employee/**`, nhân viên gọi `/api/company/orders/**`, doanh nghiệp gọi `/api/supplier/orders/**` | B | 403 |
| T7-72 | Đơn của nhà cung cấp khác, của doanh nghiệp khác | B | 404 |
| T7-73 | Ảnh năm trang mới ở 375 x 812 và 1280 x 800 | R | Không tràn ngang, nút bấm được |

## 10. Hợp đồng API

Quy ước như các đợt trước: `ProblemDetail` có `detail` là câu thông báo, `errors` theo trường khi 400; bản ghi của tổ chức khác trả 404; ngày `yyyy-MM-dd`, thời điểm ISO 8601, "hiện tại" từ `Clock` (Asia/Ho_Chi_Minh). Package Java module `order` (lượt 7b, 7c); tác vụ trong `www.n14.scheduler`.

### 10.1. Thay đổi cơ sở dữ liệu

| Migration | Bảng | Thay đổi | Lượt |
|---|---|---|---|
| V17 | `meal_type` | Nạp bốn loại bữa (`INSERT ... ON CONFLICT DO NOTHING`) | 7a |
| V17 | `menu_cell_history` | `changed_by_id` bỏ NOT NULL | 7a |
| V18 | `meal_registration` | Thêm `service_date DATE NOT NULL`, `meal_type_id BIGINT NOT NULL` (FK), `updated_at TIMESTAMPTZ`; `status`, `placed_at` NOT NULL; chỉ mục duy nhất `(employee_id, service_date, meal_type_id) WHERE status <> 'CANCELLED'` | 7b |
| V18 | `meal_order` | Thêm `seq_no`, `expected_delivery_at`, `dispatched_at`, `completed_at`, `completed_by_type`, `confirmed_by_id` (FK `user_account`), `delivery_note`, `receipt_note`, `total_amount NUMERIC(14,0)`, `version`; `order_code`, `service_date`, `type`, `status` NOT NULL; chỉ mục duy nhất `(contract_id, service_date, seq_no)`, `(shift_day_id, type)`, `(order_code)` | 7b |
| V18 | `order_line` | Thêm `line_type VARCHAR(10) NOT NULL`; `package_code`, `package_name`, `portion_name`, `ordered_qty` NOT NULL | 7b |

Cập nhật `design/tools/domain_model.py`, `design/database/schema.sql`, ảnh ERD liên quan. Entity mới: `MealRegistration`, `RegistrationStatus`, `MealOrder`, `OrderStatus`, `OrderType`, `OrderLine`, `OrderLineType`.

### 10.2. Nhân viên (7b), nhóm `/api/employee/**` cho vai trò `EMPLOYEE`

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/employee/menu?from=` | `from` làm tròn về Thứ Hai, mặc định và không trước tuần hiện tại | 200 `EmployeeMenu { from, to, days: { date, weekday, shifts: MenuShift[] }[] }`, `from` là Thứ Hai, `to` là Chủ Nhật, gồm mọi ngày có ca trong tuần |
| POST | `/api/employee/bookings` | `BookingRequest { shiftDayId, servingMenuId, portionName, dishIds: number[] }` | 201 `{ booking: BookingView, message }`. 400 T7-28; 404 T7-32; 409 T7-24, T7-25, T7-26 |
| PUT | `/api/employee/bookings/{id}` | `BookingRequest` (`shiftDayId` phải trùng) | 200 `{ booking, message: "Đã lưu lựa chọn." (đề xuất) }`. Như trên |
| GET | `/api/employee/bookings?from=&to=` | mặc định 30 ngày trước tới 13 ngày sau hôm nay | 200 `MyBooking[] { id, serviceDate, weekday, mealTypeName, supplierName, status, packageName, portionName, dishes: string[] }`, mới nhất trước, gồm cả `LOCKED`, `CANCELLED`. 400 "Khoảng ngày không hợp lệ, tối đa 92 ngày." |
| DELETE | `/api/employee/bookings/{id}` | | 200 `{ message: "Đã hủy đặt món bữa <loại bữa> <dd/MM/yyyy>." (đề xuất) }`. 409 T7-24 |

`MenuShift { shiftDayId, mealTypeName, supplierName, deliveryAddress, openAt, closeAt, state: "NOT_OPEN" | "OPEN" | "CLOSED", booking: BookingView | null, menus: { servingMenuId, packageName, portions: { name, selectable, groups: { categoryName, role, choose: number, fixed: boolean, dishes: { id, name }[] }[] }[] }[] }`. `BookingView { id, status, packageName, portionName, dishes: { id, name }[] }`. Không có trường giá.

### 10.3. Nhà cung cấp (7c)

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/supplier/orders?date=` | `date` mặc định hôm nay | 200 `{ orders: OrderRow[], overdue: OrderRow[] }` |
| GET | `/api/supplier/orders/{id}` | | 200 `OrderDetail`. 404 |
| POST | `/api/supplier/orders/{id}/dispatch` | | 200 `{ order, message: "Đã xuất giao đơn <mã>." (đề xuất) }`. 409 T7-52 |
| POST | `/api/supplier/orders/{id}/deliver` | `{ lines: { lineId, deliveredQty }[], note }` | 200 `{ order, message }`. 400 T7-54; 409 T7-52, T7-55 |
| POST | `/api/supplier/orders/{id}/complete` | | 200 `{ order, message }`. 409 T7-56, T7-52 |

### 10.4. Doanh nghiệp (7c)

| Phương thức | Đường dẫn | Request | Response, lỗi |
|---|---|---|---|
| GET | `/api/company/orders?date=` | | 200 `OrderRow[]` |
| GET | `/api/company/orders/{id}` | | 200 `OrderDetail`. 404 |
| GET | `/api/company/orders/{id}/registrations` | | 200 `OrderRegistration[] { employeeCode, fullName, departmentName, packageCode, packageName, portionName, dishes: string[] }` theo mã nhân viên (BR-38.7). 404 đơn của doanh nghiệp khác; NCC 403 |
| POST | `/api/company/orders/{id}/receive` | `{ lines: { lineId, acceptedQty }[], note }` | 200 `{ order, message }`. 400 T7-59; 409 T7-60, T7-52 |

`OrderRow { id, orderCode, serviceDate, mealTypeName, companyName, supplierName, deliveryAddress, expectedDeliveryAt, totalPortions, status }`. `OrderDetail` thêm `receiverName, receiverPhone, deliveryInstruction, dispatchedAt, deliveredAt, deliveredTimeByCompany, completedAt, completedBy, confirmedByName, deliveryNote, receiptNote, billingCycle, awaitingPayment, totalAmount, completeAfter, portions: { lineId, packageCode, packageName, portionName, orderedQty, deliveredQty, acceptedQty, unitPrice, dishes: { dishCode, dishName, qty }[] }[]`. `unitPrice`, `totalAmount` chỉ trả cho nhà cung cấp và Admin doanh nghiệp.

## 11. Ghi chú khi làm

### 11.1. Lượt 7a (25/11/2026)

- V17 `V17__meal_types_and_jobs.sql`: nạp loại bữa, `menu_cell_history.changed_by_id` cho phép để trống, hai chỉ mục một phần `ix_shift_day_open_pending`, `ix_shift_day_close_pending` (chỉ mục đóng dùng ở lượt 7b).
- Ba tác vụ nằm trong một lớp `www.n14.scheduler.ScheduledJobs` (`transitionStatuses`, `openShifts`, `remindWeeklyMenus`), chu kỳ cấu hình bằng `app.jobs.scan-delay` (mặc định một phút) và `app.jobs.initial-delay`; profile test đặt 24 giờ để test tự gọi với `MutableClock`.
- Mở ca, báo chưa công bố, nhắc công bố nằm ở `MenuScheduleService`; `WeeklyMenuService.publish` gọi `openLate` trong cùng giao dịch.
- Hợp đồng `CONFIRMED` đã quá ngày kết thúc (tác vụ không chạy suốt thời hạn) chuyển thẳng `EXPIRED`, không báo hiệu lực.
- Ba loại email dùng chung mẫu `menu-notice.html`; người nhận là tài khoản nhà cung cấp đang hoạt động và Admin doanh nghiệp đang hoạt động; khóa chống trùng: báo lấp ô theo ngày của ca, báo chưa công bố theo thực đơn tuần, nhắc công bố theo hợp đồng và tuần.
- Email báo lấp ô ghi cả dòng "lấy món mặc định" ngoài dòng "thiếu n món", để nhà cung cấp biết ô nào được điền tự động.
- Giao diện không đổi: hai nút dự phòng đã chỉ hiện khi tới ngày mà trạng thái vẫn `CONFIRMED`.
- T7-13 (số lượng chọn trong ngày) kiểm qua API thực đơn của nhân viên ở lượt 7b.

### 11.2. Lượt 7b (25/11/2026)

- V18 `V18__meal_registration_and_order.sql` theo mục 10.1; thêm ba cột bản sao giao hàng của đơn `receiver_name`, `receiver_phone`, `delivery_instruction` (mục 10.4 `OrderDetail` cần, mục 10.1 chưa ghi). Cột của lượt 7c có sẵn trong V18, entity `MealOrder` mới ánh xạ phần dùng ở 7b.
- Module `order`: `BookingService` (UC-32), `OrderCloseService` (UC-34), `EmployeeMenuController` `/api/employee/**`; `SecurityConfig` thêm nhóm `/api/employee/**` cho vai trò `EMPLOYEE`. Tác vụ chốt là `ScheduledJobs.closeShifts`, quét mỗi phút như mục 8 đề xuất 3.
- Khóa khi đặt, đổi, hủy: khóa dòng `employee` rồi dòng `shift_day`, đọc giờ server sau khi có khóa. Khóa dòng nhân viên để hai yêu cầu ở hai nhà cung cấp khác nhau (khác dòng `shift_day`) vẫn chạy lần lượt, nên luôn trả câu 6.2 có tên nhà cung cấp; chỉ mục `ux_meal_registration_one_per_meal` là chốt chặn cuối.
- Tình trạng ca: "Chưa mở" khi `opened = false` và chưa tới giờ đóng (mục 3.2 ghi "trước `open_at`"), để trong khoảng tác vụ mở ca chưa chạy tới (tối đa một phút) ca không hiện "Đã đóng".
- Số lượng chọn trong ngày như mục 2.3; hai dòng cùng một món trong nhóm được gộp thành một món. Gói, phần không có trong thực đơn của ca hoặc phần không chọn được: 400 "Gói hoặc phần đã chọn không còn trong thực đơn của ca." (đề xuất). Món không thuộc nhóm có lựa chọn nào: 400 câu 6.3 của nhóm có lựa chọn đầu tiên.
- Lượt đặt lưu cả món đã chọn và món của nhóm đi kèm, nên dòng món của đơn đếm thẳng từ lượt đặt; dòng món sắp theo mã món. Đơn giá lấy từ bản chép gói mà lượt đặt trỏ tới (phiên bản áp dụng ngày phục vụ).
- Câu 6.1 ghi giờ đóng dạng HH:mm. Email chốt ca dùng mẫu `menu-notice.html`, khóa chống trùng theo ngày của ca; `MenuScheduleService.notifyParties` chuyển thành public để dùng chung.
- Giao diện: trang con trên điện thoại làm bằng hộp thoại gần trọn màn hình; ca chưa mở hoặc đã đóng mở được ở chế độ chỉ xem. Kịch bản E2E dùng hợp đồng bắt đầu hôm nay (tham số mới `terms` của `confirmedContract`) và ca mở từ 00:00 ngày hôm trước tới 23:00 ngày phục vụ; món vào ô qua món mặc định vì ngày đã tới giờ mở không sửa ô được (BR-29.6).
- Ma trận: T7-13, T7-20 đến T7-34, T7-40 đến T7-47, T7-70, T7-71 ở `BookingTests`, `OrderCloseTests`; T7-28, T7-35 ở `booking-rules.test.ts`; E2E `employee-menu.spec.ts` (T7-20, T7-21, T7-23, T7-26, T7-29, T7-30, kiểm không tràn ngang ở hai cỡ màn hình); `responsive.spec.ts` thêm `/employee/menu`. T7-45 kiểm bằng cách giữ giao dịch chốt mở trong lúc yêu cầu đặt chờ khóa.

### 11.3. Lượt 7c (25/11/2026)

- Không có migration cho phần giao nhận: cột của UC-37, UC-38 có từ V18, `delivered_at`, `delivered_time_by_company` có từ V1; entity `MealOrder` ánh xạ thêm, `OrderCompletedBy` (`COMPANY`, `SUPPLIER`) ghi vào `completed_by_type`.
- V19 `V19__order_code_per_supplier.sql` sửa lỗi của lượt 7b do E2E 7c tìm ra: số hợp đồng chỉ duy nhất trong một nhà cung cấp (V14), nên chỉ mục duy nhất `ux_meal_order_code` toàn hệ thống làm tác vụ chốt đơn lỗi mãi ở nhà cung cấp thứ hai có cùng số hợp đồng. Bỏ chỉ mục đó, thay bằng chỉ mục thường; mã đơn vẫn duy nhất theo hợp đồng nhờ `ux_meal_order_contract_date_seq`.
- Module `order`: `DeliveryService` (UC-37, UC-38, nhắc đơn tồn), `SupplierOrderController` (`/api/supplier/orders/**`), `CompanyOrderController` (`/api/company/orders/**`); `ScheduledJobs.remindOverdueOrders` quét mỗi phút, chạy từ 08:00, khóa chống trùng theo ngày và người nhận nên mỗi tài khoản nhận một email tổng hợp mỗi ngày.
- Mỗi thao tác khóa dòng `meal_order` rồi mới kiểm trạng thái (mục 8 đề xuất 11). Đơn của tổ chức khác trả 404 "Không tìm thấy đơn hàng.". Đã giao khi doanh nghiệp đã xác nhận trả câu 6.2 của UC-37; mọi trường hợp sai trạng thái khác trả "Trạng thái đã thay đổi, vui lòng tải lại.".
- Số giao, số nhận gửi theo `lineId` của dòng suất; dòng không gửi lấy mặc định (số suất, hoặc số giao); `lineId` không phải dòng suất của đơn trả 400 "Dòng đơn không thuộc đơn hàng này." (đề xuất). Lý do giao thiếu và lý do chênh lệch là một ô cho cả đơn (mục 8 đề xuất 9).
- Câu đề xuất (đặc tả không ghi): "Đã xuất giao đơn <mã>.", "Đã ghi giao đơn <mã> lúc <HH:mm>.", "Đã đánh dấu hoàn thành đơn <mã>.", "Đã xác nhận nhận <n> suất của đơn <mã>.", email "Đơn <loại bữa> <dd/MM> đã giao, vui lòng xác nhận nhận hàng.". Email dùng mẫu `menu-notice.html`.
- Đơn của ngày trước chưa hoàn thành chỉ trả kèm khi xem hôm nay. Danh sách sắp đơn `COMPLETED` xuống cuối với mọi ngày.
- Giao diện: một trang danh sách và một trang chi tiết dùng chung cho hai bên (`app/routes/orders-page.tsx`, `features/order/components/order-list.tsx`, `order-detail.tsx`); ngày lấy từ tham số `?date=`. Phiếu giao nhận ở đường dẫn `/supplier/orders/:id` (sitemap cũ ghi `/:id/delivery`, đã sửa theo mục 1). Số liệu kiểm trước khi gửi bằng `order-rules.ts` cùng câu với backend.
- Sửa ba mục backlog của 7b: khóa dòng nhân viên khi hủy lượt đặt lúc vô hiệu hóa và kiểm lại trạng thái tài khoản sau khi khóa ở `BookingService` (401 câu đăng nhập của tài khoản bị vô hiệu hóa); `dishIds` tối đa 50 phần tử; thẻ ngày đổi từ `role="tab"` sang nút `aria-pressed`.
- Ma trận: T7-50 đến T7-62, T7-70 đến T7-72 ở `DeliveryTests`; T7-54, T7-56, T7-59 ở `order-rules.test.ts`; E2E `delivery.spec.ts` (T7-50, T7-51, T7-53, T7-56 phần nút tắt, T7-57, T7-59, T7-61, kiểm không tràn ngang trang chi tiết); `responsive.spec.ts` thêm `/supplier/orders`, `/company/orders` (T7-73). E2E đưa giờ đóng của ngày của ca về quá khứ bằng SQL rồi chờ tác vụ chốt đơn (tối đa khoảng hai phút).
