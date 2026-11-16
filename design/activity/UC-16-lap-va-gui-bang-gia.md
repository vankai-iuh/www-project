# Activity: UC-16 Lập và gửi bảng giá

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-16 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-16 Lập và gửi bảng giá, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-16-lap-va-gui-bang-gia.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-16-lap-va-gui-bang-gia"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-16 activity](UC-16-lap-va-gui-bang-gia.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-16`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NHÀ CUNG CẤP | Dòng Actor: NCC |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NHÀ CUNG CẤP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NHÀ CUNG CẤP | Mở "Đối tác", chọn doanh nghiệp, chọn "Bảng giá". | bước 1 |
| A2 | Action | HỆ THỐNG | Kiểm tra quan hệ hợp tác, hiển thị danh sách phiên bản (số phiên bản, ngày áp dụng, trạng thái) và nút "Tạo phiên bản mới". | bước 2 |
| D2_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 2.1 |
| E2_1 | Action | HỆ THỐNG | Thông báo "Chưa có quan hệ hợp tác đang hoạt động với doanh nghiệp này." | ngoại lệ 2.1 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 2.1 (kết thúc use case) |
| D3_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 3.1 |
| E3_1 | Action | HỆ THỐNG | Thông báo "Đã có phiên bản <số phiên bản> đang chờ xác nhận. Vui lòng thu hồi phiên bản đó để sửa." | ngoại lệ 3.1 |
| F2 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 3.1 (kết thúc use case) |
| A3 | Action | NHÀ CUNG CẤP | Bấm "Tạo phiên bản mới". | bước 3 |
| D4_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.1 |
| E4_1 | Action | HỆ THỐNG | Thông báo "Bảng giá mẫu chưa có gói nào. Vui lòng lập bảng giá mẫu trước." | ngoại lệ 4.1 |
| F3 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 4.1 (kết thúc use case) |
| A4 | Action | HỆ THỐNG | Tạo phiên bản ở trạng thái DRAFT, chép các gói kèm cơ cấu suất và giá từ bảng giá mẫu (nếu là phiên bản 1) hoặc từ phiên bản đã xác nhận mới nhất. | bước 4 |
| A5 | Action | NHÀ CUNG CẤP | Chỉnh nội dung phiên bản cho riêng doanh nghiệp này, rồi bấm "Gửi". | bước 5 |
| A6 | Action | HỆ THỐNG | Kiểm tra dữ liệu, chuyển phiên bản sang PENDING, gửi thông báo cho Admin doanh nghiệp và hiển thị: "Đã gửi bảng giá phiên bản <số phiên bản> cho <tên doanh nghiệp>." | bước 6 |
| D6_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.1 |
| E6_1 | Action | HỆ THỐNG | Thông báo "Vui lòng kiểm tra giá và cơ cấu của các gói được đánh dấu." | ngoại lệ 6.1 |
| D6_2 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.2 |
| E6_2 | Action | HỆ THỐNG | Thông báo "Ngày áp dụng không được ở quá khứ." | ngoại lệ 6.2 |
| D6_3 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.3 |
| E6_3 | Action | HỆ THỐNG | Thông báo "Vui lòng nhập lý do điều chỉnh." | ngoại lệ 6.3 |
| D6_4 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.4 |
| E6_4 | Action | HỆ THỐNG | Thông báo "Phiên bản <số phiên bản> đã được xác nhận và có hiệu lực từ <ngày hiệu lực thực tế>. Bạn gửi được phiên bản mới từ ngày đó." lưu bản nháp. | ngoại lệ 6.4 |
| F4 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 6 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | D2_1 |  | luồng chính |
| D2_1 | E2_1 | Quan hệ hợp tác không ở trạng thái ACTIVE | ngoại lệ 2.1 ("Nếu quan hệ hợp tác không ở trạng thái `ACTIVE`") |
| E2_1 | F1 |  | ngoại lệ 2.1 |
| D2_1 | D3_1 | Ngược lại | phủ định ngoại lệ 2.1, đi tiếp luồng chính |
| D3_1 | E3_1 | Đang có phiên bản PENDING | ngoại lệ 3.1 ("Nếu đang có phiên bản `PENDING` (BR-16.6)") |
| E3_1 | F2 |  | ngoại lệ 3.1 |
| D3_1 | A3 | Ngược lại | phủ định ngoại lệ 3.1, đi tiếp luồng chính |
| A3 | D4_1 |  | luồng chính |
| D4_1 | E4_1 | Tạo phiên bản 1 mà bảng giá mẫu chưa có gói nào | ngoại lệ 4.1 ("Nếu tạo phiên bản 1 mà bảng giá mẫu chưa có gói nào") |
| E4_1 | F3 |  | ngoại lệ 4.1 |
| D4_1 | A4 | Ngược lại | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | A6 |  | luồng chính |
| A6 | D6_1 |  | luồng chính |
| D6_1 | E6_1 | Có gói thiếu đơn giá hoặc đơn giá không lớn hơn 0, hoặc cơ cấu suất vi phạm ràng buộc | ngoại lệ 6.1 ("Nếu có gói thiếu đơn giá hoặc đơn giá không lớn hơn 0, hoặc cơ cấu suất vi phạm ràng buộc") |
| D6_1 | D6_2 | Ngược lại | phủ định ngoại lệ 6.1, đi tiếp luồng chính |
| D6_2 | E6_2 | Ngày áp dụng đề xuất ở quá khứ | ngoại lệ 6.2 ("Nếu ngày áp dụng đề xuất ở quá khứ") |
| D6_2 | D6_3 | Ngược lại | phủ định ngoại lệ 6.2, đi tiếp luồng chính |
| D6_3 | E6_3 | Từ phiên bản 2 trở đi mà chưa nhập lý do điều chỉnh | ngoại lệ 6.3 ("Nếu từ phiên bản 2 trở đi mà chưa nhập lý do điều chỉnh") |
| D6_3 | D6_4 | Ngược lại | phủ định ngoại lệ 6.3, đi tiếp luồng chính |
| D6_4 | E6_4 | Đang có phiên bản CONFIRMED chưa tới ngày hiệu lực | ngoại lệ 6.4 ("Nếu đang có phiên bản `CONFIRMED` chưa tới ngày hiệu lực (BR-16.6)") |
| D6_4 | F4 | Ngược lại | phủ định ngoại lệ 6.4, đi tiếp luồng chính |
| E6_1 | A5 |  | ngoại lệ 6.1 ("quay lại bước 5") |
| E6_2 | A5 |  | ngoại lệ 6.2 ("quay lại bước 5") |
| E6_3 | A5 |  | ngoại lệ 6.3 ("quay lại bước 5") |
| E6_4 | A5 |  | ngoại lệ 6.4 ("quay lại bước 5") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 1a.1 | NCC chọn "Bảng giá mẫu". | Không vẽ |
| 1a.2 | Hệ thống hiển thị các gói suất mẫu (mã gói, tên gói, cơ cấu tóm tắt), gói nào đã có trong bảng giá mẫu thì kèm giá mẫu. | Không vẽ |
| 1a.3 | NCC chọn các gói đưa vào bảng giá mẫu, nhập hoặc sửa giá mẫu từng gói, rồi bấm "Lưu". | Không vẽ |
| 1a.4 | Hệ thống kiểm tra giá, lưu bảng giá mẫu, cập nhật khoảng giá tham khảo trên hồ sơ công khai và thông báo: "Đã lưu bảng giá mẫu." Kết thúc use case. | Không vẽ |
| 3a.1 | NCC chọn một phiên bản `PENDING` và bấm "Thu hồi". | Không vẽ |
| 3a.2 | Hệ thống chuyển phiên bản về `DRAFT` và thông báo cho Admin doanh nghiệp. Kết thúc use case. | Không vẽ |
| 3b.1 | Đã có bản nháp. NCC bấm "Tạo phiên bản mới". | Không vẽ |
| 3b.2 | Hệ thống mở lại bản nháp đó (BR-16.12) và tiếp tục bước 5. | Không vẽ |
| 5a.1 | NCC bấm "Lưu nháp". | Không vẽ |
| 5a.2 | Hệ thống lưu phiên bản ở trạng thái `DRAFT` để sửa tiếp sau. Kết thúc use case. | Không vẽ |
| 5b.1 | Phiên bản bỏ một gói đang gắn với thực đơn phục vụ. NCC bấm "Gửi". | Không vẽ |
| 5b.2 | Hệ thống cảnh báo: "Gói <mã gói> đang gắn với thực đơn phục vụ <tên>. Từ ngày hiệu lực, thực đơn phục vụ này không còn xuất hiện trong thực đơn tuần." NCC xác nhận thì hệ thống tiếp tục bước 6; NCC hủy thì quay lại bước 5. | Không vẽ |
| 1a.4.1 | Nếu có gói được chọn mà giá mẫu trống hoặc không lớn hơn 0. Hệ thống đánh dấu gói lỗi, thông báo: "Giá mẫu phải lớn hơn 0." và quay lại bước 1a.3. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
