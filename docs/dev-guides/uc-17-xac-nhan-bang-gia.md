# UC-17 Xác nhận bảng giá

> Giai đoạn 4, module `contract`, mức Must. Cần có trước: UC-16, 0.7 (tác vụ 00:00). Phần cập nhật thực đơn tuần (BR-17.5) cần UC-29. Đặc tả: UC-17.

## 1. Mục tiêu

Admin doanh nghiệp xem phiên bản bảng giá đang chờ, thấy rõ điểm khác so với phiên bản đang áp dụng, rồi xác nhận (hệ thống tính ngày hiệu lực thực tế) hoặc từ chối kèm lý do. Tới ngày hiệu lực, hệ thống tự chuyển phiên bản mới sang đang áp dụng.

## 2. Tổng quan

Chuỗi trạng thái: `PENDING` sang `CONFIRMED` (xác nhận) hoặc `REJECTED` (từ chối); `CONFIRMED` sang `ACTIVE` lúc 00:00 ngày hiệu lực, phiên bản `ACTIVE` cũ sang `SUPERSEDED` (BR-17.4).

Ngày hiệu lực thực tế (tính lúc xác nhận):

| Trường hợp | Ngày hiệu lực |
|---|---|
| Xác nhận trước ngày áp dụng đề xuất | Ngày áp dụng đề xuất (BR-17.2) |
| Xác nhận vào hoặc sau ngày đề xuất | Ngày hôm sau ngày xác nhận (không hồi tố) |
| Phiên bản đổi cơ cấu mà ngày tính được đã có ca của hợp đồng mở đặt món | Lùi sang ngày đầu tiên mà mọi ca của hợp đồng đều chưa mở (BR-17.3) |

Giá và cơ cấu của một ngày luôn **tra theo ngày phục vụ** (BR-17.4): phiên bản áp dụng cho ngày D là phiên bản đã xác nhận có ngày hiệu lực lớn nhất mà không sau D. Trạng thái `ACTIVE` chỉ để hiển thị, không dùng để tính giá.

## 3. Các vấn đề cần giải quyết

1. **So sánh hai phiên bản** theo cặp (mã gói, cơ cấu món): gói thêm, bỏ; giá đổi; nhóm, cơ cấu món thêm, bỏ; số lượng chọn đổi kèm nghĩa ("Đi kèm" thành "Chọn 1 trong 2"); loại Món chính, Món phụ đổi.
2. **Biết phiên bản có "đổi cơ cấu" hay chỉ đổi giá** để áp BR-17.3 và BR-17.5.
3. **Tính ngày hiệu lực** đúng ba trường hợp, phụ thuộc giờ mở các ca của hợp đồng.
4. **Hai Admin cùng phản hồi**, hoặc nhà cung cấp thu hồi đúng lúc (ngoại lệ 3.1).
5. **Tác vụ 00:00 idempotent** và đúng thứ tự trong tác vụ chuyển ngày (NFR-06).
6. **Cập nhật thực đơn tuần** đã khởi tạo cho các ngày từ ngày hiệu lực (BR-17.5) và gửi danh sách ô cần điền cho nhà cung cấp.
7. **Nhân viên không thấy giá** (BR-17.7).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1, 2 | Hàm thuần `diff(oldVersion, newVersion)` trả danh sách khác biệt có loại (giá, cơ cấu) và cờ `structureChanged`; dùng `quantityMeaning` của UC-28 cho nghĩa số lượng chọn |
| 3 | Hàm `effectiveDate(proposed, confirmedOn, structureChanged, contractShiftsOpenFrom)` thuần, kiểm thử bằng bảng |
| 4 | `@Version` và điều kiện trạng thái `PENDING`; không còn `PENDING` thì câu 3.1 |
| 5 | Một bước trong tác vụ chuyển ngày (0.7), khóa nhật ký `price-list-activate:<ngày>:<partnership>` |
| 6 | Gọi service của UC-29 (`reapplyStructure(contract, fromDate)`); trước khi có UC-29 để hàm rỗng có ghi chú |
| 7 | API bảng giá chỉ cho `COMPANY_ADMIN` và `SUPPLIER_ADMIN` |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

`price_list_version` cần: người xác nhận, thời điểm xác nhận, ngày hiệu lực thực tế (ERD có `effective_date`, `proposed_effective_date`, `reject_reason`), cờ đổi cơ cấu (lưu lúc xác nhận để tác vụ và UC-29 dùng). Bổ sung cột thiếu qua `domain_model.py`.

### Bước 2. Hàm so sánh

Khóa so khớp:

- Gói: mã gói.
- Dòng: (mã gói, id mục cơ cấu món).
- Nhóm: (mã gói, tên phần, id nhóm món).

Kết quả cho từng gói: thêm, bỏ, giá cũ và mới; trong gói: nhóm thêm, bỏ, đổi loại, đổi số lượng chọn (kèm nghĩa cũ và mới), cơ cấu món thêm, bỏ. `structureChanged` đúng khi có bất kỳ khác biệt nào ngoài giá (BR-16.4, BR-16.13: bỏ gói cũng là đổi cơ cấu).

Phiên bản so với: phiên bản đang áp dụng cho hôm nay; chưa có thì không có khác biệt (phiên bản đầu).

### Bước 3. API xem `GET /api/contract/price-lists/{id}`

Cho cả hai bên của cặp (0.5). Trả các gói, cơ cấu, đơn giá, ngày áp dụng đề xuất, ghi chú, lý do điều chỉnh, kết quả `diff`.

### Bước 4. API xác nhận `POST /api/contract/price-lists/{id}/confirm`

Trong một giao dịch:

1. Phiên bản không còn `PENDING` (đã thu hồi, đã hủy, Admin khác đã phản hồi): câu 3.1 "Bảng giá không còn chờ xác nhận."
2. Tính `diff` và `structureChanged`.
3. Tính ngày hiệu lực (bảng ở mục 2). Với BR-17.3: lấy các hợp đồng của cặp đang có ca (UC-26), tìm ngày nhỏ nhất từ ngày tính được trở đi mà mọi ngày và ca của hợp đồng chưa mở đặt món (giờ mở của ngày D có thể là ngày D-1, ví dụ ca Trưa mở 14:00 ngày D-1).
4. Chuyển `CONFIRMED`, lưu người, thời điểm, ngày hiệu lực, cờ đổi cơ cấu.
5. Ngày hiệu lực là hôm nay hoặc trước (không xảy ra vì không hồi tố) thì không cần; mọi trường hợp để tác vụ 00:00 chuyển `ACTIVE`.
6. `structureChanged`: gọi cập nhật thực đơn tuần từ ngày hiệu lực (BR-17.5) và thông báo nhà cung cấp danh sách ô cần điền.
7. Thông báo nhà cung cấp; câu "Bảng giá phiên bản <số> có hiệu lực từ <ngày>."

### Bước 5. API từ chối `POST /api/contract/price-lists/{id}/reject`

Lý do bắt buộc (câu 3a.2.1); kiểm `PENDING` như bước 4; chuyển `REJECTED`; gửi lý do cho nhà cung cấp.

### Bước 6. Bước trong tác vụ chuyển ngày

Thứ tự NFR-06 (1): sau bước chuyển trạng thái hợp đồng. Với mỗi phiên bản `CONFIRMED` có ngày hiệu lực không sau hôm nay: phiên bản `ACTIVE` hiện tại của cặp sang `SUPERSEDED`, phiên bản này sang `ACTIVE`. Mỗi cặp một lần `runOnce`.

### Bước 7. Hàm tra giá theo ngày

`PriceLookup.versionFor(partnershipId, serviceDate)`: phiên bản `CONFIRMED`, `ACTIVE` hoặc `SUPERSEDED` có ngày hiệu lực lớn nhất không sau ngày phục vụ. UC-27, UC-29, UC-32, UC-34 dùng hàm này, không đọc trạng thái `ACTIVE`.

### Bước 8. Frontend

Trang bảng giá phía doanh nghiệp: thông tin phiên bản, bảng so sánh tô màu (thêm, bỏ, đổi), nhãn nghĩa số lượng chọn cũ và mới; nút "Xác nhận" (hộp xác nhận nêu ngày hiệu lực dự kiến), "Từ chối" (hộp nhập lý do).

## 6. Kiểm thử

Bảng cho hàm ngày hiệu lực:

| Đề xuất | Xác nhận ngày | Đổi cơ cấu | Ca sớm nhất chưa mở | Kết quả |
|---|---|---|---|---|
| 10/12 | 05/12 | Không | | 10/12 |
| 10/12 | 10/12 | Không | | 11/12 |
| 10/12 | 12/12 | Không | | 13/12 |
| 10/12 | 09/12 lúc 15:00 | Có | Ca Trưa ngày 10/12 đã mở từ 14:00 ngày 09/12 | 11/12 |

Kiểm thử khác:

| Trường hợp | Mong đợi |
|---|---|
| Hai Admin cùng xác nhận | Một thành công, một nhận câu 3.1 |
| Nhà cung cấp thu hồi rồi Admin xác nhận | Câu 3.1 |
| Từ chối không lý do | Câu 3a.2.1 |
| Tác vụ 00:00 chạy hai lần | Một phiên bản `ACTIVE` duy nhất |
| `PriceLookup` cho ngày trước ngày hiệu lực | Trả phiên bản cũ |
| Nhân viên gọi API bảng giá | 403 |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-16-lap-bang-gia.md`, `uc-29-thuc-don-tuan.md`, `0-7-tac-vu-theo-lich.md`
- BR-17.1 đến BR-17.7; Q-18, Q-46, Q-53, Q-55, Q-58, Q-74, Q-77; NFR-06, NFR-14
