# Activity: UC-28 Thiết lập gói suất mẫu và cơ cấu suất

> **Cần vẽ lại (Q-91, 25/11/2026).** Mã do hệ thống cấp nên sơ đồ phải bỏ nhánh ngoại lệ 12.4 và 3a.2.1; bước 12 "kiểm tra các ràng buộc của cơ cấu, cấp mã gói". Bảng truy vết dưới đây còn theo bản trước Q-91.

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-28 trong `analysis/uc/uc-specs.md` (ngày 17/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-28 Thiết lập gói suất mẫu và cơ cấu suất, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-28-thiet-lap-goi-suat-mau-va-co-cau-suat.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-28-thiet-lap-goi-suat-mau-va-co-cau-suat"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (17/11/2026), chờ duyệt |

![UC-28 activity](UC-28-thiet-lap-goi-suat-mau-va-co-cau-suat.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-28`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NHÀ CUNG CẤP | Dòng Actor: NCC |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NHÀ CUNG CẤP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NHÀ CUNG CẤP | Chọn "Gói suất mẫu". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị danh sách gói mẫu (mã gói, tên, cơ cấu tóm tắt, giá mẫu nếu đã có trong bảng giá mẫu). | bước 2 |
| A3 | Action | NHÀ CUNG CẤP | Bấm "Thêm gói", nhập mã gói và tên gói. | bước 3 |
| A4 | Action | HỆ THỐNG | Hiển thị trình soạn cơ cấu suất. | bước 4 |
| A5 | Action | NHÀ CUNG CẤP | Bấm "Thêm phần" và nhập tên phần. | bước 5 |
| A6 | Action | HỆ THỐNG | Tạo phần trống. | bước 6 |
| A7 | Action | NHÀ CUNG CẤP | Bấm "Thêm nhóm món", chọn nhóm món và loại món. | bước 7 |
| A8 | Action | HỆ THỐNG | Hiển thị các cơ cấu món đang dùng thuộc nhóm món đã chọn trong danh mục. | bước 8 |
| A9 | Action | NHÀ CUNG CẤP | Chọn các cơ cấu món và nhập số lượng chọn (mặc định 1); lặp lại từ bước 7 đến bước 9 cho các nhóm món khác của phần (Cơm, Canh, Tráng miệng). | bước 9 |
| A10 | Action | HỆ THỐNG | Hiển thị cơ cấu dạng cây gồm phần, nhóm món và cơ cấu món, kèm nghĩa của số lượng chọn ở từng nhóm. | bước 10 |
| A11 | Action | NHÀ CUNG CẤP | Lặp lại từ bước 5 đến bước 9 cho các phần khác, rồi bấm "Lưu". | bước 11 |
| A12 | Action | HỆ THỐNG | Kiểm tra các ràng buộc của cơ cấu và mã gói. | bước 12 (vế "kiểm tra") |
| D12_1 | Decision Node | HỆ THỐNG | Có phần không có nhóm món loại Món chính, hoặc có hơn một nhóm Món chính? | ngoại lệ 12.1 |
| E12_1 | Action | HỆ THỐNG | Thông báo "Mỗi phần cần đúng một nhóm Món chính." | ngoại lệ 12.1 |
| D12_2 | Decision Node | HỆ THỐNG | Có nhóm món chưa có cơ cấu món nào, một nhóm món xuất hiện hai lần trong cùng phần, hoặc một cơ cấu món xuất hiện hai lần trong gói? | ngoại lệ 12.2 |
| E12_2 | Action | HỆ THỐNG | Thông báo "Mỗi nhóm món cần ít nhất một cơ cấu món; nhóm món và cơ cấu món không được lặp lại." | ngoại lệ 12.2 |
| D12_3 | Decision Node | HỆ THỐNG | Số lượng chọn của một nhóm nhỏ hơn 1 hoặc lớn hơn số cơ cấu món của nhóm? | ngoại lệ 12.3 |
| E12_3 | Action | HỆ THỐNG | Thông báo "Số lượng chọn phải từ 1 tới số cơ cấu món của nhóm." | ngoại lệ 12.3 |
| D12_4 | Decision Node | HỆ THỐNG | Mã gói đã tồn tại? | ngoại lệ 12.4 |
| E12_4 | Action | HỆ THỐNG | Thông báo "Mã gói đã tồn tại." | ngoại lệ 12.4 |
| A12_2 | Action | HỆ THỐNG | Lưu gói và thông báo: "Đã lưu gói <tên gói> (<mã gói>)." | bước 12 (vế còn lại) |
| F1 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 12 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | A6 |  | luồng chính |
| A6 | A7 |  | luồng chính |
| A7 | A8 |  | luồng chính |
| A8 | A9 |  | luồng chính |
| A9 | A10 |  | luồng chính |
| A10 | A11 |  | luồng chính |
| A11 | A12 |  | luồng chính |
| A12 | D12_1 |  | luồng chính |
| D12_1 | E12_1 | true | ngoại lệ 12.1 ("Nếu có phần không có nhóm món loại Món chính, hoặc có hơn một nhóm Món chính") |
| D12_1 | D12_2 | false | phủ định ngoại lệ 12.1, đi tiếp luồng chính |
| D12_2 | E12_2 | true | ngoại lệ 12.2 ("Nếu có nhóm món chưa có cơ cấu món nào, một nhóm món xuất hiện hai lần trong cùng phần, hoặc một cơ cấu món xuất hiện hai lần trong gói") |
| D12_2 | D12_3 | false | phủ định ngoại lệ 12.2, đi tiếp luồng chính |
| D12_3 | E12_3 | true | ngoại lệ 12.3 ("Nếu số lượng chọn của một nhóm nhỏ hơn 1 hoặc lớn hơn số cơ cấu món của nhóm") |
| D12_3 | D12_4 | false | phủ định ngoại lệ 12.3, đi tiếp luồng chính |
| D12_4 | E12_4 | true | ngoại lệ 12.4 ("Nếu mã gói đã tồn tại") |
| D12_4 | A12_2 | false | phủ định ngoại lệ 12.4, đi tiếp luồng chính |
| A12_2 | F1 |  | kết thúc luồng chính |
| E12_1 | A7 |  | ngoại lệ 12.1 ("quay lại bước 7") |
| E12_2 | A7 |  | ngoại lệ 12.2 ("quay lại bước 7") |
| E12_3 | A9 |  | ngoại lệ 12.3 ("quay lại bước 9") |
| E12_4 | A3 |  | ngoại lệ 12.4 ("quay lại bước 3") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 3a.1 | NCC chọn một gói có sẵn, sửa mã gói, tên gói hoặc cơ cấu, rồi bấm "Lưu". | Không vẽ |
| 3a.2 | Hệ thống kiểm tra như bước 12 và lưu. Các bảng giá đã tạo từ gói này không thay đổi. Hệ thống quay lại bước 2. | Không vẽ |
| 3b.1 | NCC chọn một gói và bấm "Xóa". | Không vẽ |
| 3b.2 | Hệ thống kiểm tra gói chưa từng có trong bảng giá mẫu hay bảng giá riêng, xóa gói và quay lại bước 2. | Không vẽ |
| 3c.1 | NCC chọn một gói và bấm "Ngừng dùng". | Không vẽ |
| 3c.2 | Hệ thống chuyển gói sang `INACTIVE`, gỡ gói khỏi hồ sơ công khai, không cho chép gói vào bảng giá mới (BR-28.11) và quay lại bước 2. | Không vẽ |
| 8a.1 | Cơ cấu món cần dùng chưa có trong danh mục. NCC bấm "Thêm cơ cấu món" và nhập tên hiển thị (vd "Món mặn 3"). | Không vẽ |
| 8a.2 | Hệ thống tạo mục mới trong danh mục cơ cấu món, thuộc nhóm món đang chọn, rồi quay lại bước 9. | Không vẽ |
| 9a.1 | NCC thêm một cơ cấu món vào nhóm món đã có số lượng chọn (vd thêm Tráng miệng 3 vào nhóm Tráng miệng của G00002). | Không vẽ |
| 9a.2 | Hệ thống hiển thị nghĩa mới của số lượng chọn hiện tại (vd "Số lượng chọn 1: đổi từ Đi kèm thành Chọn 1 trong 2") và hỏi NCC giữ hay đổi số lượng chọn. NCC chọn xong thì hệ thống quay lại bước 10. | Không vẽ |
| 3a.2.1 | Nếu NCC sửa mã của một gói đã được chép vào bảng giá. Hệ thống thông báo: "Mã gói đã được dùng trong bảng giá nên không sửa được.", không lưu mã mới và quay lại bước 3a.1. | Không vẽ |
| 3b.2.1 | Nếu gói đã có trong bảng giá mẫu hoặc bảng giá riêng. Hệ thống thông báo: "Gói đã được dùng trong bảng giá nên không xóa được. Bạn có thể chọn Ngừng dùng." và kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Nút quyết định ghi điều kiện của ngoại lệ dạng câu hỏi; nhánh ngoại lệ ghi true, nhánh đi tiếp ghi false (AD-03, chốt 17/11/2026).
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
