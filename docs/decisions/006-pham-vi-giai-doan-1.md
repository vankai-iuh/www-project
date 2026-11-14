# ADR-006: Phạm vi giai đoạn 1 còn 25 UC, vẫn đủ vòng đời quy trình (cập nhật: 26 UC)

- **Ngày**: 2026-11-13
- **Người quyết định**: Mai Văn Khai (đại diện Nhóm 14)
- **Trạng thái**: Đã chốt. **Sửa một phần ADR-003**: UC giai đoạn 2 không đặc tả chi tiết trong báo cáo đợt này.
- **Cập nhật 13/11/2026**: bỏ hẳn tính năng một email có tài khoản ở nhiều tổ chức (Q-45) và đổi email (Q-72), không còn ở giai đoạn 2. Ở mọi giai đoạn, một email chỉ có một tài khoản trên toàn nền tảng.
- **Cập nhật 13/11/2026 (Q-42)**: danh mục nguyên liệu và định lượng của món chuyển giai đoạn 2; giai đoạn 1 chỉ quản lý món. UC-25 đổi tên thành "Quản lý ngân hàng món và danh mục nhóm món".
- **Cập nhật 13/11/2026 (Q-61)**: thêm **UC-42 Khóa / mở khóa doanh nghiệp** (mức Should) do quản trị nền tảng thực hiện, chỉ khi doanh nghiệp không có hợp đồng chưa kết thúc. Giai đoạn 1 gồm **26 UC**.

## Bối cảnh

Phạm vi hiện có 41 UC, 9 vai trò người dùng và nhiều tính năng phụ (sao chép, import Excel, khiếu nại, đơn bổ sung, phát suất). Khối lượng này vượt khả năng của nhóm 5 người trong một học kỳ. Nhóm cần thu hẹp giai đoạn 1 nhưng hệ thống vẫn phải chạy trọn vòng đời: đăng ký → kết nối → bảng giá → hợp đồng → thực đơn → đặt món → chốt đơn → giao nhận → thanh toán → kết thúc hợp đồng.

## Quyết định

### 1. Giai đoạn 1 gồm 25 UC (cập nhật: 26 UC)

23 UC mức Must (ADR-003) cộng UC-21 và UC-41; từ 13/11/2026 thêm UC-42 (Q-61):

| Bước | UC |
|---|---|
| Tham gia nền tảng | UC-01 Đăng ký tài khoản doanh nghiệp, UC-02 Đăng ký tài khoản nhà cung cấp, UC-03 Đăng nhập, UC-06 Xác minh tài khoản nhà cung cấp, UC-41 Tài khoản cá nhân và thông báo, UC-42 Khóa / mở khóa doanh nghiệp |
| NCC chuẩn bị dữ liệu | UC-11 Hồ sơ công khai, UC-25 Ngân hàng món & danh mục nhóm món, UC-28 Gói suất mẫu & cơ cấu suất |
| Kết nối | UC-12 Tìm kiếm và xem hồ sơ nhà cung cấp, UC-13 Gửi lời mời hợp tác, UC-14 Phản hồi lời mời |
| Bảng giá & hợp đồng | UC-16 Lập và gửi bảng giá, UC-17 Xác nhận bảng giá, UC-18 Tạo và gửi hợp đồng, UC-19 Xác nhận hợp đồng, UC-21 Hết hạn & chấm dứt hợp đồng |
| Chuẩn bị vận hành | UC-04 Quản lý nhân viên doanh nghiệp, UC-26 Thiết lập ca ăn, UC-27 Thiết lập thực đơn phục vụ, UC-29 Lập và công bố thực đơn tuần |
| Đặt món → giao nhận | UC-32 Đặt món, UC-34 Chốt đơn, UC-37 Giao hàng, UC-38 Xác nhận nhận hàng |
| Thanh toán | UC-22 Bảng kê & ghi nhận thanh toán |

Mức ưu tiên code trong giai đoạn 1: 23 Must, 3 Should (UC-21, UC-41, UC-42).

### 2. Giai đoạn 2 gồm 16 UC

UC-05 Quản lý tài khoản nhân viên NCC, UC-07 Yêu cầu hỗ trợ, UC-08 Xử lý vi phạm NCC, UC-09 Quản lý danh mục hệ thống, UC-10 Dashboard nền tảng, UC-15 NCC mời doanh nghiệp kết nối, UC-20 Phụ lục hợp đồng, UC-23 Báo cáo NCC, UC-24 Báo cáo doanh nghiệp, UC-30 Điều chỉnh lịch phục vụ, UC-31 Hủy phục vụ đột xuất, UC-33 Đặt hộ nhân viên, UC-35 Phiếu tổng hợp sản xuất & dự trù nguyên liệu, UC-36 Đơn bổ sung suất ăn, UC-39 Khiếu nại đơn, UC-40 Phát & nhận suất ăn.

Báo cáo đợt này chỉ liệt kê tên và mục tiêu của các UC này ở mục Hướng phát triển (Chương 5); không đặc tả, không vẽ Activity. Nội dung nghiệp vụ đã thiết kế được lưu ở `analysis/scenario-phase2.md`.

### 3. Actor giai đoạn 1

| Actor | Ghi chú |
|---|---|
| Khách | Đăng ký tài khoản (UC-01, UC-02), tìm kiếm và xem hồ sơ NCC (UC-12) |
| Admin doanh nghiệp | Đồng thời là nhân viên |
| Nhân viên doanh nghiệp | Tự đặt món; phải có email để đăng nhập |
| NCC | **Một tài khoản Admin NCC** (người đăng ký) làm mọi chức năng phía NCC. NCC – Quản lý, NCC – Bếp, NCC – Giao hàng gộp thành actor này |
| Quản trị nền tảng (Admin hệ thống) | Xác minh NCC, khóa / mở khóa doanh nghiệp (UC-42) |
| Bộ hẹn giờ | Actor hệ thống: chốt đơn, chuyển trạng thái bảng giá và hợp đồng, tạo bảng kê |

Vai trò giai đoạn 2: Trưởng bộ phận, nhiều tài khoản nhân viên NCC có phân quyền (Admin NCC tạo tài khoản và gắn quyền), nhân viên quầy phát suất (Q-57).

### 4. Phần phụ trong UC giai đoạn 1 chuyển giai đoạn 2

| Tính năng | UC | Giai đoạn 1 làm thế nào |
|---|---|---|
| Chép thực đơn tuần sang khách hàng khác (Q-38) | UC-29 | Mỗi khách hàng điền thực đơn riêng |
| Nhân bản gói suất mẫu | UC-28 | Tạo gói mới từ đầu |
| Mẫu hợp đồng riêng của NCC (Q-02) | UC-18 | Chỉ dùng mẫu mặc định của nền tảng |
| Import Excel nhân viên | UC-04 | Thêm từng người |
| Đặt nhiều ngày một lần (Q-49) | UC-32 | Mỗi lần đặt một ngày |
| Khoản điều chỉnh bảng kê (Q-36) | UC-22 | Không có; bảng kê chỉ gom đơn hoàn thành |
| Nhân viên không có email, đặt hộ (Q-34) | UC-04, UC-32 | Mọi nhân viên có email và tự đặt |
| Gia hạn hợp đồng bằng phụ lục (Q-04) | UC-21 | Hết hạn thì lập hợp đồng mới |
| Danh mục nguyên liệu và định lượng của món (Q-42) | UC-25 | Món chỉ có mã, tên, nhóm món, mô tả, ảnh; không khai định lượng |
| Nhiều bếp của một NCC (Q-63) | UC-02, UC-11, UC-18 | Mỗi NCC một bếp |
| Chép khung từ hợp đồng cũ (Q-67) | UC-26, UC-27 | Lập khung mới cho hợp đồng kế tiếp |
| Khóa doanh nghiệp đang có hợp đồng (Q-61) | UC-42 | Chỉ khóa doanh nghiệp không có hợp đồng chưa kết thúc |

Các tham chiếu tới UC giai đoạn 2 trong UC giai đoạn 1 (khiếu nại 24 giờ, hủy đột xuất, đổi món đột xuất, ngày không phục vụ, đơn bổ sung, phiếu tổng hợp, mã QR, yêu cầu kết nối của NCC, vô hiệu hóa NCC) được bỏ hoặc ghi "giai đoạn 2".

## Hệ quả

- Sơ đồ Use Case tổng quát chỉ vẽ 26 UC (25 UC cộng UC-42), 7 actor (gồm *Người dùng* trừu tượng), 4 generalization.
- `analysis/scenario.md` là kịch bản chuẩn của giai đoạn 1; các đoạn chi tiết của giai đoạn 2 chuyển sang `analysis/scenario-phase2.md`.
- Bản nháp đặc tả `analysis/uc/_draft-uc-must.md` (nay là `analysis/uc/uc-specs.md`) giữ 23 UC Must; UC-21, UC-41 và UC-42 cần đặc tả thêm.
- Hạn chế của bản demo ghi ở Chương 5: không gia hạn bằng phụ lục, doanh nghiệp không khiếu nại trên hệ thống sau khi đơn hoàn thành, mọi nhân viên phải có email.
- Thiết kế dữ liệu (ERD, Class) vẫn nên chừa chỗ cho giai đoạn 2 (vd vai trò người dùng, loại đơn `SUPPLEMENTARY`), để không phải sửa cấu trúc lớn khi mở rộng.
