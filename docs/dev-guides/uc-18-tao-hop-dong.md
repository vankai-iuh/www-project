# UC-18 Tạo và gửi hợp đồng

> Giai đoạn 4, module `contract`, mức Must. Cần có trước: UC-17 (bảng giá đã xác nhận), 0.6 (email kèm file), 0.8 (lưu file PDF). Đặc tả: UC-18.

## 1. Mục tiêu

Nhà cung cấp lập hợp đồng với một doanh nghiệp đang hợp tác từ mẫu mặc định của nền tảng: hệ thống điền sẵn Phần A, chép Phần B; nhà cung cấp nhập phạm vi, địa chỉ giao hàng, thời hạn, thanh toán; xuất PDF xem lại; gửi email kèm PDF. Thu hồi được hợp đồng chưa phản hồi; hủy được bản nháp hoặc hợp đồng bị từ chối.

## 2. Tổng quan

Hợp đồng gồm hai phần (BR-18.3):

| Phần | Nội dung | Lưu ở |
|---|---|---|
| Phần A (dữ liệu có cấu trúc, dùng để vận hành) | Hai bên (tên pháp lý, mã số thuế, địa chỉ, người đại diện, chức vụ), bếp phục vụ B01, phạm vi theo loại bữa, địa chỉ giao hàng, thời hạn, thanh toán, số ngày báo trước khi chấm dứt, câu tham chiếu đơn giá cố định (BR-18.4) | Cột của `contract`, `contract_scope`, `delivery_address` |
| Phần B (điều khoản văn bản) | Chép từ mẫu khi tạo, sửa được, không có trường trộn | `contract.part_b_text` |

Trạng thái ở UC này: `DRAFT`, `SENT`, `REJECTED` (do UC-19), `CANCELLED`.

Hai ràng buộc về số lượng (BR-18.2):

- Mỗi cặp chỉ có một hợp đồng ở `DRAFT`, `SENT` hoặc `REJECTED`.
- Thời hạn các hợp đồng chưa kết thúc của cặp không giao nhau; hợp đồng kế tiếp lập được khi hợp đồng cũ còn hiệu lực.

## 3. Các vấn đề cần giải quyết

1. **Điều kiện tạo** (BR-18.1, 2.1, 2.2): quan hệ `ACTIVE`; có bảng giá `CONFIRMED` hoặc `ACTIVE`; chưa có hợp đồng đang soạn hoặc chờ.
2. **Số hợp đồng** dạng `HĐ-<năm>-<4 chữ số>` theo dãy riêng của từng nhà cung cấp và năm, cấp khi tạo nháp, không tái sử dụng kể cả khi hủy (BR-18.9). Hai bản nháp tạo cùng lúc không được trùng số.
3. **Điền sẵn từ hợp đồng gần nhất** (BR-18.13): người đại diện của cặp. Hợp đồng không ghi phương thức và tài khoản nhận tiền (Q-87).
4. **Kiểm giao thời hạn** với các hợp đồng chưa kết thúc (6.2), dùng ngày kết thúc hoặc ngày chấm dứt.
5. **Hai cảnh báo không chặn:** địa chỉ giao ngoài khu vực giao; bảng giá chưa hiệu lực tại ngày bắt đầu.
6. **PDF tiếng Việt** gồm Phần A và Phần B, không in bảng giá.
7. **Gửi email kèm PDF** mà PDF phải đúng nội dung tại lúc gửi; thu hồi thì bản đã gửi hết giá trị.
8. **Bản sao địa chỉ** tại thời điểm tạo (BR-18.5): sửa địa chỉ công ty sau đó không đổi hợp đồng.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Hàm kiểm điều kiện dùng chung cho API kiểm trước và API tạo; chỉ mục duy nhất có điều kiện `contract (partnership_id) WHERE status IN ('DRAFT','SENT','REJECTED')` |
| 2 | Bảng kỹ thuật bộ đếm `(supplier_id, year, last_no)`; tăng bằng `UPDATE … RETURNING` trong giao dịch tạo; ràng buộc duy nhất `contract.contract_no` |
| 3 | Truy vấn hợp đồng mới nhất của cặp và của nhà cung cấp |
| 4 | Truy vấn hợp đồng của cặp ở trạng thái chưa kết thúc (`CONFIRMED`, `ACTIVE`, `TERMINATING`, cộng `SENT` nếu tính) có khoảng thời gian giao; khoảng giao khi `start_mới <= end_cũ` và `start_cũ <= end_mới` |
| 5 | Phản hồi lưu trả kèm danh sách `warnings` |
| 6 | Mẫu Thymeleaf `contract.html`, OpenHTMLtoPDF; nhúng phông Unicode (ví dụ phông có dấu tiếng Việt đặt trong `resources/fonts`) |
| 7 | Sinh PDF lúc gửi, lưu file (0.8), đính kèm email; thu hồi thì đánh dấu file không còn giá trị |
| 8 | `delivery_address` là bản ghi riêng của hợp đồng (composition), chép từ công ty khi tạo |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

- `contract`: cột chức vụ người đại diện nếu chưa có; khóa file PDF đã gửi; lý do hủy; lý do từ chối (UC-19); `version`.
- Bảng kỹ thuật bộ đếm số hợp đồng.
- Chỉ mục duy nhất có điều kiện ở vấn đề 1; duy nhất `contract_no`.
- Kiểm `delivery_address` có đủ trường BR-18.5 (tên điểm nhận, số nhà và đường, Phường/Xã, người nhận, số điện thoại, ghi chú).

### Bước 2. API kiểm trước và tạo

- `GET /api/contract/partnerships/{id}/contract-eligibility`: câu 2.1 hoặc 2.2 nếu không đạt; đạt thì trả danh sách mẫu.
- `POST /api/contract/partnerships/{id}/contracts` (nhận `templateId`): kiểm lại; cấp số; tạo `DRAFT`; điền Phần A (hồ sơ hai bên, hợp đồng gần nhất), bếp B01 (BR-18.10), địa chỉ giao hàng bằng địa chỉ công ty; chép Phần B; câu thông báo.

### Bước 3. API lưu `PUT /api/contract/contracts/{id}`

Chỉ `DRAFT` hoặc `REJECTED` (luồng 1a sửa hợp đồng bị từ chối). Kiểm:

1. Trường bắt buộc của Phần A; ngày kết thúc sau ngày bắt đầu (BR-18.8): câu 6.1.
2. Phạm vi: ít nhất một dòng; mỗi dòng một loại bữa, các ngày trong tuần, số suất dự kiến tối thiểu, tối đa (BR-18.7).
3. Giao thời hạn: câu 6.2 nêu số hợp đồng bị giao và ngày phục vụ cuối.
4. Cảnh báo: Phường/Xã giao không thuộc khu vực giao của nhà cung cấp; bảng giá (theo `PriceLookup` của UC-17) chưa có hiệu lực tại ngày bắt đầu.

Lưu và trả `warnings`.

### Bước 4. Xuất PDF `GET /api/contract/contracts/{id}/pdf`

Dựng HTML từ mẫu với dữ liệu Phần A và văn bản Phần B, chuyển PDF, trả `application/pdf` để xem trước. Không lưu ở bước này.

Lưu ý OpenHTMLtoPDF: cần đăng ký phông có đủ ký tự tiếng Việt (`builder.useFont(...)`), nếu không chữ có dấu sẽ thành ô vuông.

### Bước 5. Gửi `POST /api/contract/contracts/{id}/send`

1. Ngày bắt đầu ở quá khứ: câu 10.1.
2. Kiểm lại như bước 3 (trạng thái có thể đổi từ lúc lưu).
3. Sinh PDF, lưu file (0.8, nhóm `contract-pdf`), ghi khóa file vào hợp đồng.
4. Chuyển `SENT`; thông báo Admin doanh nghiệp kèm file đính kèm (sự kiện "Hợp đồng được gửi, kèm file PDF"); câu "Đã gửi hợp đồng <số>."

Mục 0.6 cần hỗ trợ đính kèm file cho sự kiện này (lưu khóa file trong dữ liệu của dòng outbox, tác vụ gửi đọc file khi gửi).

### Bước 6. Thu hồi và hủy

- `POST /api/contract/contracts/{id}/withdraw`: chỉ `SENT`; doanh nghiệp đã phản hồi thì câu 1b.2.1 "Trạng thái đã thay đổi, vui lòng tải lại."; chuyển `DRAFT`, đánh dấu PDF đã gửi hết giá trị, thông báo doanh nghiệp.
- `POST /api/contract/contracts/{id}/cancel`: chỉ `DRAFT`, `REJECTED`; lý do bắt buộc (câu 1c.2.1); chuyển `CANCELLED`; thông báo doanh nghiệp nếu hợp đồng đã từng gửi; số hợp đồng không cấp lại.

### Bước 7. Frontend

- Trang "Đối tác", mục "Hợp đồng": danh sách hợp đồng của cặp, nút "Tạo hợp đồng".
- Trình soạn hợp đồng: các nhóm Phần A (hai bên, phạm vi dạng bảng nhiều dòng, địa chỉ giao hàng, thời hạn, thanh toán), ô văn bản Phần B; vùng cảnh báo; nút "Lưu", "Xuất PDF" (mở bản xem trước), "Gửi email", "Thu hồi", "Hủy hợp đồng".

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Chưa có bảng giá xác nhận | Câu 2.1 |
| Đã có hợp đồng `SENT` với doanh nghiệp | Câu 2.2 |
| Hai bản nháp của hai doanh nghiệp tạo song song | Số khác nhau, liên tiếp |
| Hủy nháp rồi tạo mới | Số mới, không dùng lại số đã hủy |
| Ngày kết thúc trước ngày bắt đầu | Câu 6.1 |
| Hợp đồng kế tiếp bắt đầu đúng ngày kết thúc của hợp đồng đang hiệu lực | Câu 6.2 |
| Hợp đồng kế tiếp bắt đầu sau ngày kết thúc | Lưu được |
| Địa chỉ giao ngoài khu vực giao | Lưu được, có cảnh báo |
| Gửi với ngày bắt đầu hôm qua | Câu 10.1 |
| PDF | Có chữ tiếng Việt đúng dấu, không có bảng giá |
| Thu hồi sau khi doanh nghiệp xác nhận | Câu 1b.2.1 |

## 7. Tài liệu liên quan

- `docs/dev-guides/uc-17-xac-nhan-bang-gia.md` (`PriceLookup`), `uc-19-xac-nhan-hop-dong.md`, `0-6-thong-bao-email.md`, `0-8-luu-file.md`
- BR-18.1 đến BR-18.14; Q-02, Q-10, Q-16, Q-24, Q-31, Q-35, Q-63, Q-66, Q-67, Q-78
