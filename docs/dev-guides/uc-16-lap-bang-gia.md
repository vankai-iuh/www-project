# UC-16 Lập và gửi bảng giá

> Giai đoạn 4, module `contract`, mức Must. Cần có trước: UC-14 (quan hệ hợp tác), UC-28 (gói mẫu, trình soạn cơ cấu). Đặc tả: UC-16.

## 1. Mục tiêu

Hai việc:

1. **Bảng giá mẫu:** nhà cung cấp chọn các gói mẫu và nhập giá mẫu; là nguồn của giá tham khảo trên hồ sơ (UC-11, UC-12) và của phiên bản 1.
2. **Bảng giá riêng có phiên bản:** cho từng doanh nghiệp đang hợp tác, nhà cung cấp tạo phiên bản, chỉnh giá và cơ cấu cho riêng doanh nghiệp đó, rồi gửi để doanh nghiệp xác nhận (UC-17).

## 2. Tổng quan

```
Bảng giá mẫu (TemplatePriceItem): gói mẫu + giá mẫu, không phiên bản
Bảng giá riêng của cặp (Partnership)
  Phiên bản (PriceListVersion): số phiên bản, ngày áp dụng đề xuất, ghi chú, lý do, trạng thái
    Gói trong phiên bản (PriceListPackage): đơn giá
      Bản chép riêng của gói (MealPackage + phần + nhóm + cơ cấu món), Q-84
```

Trạng thái phiên bản: `DRAFT`, `PENDING`, `REJECTED`, `CONFIRMED`, `ACTIVE`, `SUPERSEDED`, `CANCELLED`. UC này làm `DRAFT`, `PENDING` và thu hồi về `DRAFT`; UC-17 làm phần còn lại; UC-21 làm `CANCELLED`.

Tạo phiên bản mới là **sao chép sâu**: chép từng gói kèm toàn bộ cây cơ cấu thành bản chép mới thuộc phiên bản mới (BR-16.12, Q-84). Nguồn chép:

| Tình huống | Nguồn |
|---|---|
| Chưa có phiên bản nào được xác nhận, chưa có phiên bản bị từ chối | Bảng giá mẫu (gói mẫu `ACTIVE` có trong bảng giá mẫu, kèm giá mẫu) |
| Có phiên bản `CONFIRMED` | Phiên bản `CONFIRMED` |
| Không có `CONFIRMED`, có `ACTIVE` | Phiên bản `ACTIVE` |
| Chưa có phiên bản nào được xác nhận, có phiên bản bị từ chối | Phiên bản bị từ chối gần nhất |

## 3. Các vấn đề cần giải quyết

1. **Sao chép sâu đúng** cả cây (phần, nhóm, cơ cấu món) mà không làm đổi bản nguồn.
2. **Nhiều ràng buộc về số phiên bản đang mở** (BR-16.6, BR-16.12): tối đa một `DRAFT`; tối đa một phiên bản "đang chờ" (`PENDING`, hoặc `CONFIRMED` chưa tới ngày hiệu lực); có `PENDING` thì không tạo được nháp mới (ngoại lệ 3.1); có `CONFIRMED` chờ hiệu lực thì soạn được nháp nhưng không gửi được (6.4).
3. **Số phiên bản cấp khi gửi lần đầu**, tăng dần trong cặp (BR-16.2, BR-16.12); bản nháp chưa có số.
4. **Giữ danh tính dòng** (mã gói, cơ cấu món) qua các phiên bản (BR-16.8) để UC-17 so sánh được.
5. **Kiểm khi gửi:** giá lớn hơn 0, cơ cấu hợp lệ (dùng lại `validateStructure` của UC-28), ngày áp dụng không ở quá khứ, lý do điều chỉnh bắt buộc từ phiên bản 2 (6.1 đến 6.3).
6. **Cảnh báo bỏ gói đang gắn thực đơn phục vụ** (5b, BR-16.13).
7. **Hai thao tác cùng lúc** (gửi và thu hồi, hai tab cùng gửi).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Một hàm `copyPackage(source)` tạo `MealPackage` mới cùng mã, tên, chép từng phần, nhóm, danh sách cơ cấu món (cơ cấu món là mục danh mục dùng chung của nhà cung cấp, chỉ chép tham chiếu) |
| 2 | Ràng buộc duy nhất có điều kiện: một `DRAFT` mỗi cặp; một `PENDING` mỗi cặp. Điều kiện `CONFIRMED` chờ hiệu lực kiểm ở service lúc gửi |
| 3 | Khi gửi lần đầu: `max(version_no) + 1` trong cặp, trong giao dịch có khóa bản ghi `partnership`; ràng buộc duy nhất `(partnership_id, version_no)` làm chốt chặn |
| 4 | Bản chép giữ nguyên mã gói và tham chiếu tới cùng mục cơ cấu món |
| 5 | Kiểm theo thứ tự ngoại lệ, gom lỗi theo gói |
| 6 | API gửi có cờ `confirmDroppedPackages`; thiếu cờ mà có gói bị bỏ đang gắn thực đơn phục vụ thì trả 409 kèm danh sách để frontend hỏi |
| 7 | `@Version` trên `price_list_version` |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

- `template_price_item`: ràng buộc duy nhất `(supplier_id, meal_package_id)`; CHECK `sample_price > 0`.
- `price_list_version`: `version_no` cho phép rỗng (nháp chưa có số); `version`; chỉ mục duy nhất có điều kiện `(partnership_id) WHERE status = 'DRAFT'` và `(partnership_id) WHERE status = 'PENDING'`; duy nhất `(partnership_id, version_no)`.
- `price_list_package`: CHECK `unit_price > 0` (chỉ kiểm khi gửi, nên có thể để kiểm ở service vì nháp cho phép trống).

### Bước 2. Bảng giá mẫu

- `GET /api/contract/template-prices`: gói mẫu (mã, tên, cơ cấu tóm tắt) kèm giá mẫu nếu đã có.
- `PUT /api/contract/template-prices`: danh sách (gói, giá); giá trống hoặc không lớn hơn 0: câu 1a.4.1 "Giá mẫu phải lớn hơn 0." đánh dấu đúng gói; chỉ nhận gói mẫu `ACTIVE`; câu "Đã lưu bảng giá mẫu." Sau khi lưu, hồ sơ công khai tự có giá tham khảo mới vì UC-12 tính trực tiếp.

Lập được từ khi kích hoạt, kể cả khi chờ xác minh (BR-16.10).

### Bước 3. Danh sách phiên bản `GET /api/contract/partnerships/{id}/price-lists`

Quan hệ phải thuộc nhà cung cấp hiện tại và `ACTIVE`; không thì câu 2.1 "Chưa có quan hệ hợp tác đang hoạt động với doanh nghiệp này." Trả số phiên bản, ngày áp dụng, trạng thái.

### Bước 4. Tạo phiên bản `POST /api/contract/partnerships/{id}/price-lists`

1. Đã có `DRAFT`: trả bản nháp đó (3b.2).
2. Có `PENDING`: câu 3.1 "Đã có phiên bản <số> đang chờ xác nhận. Vui lòng thu hồi phiên bản đó để sửa."
3. Chọn nguồn theo bảng ở mục 2. Nguồn là bảng giá mẫu mà không có gói nào: câu 4.1.
4. Tạo `price_list_version` `DRAFT`; với mỗi gói nguồn: `copyPackage`, tạo `price_list_package` với đơn giá chép.

### Bước 5. Sửa nháp `PUT /api/contract/price-lists/{id}` (5a "Lưu nháp")

Nhận: ngày áp dụng đề xuất, ghi chú, lý do điều chỉnh, danh sách gói (thêm gói từ gói mẫu, bỏ gói, sửa đơn giá, sửa cơ cấu của bản chép bằng trình soạn của UC-28). Chỉ phiên bản `DRAFT` mới sửa được. Lưu nháp không kiểm đầy đủ (cho phép đang dở).

Sửa cơ cấu bản chép: dùng lại hàm lưu cây của UC-28 nhưng trên `MealPackage` bản chép; mã gói không đổi được (BR-16.8).

### Bước 6. Gửi `POST /api/contract/price-lists/{id}/send`

Trong một giao dịch, khóa `partnership`:

1. Quan hệ không `ACTIVE`: câu 2.1.
2. Gói thiếu đơn giá, đơn giá không lớn hơn 0, cơ cấu sai: câu 6.1, kèm danh sách gói lỗi.
3. Ngày áp dụng ở quá khứ: câu 6.2.
4. Phiên bản 2 trở đi thiếu lý do: câu 6.3.
5. Có phiên bản `CONFIRMED` chưa tới ngày hiệu lực: câu 6.4 (phiên bản giữ `DRAFT`).
6. Có gói của phiên bản đang áp dụng bị bỏ và gói đó đang gắn thực đơn phục vụ (UC-27), chưa có cờ xác nhận: 409 câu 5b.2.
7. Cấp số phiên bản nếu chưa có; chuyển `PENDING`; thông báo Admin doanh nghiệp (sự kiện "Bảng giá được gửi"); câu "Đã gửi bảng giá phiên bản <số> cho <tên doanh nghiệp>."

### Bước 7. Thu hồi `POST /api/contract/price-lists/{id}/withdraw`

Chỉ `PENDING`; chuyển `DRAFT`; thông báo doanh nghiệp (3a.2). Doanh nghiệp đã phản hồi trước đó thì 409 nhờ `@Version`.

### Bước 8. Hàm cho UC-21

`cancelPendingByPartnership(partnershipId)`: phiên bản `PENDING` sang `CANCELLED` (BR-16.9).

### Bước 9. Frontend

- Trang "Bảng giá mẫu": bảng gói mẫu có ô chọn và ô giá.
- Trang "Đối tác" của nhà cung cấp, mục "Bảng giá" của một doanh nghiệp: danh sách phiên bản, nút "Tạo phiên bản mới".
- Trang soạn phiên bản: thông tin chung, danh sách gói (mỗi gói mở trình soạn cơ cấu của UC-28), nút "Lưu nháp", "Gửi"; hộp xác nhận cho cảnh báo 5b.

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Phiên bản 1 khi bảng giá mẫu rỗng | Câu 4.1 |
| Phiên bản 1 | Chép gói mẫu kèm giá mẫu; sửa cơ cấu bản chép không đổi gói mẫu |
| Bấm tạo khi đã có nháp | Mở lại nháp, không tạo thêm |
| Tạo khi có `PENDING` | Câu 3.1 |
| Gửi phiên bản 2 không có lý do | Câu 6.3 |
| Gửi khi có `CONFIRMED` chưa hiệu lực | Câu 6.4, phiên bản giữ `DRAFT` |
| Gửi với ngày áp dụng hôm qua | Câu 6.2 |
| Nhóm có 2 cơ cấu món, n = 3 | Câu 6.1 |
| Số phiên bản | Tăng dần 1, 2, 3; nháp bị thu hồi rồi gửi lại giữ số cũ |
| Thu hồi khi doanh nghiệp vừa xác nhận | 409 |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-28-goi-suat-co-cau.md` (kiểm cơ cấu, trình soạn), `uc-17-xac-nhan-bang-gia.md`
- `design/class/giai-thich-class-diagram.md` mục 4.4, 5.5 (bản chép riêng)
- BR-16.1 đến BR-16.13; Q-06, Q-19, Q-21, Q-53, Q-66, Q-74, Q-77, Q-84
