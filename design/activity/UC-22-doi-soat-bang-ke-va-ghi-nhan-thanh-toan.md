# Activity: UC-22 Đối soát bảng kê và ghi nhận thanh toán

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-22 trong `analysis/uc/uc-specs.md` (ngày 17/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-22 Đối soát bảng kê và ghi nhận thanh toán, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-22-doi-soat-bang-ke-va-ghi-nhan-thanh-toan.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-22-doi-soat-bang-ke-va-ghi-nhan-thanh-toan"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (17/11/2026), chờ duyệt |

![UC-22 activity](UC-22-doi-soat-bang-ke-va-ghi-nhan-thanh-toan.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-22`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| BỘ HẸN GIỜ | Dòng Actor: Bộ hẹn giờ («system»), NCC, Admin doanh nghiệp |
| NHÀ CUNG CẤP | Dòng Actor: Bộ hẹn giờ («system»), NCC, Admin doanh nghiệp |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | BỘ HẸN GIỜ |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | BỘ HẸN GIỜ | Kích hoạt tác vụ lập bảng kê. | bước 1 |
| A2 | Action | HỆ THỐNG | Xác định các hợp đồng có kỳ thanh toán vừa kết thúc theo chu kỳ. | bước 2 |
| M3_1 | Merge Node | HỆ THỐNG |  | ngoại lệ 3.1 (quay lại với hợp đồng kế tiếp) |
| D3_1 | Decision Node | HỆ THỐNG | Kỳ không có đơn hoàn thành? | ngoại lệ 3.1 |
| E3_1 | Action | HỆ THỐNG | Không tạo bảng kê cho hợp đồng đó. | ngoại lệ 3.1 |
| D3_1_L | Decision Node | HỆ THỐNG | Còn hợp đồng kế tiếp? | ngoại lệ 3.1 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 3.1 ("hết hợp đồng thì kết thúc use case") |
| A3 | Action | HỆ THỐNG | Gom các đơn COMPLETED của kỳ, tính tổng tiền, tính hạn thanh toán, tạo bảng kê UNPAID, rồi gửi email và thông báo cho hai bên. | bước 3 |
| A4 | Action | NHÀ CUNG CẤP | Sau khi nhận tiền ngoài hệ thống, NCC mở bảng kê, bấm "Ghi nhận đã thu", nhập số tiền, ngày, phương thức và mã giao dịch. | bước 4 |
| A5 | Action | HỆ THỐNG | Kiểm tra số tiền. | bước 5 (vế "kiểm tra") |
| D5_1 | Decision Node | HỆ THỐNG | Số tiền không lớn hơn 0 hoặc vượt số còn phải thu? | ngoại lệ 5.1 |
| E5_1 | Action | HỆ THỐNG | Thông báo "Số tiền ghi nhận không hợp lệ. Số còn phải thu là <số tiền còn phải thu>." | ngoại lệ 5.1 |
| A5_2 | Action | HỆ THỐNG | Lưu lần thu, tính lại số còn phải thu, chuyển bảng kê sang PAID nếu đã thu đủ (hoặc PARTIALLY_PAID nếu còn thiếu) và thông báo cho Admin doanh nghiệp. | bước 5 (vế còn lại) |
| F2 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 5 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | M3_1 |  | luồng chính |
| M3_1 | D3_1 |  | luồng chính |
| D3_1 | E3_1 | true | ngoại lệ 3.1 ("Nếu kỳ không có đơn hoàn thành") |
| E3_1 | D3_1_L |  | ngoại lệ 3.1 |
| D3_1_L | M3_1 | true | ngoại lệ 3.1 ("quay lại bước 3 với hợp đồng kế tiếp") |
| D3_1_L | F1 | false | ngoại lệ 3.1 ("hết hợp đồng thì kết thúc use case") |
| D3_1 | A3 | false | phủ định ngoại lệ 3.1, đi tiếp luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | D5_1 |  | luồng chính |
| D5_1 | E5_1 | true | ngoại lệ 5.1 ("Nếu số tiền không lớn hơn 0 hoặc vượt số còn phải thu") |
| D5_1 | A5_2 | false | phủ định ngoại lệ 5.1, đi tiếp luồng chính |
| A5_2 | F2 |  | kết thúc luồng chính |
| E5_1 | A4 |  | ngoại lệ 5.1 ("quay lại bước 4") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 1a.1 | Hợp đồng dùng chu kỳ Ngày: một đơn chuyển `COMPLETED`. | Không vẽ |
| 1a.2 | Hệ thống tạo ngay bảng kê cho đơn đó và tiếp tục bước 3. | Không vẽ |
| 1b.1 | Bộ hẹn giờ kích hoạt lúc 00:00 ngày thứ hai sau ngày phục vụ cuối của một hợp đồng đã hết hạn hoặc chấm dứt (vd 00:00 ngày 02/04/2027 cho hợp đồng có ngày chấm dứt 31/03/2027). | Không vẽ |
| 1b.2 | Hệ thống tạo bảng kê cuối gồm các đơn `COMPLETED` của kỳ dở dang và tiếp tục bước 3. | Không vẽ |
| 1c.1 | Đơn cuối cùng của hợp đồng đã kết thúc chuyển `COMPLETED` sau khi bảng kê cuối đã tạo (vd đơn 31/03 được đánh dấu hoàn thành ngày 03/04). | Không vẽ |
| 1c.2 | Hệ thống tạo bảng kê bổ sung mang nhãn "Trễ" gồm các đơn hoàn thành sau bảng kê cuối, hạn thanh toán tính từ ngày tạo, và tiếp tục bước 3. | Không vẽ |
| 1d.1 | Bộ hẹn giờ kích hoạt tác vụ quét hạn thanh toán lúc 00:00 hằng ngày. | Không vẽ |
| 1d.2 | Hệ thống đánh dấu `OVERDUE` các bảng kê đã qua ngày hạn mà chưa thu đủ, gửi email nhắc Admin doanh nghiệp vào ngày đầu quá hạn và sau đó cứ 7 ngày một lần (BR-22.8). Kết thúc use case. | Không vẽ |
| 4a.1 | Admin doanh nghiệp mở bảng kê. | Không vẽ |
| 4a.2 | Hệ thống hiển thị chi tiết theo ngày phục vụ và gói: số suất, đơn giá, giá trị, tổng tiền, hạn thanh toán, đã thu, còn phải thu. | Không vẽ |
| 4a.3 | Admin chuyển khoản ngoài hệ thống, đính kèm ảnh chứng từ (tùy chọn) và bấm "Báo đã thanh toán". | Không vẽ |
| 4a.4 | Hệ thống lưu chứng từ và thông báo cho NCC kiểm tra và ghi nhận đã thu. Kết thúc use case. | Không vẽ |
| 4b.1 | Admin doanh nghiệp hoặc NCC mở "Sổ đối soát" và chọn khoảng ngày. | Không vẽ |
| 4b.2 | Hệ thống hiển thị số đặt, số giao, số chấp nhận, đơn giá, giá trị, đã thu, còn nợ theo từng ngày. Kết thúc use case. | Không vẽ |
| 5a.1 | NCC phát hiện một lần thu ghi nhầm, chọn lần thu đó, bấm "Hủy lần thu" và nhập lý do. | Không vẽ |
| 5a.2 | Hệ thống chuyển lần thu sang `VOIDED`, tính lại số còn phải thu và trạng thái bảng kê (BR-22.11), thông báo cho Admin doanh nghiệp và hiển thị: "Đã hủy lần thu <số tiền> ngày <ngày thu>." Kết thúc use case. | Không vẽ |
| 4a.4.1 | Nếu file chứng từ sai loại hoặc quá dung lượng. Hệ thống thông báo: "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB." và quay lại bước 4a.3. | Không vẽ |
| 5a.2.1 | Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do hủy lần thu." và quay lại bước 5a.1. | Không vẽ |

## 5. Câu hỏi còn mở

- Nút quyết định ghi điều kiện của ngoại lệ dạng câu hỏi; nhánh ngoại lệ ghi true, nhánh đi tiếp ghi false (AD-03, chốt 17/11/2026).
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
