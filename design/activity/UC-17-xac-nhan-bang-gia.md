# Activity: UC-17 Xác nhận bảng giá

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-17 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-17 Xác nhận bảng giá, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-17-xac-nhan-bang-gia.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-17-xac-nhan-bang-gia"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-17 activity](UC-17-xac-nhan-bang-gia.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-17`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| ADMIN DOANH NGHIỆP | Dòng Actor: Admin doanh nghiệp |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | ADMIN DOANH NGHIỆP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | ADMIN DOANH NGHIỆP | Mở thông báo, hoặc mở mục "Bảng giá" trong "Nhà cung cấp". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị phiên bản PENDING: các gói, cơ cấu suất từng gói, đơn giá, ngày áp dụng đề xuất, ghi chú, lý do điều chỉnh, và các điểm khác so với phiên bản đang áp dụng, kể cả nghĩa của số lượng chọn ở từng nhóm. | bước 2 |
| D3_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 3.1 |
| E3_1 | Action | HỆ THỐNG | Thông báo "Bảng giá không còn chờ xác nhận." | ngoại lệ 3.1 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 3.1 (kết thúc use case) |
| A3 | Action | ADMIN DOANH NGHIỆP | Kiểm tra và bấm "Xác nhận". | bước 3 |
| A4 | Action | HỆ THỐNG | Tính ngày hiệu lực thực tế, chuyển phiên bản sang CONFIRMED, lưu người và thời điểm xác nhận, cập nhật cơ cấu thực đơn tuần nếu phiên bản đổi cơ cấu, thông báo cho NCC và hiển thị: "Bảng giá phiên bản <số phiên bản> có hiệu lực từ <ngày hiệu lực thực tế>." | bước 4 |
| F2 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 4 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | D3_1 |  | luồng chính |
| D3_1 | E3_1 | NCC đã thu hồi phiên bản, phiên bản đã bị hủy vì quan hệ hợp tác kết thúc, hoặc một Admin khác đã phản hồi, trước khi Admin phản hồi | ngoại lệ 3.1 ("Nếu NCC đã thu hồi phiên bản, phiên bản đã bị hủy vì quan hệ hợp tác kết thúc (Q-66), hoặc một Admin khác đã phản hồi (NFR-14), trước khi Admin phản hồi") |
| E3_1 | F1 |  | ngoại lệ 3.1 |
| D3_1 | A3 | Ngược lại | phủ định ngoại lệ 3.1, đi tiếp luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | F2 |  | kết thúc luồng chính |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 3a.1 | Admin bấm "Từ chối" và nhập lý do (vd "Suất thường đề nghị 33.000đ"). | Không vẽ |
| 3a.2 | Hệ thống chuyển phiên bản sang `REJECTED` và gửi lý do cho NCC. Kết thúc use case. | Không vẽ |
| 3a.2.1 | Nếu chưa nhập lý do. Hệ thống thông báo: "Vui lòng nhập lý do từ chối." và quay lại bước 3a.1. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
