# UC-21 Kết thúc hợp đồng (hết hạn và chấm dứt)

> Giai đoạn 8, module `contract`, mức Should. Cần có trước: UC-19, UC-32 (hủy lượt đặt), UC-22 (bảng kê cuối), UC-16 (hủy bảng giá chờ). Đặc tả: UC-21.

## 1. Mục tiêu

Hai bên chấm dứt hợp đồng trước hạn (thỏa thuận hoặc đơn phương), hủy hợp đồng chưa có hiệu lực theo thỏa thuận, kết thúc quan hệ hợp tác khi không còn hợp đồng; hệ thống tự nhắc trước 30 ngày và tự chuyển hợp đồng sang hết hạn hoặc đã chấm dứt đúng ngày, hủy lượt đặt của các ngày ngoài thời hạn.

## 2. Tổng quan

Các luồng và chuyển trạng thái hợp đồng:

| Luồng | Ai | Từ | Sang |
|---|---|---|---|
| Đơn phương (chính) | Một bên | `ACTIVE` | `TERMINATING` ngay khi gửi |
| Thỏa thuận (3a) | Một bên đề xuất, bên kia xác nhận | `ACTIVE` | `TERMINATING` khi xác nhận |
| Từ chối, rút đề xuất (3b, 3c) | | | Giữ `ACTIVE` |
| Rút thông báo đơn phương (6a) | Bên đã gửi | `TERMINATING` | `ACTIVE` |
| Tới ngày (6, 1a) | Bộ hẹn giờ | `TERMINATING`; `ACTIVE` | `TERMINATED` (sau ngày chấm dứt); `EXPIRED` (sau ngày kết thúc) |
| Hủy trước hiệu lực (1b, 1c) | Một bên đề xuất, bên kia xác nhận | `CONFIRMED` | `CANCELLED` |
| Kết thúc quan hệ (1d) | Một bên | Quan hệ `ACTIVE` | `ENDED` |

Ngày chấm dứt là ngày phục vụ cuối; phải từ ngày mai trở đi và trước ngày kết thúc (BR-21.4); đơn phương thì không sớm hơn ngày thông báo cộng số ngày báo trước của hợp đồng (BR-21.3). Mỗi hợp đồng tối đa một yêu cầu chấm dứt đang mở (BR-21.5).

## 3. Các vấn đề cần giải quyết

1. **Lưu yêu cầu chấm dứt và đề xuất hủy:** mô hình chưa có lớp nào cho việc này. Yêu cầu có loại (đơn phương, thỏa thuận chấm dứt, đề xuất hủy), bên gửi, lý do, ngày chấm dứt, trạng thái (mở, đã xác nhận, bị từ chối, đã rút), lý do từ chối.
2. **Một yêu cầu đang mở mỗi hợp đồng** kể cả khi hai bên gửi cùng lúc.
3. **Kiểm ngày** theo ba quy tắc, và kiểm lại lúc xác nhận (3a.4.1).
4. **Tác vụ 00:00** chuyển `EXPIRED`, `TERMINATED`, nhắc 30 ngày; đúng thứ tự trong tác vụ chuyển ngày (bước đầu, cùng bước của UC-19).
5. **Hệ quả của kết thúc:** hủy lượt `PLACED` của ngày sau ngày phục vụ cuối và báo nhân viên (BR-21.7, BR-32.12); không khởi tạo thực đơn tuần, không mở ca cho các ngày đó (dùng `ContractRules.coversServiceDate`); đơn đã chốt vẫn giao nhận, thanh toán.
6. **Hủy hợp đồng `CONFIRMED`** mà hợp đồng chuyển `ACTIVE` trước khi bên kia xác nhận (1b.4.1).
7. **Kết thúc quan hệ:** kiểm không còn hợp đồng ở `DRAFT` tới `TERMINATING`; hủy bảng giá `PENDING` (BR-16.9).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Thêm class `ContractTerminationRequest` vào `domain_model.py` (kèm dòng glossary và enumeration trạng thái, nguồn BR-21.3, BR-21.5, BR-21.9); composition từ `Contract` |
| 2 | Chỉ mục duy nhất có điều kiện `(contract_id) WHERE status = 'OPEN'` |
| 3 | Hàm thuần `validateTerminationDate(type, date, today, endDate, noticeDays)` |
| 4 | Thêm vào bước "chuyển trạng thái hợp đồng" của tác vụ 00:00 (0.7, UC-19 bước 5) |
| 5 | Gọi `cancelPlacedOutsideTerm` (UC-32) trong cùng giao dịch chuyển trạng thái |
| 6 | Kiểm trạng thái hợp đồng còn `CONFIRMED` lúc xác nhận; `@Version` |
| 7 | Truy vấn đếm hợp đồng chưa kết thúc của cặp; gọi `cancelPendingByPartnership` (UC-16) |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

Class và bảng `contract_termination_request`; cột ngày chấm dứt trên `contract` (ngày phục vụ cuối khi có); `partnership.ended_at` nếu cần hiển thị.

### Bước 2. API chấm dứt

- `GET /api/contract/contracts/{id}/termination-options`: số ngày báo trước, ngày chấm dứt sớm nhất của cách đơn phương (bước 2).
- `POST /api/contract/contracts/{id}/terminations` (loại, lý do, ngày):
  1. Thiếu lý do: câu 4.1.
  2. Ngày không hợp lệ: câu 4.2; đơn phương mà sớm hơn ngày thông báo cộng số ngày báo trước: câu 4.3.
  3. Có yêu cầu đang mở: câu 4.4 (cộng chốt chặn ràng buộc duy nhất).
  4. Đơn phương: lưu yêu cầu, hợp đồng sang `TERMINATING` với ngày chấm dứt; thông báo bên kia; câu "Hợp đồng <số> sẽ chấm dứt sau ngày <ngày>."
  5. Thỏa thuận: lưu đề xuất, hợp đồng giữ `ACTIVE`; thông báo bên kia.
- `POST /api/contract/terminations/{id}/confirm` (bên kia): kiểm lại ngày (câu 3a.4.1); hợp đồng sang `TERMINATING`.
- `POST /api/contract/terminations/{id}/reject` (bên kia, có lý do), `POST /api/contract/terminations/{id}/withdraw` (bên đề xuất khi chưa phản hồi; hoặc bên đã gửi đơn phương trước ngày chấm dứt, hợp đồng về `ACTIVE`).

Các trang của hợp đồng `TERMINATING` hiện cảnh báo "Hợp đồng sẽ chấm dứt sau ngày …" (BR-21.6).

### Bước 3. API hủy trước hiệu lực

- `POST /api/contract/contracts/{id}/cancel-requests` (lý do): hợp đồng phải `CONFIRMED`.
- `POST /api/contract/cancel-requests/{id}/confirm`: hợp đồng không còn `CONFIRMED`: câu 1b.4.1; chuyển `CANCELLED`, hủy lượt `PLACED` (nếu ca ngày đầu đã mở), thông báo hai bên và nhân viên có lượt đặt.
- `POST /api/contract/cancel-requests/{id}/reject`.

### Bước 4. Kết thúc quan hệ `POST /api/contract/partnerships/{id}/end`

Còn hợp đồng ở `DRAFT`, `SENT`, `REJECTED`, `CONFIRMED`, `ACTIVE`, `TERMINATING`: câu 1d.2.1 kèm danh sách số hợp đồng. Không còn: quan hệ `ENDED`, hủy bảng giá `PENDING`, thông báo bên kia. Hợp tác lại qua lời mời mới (UC-13).

### Bước 5. Tác vụ 00:00

Trong bước chuyển trạng thái hợp đồng (trước bước bảng giá, bảng kê):

1. `TERMINATING` có ngày chấm dứt trước hôm nay: `TERMINATED`.
2. `ACTIVE` có ngày kết thúc trước hôm nay: `EXPIRED`.
3. Với cả hai: hủy lượt `PLACED` của các ngày sau ngày phục vụ cuối, báo nhân viên; thông báo hai bên.
4. `ACTIVE` còn đúng 30 ngày tới ngày kết thúc: email nhắc hai bên (BR-21.1).

Mỗi hợp đồng một `runOnce`. Bảng kê cuối do bước tạo bảng kê của UC-22 đảm nhận.

### Bước 6. Frontend

Trên trang hợp đồng của cả hai bên: nút "Chấm dứt hợp đồng" (hộp chọn cách, nhập lý do, chọn ngày có gợi ý ngày sớm nhất), khung yêu cầu đang mở với nút Xác nhận, Từ chối, Rút; nút "Đề xuất hủy hợp đồng" khi `CONFIRMED`. Trang "Đối tác": nút "Kết thúc quan hệ hợp tác".

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Đơn phương ngày 01/03, báo trước 30 ngày, chọn 20/03 | Câu 4.3 nêu ngày sớm nhất 31/03 |
| Chọn ngày chấm dứt hôm nay; sau ngày kết thúc | Câu 4.2 |
| Gửi yêu cầu khi đã có đề xuất đang mở | Câu 4.4 |
| Đề xuất thỏa thuận ngày 10/03, xác nhận ngày 11/03 | Câu 3a.4.1 |
| Rút thông báo đơn phương | Hợp đồng về `ACTIVE`, bỏ cảnh báo |
| Tác vụ 00:00 01/04, ngày chấm dứt 31/03, có lượt `PLACED` ngày 01/04 | `TERMINATED`; lượt bị hủy; nhân viên nhận thông báo; đơn ngày 31/03 vẫn giao được |
| Hủy hợp đồng `CONFIRMED` sau khi đã `ACTIVE` | Câu 1b.4.1 |
| Kết thúc quan hệ khi còn hợp đồng `TERMINATING` | Câu 1d.2.1 |
| Kết thúc quan hệ khi có bảng giá `PENDING` | Bảng giá `CANCELLED` |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-19-xac-nhan-hop-dong.md` (`ContractRules`, bước tác vụ), `uc-32-dat-mon.md`, `uc-22-bang-ke-thanh-toan.md`, `uc-16-lap-bang-gia.md`
- BR-21.1 đến BR-21.12, BR-32.12; Q-04, Q-32, Q-66, Q-67, Q-68, Q-69, Q-70; NFR-06, NFR-09
