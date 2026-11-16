# Activity: UC-37 Giao hàng

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-37 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-37 Giao hàng, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-37-giao-hang.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-37-giao-hang"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-37 activity](UC-37-giao-hang.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-37`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NHÀ CUNG CẤP | Dòng Actor: NCC |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NHÀ CUNG CẤP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NHÀ CUNG CẤP | Mở "Phiếu giao nhận hôm nay". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị các phiếu của đơn hôm nay chưa hoàn thành: doanh nghiệp, địa chỉ giao, giờ giao dự kiến, số suất, trạng thái. | bước 2 |
| A3 | Action | NHÀ CUNG CẤP | Chọn một phiếu CLOSED, kiểm hàng và bấm "Xuất giao". | bước 3 |
| A4 | Action | HỆ THỐNG | Chuyển đơn sang DELIVERING, ghi giờ xuất giao, thông báo cho Admin doanh nghiệp: "Đơn <loại bữa> <ngày phục vụ> đang được giao." | bước 4 |
| A5 | Action | NHÀ CUNG CẤP | Tới điểm nhận, NCC mở lại phiếu, kiểm tra số giao theo từng gói và phần (mặc định bằng số suất của đơn; giảm thì ghi lý do), rồi bấm "Đã giao". | bước 5 |
| D6_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.1 |
| E6_1 | Action | HỆ THỐNG | Thông báo "Số giao không được lớn hơn số suất của đơn; giao thiếu thì ghi lý do." | ngoại lệ 6.1 |
| D6_2 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.2 |
| E6_2 | Action | HỆ THỐNG | Thông báo "Doanh nghiệp đã xác nhận nhận hàng cho đơn này." | ngoại lệ 6.2 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 6.2 (kết thúc use case) |
| A6 | Action | HỆ THỐNG | Lưu số giao, chuyển đơn sang DELIVERED, ghi giờ giao thực tế và thông báo cho Admin doanh nghiệp xác nhận nhận hàng. | bước 6 |
| F2 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 6 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | D6_1 |  | luồng chính |
| D6_1 | E6_1 | Số giao lớn hơn số suất của đơn, hoặc nhỏ hơn mà chưa ghi lý do | ngoại lệ 6.1 ("Nếu số giao lớn hơn số suất của đơn, hoặc nhỏ hơn mà chưa ghi lý do") |
| D6_1 | D6_2 | Ngược lại | phủ định ngoại lệ 6.1, đi tiếp luồng chính |
| D6_2 | E6_2 | Admin doanh nghiệp đã xác nhận nhận hàng khi đơn còn DELIVERING | ngoại lệ 6.2 ("Nếu Admin doanh nghiệp đã xác nhận nhận hàng khi đơn còn `DELIVERING` (UC-38)") |
| E6_2 | F1 |  | ngoại lệ 6.2 |
| D6_2 | A6 | Ngược lại | phủ định ngoại lệ 6.2, đi tiếp luồng chính |
| A6 | F2 |  | kết thúc luồng chính |
| E6_1 | A5 |  | ngoại lệ 6.1 ("quay lại bước 5") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 3a.1 | NCC chọn một phiếu `DELIVERED` đã quá 2 giờ kể từ giờ giao thực tế mà doanh nghiệp chưa xác nhận, và bấm "Đánh dấu hoàn thành". | Không vẽ |
| 3a.2 | Hệ thống chuyển đơn sang `COMPLETED` với số suất chấp nhận bằng số giao (BR-37.5), và thông báo cho Admin doanh nghiệp: "Đơn <loại bữa> <ngày phục vụ> đã được đánh dấu hoàn thành." Kết thúc use case. | Không vẽ |
| 6a.1 | Nếu hợp đồng dùng chu kỳ Ngày, sau khi doanh nghiệp xác nhận nhận hàng, phiếu giao nhận hiển thị "Chờ doanh nghiệp thanh toán trước khi bàn giao" cho tới khi NCC ghi nhận đã thu (BR-37.7, UC-22). Kết thúc use case. | Không vẽ |
| 3a.2.1 | Nếu chưa đủ 2 giờ kể từ giờ giao thực tế. Hệ thống thông báo: "Chỉ được đánh dấu hoàn thành sau <giờ giao thực tế + 2 giờ>." và kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
