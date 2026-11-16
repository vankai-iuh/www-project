# Activity: UC-42 Khóa / mở khóa doanh nghiệp

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-42 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-42 Khóa / mở khóa doanh nghiệp, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-42-khoa-mo-khoa-doanh-nghiep.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-42-khoa-mo-khoa-doanh-nghiep"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-42 activity](UC-42-khoa-mo-khoa-doanh-nghiep.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-42`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| QUẢN TRỊ NỀN TẢNG | Dòng Actor: Quản trị nền tảng |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | QUẢN TRỊ NỀN TẢNG |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | QUẢN TRỊ NỀN TẢNG | Quản trị chọn "Doanh nghiệp". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị danh sách doanh nghiệp (tên pháp lý, mã số thuế, ngày kích hoạt, trạng thái), tìm được theo tên hoặc mã số thuế. | bước 2 |
| A3 | Action | QUẢN TRỊ NỀN TẢNG | Quản trị chọn một doanh nghiệp ACTIVE. | bước 3 |
| A4 | Action | HỆ THỐNG | Hiển thị thông tin doanh nghiệp, danh sách Admin, các hợp đồng chưa kết thúc (nếu có) và lịch sử khóa, mở khóa. | bước 4 |
| A5 | Action | QUẢN TRỊ NỀN TẢNG | Quản trị bấm "Khóa doanh nghiệp", nhập lý do và xác nhận. | bước 5 |
| A6 | Action | HỆ THỐNG | Kiểm tra đã có lý do và doanh nghiệp không còn hợp đồng chưa kết thúc. | bước 6 |
| D6_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.1 |
| E6_1 | Action | HỆ THỐNG | Thông báo "Vui lòng nhập lý do khóa." | ngoại lệ 6.1 |
| D6_2 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.2 |
| E6_2 | Action | HỆ THỐNG | Thông báo "Doanh nghiệp còn <số> hợp đồng chưa kết thúc (<danh sách số hợp đồng>). Giai đoạn 1 chỉ khóa được doanh nghiệp không có hợp đồng chưa kết thúc." | ngoại lệ 6.2 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 6.2 (kết thúc use case) |
| A7 | Action | HỆ THỐNG | Chuyển doanh nghiệp sang DISABLED, thu hồi mọi phiên đăng nhập của doanh nghiệp, chuyển các lời mời hợp tác đang chờ sang CANCELLED, lưu lịch sử, gửi email kèm lý do cho mọi Admin của doanh nghiệp và thông báo: "Đã khóa doanh nghiệp <tên doanh nghiệp>." | bước 7 |
| F2 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 7 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | A6 |  | luồng chính |
| A6 | D6_1 |  | luồng chính |
| D6_1 | E6_1 | Chưa nhập lý do | ngoại lệ 6.1 ("Nếu chưa nhập lý do") |
| D6_1 | D6_2 | Ngược lại | phủ định ngoại lệ 6.1, đi tiếp luồng chính |
| D6_2 | E6_2 | Doanh nghiệp còn hợp đồng chưa kết thúc | ngoại lệ 6.2 ("Nếu doanh nghiệp còn hợp đồng chưa kết thúc") |
| E6_2 | F1 |  | ngoại lệ 6.2 |
| D6_2 | A7 | Ngược lại | phủ định ngoại lệ 6.2, đi tiếp luồng chính |
| A7 | F2 |  | kết thúc luồng chính |
| E6_1 | A5 |  | ngoại lệ 6.1 ("quay lại bước 5") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 3a.1 | Quản trị chọn một doanh nghiệp `DISABLED`, bấm "Mở khóa", nhập lý do và xác nhận. | Không vẽ |
| 3a.2 | Hệ thống chuyển doanh nghiệp về `ACTIVE`; các tài khoản trở lại trạng thái trước khi khóa. Hệ thống lưu lịch sử, gửi email kèm lý do cho mọi Admin và thông báo: "Đã mở khóa doanh nghiệp <tên doanh nghiệp>." Kết thúc use case. | Không vẽ |
| 3a.2.1 | Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do mở khóa." và quay lại bước 3a.1. | Không vẽ |
| 3a.2.2 | Nếu mã số thuế của doanh nghiệp đã thuộc một doanh nghiệp khác đang hoạt động. Hệ thống thông báo: "Mã số thuế đã được doanh nghiệp khác sử dụng nên không mở khóa được." và kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
