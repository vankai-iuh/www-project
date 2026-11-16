# Activity: UC-04 Quản lý nhân viên doanh nghiệp

> Sinh tự động bằng `design/activity/tools/gen_trace_from_specs.py` từ UC-04 trong `analysis/uc/uc-specs.md` (ngày 16/11/2026). Chờ người dùng rà theo mẫu chuẩn UC-13. Sửa đặc tả thì chạy lại script; sửa tay file này thì xóa dòng "Sinh tự động" để script không ghi đè.

| | |
|---|---|
| UC | UC-04 Quản lý nhân viên doanh nghiệp, `analysis/uc/uc-specs.md` |
| Ảnh | `design/activity/UC-04-quan-ly-nhan-vien-doanh-nghiep.png` (xuất từ Visual Paradigm) |
| Project VP | `design/vp/activity.vpp`, sơ đồ "UC-04-quan-ly-nhan-vien-doanh-nghiep"; XML nguồn `design/vp/activity.xml` |
| Trạng thái | Đã vẽ tự động (16/11/2026), chờ duyệt |

![UC-04 activity](UC-04-quan-ly-nhan-vien-doanh-nghiep.png)

Vẽ lại: `python3 design/activity/tools/gen_vp_activity.py UC-04`.

## 1. Làn

| Làn | Nguồn |
|---|---|
| ADMIN DOANH NGHIỆP | Dòng Actor: Admin doanh nghiệp |
| HỆ THỐNG | AD-04 |

## 2. Phần tử

| Mã | Loại (VP) | Làn | Nội dung trên sơ đồ | Nguồn trong đặc tả |
|---|---|---|---|---|
| I1 | Initial Node | ADMIN DOANH NGHIỆP |  | Bắt đầu luồng chính (AD-01) |
| A1 | Action | ADMIN DOANH NGHIỆP | Chọn "Nhân viên". | bước 1 |
| A2 | Action | HỆ THỐNG | Hiển thị danh sách nhân viên (mã NV, họ tên, phòng ban, email, vai trò, trạng thái), lọc được theo phòng ban. | bước 2 |
| A3 | Action | ADMIN DOANH NGHIỆP | Bấm "Thêm nhân viên", nhập mã NV, họ tên, phòng ban, email, số điện thoại, rồi bấm "Lưu". | bước 3 |
| A4 | Action | HỆ THỐNG | Kiểm tra các trường bắt buộc, mã NV chưa trùng trong doanh nghiệp và email chưa được dùng trên nền tảng. | bước 4 |
| D4_1 | Decision Node | HỆ THỐNG | (không ghi chữ) | ngoại lệ 4.1 |
| E4_1 | Action | HỆ THỐNG | Thông báo "Mã NV đã tồn tại trong doanh nghiệp hoặc email đã được sử dụng." | ngoại lệ 4.1 |
| A5 | Action | HỆ THỐNG | Tạo hồ sơ nhân viên với vai trò Nhân viên. Hệ thống tạo tài khoản PENDING_ACTIVATION và gửi email đặt mật khẩu. Hệ thống thông báo: "Đã thêm nhân viên <họ tên> (<mã NV>)." | bước 5 |
| F1 | Activity Final Node | HỆ THỐNG |  | kết thúc luồng chính sau bước 5 |

## 3. Control flow

| Từ | Tới | Guard | Nguồn trong đặc tả |
|---|---|---|---|
| I1 | A1 |  | luồng chính |
| A1 | A2 |  | luồng chính |
| A2 | A3 |  | luồng chính |
| A3 | A4 |  | luồng chính |
| A4 | D4_1 |  | luồng chính |
| D4_1 | E4_1 | Thiếu trường bắt buộc, mã NV đã tồn tại trong doanh nghiệp, hoặc email đã được sử dụng trên nền tảng | ngoại lệ 4.1 ("Nếu thiếu trường bắt buộc, mã NV đã tồn tại trong doanh nghiệp, hoặc email đã được sử dụng trên nền tảng") |
| D4_1 | A5 | Ngược lại | phủ định ngoại lệ 4.1, đi tiếp luồng chính |
| A5 | F1 |  | kết thúc luồng chính |
| E4_1 | A3 |  | ngoại lệ 4.1 ("quay lại bước 3") |

## 4. Luồng thay thế không vẽ (AD-22)

| Luồng | Nội dung | Ghi chú |
|---|---|---|
| 3a.1 | Admin chọn một nhân viên, sửa thông tin (kể cả đổi mã NV tạm sang mã chính thức), rồi bấm "Lưu". | Không vẽ |
| 3a.2 | Hệ thống kiểm tra như bước 4 và lưu thay đổi; lịch sử đặt món giữ nguyên. Kết thúc use case. | Không vẽ |
| 3b.1 | Admin chọn một nhân viên, bấm "Phân quyền", nâng lên Admin hoặc hạ quyền Admin. | Không vẽ |
| 3b.2 | Hệ thống kiểm tra điều kiện, cập nhật quyền (có hiệu lực ngay) và gửi thông báo cho nhân viên đó. Kết thúc use case. | Không vẽ |
| 3c.1 | Admin chọn một nhân viên, bấm "Vô hiệu hóa" và xác nhận. | Không vẽ |
| 3c.2 | Hệ thống kiểm tra điều kiện, chuyển tài khoản sang `DISABLED` (thu hồi phiên đang mở), hủy các lượt đặt `PLACED` của những ca chưa đóng, và giữ lịch sử đặt món. Kết thúc use case. | Không vẽ |
| 3d.1 | Admin chọn một nhân viên `DISABLED`, bấm "Kích hoạt lại" và xác nhận. | Không vẽ |
| 3d.2 | Hệ thống chuyển tài khoản sang `ACTIVE`, gửi email đặt mật khẩu mới và thông báo: "Đã kích hoạt lại tài khoản <họ tên> (<mã NV>)." Kết thúc use case. | Không vẽ |
| 3b.2.1 | Nếu thao tác hạ quyền Admin cuối cùng. Hệ thống thông báo: "Doanh nghiệp phải còn ít nhất một Admin đang hoạt động." và kết thúc use case. | Không vẽ |
| 3c.2.1 | Nếu nhân viên là Admin cuối cùng. Hệ thống thông báo: "Doanh nghiệp phải còn ít nhất một Admin đang hoạt động." và kết thúc use case. | Không vẽ |

## 5. Câu hỏi còn mở

- Guard của nhánh đi tiếp ghi "Ngược lại" (sinh tự động), khác UC-13 dùng mệnh đề phủ định viết tay. Chờ người dùng chọn một cách cho mọi sơ đồ.
- Action bỏ phần ví dụ "(vd …)" và mã dẫn chiếu trong ngoặc của đặc tả để sơ đồ gọn và đúng WR-51.

## 6. Kết quả rà ảnh

Xem `design/review/2026-11-16-kiem-tra-so-do.md`.
