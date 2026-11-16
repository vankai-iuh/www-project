# Activity: UC-32 Đặt món

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-32 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-32 Đặt món, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-32-dat-mon.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-32-dat-mon"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-32 activity](UC-32-dat-mon.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-32`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| NHÂN VIÊN DOANH NGHIỆP | Dòng Actor: Nhân viên doanh nghiệp (Admin doanh nghiệp kế thừa, vì Admin đồng thời là nhân viên) |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | NHÂN VIÊN DOANH NGHIỆP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | NHÂN VIÊN DOANH NGHIỆP | Chọn "Thực đơn". | bước 1 |
| D2_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 2.1 |
| E2_1 | Action | HỆ THỐNG | Thông báo "Không có ca nào đang mở hoặc sắp mở." | ngoại lệ 2.1 |
| F1 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 2.1 (kết thúc use case) |
| A2 | Action | HỆ THỐNG | Hiển thị thực đơn đã công bố của các ngày có ca đang mở hoặc sắp mở trong 7 ngày tới, theo ngày. Mỗi ca ghi tên NCC, "Giao tại: …", tình trạng ca (chưa mở, đang mở đến giờ đóng, đã đóng) và lượt đặt hiện có của nhân viên. | bước 2 |
| A3 | Action | NHÂN VIÊN DOANH NGHIỆP | Chọn một ngày và ca đang mở, hoặc bấm chuyển tuần để xem tuần khác. | bước 3 |
| A4 | Action | HỆ THỐNG | Hiển thị các gói (không kèm giá). Mỗi gói gồm các phần; mỗi nhóm có lựa chọn (món chính hay món phụ) hiển thị ô chọn, các nhóm đi kèm hiển thị danh sách món. | bước 4 |
| A5 | Action | NHÂN VIÊN DOANH NGHIỆP | Chọn gói, phần và từ 1 tới n món ở mỗi nhóm có lựa chọn, rồi bấm "Đặt món". | bước 5 |
| A6 | Action | HỆ THỐNG | Kiểm tra ca còn mở, nhân viên chưa có suất cùng loại bữa trong ngày đó, và lựa chọn đúng cơ cấu (mỗi nhóm có lựa chọn từ 1 tới n món). | bước 6 |
| D6_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.1 |
| E6_1 | Action | HỆ THỐNG | Thông báo "Ca đã đóng đặt món lúc <giờ đóng>. Không thể đặt hoặc sửa." | ngoại lệ 6.1 |
| F2 | Activity Final Node | HỆ THỐNG |  | ngoại lệ 6.1 (kết thúc use case) |
| D6_2 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.2 |
| E6_2 | Action | HỆ THỐNG | Thông báo "Bạn đã có suất bữa <loại bữa> ngày <ngày phục vụ> của <tên NCC>." | ngoại lệ 6.2 |
| D6_3 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 6.3 |
| E6_3 | Action | HỆ THỐNG | Thông báo "Vui lòng chọn ít nhất 1 và tối đa <n> món ở nhóm <tên nhóm món> của <tên phần>." | ngoại lệ 6.3 |
| A7 | Action | HỆ THỐNG | Lưu lượt đặt ở trạng thái PLACED, ghi người đặt là chính nhân viên, và thông báo: "Đã đặt <tên gói>, <tên phần>, <các món đã chọn> cho bữa <loại bữa> <thứ, ngày phục vụ>." | bước 7 |
| F3 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 7 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | D2_1 |  | luồng chính |
| D2_1 | E2_1 | Không có ca nào đang mở hoặc sắp mở trong 7 ngày tới | ngoại lệ 2.1 ("Nếu không có ca nào đang mở hoặc sắp mở trong 7 ngày tới") |
| E2_1 | F1 |  | ngoại lệ 2.1 |
| D2_1 | A2 | Ngược lại | phủ định ngoại lệ 2.1, đi tiếp luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | A5 |  | luồng chính |
| A5 | A6 |  | luồng chính |
| A6 | D6_1 |  | luồng chính |
| D6_1 | E6_1 | Ca đã đóng đặt món (kể cả khi đổi hoặc hủy ở luồng 3a, 3b) | ngoại lệ 6.1 ("Nếu ca đã đóng đặt món (kể cả khi đổi hoặc hủy ở luồng 3a, 3b)") |
| E6_1 | F2 |  | ngoại lệ 6.1 |
| D6_1 | D6_2 | Ngược lại | phủ định ngoại lệ 6.1, đi tiếp luồng chính |
| D6_2 | E6_2 | Nhân viên đã có suất cùng loại bữa trong ngày (kể cả của NCC khác) | ngoại lệ 6.2 ("Nếu nhân viên đã có suất cùng loại bữa trong ngày (kể cả của NCC khác)") |
| D6_2 | D6_3 | Ngược lại | phủ định ngoại lệ 6.2, đi tiếp luồng chính |
| D6_3 | E6_3 | Có nhóm có lựa chọn chưa chọn món nào hoặc chọn quá số lượng cho phép | ngoại lệ 6.3 ("Nếu có nhóm có lựa chọn chưa chọn món nào hoặc chọn quá số lượng cho phép") |
| D6_3 | A7 | Ngược lại | phủ định ngoại lệ 6.3, đi tiếp luồng chính |
| A7 | F3 |  | kết thúc luồng chính |
| E6_2 | A3 |  | ngoại lệ 6.2 ("quay lại bước 3") |
| E6_3 | A5 |  | ngoại lệ 6.3 ("quay lại bước 5") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 3a.1 | Nhân viên chọn một lượt đặt `PLACED` của ca đang mở, đổi gói, phần hoặc món, rồi bấm "Lưu". | Không vẽ |
| 3a.2 | Hệ thống kiểm tra như bước 6 và cập nhật lượt đặt. Kết thúc use case. | Không vẽ |
| 3b.1 | Nhân viên chọn một lượt đặt `PLACED` của ca đang mở, bấm "Hủy đặt món" và xác nhận. | Không vẽ |
| 3b.2 | Hệ thống kiểm tra ca còn mở và chuyển lượt đặt sang `CANCELLED`. Kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
