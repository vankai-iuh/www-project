# Activity: UC-38 Xác nhận nhận hàng

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-38 trong `analysis/uc/uc-specs.md` (ngày 17/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-38 Xác nhận nhận hàng, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-38-xac-nhan-nhan-hang.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-38-xac-nhan-nhan-hang"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (17/11/2026), chờ duyệt |

![UC-38 activity](UC-38-xac-nhan-nhan-hang.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-38`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| ADMIN DOANH NGHIỆP | Dòng Actor: Admin doanh nghiệp |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | ADMIN DOANH NGHIỆP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | ADMIN DOANH NGHIỆP | Mở thông báo "Đã giao", hoặc mở "Đơn hàng". | bước 1 |
| D2_1 | Decision Node | HỆ THỐNG | Đơn không còn ở DELIVERED vì NCC đã đánh dấu hoàn thành? | ngoại lệ 2.1 |
| E2_1 | Action | HỆ THỐNG | Thông báo "Đơn đã được nhà cung cấp đánh dấu hoàn thành; số suất đã giao được coi là số suất chấp nhận." | ngoại lệ 2.1 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 2.1 (kết thúc use case) |
| A2 | Action | HỆ THỐNG | Hiển thị đơn DELIVERED: số suất theo gói và phần, số giao, giờ giao thực tế, ô nhập số suất thực nhận (mặc định bằng số giao). | bước 2 |
| A3 | Action | ADMIN DOANH NGHIỆP | Kiểm đếm, nhập số suất thực nhận, ghi lý do chênh lệch, rồi bấm "Xác nhận nhận hàng". | bước 3 |
| A4 | Action | HỆ THỐNG | Kiểm tra số liệu. | bước 4 (vế "kiểm tra") |
| D4_1 | Decision Node | HỆ THỐNG | Số suất thực nhận lớn hơn số giao? | ngoại lệ 4.1 |
| E4_1 | Action | HỆ THỐNG | Thông báo "Số suất thực nhận không được lớn hơn số suất đã giao." | ngoại lệ 4.1 |
| D4_2 | Decision Node | HỆ THỐNG | Số suất thực nhận nhỏ hơn số giao mà chưa ghi lý do? | ngoại lệ 4.2 |
| E4_2 | Action | HỆ THỐNG | Thông báo "Vui lòng ghi lý do chênh lệch." | ngoại lệ 4.2 |
| A4_2 | Action | HỆ THỐNG | Chuyển đơn sang COMPLETED, lưu số suất chấp nhận, ghi chú, người và thời điểm xác nhận. | bước 4 (vế còn lại) |
| A5 | Action | HỆ THỐNG | Tính giá trị đơn và thông báo cho NCC: "Doanh nghiệp đã xác nhận nhận <số suất> suất của đơn <loại bữa> <ngày phục vụ>." | bước 5 |
| F2 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 5 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | D2_1 |  | luồng chính |
| D2_1 | E2_1 | true | ngoại lệ 2.1 ("Nếu đơn không còn ở `DELIVERED` vì NCC đã đánh dấu hoàn thành") |
| E2_1 | F1 |  | ngoại lệ 2.1 |
| D2_1 | A2 | false | phủ định ngoại lệ 2.1, đi tiếp luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | D4_1 |  | luồng chính |
| D4_1 | E4_1 | true | ngoại lệ 4.1 ("Nếu số suất thực nhận lớn hơn số giao") |
| D4_1 | D4_2 | false | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| D4_2 | E4_2 | true | ngoại lệ 4.2 ("Nếu số suất thực nhận nhỏ hơn số giao mà chưa ghi lý do") |
| D4_2 | A4_2 | false | phủ định ngoại lệ 4.2, đi tiếp luồng chính |
| A4_2 | A5 |  | luồng chính |
| A5 | F2 |  | kết thúc luồng chính |
| E4_1 | A3 |  | ngoại lệ 4.1 ("quay lại bước 3") |
| E4_2 | A3 |  | ngoại lệ 4.2 ("quay lại bước 3") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 1a.1 | Người giao hàng quên bấm Đã giao. Admin mở một đơn `DELIVERING` đã nhận hàng thực tế và bấm "Xác nhận nhận hàng". | Không vẽ |
| 1a.2 | Hệ thống ghi giờ giao thực tế bằng thời điểm hiện tại, đánh dấu "Giờ giao do doanh nghiệp ghi", lấy số giao bằng số suất của đơn (BR-38.2), hiển thị ô nhập số suất thực nhận và quay lại bước 3. | Không vẽ |
| 5a.1 | Nếu hợp đồng dùng chu kỳ Ngày, hệ thống tạo bảng kê của đơn (UC-22) và hiển thị số tiền cần thanh toán; người giao hàng bàn giao sau khi NCC ghi nhận đã thu. Kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Nút quyết định ghi điều kiện của ngoại lệ dạng câu hỏi; nhánh ngoại lệ ghi true, nhánh đi tiếp ghi false (AD-03, chốt 17/11/2026).
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
