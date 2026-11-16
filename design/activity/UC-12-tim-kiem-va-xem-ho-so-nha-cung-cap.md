# Activity: UC-12 Tìm kiếm và xem hồ sơ nhà cung cấp

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-12 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-12 Tìm kiếm và xem hồ sơ nhà cung cấp, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-12-tim-kiem-va-xem-ho-so-nha-cung-cap.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-12-tim-kiem-va-xem-ho-so-nha-cung-cap"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-12 activity](UC-12-tim-kiem-va-xem-ho-so-nha-cung-cap.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-12`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NGƯỜI DÙNG | Dòng Actor: Khách (Guest), Admin doanh nghiệp |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NGƯỜI DÙNG |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NGƯỜI DÙNG | Mở "Tìm nhà cung cấp". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị bộ lọc (điền sẵn Phường/Xã của công ty nếu người dùng là Admin doanh nghiệp) và danh sách NCC phù hợp. | bước 2 |
| A3 | Action | NGƯỜI DÙNG | Chọn khu vực giao, năng lực tối thiểu, loại hình, ca phục vụ, mức giá, rồi bấm "Tìm". | bước 3 |
| D4_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.1 |
| E4_1 | Action | HỆ THỐNG | Thông báo "Không tìm thấy nhà cung cấp phù hợp. Hãy thử nới rộng bộ lọc." | ngoại lệ 4.1 |
| A4 | Action | HỆ THỐNG | Lọc các NCC được hiển thị theo điều kiện, hiển thị thẻ kết quả (tên, ảnh, nhãn xác minh, khu vực giao, năng lực, loại hình, ca, khoảng giá tham khảo hoặc "Chưa có giá tham khảo"), sắp xếp theo giá tham khảo tăng dần. | bước 4 |
| A5 | Action | NGƯỜI DÙNG | Chọn một NCC. | bước 5 |
| D6_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.1 |
| E6_1 | Action | HỆ THỐNG | Thông báo "Nhà cung cấp hiện không công khai." | ngoại lệ 6.1 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 6.1 (kết thúc use case) |
| A6 | Action | HỆ THỐNG | Hiển thị hồ sơ chi tiết: thông tin doanh nghiệp, năng lực phục vụ, gói mẫu kèm cơ cấu suất và giá tham khảo, thực đơn mẫu, chất lượng và tuân thủ (ngày xác minh, nhãn ATTP nếu có). | bước 6 |
| F2 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 6 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | D4_1 |  | luồng chính |
| D4_1 | E4_1 | Không có NCC nào thỏa điều kiện | ngoại lệ 4.1 ("Nếu không có NCC nào thỏa điều kiện") |
| D4_1 | A4 | Ngược lại | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | D6_1 |  | luồng chính |
| D6_1 | E6_1 | Người dùng mở hồ sơ bằng đường dẫn đã lưu trong khi NCC không còn được hiển thị trên trang tìm kiếm, và người dùng không phải Admin doanh nghiệp đang hợp tác với NCC | ngoại lệ 6.1 ("Nếu người dùng mở hồ sơ bằng đường dẫn đã lưu trong khi NCC không còn được hiển thị trên trang tìm kiếm, và người dùng không phải Admin doanh nghiệp đang hợp tác với NCC (BR-12.8)") |
| E6_1 | F1 |  | ngoại lệ 6.1 |
| D6_1 | A6 | Ngược lại | phủ định ngoại lệ 6.1, đi tiếp luồng chính |
| A6 | F2 |  | kết thúc luồng chính |
| E4_1 | A3 |  | ngoại lệ 4.1 ("quay lại bước 3") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 3a.1 | Người dùng đổi cách sắp xếp sang giá giảm dần. | Không vẽ |
| 3a.2 | Hệ thống sắp xếp lại danh sách và tiếp tục bước 5. | Không vẽ |
| 3b.1 | Người dùng nhập tên NCC vào ô tìm kiếm và bấm "Tìm". | Không vẽ |
| 3b.2 | Hệ thống bỏ bộ lọc khu vực mặc định, tìm theo tên (BR-12.7), hiển thị thẻ kết quả như bước 4 và tiếp tục bước 5. | Không vẽ |
| 6a.1 | Admin doanh nghiệp bấm "Gửi lời mời hợp tác" trên hồ sơ. | Không vẽ |
| 6a.2 | Hệ thống chuyển sang UC-13 (điểm mở rộng). Kết thúc use case. | Không vẽ |
| 6b.1 | Khách bấm "Gửi lời mời hợp tác" trên hồ sơ. | Không vẽ |
| 6b.2 | Hệ thống thông báo: "Vui lòng đăng nhập hoặc đăng ký tài khoản doanh nghiệp để gửi lời mời." và hiển thị nút đăng nhập (UC-03), đăng ký (UC-01). Kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
