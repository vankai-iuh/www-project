# Activity: UC-18 Tạo và gửi hợp đồng

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-18 trong `analysis/uc/uc-specs.md` (ngày 17/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-18 Tạo và gửi hợp đồng, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-18-tao-va-gui-hop-dong.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-18-tao-va-gui-hop-dong"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (17/11/2026), chờ duyệt |

![UC-18 activity](UC-18-tao-va-gui-hop-dong.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-18`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NHÀ CUNG CẤP | Dòng Actor: NCC |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NHÀ CUNG CẤP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NHÀ CUNG CẤP | Chọn doanh nghiệp đối tác và bấm "Tạo hợp đồng". | bước 1 |
| A2 | Action | HỆ THỐNG | Kiểm tra điều kiện lập hợp đồng. | bước 2 (vế "kiểm tra") |
| D2_1 | Decision Node | HỆ THỐNG | Quan hệ hợp tác không ACTIVE, hoặc chưa có bảng giá đã được xác nhận? | ngoại lệ 2.1 |
| E2_1 | Action | HỆ THỐNG | Thông báo "Cần có quan hệ hợp tác đang hoạt động và bảng giá đã được doanh nghiệp xác nhận trước khi tạo hợp đồng." | ngoại lệ 2.1 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 2.1 (kết thúc use case) |
| D2_2 | Decision Node | HỆ THỐNG | Đã có hợp đồng đang soạn hoặc đang chờ xác nhận với doanh nghiệp này? | ngoại lệ 2.2 |
| E2_2 | Action | HỆ THỐNG | Thông báo "Đã có hợp đồng đang soạn hoặc chờ xác nhận với doanh nghiệp này." | ngoại lệ 2.2 |
| F2 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 2.2 (kết thúc use case) |
| A2_2 | Action | HỆ THỐNG | Hiển thị danh sách mẫu mặc định của nền tảng. | bước 2 (vế còn lại) |
| A3 | Action | NHÀ CUNG CẤP | Chọn một mẫu. | bước 3 |
| A4 | Action | HỆ THỐNG | Tạo hợp đồng ở trạng thái DRAFT, sinh số hợp đồng, điền Phần A từ hồ sơ hai bên và từ hợp đồng gần nhất, điền địa chỉ giao hàng bằng địa chỉ công ty, và chép Phần B từ mẫu. | bước 4 |
| A5 | Action | NHÀ CUNG CẤP | Nhập phạm vi, địa chỉ giao hàng, thời hạn và thanh toán, rồi bấm "Lưu". | bước 5 |
| A6 | Action | HỆ THỐNG | Kiểm tra dữ liệu. | bước 6 (vế "kiểm tra") |
| D6_1 | Decision Node | HỆ THỐNG | Thiếu trường bắt buộc của Phần A, hoặc ngày kết thúc không sau ngày bắt đầu? | ngoại lệ 6.1 |
| E6_1 | Action | HỆ THỐNG | Thông báo "Vui lòng kiểm tra lại các trường được đánh dấu." | ngoại lệ 6.1 |
| D6_2 | Decision Node | HỆ THỐNG | Thời hạn giao với thời hạn của một hợp đồng chưa kết thúc khác giữa hai bên? | ngoại lệ 6.2 |
| E6_2 | Action | HỆ THỐNG | Thông báo "Thời hạn giao với <số hợp đồng> (từ <ngày bắt đầu> đến <ngày phục vụ cuối>). Ngày bắt đầu phải sau <ngày phục vụ cuối>." | ngoại lệ 6.2 |
| A6_2 | Action | HỆ THỐNG | Nếu Phường/Xã giao hàng nằm ngoài khu vực giao, hệ thống hiển thị cảnh báo: "Địa chỉ giao nằm ngoài khu vực giao đã khai báo." (không chặn). Nếu bảng giá chưa có hiệu lực tại ngày bắt đầu, hệ thống hiển thị cảnh báo: "Bảng giá có hiệu lực từ <ngày hiệu lực>, sau ngày bắt đầu hợp đồng." (không chặn). Hệ thống lưu hợp đồng. | bước 6 (vế còn lại) |
| A7 | Action | NHÀ CUNG CẤP | Bấm "Xuất PDF". | bước 7 |
| A8 | Action | HỆ THỐNG | Tạo file PDF gồm Phần A và Phần B, hiển thị bản xem trước. | bước 8 |
| A9 | Action | NHÀ CUNG CẤP | Bấm "Gửi email". | bước 9 |
| D10_1 | Decision Node | HỆ THỐNG | Ngày bắt đầu đã ở quá khứ? | ngoại lệ 10.1 |
| E10_1 | Action | HỆ THỐNG | Thông báo "Ngày bắt đầu không được ở quá khứ." | ngoại lệ 10.1 |
| A10 | Action | HỆ THỐNG | Chuyển hợp đồng sang SENT, gửi email kèm file PDF cho Admin doanh nghiệp, gửi thông báo trong hệ thống và hiển thị: "Đã gửi hợp đồng <số hợp đồng>." | bước 10 |
| F3 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 10 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | D2_1 |  | luồng chính |
| D2_1 | E2_1 | true | ngoại lệ 2.1 ("Nếu quan hệ hợp tác không `ACTIVE`, hoặc chưa có bảng giá đã được xác nhận") |
| E2_1 | F1 |  | ngoại lệ 2.1 |
| D2_1 | D2_2 | false | phủ định ngoại lệ 2.1, đi tiếp luồng chính |
| D2_2 | E2_2 | true | ngoại lệ 2.2 ("Nếu đã có hợp đồng đang soạn hoặc đang chờ xác nhận với doanh nghiệp này") |
| E2_2 | F2 |  | ngoại lệ 2.2 |
| D2_2 | A2_2 | false | phủ định ngoại lệ 2.2, đi tiếp luồng chính |
| A2_2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | A6 |  | luồng chính |
| A6 | D6_1 |  | luồng chính |
| D6_1 | E6_1 | true | ngoại lệ 6.1 ("Nếu thiếu trường bắt buộc của Phần A, hoặc ngày kết thúc không sau ngày bắt đầu") |
| D6_1 | D6_2 | false | phủ định ngoại lệ 6.1, đi tiếp luồng chính |
| D6_2 | E6_2 | true | ngoại lệ 6.2 ("Nếu thời hạn giao với thời hạn của một hợp đồng chưa kết thúc khác giữa hai bên") |
| D6_2 | A6_2 | false | phủ định ngoại lệ 6.2, đi tiếp luồng chính |
| A6_2 | A7 |  | luồng chính |
| A7 | A8 |  | luồng chính |
| A8 | A9 |  | luồng chính |
| A9 | D10_1 |  | luồng chính |
| D10_1 | E10_1 | true | ngoại lệ 10.1 ("Nếu ngày bắt đầu đã ở quá khứ (BR-18.14)") |
| D10_1 | A10 | false | phủ định ngoại lệ 10.1, đi tiếp luồng chính |
| A10 | F3 |  | kết thúc luồng chính |
| E6_1 | A5 |  | ngoại lệ 6.1 ("quay lại bước 5") |
| E6_2 | A5 |  | ngoại lệ 6.2 ("quay lại bước 5") |
| E10_1 | A5 |  | ngoại lệ 10.1 ("quay lại bước 5") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 1a.1 | NCC mở một hợp đồng `REJECTED`, xem lý do từ chối. | Không vẽ |
| 1a.2 | Hệ thống mở hợp đồng ở chế độ sửa và quay lại bước 5; sau bước 10, hợp đồng trở lại `SENT`. | Không vẽ |
| 1b.1 | NCC mở một hợp đồng `SENT` mà doanh nghiệp chưa phản hồi và bấm "Thu hồi". | Không vẽ |
| 1b.2 | Hệ thống chuyển hợp đồng về `DRAFT`, đánh dấu file PDF đã gửi không còn giá trị, thông báo cho Admin doanh nghiệp và quay lại bước 5. | Không vẽ |
| 1c.1 | NCC mở một hợp đồng `DRAFT` hoặc `REJECTED`, bấm "Hủy hợp đồng" và nhập lý do. | Không vẽ |
| 1c.2 | Hệ thống chuyển hợp đồng sang `CANCELLED`, thông báo cho Admin doanh nghiệp nếu hợp đồng đã từng được gửi, và hiển thị: "Đã hủy hợp đồng <số hợp đồng>." Kết thúc use case. | Không vẽ |
| 1b.2.1 | Nếu doanh nghiệp đã phản hồi trước khi NCC thu hồi (NFR-14). Hệ thống thông báo: "Trạng thái đã thay đổi, vui lòng tải lại." và kết thúc use case. | Không vẽ |
| 1c.2.1 | Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do hủy." và quay lại bước 1c.1. | Không vẽ |

## 5. Câu hỏi còn mở

- Nút quyết định ghi điều kiện của ngoại lệ dạng câu hỏi; nhánh ngoại lệ ghi true, nhánh đi tiếp ghi false (AD-03, chốt 17/11/2026).
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
