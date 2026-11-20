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
| ADMIN DOANH NGHIỆP | Dòng Actor: Bộ hẹn giờ («system»), NCC, Admin doanh nghiệp |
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
| A4 | Action | ADMIN DOANH NGHIỆP | Mở bảng kê. | bước 4 |
| D5_1 | Decision Node | HỆ THỐNG | NCC chưa có phương thức thanh toán đang dùng? | ngoại lệ 5.1 |
| E5_1 | Action | HỆ THỐNG | Thông báo "Nhà cung cấp chưa khai phương thức thanh toán." | ngoại lệ 5.1 |
| F2 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 5.1 (kết thúc use case) |
| A5 | Action | HỆ THỐNG | Hiển thị chi tiết theo ngày phục vụ và gói: số suất, đơn giá, giá trị, tổng tiền, hạn thanh toán, đã thu, còn phải thu, các phiếu thanh toán và các phương thức thanh toán đang dùng của NCC. | bước 5 |
| A6 | Action | ADMIN DOANH NGHIỆP | Chọn một phương thức thanh toán và bấm "Thanh toán". | bước 6 |
| D7_1 | Decision Node | HỆ THỐNG | Bảng kê đang có phiếu PENDING? | ngoại lệ 7.1 |
| E7_1 | Action | HỆ THỐNG | Thông báo "Bảng kê đang có phiếu thanh toán chờ nhà cung cấp xác nhận." | ngoại lệ 7.1 |
| F3 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 7.1 (kết thúc use case) |
| D7_2 | Decision Node | HỆ THỐNG | Bảng kê đã PAID? | ngoại lệ 7.2 |
| E7_2 | Action | HỆ THỐNG | Thông báo "Bảng kê đã được thanh toán đủ." | ngoại lệ 7.2 |
| F4 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 7.2 (kết thúc use case) |
| A7 | Action | HỆ THỐNG | Tạo phiếu thanh toán PENDING với số tiền yêu cầu bằng số còn phải thu và mã phiếu, hiển thị thông tin trả tiền theo phương thức đã chọn, rồi thông báo cho NCC. | bước 7 |
| A8 | Action | NHÀ CUNG CẤP | Sau khi nhận tiền ngoài hệ thống, NCC mở phiếu, bấm "Xác nhận đã thu", nhập số tiền thực nhận, ngày nhận, chọn phương thức thực tế và nhập mã giao dịch (không bắt buộc với Tiền mặt). | bước 8 |
| A9 | Action | HỆ THỐNG | Kiểm tra số tiền. | bước 9 (vế "kiểm tra") |
| D9_1 | Decision Node | HỆ THỐNG | Số tiền không lớn hơn 0 hoặc vượt số còn phải thu? | ngoại lệ 9.1 |
| E9_1 | Action | HỆ THỐNG | Thông báo "Số tiền ghi nhận không hợp lệ. Số còn phải thu là <số tiền còn phải thu>." | ngoại lệ 9.1 |
| A9_2 | Action | HỆ THỐNG | Chuyển phiếu sang RECORDED, tính lại số còn phải thu, chuyển bảng kê sang PAID nếu đã thu đủ (hoặc PARTIALLY_PAID nếu còn thiếu) và thông báo cho Admin doanh nghiệp. | bước 9 (vế còn lại) |
| F5 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 9 |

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
| A4 | D5_1 |  | luồng chính |
| D5_1 | E5_1 | true | ngoại lệ 5.1 ("Nếu NCC chưa có phương thức thanh toán đang dùng") |
| E5_1 | F2 |  | ngoại lệ 5.1 |
| D5_1 | A5 | false | phủ định ngoại lệ 5.1, đi tiếp luồng chính |
| A5 | A6 |  | luồng chính |
| A6 | D7_1 |  | luồng chính |
| D7_1 | E7_1 | true | ngoại lệ 7.1 ("Nếu bảng kê đang có phiếu `PENDING`") |
| E7_1 | F3 |  | ngoại lệ 7.1 |
| D7_1 | D7_2 | false | phủ định ngoại lệ 7.1, đi tiếp luồng chính |
| D7_2 | E7_2 | true | ngoại lệ 7.2 ("Nếu bảng kê đã `PAID`") |
| E7_2 | F4 |  | ngoại lệ 7.2 |
| D7_2 | A7 | false | phủ định ngoại lệ 7.2, đi tiếp luồng chính |
| A7 | A8 |  | luồng chính |
| A8 | A9 |  | luồng chính |
| A9 | D9_1 |  | luồng chính |
| D9_1 | E9_1 | true | ngoại lệ 9.1 ("Nếu số tiền không lớn hơn 0 hoặc vượt số còn phải thu") |
| D9_1 | A9_2 | false | phủ định ngoại lệ 9.1, đi tiếp luồng chính |
| A9_2 | F5 |  | kết thúc luồng chính |
| E9_1 | A8 |  | ngoại lệ 9.1 ("quay lại bước 8") |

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
| 1e.1 | NCC mở hợp đồng và chọn "Lập bảng kê". | Không vẽ |
| 1e.2 | Hệ thống liệt kê các kỳ thanh toán đã kết thúc có đơn `COMPLETED` chưa vào bảng kê nào (BR-22.15). | Không vẽ |
| 1e.3 | NCC chọn một kỳ và bấm "Lập bảng kê". | Không vẽ |
| 1e.4 | Hệ thống lập bảng kê cho kỳ đó theo cùng quy tắc với bảng kê tự động, ghi nhật ký và tiếp tục bước 3. | Không vẽ |
| 4a.1 | Admin doanh nghiệp hoặc NCC mở "Sổ đối soát" và chọn khoảng ngày. | Không vẽ |
| 4a.2 | Hệ thống hiển thị số đặt, số giao, số chấp nhận, đơn giá, giá trị, đã thu, còn nợ theo từng ngày. Kết thúc use case. | Không vẽ |
| 4b.1 | NCC chọn "Phương thức thanh toán", thêm phương thức (Tiền mặt, hoặc Chuyển khoản kèm ngân hàng, số tài khoản, chủ tài khoản), sửa hoặc ngưng dùng một phương thức, rồi bấm "Lưu". | Không vẽ |
| 4b.2 | Hệ thống kiểm tra dữ liệu, lưu phương thức (BR-22.12) và hiển thị: "Đã lưu phương thức thanh toán." Kết thúc use case. | Không vẽ |
| 9a.1 | NCC phát hiện một lần thu đã xác nhận bị ghi nhầm, chọn lần thu đó, bấm "Hủy lần thu" và nhập lý do. | Không vẽ |
| 9a.2 | Hệ thống chuyển lần thu sang `VOIDED`, tính lại số còn phải thu và trạng thái bảng kê (BR-22.11), thông báo cho Admin doanh nghiệp và hiển thị: "Đã hủy lần thu <số tiền> ngày <ngày thu>." Kết thúc use case. | Không vẽ |
| 1e.2.1 | Nếu không có kỳ nào cần lập bảng kê. Hệ thống thông báo: "Không có kỳ thanh toán nào cần lập bảng kê." và kết thúc use case. | Không vẽ |
| 1e.4.1 | Nếu kỳ đã có bảng kê trong lúc NCC thao tác (vd tác vụ tự động vừa chạy). Hệ thống thông báo: "Kỳ thanh toán này đã có bảng kê." và kết thúc use case. | Không vẽ |
| 4b.2.1 | Nếu phương thức Chuyển khoản thiếu ngân hàng, số tài khoản hoặc chủ tài khoản. Hệ thống thông báo: "Vui lòng nhập ngân hàng, số tài khoản và chủ tài khoản." và quay lại bước 4b.1. | Không vẽ |
| 9a.2.1 | Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do hủy lần thu." và quay lại bước 9a.1. | Không vẽ |

## 5. Câu hỏi còn mở

- Nút quyết định ghi điều kiện của ngoại lệ dạng câu hỏi; nhánh ngoại lệ ghi true, nhánh đi tiếp ghi false (AD-03, chốt 17/11/2026).
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
