# Activity: UC-01 Đăng ký tài khoản doanh nghiệp

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-01 trong `analysis/uc/uc-specs.md` (ngày 17/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-01 Đăng ký tài khoản doanh nghiệp, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-01-dang-ky-tai-khoan-doanh-nghiep.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-01-dang-ky-tai-khoan-doanh-nghiep"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (17/11/2026), chờ duyệt |

![UC-01 activity](UC-01-dang-ky-tai-khoan-doanh-nghiep.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-01`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| KHÁCH | Dòng Actor: Khách (Guest) |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | KHÁCH |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | KHÁCH | Chọn "Đăng ký" rồi chọn "Dành cho công ty". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị form đăng ký gồm thông tin công ty và thông tin người liên hệ. | bước 2 |
| A3 | Action | KHÁCH | Nhập thông tin công ty và thông tin người liên hệ, rồi bấm "Đăng ký". | bước 3 |
| A4 | Action | HỆ THỐNG | Kiểm tra các trường bắt buộc, định dạng mã số thuế, email và số điện thoại, độ mạnh mật khẩu, và tính duy nhất của mã số thuế và email. | bước 4 |
| D4_1 | Decision Node | HỆ THỐNG | Thiếu trường bắt buộc hoặc sai định dạng? | ngoại lệ 4.1 |
| E4_1 | Action | HỆ THỐNG | Thông báo "Vui lòng kiểm tra lại các trường được đánh dấu." | ngoại lệ 4.1 |
| D4_2 | Decision Node | HỆ THỐNG | Mã số thuế đã thuộc một tổ chức cùng loại đã kích hoạt? | ngoại lệ 4.2 |
| E4_2 | Action | HỆ THỐNG | Thông báo "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu." | ngoại lệ 4.2 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 4.2 (kết thúc use case) |
| D4_3 | Decision Node | HỆ THỐNG | Email đã có tài khoản trên nền tảng? | ngoại lệ 4.3 |
| E4_3 | Action | HỆ THỐNG | Thông báo "Email đã được sử dụng." | ngoại lệ 4.3 |
| D4_4 | Decision Node | HỆ THỐNG | Mã số thuế đang có một bản đăng ký doanh nghiệp chờ kích hoạt? | ngoại lệ 4.4 |
| E4_4 | Action | HỆ THỐNG | Thông báo "Mã số thuế đang chờ kích hoạt. Link kích hoạt đã gửi tới <email đã che một phần>." kèm nút "Gửi lại link" tới email đã khai. | ngoại lệ 4.4 |
| F2 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 4.4 (kết thúc use case) |
| A5 | Action | HỆ THỐNG | Lưu bản đăng ký, tạo tài khoản ở trạng thái chờ kích hoạt, gửi email kích hoạt và thông báo: "Vui lòng kiểm tra email để kích hoạt tài khoản." | bước 5 |
| A6 | Action | KHÁCH | Mở email và bấm link kích hoạt. | bước 6 |
| A7 | Action | HỆ THỐNG | Kiểm tra lại mã số thuế. | bước 7 (vế "kiểm tra") |
| D7_1 | Decision Node | HỆ THỐNG | Link kích hoạt đã hết hạn hoặc đã được dùng? | ngoại lệ 7.1 |
| E7_1 | Action | HỆ THỐNG | Thông báo "Link kích hoạt không còn hiệu lực." | ngoại lệ 7.1 |
| D7_2 | Decision Node | HỆ THỐNG | Lúc kích hoạt mã số thuế đã thuộc một doanh nghiệp khác đã kích hoạt? | ngoại lệ 7.2 |
| E7_2 | Action | HỆ THỐNG | Thông báo "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu." | ngoại lệ 7.2 |
| F3 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 7.2 (kết thúc use case) |
| A7_2 | Action | HỆ THỐNG | Tạo doanh nghiệp ở trạng thái ACTIVE, kích hoạt tài khoản, gán vai trò Admin doanh nghiệp, tạo hồ sơ nhân viên với mã NV tạm ADMIN-01 và phòng ban "Chưa phân loại", rồi chuyển tới trang đăng nhập với thông báo: "Kích hoạt tài khoản thành công." | bước 7 (vế còn lại) |
| F4 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 7 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | D4_1 |  | luồng chính |
| D4_1 | E4_1 | true | ngoại lệ 4.1 ("Nếu thiếu trường bắt buộc hoặc sai định dạng") |
| D4_1 | D4_2 | false | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| D4_2 | E4_2 | true | ngoại lệ 4.2 ("Nếu mã số thuế đã thuộc một tổ chức cùng loại đã kích hoạt") |
| E4_2 | F1 |  | ngoại lệ 4.2 |
| D4_2 | D4_3 | false | phủ định ngoại lệ 4.2, đi tiếp luồng chính |
| D4_3 | E4_3 | true | ngoại lệ 4.3 ("Nếu email đã có tài khoản trên nền tảng") |
| D4_3 | D4_4 | false | phủ định ngoại lệ 4.3, đi tiếp luồng chính |
| D4_4 | E4_4 | true | ngoại lệ 4.4 ("Nếu mã số thuế đang có một bản đăng ký doanh nghiệp chờ kích hoạt") |
| E4_4 | F2 |  | ngoại lệ 4.4 |
| D4_4 | A5 | false | phủ định ngoại lệ 4.4, đi tiếp luồng chính |
| A5 | A6 |  | luồng chính |
| A6 | A7 |  | luồng chính |
| A7 | D7_1 |  | luồng chính |
| D7_1 | E7_1 | true | ngoại lệ 7.1 ("Nếu link kích hoạt đã hết hạn hoặc đã được dùng") |
| D7_1 | D7_2 | false | phủ định ngoại lệ 7.1, đi tiếp luồng chính |
| D7_2 | E7_2 | true | ngoại lệ 7.2 ("Nếu lúc kích hoạt mã số thuế đã thuộc một doanh nghiệp khác đã kích hoạt") |
| E7_2 | F3 |  | ngoại lệ 7.2 |
| D7_2 | A7_2 | false | phủ định ngoại lệ 7.2, đi tiếp luồng chính |
| A7_2 | F4 |  | kết thúc luồng chính |
| E4_1 | A3 |  | ngoại lệ 4.1 ("quay lại bước 3") |
| E4_3 | A3 |  | ngoại lệ 4.3 ("quay lại bước 3") |
| E7_1 | A6 |  | ngoại lệ 7.1 ("quay lại bước 6") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 6a.1 | Khách bấm "Gửi lại email kích hoạt". | Không vẽ |
| 6a.2 | Hệ thống gửi link mới, link cũ hết hiệu lực, rồi quay lại bước 6. | Không vẽ |
| 6b.1 | Nếu quá 7 ngày mà bản đăng ký chưa được kích hoạt, hệ thống tự hủy bản đăng ký; mã số thuế và email dùng lại được. Kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Nút quyết định ghi điều kiện của ngoại lệ dạng câu hỏi; nhánh ngoại lệ ghi true, nhánh đi tiếp ghi false (AD-03, chốt 17/11/2026).
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
