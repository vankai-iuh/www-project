# Activity: UC-34 Chốt đơn

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-34 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-34 Chốt đơn, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-34-chot-don.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-34-chot-don"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-34 activity](UC-34-chot-don.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-34`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| BỘ HẸN GIỜ | Dòng Actor: Bộ hẹn giờ («system») |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | BỘ HẸN GIỜ |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | BỘ HẸN GIỜ | Kích hoạt tác vụ chốt đơn. | bước 1 |
| A2 | Action | HỆ THỐNG | Xác định các ca của các hợp đồng ACTIVE hoặc TERMINATING có giờ đóng là thời điểm này và chưa được chốt. | bước 2 |
| A3 | Action | HỆ THỐNG | Với từng ca, hệ thống khóa bản ghi ngày và ca, đặt cờ đã chốt và chuyển các lượt đặt PLACED sang LOCKED. | bước 3 |
| D4_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.1 |
| E4_1 | Action | HỆ THỐNG | Hủy toàn bộ thao tác của ca đó, giữ khóa đặt món, ghi nhật ký lỗi. | ngoại lệ 4.1 |
| A4 | Action | HỆ THỐNG | Gom các lượt đặt của từng hợp đồng thành 1 đơn REGULAR ở trạng thái CLOSED, cấp mã đơn, lưu cố định đơn giá và bản sao tên gói, phần, món. | bước 4 |
| A5 | Action | HỆ THỐNG | Gửi thông báo cho NCC và Admin doanh nghiệp: "Đã chốt ca <loại bữa> <ngày phục vụ>: <số suất> suất." | bước 5 |
| F1 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 5 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | D4_1 |  | luồng chính |
| D4_1 | E4_1 | Xảy ra lỗi khi tạo đơn của một ca | ngoại lệ 4.1 ("Nếu xảy ra lỗi khi tạo đơn của một ca") |
| D4_1 | A4 | Ngược lại | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | F1 |  | kết thúc luồng chính |
| E4_1 | A3 |  | ngoại lệ 4.1 ("quay lại bước 3") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 1a.1 | Server khởi động lại sau khi đã qua giờ đóng của một số ca. | Không vẽ |
| 1a.2 | Hệ thống chạy bù cho các ca đã quá giờ đóng mà chưa được chốt, rồi tiếp tục bước 3. Các yêu cầu đặt món gửi tới sau giờ đóng vẫn bị từ chối. | Không vẽ |
| 3a.1 | Nếu ca không có lượt đặt nào, hệ thống không tạo đơn, gửi thông báo "Ca <loại bữa> <ngày phục vụ>: 0 suất" cho NCC và Admin doanh nghiệp, rồi quay lại bước 3 với ca kế tiếp. Hết ca thì kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
