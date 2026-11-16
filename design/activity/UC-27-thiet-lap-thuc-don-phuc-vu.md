# Activity: UC-27 Thiết lập thực đơn phục vụ

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-27 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-27 Thiết lập thực đơn phục vụ, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-27-thiet-lap-thuc-don-phuc-vu.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-27-thiet-lap-thuc-don-phuc-vu"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-27 activity](UC-27-thiet-lap-thuc-don-phuc-vu.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-27`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NHÀ CUNG CẤP | Dòng Actor: NCC |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NHÀ CUNG CẤP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NHÀ CUNG CẤP | Mở một ca và bấm "Thêm thực đơn phục vụ". | bước 1 |
| D2_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 2.1 |
| E2_1 | Action | HỆ THỐNG | Thông báo "Tất cả các gói đã có thực đơn phục vụ trong ca này." | ngoại lệ 2.1 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 2.1 (kết thúc use case) |
| A2 | Action | HỆ THỐNG | Hiển thị các gói trong bảng giá ACTIVE và CONFIRMED của hợp đồng, ẩn các gói đã gắn trong ca. | bước 2 |
| A3 | Action | NHÀ CUNG CẤP | Chọn một gói, nhập tên thực đơn phục vụ và chọn các ngày áp dụng trong tuần. | bước 3 |
| A4 | Action | HỆ THỐNG | Chỉ cho chọn những ngày thuộc dòng phạm vi hợp đồng của loại bữa của ca, rồi hiển thị cơ cấu suất của gói theo dạng cây gồm phần, nhóm món và cơ cấu món. | bước 4 |
| A5 | Action | NHÀ CUNG CẤP | Với từng cơ cấu món, NCC chọn món mặc định (tùy chọn), rồi bấm "Lưu". | bước 5 |
| D6_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.1 |
| E6_1 | Action | HỆ THỐNG | Thông báo "Vui lòng chọn ít nhất một ngày áp dụng." | ngoại lệ 6.1 |
| A6 | Action | HỆ THỐNG | Chỉ liệt kê món ACTIVE thuộc nhóm món của dòng; kiểm tra dữ liệu, lưu thực đơn phục vụ và cập nhật ngày phục vụ của ca. | bước 6 |
| F2 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 6 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | D2_1 |  | luồng chính |
| D2_1 | E2_1 | Mọi gói đều đã được gắn trong ca | ngoại lệ 2.1 ("Nếu mọi gói đều đã được gắn trong ca") |
| E2_1 | F1 |  | ngoại lệ 2.1 |
| D2_1 | A2 | Ngược lại | phủ định ngoại lệ 2.1, đi tiếp luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | D6_1 |  | luồng chính |
| D6_1 | E6_1 | Chưa chọn ngày áp dụng nào | ngoại lệ 6.1 ("Nếu chưa chọn ngày áp dụng nào") |
| D6_1 | A6 | Ngược lại | phủ định ngoại lệ 6.1, đi tiếp luồng chính |
| A6 | F2 |  | kết thúc luồng chính |
| E6_1 | A3 |  | ngoại lệ 6.1 ("quay lại bước 3") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 3a.1 | NCC chọn một thực đơn phục vụ có sẵn để sửa ngày áp dụng hoặc món mặc định, hoặc bấm "Xóa". | Không vẽ |
| 3a.2 | Hệ thống lưu thay đổi. Thay đổi áp dụng cho các tuần khởi tạo sau, hoặc cho các tuần đã khởi tạo khi NCC dùng "Cập nhật cấu hình mới nhất" (UC-29). Kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
