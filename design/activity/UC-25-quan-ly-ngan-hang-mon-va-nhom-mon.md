# Activity: UC-25 Quản lý ngân hàng món và nhóm món

> **Cần vẽ lại (Q-91, 25/11/2026).** Mã do hệ thống cấp nên sơ đồ phải bỏ bước "Kiểm tra mã món chưa trùng" và nhánh ngoại lệ 4.1; luồng 3e kiểm tên nhóm thay cho mã nhóm. Bảng truy vết dưới đây còn theo bản trước Q-91.

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-25 trong `analysis/uc/uc-specs.md` (ngày 17/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-25 Quản lý ngân hàng món và nhóm món, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-25-quan-ly-ngan-hang-mon-va-nhom-mon.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-25-quan-ly-ngan-hang-mon-va-nhom-mon"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (17/11/2026), chờ duyệt |

![UC-25 activity](UC-25-quan-ly-ngan-hang-mon-va-nhom-mon.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-25`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NHÀ CUNG CẤP | Dòng Actor: NCC |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NHÀ CUNG CẤP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NHÀ CUNG CẤP | Chọn "Ngân hàng món". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị danh sách món (mã, tên, các nhóm món, trạng thái), lọc được theo nhóm món. | bước 2 |
| A3 | Action | NHÀ CUNG CẤP | Bấm "Thêm món", nhập mã món, tên món, chọn một hoặc nhiều nhóm món, nhập mô tả và ảnh (tùy chọn), rồi bấm "Lưu". | bước 3 |
| A4 | Action | HỆ THỐNG | Kiểm tra mã món chưa trùng. | bước 4 |
| D4_1 | Decision Node | HỆ THỐNG | Mã món đã tồn tại? | ngoại lệ 4.1 |
| E4_1 | Action | HỆ THỐNG | Thông báo "Mã món đã tồn tại." | ngoại lệ 4.1 |
| A5 | Action | HỆ THỐNG | Lưu món ở trạng thái ACTIVE và thông báo: "Đã thêm món <tên món> (<mã món>)." | bước 5 |
| F1 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 5 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | D4_1 |  | luồng chính |
| D4_1 | E4_1 | true | ngoại lệ 4.1 ("Nếu mã món đã tồn tại") |
| D4_1 | A5 | false | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| A5 | F1 |  | kết thúc luồng chính |
| E4_1 | A3 |  | ngoại lệ 4.1 ("quay lại bước 3") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 3a.1 | NCC chọn một món có sẵn, sửa thông tin hoặc nhóm món, rồi bấm "Lưu". | Không vẽ |
| 3a.2 | Hệ thống kiểm tra như bước 4 và lưu thay đổi, rồi quay lại bước 2. | Không vẽ |
| 3b.1 | NCC chọn một món và bấm "Ngừng sử dụng". | Không vẽ |
| 3b.2 | Hệ thống chuyển món sang `INACTIVE`. Món không còn trong danh sách chọn món của thực đơn tuần mới; các ô đã điền vẫn giữ món. Hệ thống liệt kê các ô từ hôm nay trở đi và các thực đơn phục vụ đang dùng món làm món mặc định (BR-25.5), rồi quay lại bước 2. | Không vẽ |
| 3c.1 | NCC chọn một món `INACTIVE` và bấm "Dùng lại". | Không vẽ |
| 3c.2 | Hệ thống chuyển món về `ACTIVE` và quay lại bước 2. | Không vẽ |
| 3d.1 | NCC chọn một món và bấm "Xóa". | Không vẽ |
| 3d.2 | Hệ thống kiểm tra món chưa từng được dùng trong thực đơn tuần, rồi xóa món và quay lại bước 2. | Không vẽ |
| 3e.1 | NCC mở "Danh mục nhóm món", thêm nhóm (mã, tên), sửa tên hoặc ngừng dùng một nhóm. | Không vẽ |
| 3e.2 | Hệ thống kiểm tra mã nhóm chưa trùng và lưu thay đổi. Nhóm ngừng dùng không còn chọn được cho cơ cấu mới và món mới; các gói đang dùng nhóm giữ nguyên. Hệ thống quay lại bước 2. | Không vẽ |
| 4a.1 | Nếu món chưa được gắn nhóm món nào, hệ thống cảnh báo: "Món chưa thuộc nhóm món nào nên sẽ không chọn được khi điền thực đơn." NCC xác nhận thì hệ thống tiếp tục bước 5; nếu không thì quay lại bước 3. | Không vẽ |
| 3a.2.1 | Nếu NCC bỏ một nhóm món mà món đang được dùng ở ô thực đơn tuần từ hôm nay trở đi hoặc là món mặc định thuộc nhóm đó. Hệ thống thông báo: "Món đang được dùng ở <số ô> ô và <số món mặc định> món mặc định thuộc nhóm <tên nhóm món>. Vui lòng đổi món ở các chỗ này trước." kèm danh sách các chỗ đang dùng, và quay lại bước 3a.1. | Không vẽ |
| 3d.2.1 | Nếu món đã được dùng trong thực đơn tuần. Hệ thống thông báo: "Món đã được dùng trong thực đơn tuần nên không xóa được. Bạn có thể chọn Ngừng sử dụng." và kết thúc use case. | Không vẽ |
| 3e.2.1 | Nếu mã nhóm món đã tồn tại. Hệ thống thông báo: "Mã nhóm món đã tồn tại." và quay lại bước 3e.1. | Không vẽ |

## 5. Câu hỏi còn mở

- Nút quyết định ghi điều kiện của ngoại lệ dạng câu hỏi; nhánh ngoại lệ ghi true, nhánh đi tiếp ghi false (AD-03, chốt 17/11/2026).
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
