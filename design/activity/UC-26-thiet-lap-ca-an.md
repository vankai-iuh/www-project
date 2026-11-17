# Activity: UC-26 Thiết lập ca ăn

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-26 trong `analysis/uc/uc-specs.md` (ngày 17/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-26 Thiết lập ca ăn, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-26-thiet-lap-ca-an.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-26-thiet-lap-ca-an"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (17/11/2026), chờ duyệt |

![UC-26 activity](UC-26-thiet-lap-ca-an.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-26`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NHÀ CUNG CẤP | Dòng Actor: NCC |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NHÀ CUNG CẤP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NHÀ CUNG CẤP | Chọn hợp đồng, mở "Khung thực đơn" rồi chọn "Ca ăn". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị danh sách ca của hợp đồng. | bước 2 |
| A3 | Action | NHÀ CUNG CẤP | Bấm "Thêm ca" và chọn loại bữa. | bước 3 |
| D4_1 | Decision Node | HỆ THỐNG | Loại bữa đã có ca trong hợp đồng? | ngoại lệ 4.1 |
| E4_1 | Action | HỆ THỐNG | Thông báo "Hợp đồng đã có ca cho loại bữa này." | ngoại lệ 4.1 |
| A4 | Action | HỆ THỐNG | Chỉ cho chọn loại bữa trong phạm vi hợp đồng, và điền giờ mẫu theo loại bữa. | bước 4 |
| A5 | Action | NHÀ CUNG CẤP | Chỉnh giờ mở đặt món, giờ đóng đặt món, giờ giao dự kiến, rồi bấm "Lưu". | bước 5 |
| A6 | Action | HỆ THỐNG | Kiểm tra thứ tự các mốc giờ. | bước 6 (vế "kiểm tra") |
| D6_1 | Decision Node | HỆ THỐNG | Các mốc giờ sai thứ tự? | ngoại lệ 6.1 |
| E6_1 | Action | HỆ THỐNG | Thông báo "Giờ mở đặt món phải trước giờ đóng, và giờ đóng phải trước giờ giao." | ngoại lệ 6.1 |
| D6_2 | Decision Node | HỆ THỐNG | Giờ giao không nằm trong ngày phục vụ, hoặc giờ mở sớm hơn 00:00 ngày D-1? | ngoại lệ 6.2 |
| E6_2 | Action | HỆ THỐNG | Thông báo "Giờ giao phải nằm trong ngày phục vụ; giờ mở và giờ đóng đặt món phải từ 00:00 ngày hôm trước tới trước giờ giao." | ngoại lệ 6.2 |
| A6_2 | Action | HỆ THỐNG | Lưu ca và thông báo: "Đã lưu ca <loại bữa>. Ca chưa có thực đơn phục vụ nên chưa mở đặt món." | bước 6 (vế còn lại) |
| F1 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 6 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | D4_1 |  | luồng chính |
| D4_1 | E4_1 | true | ngoại lệ 4.1 ("Nếu loại bữa đã có ca trong hợp đồng") |
| D4_1 | A4 | false | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | A6 |  | luồng chính |
| A6 | D6_1 |  | luồng chính |
| D6_1 | E6_1 | true | ngoại lệ 6.1 ("Nếu các mốc giờ sai thứ tự") |
| D6_1 | D6_2 | false | phủ định ngoại lệ 6.1, đi tiếp luồng chính |
| D6_2 | E6_2 | true | ngoại lệ 6.2 ("Nếu giờ giao không nằm trong ngày phục vụ, hoặc giờ mở sớm hơn 00:00 ngày D-1 (BR-26.3)") |
| D6_2 | A6_2 | false | phủ định ngoại lệ 6.2, đi tiếp luồng chính |
| A6_2 | F1 |  | kết thúc luồng chính |
| E4_1 | A3 |  | ngoại lệ 4.1 ("quay lại bước 3") |
| E6_1 | A5 |  | ngoại lệ 6.1 ("quay lại bước 5") |
| E6_2 | A5 |  | ngoại lệ 6.2 ("quay lại bước 5") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 3a.1 | NCC chọn một ca có sẵn, sửa giờ, rồi bấm "Lưu". | Không vẽ |
| 3a.2 | Hệ thống kiểm tra như bước 6 và lưu. Các tuần đã khởi tạo không đổi cho tới khi NCC dùng "Cập nhật cấu hình mới nhất" (UC-29). Kết thúc use case. | Không vẽ |
| 3b.1 | NCC chọn một ca và bấm "Xóa". | Không vẽ |
| 3b.2 | Hệ thống kiểm tra ca chưa có trong thực đơn tuần nào đã khởi tạo (BR-26.9), xóa ca cùng các thực đơn phục vụ của ca và quay lại bước 2. | Không vẽ |
| 3b.2.1 | Nếu ca đã có trong thực đơn tuần đã khởi tạo. Hệ thống thông báo: "Ca đã được dùng trong thực đơn tuần nên không xóa được." và kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Nút quyết định ghi điều kiện của ngoại lệ dạng câu hỏi; nhánh ngoại lệ ghi true, nhánh đi tiếp ghi false (AD-03, chốt 17/11/2026).
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
