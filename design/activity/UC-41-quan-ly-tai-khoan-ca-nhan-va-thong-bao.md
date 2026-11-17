# Activity: UC-41 Quản lý tài khoản cá nhân và thông báo

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-41 trong `analysis/uc/uc-specs.md` (ngày 17/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-41 Quản lý tài khoản cá nhân và thông báo, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-41-quan-ly-tai-khoan-ca-nhan-va-thong-bao.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-41-quan-ly-tai-khoan-ca-nhan-va-thong-bao"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (17/11/2026), chờ duyệt |

![UC-41 activity](UC-41-quan-ly-tai-khoan-ca-nhan-va-thong-bao.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-41`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NGƯỜI DÙNG | Dòng Actor: Người dùng: Admin doanh nghiệp, Nhân viên, NCC, Quản trị nền tảng |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NGƯỜI DÙNG |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NGƯỜI DÙNG | Chọn "Tài khoản cá nhân". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị họ tên, email (chỉ đọc), số điện thoại, vai trò và tổ chức của người dùng. | bước 2 |
| A3 | Action | NGƯỜI DÙNG | Sửa họ tên, số điện thoại, rồi bấm "Lưu". | bước 3 |
| A4 | Action | HỆ THỐNG | Kiểm tra họ tên không trống và số điện thoại đúng định dạng. | bước 4 (vế "kiểm tra") |
| D4_1 | Decision Node | HỆ THỐNG | Họ tên trống hoặc số điện thoại sai định dạng? | ngoại lệ 4.1 |
| E4_1 | Action | HỆ THỐNG | Thông báo "Vui lòng kiểm tra lại họ tên và số điện thoại." | ngoại lệ 4.1 |
| A4_2 | Action | HỆ THỐNG | Lưu thay đổi và thông báo: "Đã cập nhật thông tin cá nhân." | bước 4 (vế còn lại) |
| F1 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 4 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | D4_1 |  | luồng chính |
| D4_1 | E4_1 | true | ngoại lệ 4.1 ("Nếu họ tên trống hoặc số điện thoại sai định dạng") |
| D4_1 | A4_2 | false | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| A4_2 | F1 |  | kết thúc luồng chính |
| E4_1 | A3 |  | ngoại lệ 4.1 ("quay lại bước 3") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 1a.1 | Ở trang đăng nhập (UC-03), người dùng bấm "Quên mật khẩu" và nhập email. | Không vẽ |
| 1a.2 | Hệ thống thông báo: "Nếu email có tài khoản, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu." Nếu email thuộc một tài khoản `ACTIVE`, hệ thống gửi email chứa link đặt lại, hiệu lực 24 giờ. | Không vẽ |
| 1a.3 | Người dùng mở link, nhập mật khẩu mới hai lần và bấm "Đặt lại mật khẩu". | Không vẽ |
| 1a.4 | Hệ thống kiểm tra link và mật khẩu mới, lưu mật khẩu, vô hiệu link, rồi chuyển tới trang đăng nhập với thông báo: "Đặt lại mật khẩu thành công." Kết thúc use case. | Không vẽ |
| 1b.1 | Người dùng bấm biểu tượng chuông (vd hiện số 3). | Không vẽ |
| 1b.2 | Hệ thống hiển thị danh sách thông báo, mới nhất ở trên; thông báo chưa đọc được đánh dấu. | Không vẽ |
| 1b.3 | Người dùng bấm vào một thông báo (vd "Bảng giá phiên bản 2 đã được gửi"). | Không vẽ |
| 1b.4 | Hệ thống đánh dấu thông báo đã đọc, giảm số trên chuông và mở đúng đối tượng liên quan (vd bảng giá phiên bản 2 của Suất ăn Phúc Lộc). Kết thúc use case. | Không vẽ |
| 1c.1 | Trong danh sách thông báo, người dùng bấm "Đánh dấu tất cả đã đọc". | Không vẽ |
| 1c.2 | Hệ thống đánh dấu mọi thông báo đã đọc và đặt số trên chuông về 0. Kết thúc use case. | Không vẽ |
| 3a.1 | Người dùng chọn "Đổi mật khẩu", nhập mật khẩu hiện tại, mật khẩu mới và nhập lại mật khẩu mới, rồi bấm "Lưu". | Không vẽ |
| 3a.2 | Hệ thống kiểm tra mật khẩu hiện tại, độ mạnh của mật khẩu mới và hai lần nhập khớp nhau, lưu mật khẩu mới và thông báo: "Đã đổi mật khẩu." Kết thúc use case. | Không vẽ |
| 1a.4.1 | Nếu link đã hết hạn hoặc đã được dùng. Hệ thống thông báo: "Link đặt lại mật khẩu không còn hiệu lực. Vui lòng yêu cầu lại." và kết thúc use case. | Không vẽ |
| 1a.4.2 | Nếu mật khẩu mới chưa đủ mạnh hoặc hai lần nhập không khớp. Hệ thống thông báo: "Mật khẩu mới chưa đạt yêu cầu hoặc hai lần nhập không khớp." và quay lại bước 1a.3. | Không vẽ |
| 3a.2.1 | Nếu mật khẩu hiện tại không đúng. Hệ thống thông báo: "Mật khẩu hiện tại không đúng." và quay lại bước 3a.1. | Không vẽ |
| 3a.2.2 | Nếu mật khẩu mới chưa đủ mạnh hoặc hai lần nhập không khớp. Hệ thống thông báo: "Mật khẩu mới chưa đạt yêu cầu hoặc hai lần nhập không khớp." và quay lại bước 3a.1. | Không vẽ |

## 5. Câu hỏi còn mở

- Nút quyết định ghi điều kiện của ngoại lệ dạng câu hỏi; nhánh ngoại lệ ghi true, nhánh đi tiếp ghi false (AD-03, chốt 17/11/2026).
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
