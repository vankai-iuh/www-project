# Activity: UC-29 Lập và công bố thực đơn tuần

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-29 trong `analysis/uc/uc-specs.md` (ngày 17/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-29 Lập và công bố thực đơn tuần, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-29-lap-va-cong-bo-thuc-don-tuan.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-29-lap-va-cong-bo-thuc-don-tuan"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (17/11/2026), chờ duyệt |

![UC-29 activity](UC-29-lap-va-cong-bo-thuc-don-tuan.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-29`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NHÀ CUNG CẤP | Dòng Actor: NCC |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NHÀ CUNG CẤP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NHÀ CUNG CẤP | Chọn hợp đồng và tuần, bấm "Khởi tạo thực đơn tuần". | bước 1 |
| A2 | Action | HỆ THỐNG | Kiểm tra tuần và khung thực đơn. | bước 2 (vế "kiểm tra") |
| D2_1 | Decision Node | HỆ THỐNG | Tuần nằm ngoài thời hạn hợp đồng? | ngoại lệ 2.1 |
| E2_1 | Action | HỆ THỐNG | Thông báo "Tuần này nằm ngoài thời hạn của hợp đồng đã xác nhận." | ngoại lệ 2.1 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 2.1 (kết thúc use case) |
| D2_2 | Decision Node | HỆ THỐNG | Khung thực đơn chưa có ca hoặc thực đơn phục vụ? | ngoại lệ 2.2 |
| E2_2 | Action | HỆ THỐNG | Thông báo "Chưa có khung thực đơn. Vui lòng thiết lập ca và thực đơn phục vụ trước." | ngoại lệ 2.2 |
| F2 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 2.2 (kết thúc use case) |
| A2_2 | Action | HỆ THỐNG | Khởi tạo thực đơn tuần ở trạng thái DRAFT. Nếu có ngày mà gói của một thực đơn phục vụ chưa có giá, hệ thống bỏ qua thực đơn phục vụ đó ở ngày đó và báo cho NCC. | bước 2 (vế còn lại) |
| A3 | Action | HỆ THỐNG | Hiển thị lưới tuần: mỗi ngày chỉ có các thực đơn phục vụ áp dụng cho ngày đó, chia theo phần, nhóm món và cơ cấu món; các ô còn trống được đánh dấu. | bước 3 |
| A4 | Action | NHÀ CUNG CẤP | Chọn một ô và chọn món. | bước 4 |
| A5 | Action | HỆ THỐNG | Chỉ liệt kê món ACTIVE thuộc nhóm món của dòng, rồi lưu món vào ô. | bước 5 |
| A6 | Action | NHÀ CUNG CẤP | Điền hết các ô còn trống và bấm "Công bố". | bước 6 |
| A7 | Action | HỆ THỐNG | Kiểm tra mọi ô đều có món. | bước 7 (vế "kiểm tra") |
| D7_1 | Decision Node | HỆ THỐNG | Còn ô chưa có món? | ngoại lệ 7.1 |
| E7_1 | Action | HỆ THỐNG | Thông báo "Còn <số ô> ô chưa có món." kèm danh sách ô. | ngoại lệ 7.1 |
| A7_2 | Action | HỆ THỐNG | Chuyển thực đơn tuần sang PUBLISHED, thông báo cho Admin doanh nghiệp và nhân viên: "Thực đơn tuần <số tuần> của <tên NCC> đã được công bố." Nếu có ca đã qua giờ mở nhưng chưa tới giờ đóng, hệ thống mở ca đó ngay. | bước 7 (vế còn lại) |
| F3 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 7 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | D2_1 |  | luồng chính |
| D2_1 | E2_1 | true | ngoại lệ 2.1 ("Nếu tuần nằm ngoài thời hạn hợp đồng") |
| E2_1 | F1 |  | ngoại lệ 2.1 |
| D2_1 | D2_2 | false | phủ định ngoại lệ 2.1, đi tiếp luồng chính |
| D2_2 | E2_2 | true | ngoại lệ 2.2 ("Nếu khung thực đơn chưa có ca hoặc thực đơn phục vụ") |
| E2_2 | F2 |  | ngoại lệ 2.2 |
| D2_2 | A2_2 | false | phủ định ngoại lệ 2.2, đi tiếp luồng chính |
| A2_2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | A6 |  | luồng chính |
| A6 | A7 |  | luồng chính |
| A7 | D7_1 |  | luồng chính |
| D7_1 | E7_1 | true | ngoại lệ 7.1 ("Nếu còn ô chưa có món") |
| D7_1 | A7_2 | false | phủ định ngoại lệ 7.1, đi tiếp luồng chính |
| A7_2 | F3 |  | kết thúc luồng chính |
| E7_1 | A4 |  | ngoại lệ 7.1 ("quay lại bước 4") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 1a.1 | NCC chọn một tuần đã được khởi tạo trước đó. | Không vẽ |
| 1a.2 | Hệ thống mở lưới tuần hiện có và quay lại bước 3. | Không vẽ |
| 4a.1 | Thực đơn tuần đã công bố. NCC đổi món ở một ô của ngày chưa tới giờ mở đặt món. | Không vẽ |
| 4a.2 | Hệ thống kiểm tra giờ mở đặt món và nhóm món của món, lưu thay đổi và ghi lịch sử. Kết thúc use case. | Không vẽ |
| 4b.1 | NCC bấm "Cập nhật cấu hình mới nhất". | Không vẽ |
| 4b.2 | Hệ thống hiển thị bản xem trước cho các ngày chưa mở đặt món: phần được thêm, phần bị gỡ và số ô mất món (BR-29.10). | Không vẽ |
| 4b.3 | NCC bấm "Áp dụng". | Không vẽ |
| 4b.4 | Hệ thống đồng bộ theo bản xem trước, giữ nguyên món ở các dòng còn lại, báo các ô mới cần điền, và quay lại bước 3. | Không vẽ |
| 5a.1 | Nếu món vừa chọn đã có ở dòng khác của cùng nhóm có lựa chọn trong ngày đó, hệ thống vẫn lưu và cảnh báo: "Nhóm <tên nhóm món> của <tên thực đơn phục vụ> ngày <ngày> có hai dòng cùng món <tên món>; nhân viên sẽ phải chọn giữa hai món giống nhau.", rồi quay lại bước 4. | Không vẽ |
| 4a.2.1 | Nếu ngày đó đã tới giờ mở đặt món. Hệ thống thông báo: "Ca đã mở đặt món nên không đổi được món của ngày này." và kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Nút quyết định ghi điều kiện của ngoại lệ dạng câu hỏi; nhánh ngoại lệ ghi true, nhánh đi tiếp ghi false (AD-03, chốt 17/11/2026).
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
