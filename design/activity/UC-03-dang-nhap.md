# Activity: UC-03 Đăng nhập

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-03 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-03 Đăng nhập, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-03-dang-nhap.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-03-dang-nhap"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-03 activity](UC-03-dang-nhap.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-03`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NGƯỜI DÙNG | Dòng Actor: Người dùng: Admin doanh nghiệp, Nhân viên, NCC, Quản trị nền tảng |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NGƯỜI DÙNG |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NGƯỜI DÙNG | Mở trang đăng nhập. | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị form gồm email và mật khẩu. | bước 2 |
| A3 | Action | NGƯỜI DÙNG | Nhập email, mật khẩu và bấm "Đăng nhập". | bước 3 |
| D4_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.1 |
| E4_1 | Action | HỆ THỐNG | Thông báo "Email hoặc mật khẩu không đúng." | ngoại lệ 4.1 |
| D4_2 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.2 |
| E4_2 | Action | HỆ THỐNG | Thông báo "Tài khoản chưa được kích hoạt. Vui lòng kiểm tra email." | ngoại lệ 4.2 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 4.2 (kết thúc use case) |
| D4_3 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.3 |
| E4_3 | Action | HỆ THỐNG | Thông báo "Tài khoản đã bị vô hiệu hóa. Vui lòng liên hệ quản trị của tổ chức." | ngoại lệ 4.3 |
| F2 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 4.3 (kết thúc use case) |
| D4_4 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.4 |
| E4_4 | Action | HỆ THỐNG | Thông báo "Bạn đã nhập sai quá số lần cho phép. Vui lòng thử lại sau 15 phút." | ngoại lệ 4.4 |
| F3 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 4.4 (kết thúc use case) |
| D4_5 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.5 |
| E4_5 | Action | HỆ THỐNG | Thông báo "Tài khoản của tổ chức đã bị khóa. Vui lòng liên hệ quản trị nền tảng." | ngoại lệ 4.5 |
| F4 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 4.5 (kết thúc use case) |
| A4 | Action | HỆ THỐNG | Tìm tài khoản có email này và kiểm tra mật khẩu. | bước 4 |
| A5 | Action | HỆ THỐNG | Tạo phiên đăng nhập và chuyển tới trang chủ theo vai trò. | bước 5 |
| F5 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 5 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | D4_1 |  | luồng chính |
| D4_1 | E4_1 | Không có tài khoản với email này hoặc mật khẩu sai | ngoại lệ 4.1 ("Nếu không có tài khoản với email này hoặc mật khẩu sai") |
| D4_1 | D4_2 | Ngược lại | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| D4_2 | E4_2 | Tài khoản chưa kích hoạt | ngoại lệ 4.2 ("Nếu tài khoản chưa kích hoạt") |
| E4_2 | F1 |  | ngoại lệ 4.2 |
| D4_2 | D4_3 | Ngược lại | phủ định ngoại lệ 4.2, đi tiếp luồng chính |
| D4_3 | E4_3 | Tài khoản bị vô hiệu hóa | ngoại lệ 4.3 ("Nếu tài khoản bị vô hiệu hóa") |
| E4_3 | F2 |  | ngoại lệ 4.3 |
| D4_3 | D4_4 | Ngược lại | phủ định ngoại lệ 4.3, đi tiếp luồng chính |
| D4_4 | E4_4 | Đã sai mật khẩu 5 lần liên tiếp | ngoại lệ 4.4 ("Nếu đã sai mật khẩu 5 lần liên tiếp") |
| E4_4 | F3 |  | ngoại lệ 4.4 |
| D4_4 | D4_5 | Ngược lại | phủ định ngoại lệ 4.4, đi tiếp luồng chính |
| D4_5 | E4_5 | Doanh nghiệp của tài khoản đang bị khóa | ngoại lệ 4.5 ("Nếu doanh nghiệp của tài khoản đang bị khóa") |
| E4_5 | F4 |  | ngoại lệ 4.5 |
| D4_5 | A4 | Ngược lại | phủ định ngoại lệ 4.5, đi tiếp luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | F5 |  | kết thúc luồng chính |
| E4_1 | A3 |  | ngoại lệ 4.1 ("quay lại bước 3") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 3a.1 | Người dùng bấm "Quên mật khẩu". | Không vẽ |
| 3a.2 | Hệ thống chuyển sang chức năng đặt lại mật khẩu (UC-41). Kết thúc use case. | Không vẽ |
| 5a.1 | Trong phiên làm việc, người dùng bấm "Đăng xuất". | Không vẽ |
| 5a.2 | Hệ thống hủy phiên, chuyển về trang đăng nhập với thông báo: "Bạn đã đăng xuất." Kết thúc use case. | Không vẽ |
| 5b.1 | Trong phiên làm việc, người dùng không thao tác quá 30 phút. | Không vẽ |
| 5b.2 | Hệ thống hết phiên, chuyển về trang đăng nhập với thông báo: "Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại." và quay lại bước 2. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
