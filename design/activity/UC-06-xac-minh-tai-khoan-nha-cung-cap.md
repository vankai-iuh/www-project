# Activity: UC-06 Xác minh tài khoản nhà cung cấp

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-06 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-06 Xác minh tài khoản nhà cung cấp, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-06-xac-minh-tai-khoan-nha-cung-cap.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-06-xac-minh-tai-khoan-nha-cung-cap"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-06 activity](UC-06-xac-minh-tai-khoan-nha-cung-cap.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-06`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| QUẢN TRỊ NỀN TẢNG | Dòng Actor: Quản trị nền tảng |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | QUẢN TRỊ NỀN TẢNG |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | QUẢN TRỊ NỀN TẢNG | Quản trị chọn "Xác minh NCC". | bước 1 |
| D2_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 2.1 |
| E2_1 | Action | HỆ THỐNG | Thông báo "Không có nhà cung cấp nào đang chờ xác minh." | ngoại lệ 2.1 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 2.1 (kết thúc use case) |
| A2 | Action | HỆ THỐNG | Hiển thị các NCC PENDING_VERIFICATION có lần gửi xác minh SUBMITTED hoặc RESUBMITTED, sắp theo ngày của lần gửi gần nhất, cũ nhất lên trước. | bước 2 |
| A3 | Action | QUẢN TRỊ NỀN TẢNG | Quản trị chọn một NCC. | bước 3 |
| A4 | Action | HỆ THỐNG | Hiển thị tên pháp lý, mã số thuế, địa chỉ bếp, người liên hệ, file giấy chứng nhận đăng ký kinh doanh, giấy ATTP (nếu có) và lịch sử các lần gửi trước. | bước 4 |
| A5 | Action | QUẢN TRỊ NỀN TẢNG | Quản trị đối chiếu thông tin và bấm "Xác minh". | bước 5 |
| A6 | Action | HỆ THỐNG | Chuyển NCC sang VERIFIED, ghi ngày xác minh và người xác minh, gửi thông báo cho NCC: "Tài khoản đã được xác minh và hiện trên trang tìm kiếm." | bước 6 |
| F2 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 6 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | D2_1 |  | luồng chính |
| D2_1 | E2_1 | Không có NCC nào chờ xác minh | ngoại lệ 2.1 ("Nếu không có NCC nào chờ xác minh") |
| E2_1 | F1 |  | ngoại lệ 2.1 |
| D2_1 | A2 | Ngược lại | phủ định ngoại lệ 2.1, đi tiếp luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | A6 |  | luồng chính |
| A6 | F2 |  | kết thúc luồng chính |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 5a.1 | Quản trị bấm "Từ chối" và nhập lý do. | Không vẽ |
| 5a.2 | Hệ thống chuyển lần gửi xác minh sang `NEEDS_INFO`, giữ NCC ở `PENDING_VERIFICATION`, lưu lý do và gửi thông báo cho NCC: "Hồ sơ cần bổ sung: <lý do>." NCC bổ sung và gửi lại ở UC-11 (luồng 1a). Kết thúc use case. | Không vẽ |
| 5a.2.1 | Nếu quản trị chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do từ chối." và quay lại bước 5a.1. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
