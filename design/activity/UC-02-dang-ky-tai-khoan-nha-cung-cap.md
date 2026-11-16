# Activity: UC-02 Đăng ký tài khoản nhà cung cấp

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-02 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-02 Đăng ký tài khoản nhà cung cấp, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-02-dang-ky-tai-khoan-nha-cung-cap.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-02-dang-ky-tai-khoan-nha-cung-cap"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-02 activity](UC-02-dang-ky-tai-khoan-nha-cung-cap.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-02`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| KHÁCH | Dòng Actor: Khách (Guest) |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | KHÁCH |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | KHÁCH | Chọn "Đăng ký" rồi chọn "Nhà cung cấp". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị form đăng ký NCC. | bước 2 |
| A3 | Action | KHÁCH | Nhập thông tin đăng ký, đính kèm giấy tờ, rồi bấm "Đăng ký". | bước 3 |
| A4 | Action | HỆ THỐNG | Kiểm tra các trường bắt buộc, định dạng, tính duy nhất của mã số thuế và email, loại và dung lượng file. | bước 4 |
| D4_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.1 |
| E4_1 | Action | HỆ THỐNG | Thông báo "Vui lòng kiểm tra lại các trường được đánh dấu." | ngoại lệ 4.1 |
| D4_2 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.2 |
| E4_2 | Action | HỆ THỐNG | Thông báo "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu." | ngoại lệ 4.2 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 4.2 (kết thúc use case) |
| D4_3 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.3 |
| E4_3 | Action | HỆ THỐNG | Thông báo "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB." | ngoại lệ 4.3 |
| D4_4 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.4 |
| E4_4 | Action | HỆ THỐNG | Thông báo "Ngày hết hạn phải sau ngày cấp." | ngoại lệ 4.4 |
| D4_5 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.5 |
| E4_5 | Action | HỆ THỐNG | Thông báo "Email đã được sử dụng." | ngoại lệ 4.5 |
| D4_6 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.6 |
| E4_6 | Action | HỆ THỐNG | Thông báo "Mã số thuế đang chờ kích hoạt. Link kích hoạt đã gửi tới <email đã che một phần>." kèm nút "Gửi lại link" tới email đã khai. | ngoại lệ 4.6 |
| F2 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 4.6 (kết thúc use case) |
| A5 | Action | HỆ THỐNG | Tạo tài khoản chờ kích hoạt, gửi email kích hoạt và thông báo: "Vui lòng kiểm tra email để kích hoạt tài khoản." | bước 5 |
| A6 | Action | KHÁCH | Bấm link kích hoạt trong email. | bước 6 |
| A7 | Action | HỆ THỐNG | Kiểm tra lại mã số thuế, tạo NCC ở trạng thái PENDING_VERIFICATION kèm bếp B01 lấy từ địa chỉ bếp, kích hoạt tài khoản và gán vai trò Admin NCC, tạo lần gửi xác minh ở trạng thái SUBMITTED, rồi gửi thông báo cho quản trị nền tảng. | bước 7 |
| D7_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 7.1 |
| E7_1 | Action | HỆ THỐNG | Thông báo "Link kích hoạt không còn hiệu lực." | ngoại lệ 7.1 |
| D7_2 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 7.2 |
| E7_2 | Action | HỆ THỐNG | Thông báo "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu." | ngoại lệ 7.2 |
| F3 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 7.2 (kết thúc use case) |
| A8 | Action | HỆ THỐNG | Hiển thị: "Tài khoản đang chờ xác minh. Bạn có thể chuẩn bị hồ sơ, ngân hàng món và gói suất trong lúc chờ." | bước 8 |
| F4 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 8 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | D4_1 |  | luồng chính |
| D4_1 | E4_1 | Thiếu trường bắt buộc hoặc thiếu giấy chứng nhận đăng ký kinh doanh | ngoại lệ 4.1 ("Nếu thiếu trường bắt buộc hoặc thiếu giấy chứng nhận đăng ký kinh doanh") |
| D4_1 | D4_2 | Ngược lại | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| D4_2 | E4_2 | Mã số thuế đã thuộc một tổ chức cùng loại đã kích hoạt | ngoại lệ 4.2 ("Nếu mã số thuế đã thuộc một tổ chức cùng loại đã kích hoạt") |
| E4_2 | F1 |  | ngoại lệ 4.2 |
| D4_2 | D4_3 | Ngược lại | phủ định ngoại lệ 4.2, đi tiếp luồng chính |
| D4_3 | E4_3 | File sai loại hoặc quá dung lượng | ngoại lệ 4.3 ("Nếu file sai loại hoặc quá dung lượng") |
| D4_3 | D4_4 | Ngược lại | phủ định ngoại lệ 4.3, đi tiếp luồng chính |
| D4_4 | E4_4 | Ngày hết hạn của giấy ATTP trước ngày cấp | ngoại lệ 4.4 ("Nếu ngày hết hạn của giấy ATTP trước ngày cấp") |
| D4_4 | D4_5 | Ngược lại | phủ định ngoại lệ 4.4, đi tiếp luồng chính |
| D4_5 | E4_5 | Email đã có tài khoản trên nền tảng | ngoại lệ 4.5 ("Nếu email đã có tài khoản trên nền tảng") |
| D4_5 | D4_6 | Ngược lại | phủ định ngoại lệ 4.5, đi tiếp luồng chính |
| D4_6 | E4_6 | Mã số thuế đang có một bản đăng ký NCC chờ kích hoạt | ngoại lệ 4.6 ("Nếu mã số thuế đang có một bản đăng ký NCC chờ kích hoạt") |
| E4_6 | F2 |  | ngoại lệ 4.6 |
| D4_6 | A5 | Ngược lại | phủ định ngoại lệ 4.6, đi tiếp luồng chính |
| A5 | A6 |  | luồng chính |
| A6 | A7 |  | luồng chính |
| A7 | D7_1 |  | luồng chính |
| D7_1 | E7_1 | Link kích hoạt đã hết hạn hoặc đã được dùng | ngoại lệ 7.1 ("Nếu link kích hoạt đã hết hạn hoặc đã được dùng") |
| D7_1 | D7_2 | Ngược lại | phủ định ngoại lệ 7.1, đi tiếp luồng chính |
| D7_2 | E7_2 | Lúc kích hoạt mã số thuế đã thuộc một NCC khác đã kích hoạt | ngoại lệ 7.2 ("Nếu lúc kích hoạt mã số thuế đã thuộc một NCC khác đã kích hoạt") |
| E7_2 | F3 |  | ngoại lệ 7.2 |
| D7_2 | A8 | Ngược lại | phủ định ngoại lệ 7.2, đi tiếp luồng chính |
| A8 | F4 |  | kết thúc luồng chính |
| E4_1 | A3 |  | ngoại lệ 4.1 ("quay lại bước 3") |
| E4_3 | A3 |  | ngoại lệ 4.3 ("quay lại bước 3") |
| E4_4 | A3 |  | ngoại lệ 4.4 ("quay lại bước 3") |
| E4_5 | A3 |  | ngoại lệ 4.5 ("quay lại bước 3") |
| E7_1 | A6 |  | ngoại lệ 7.1 ("quay lại bước 6") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 6a.1 | Khách bấm "Gửi lại email kích hoạt". | Không vẽ |
| 6a.2 | Hệ thống gửi link mới, link cũ hết hiệu lực, rồi quay lại bước 6. | Không vẽ |
| 6b.1 | Nếu quá 7 ngày mà bản đăng ký chưa được kích hoạt, hệ thống tự hủy bản đăng ký; mã số thuế và email dùng lại được. Kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
