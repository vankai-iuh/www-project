# UC-XX: <Tên use case>

> Khung một UC. Thêm UC mới thì chép phần dưới dòng này vào đúng nhóm trong `analysis/uc/uc-specs.md` (đặc tả gộp, không tạo file riêng), rồi cập nhật trạng thái trong `analysis/use-cases.md`.
> Khung theo mẫu `analysis/references/Mẫu Phân Tích Đặc Tả UseCase.docx` và `docs/quy-uoc-tai-lieu.md` mục 3 (Khung đặc tả Use Case); quy tắc viết: `analysis/uc/writing-rules.md`.
> Thứ tự mục đúng như báo cáo: Quy trình, Quy tắc nghiệp vụ, Đặc tả use case, Các trạng thái. Phần Bổ sung cuối khung chỉ dùng trong file làm việc, không chép vào bảng đặc tả của báo cáo.

| | |
|---|---|
| **Mã** | UC-XX |
| **Module** | account / supplier / contract / menu / order / payment / report |
| **Actor** | |
| **Phụ trách** | |
| **Trạng thái** | Đang đặc tả |
| **Liên quan** | UC-.., ADR-.., Q-.. |

## Quy trình <tên nghiệp vụ>

- B1: …
- B2: …

## Quy tắc nghiệp vụ

- BR-XX.1: … Giúp … (Q-..)
- BR-XX.2: …

## Đặc tả use case

| Use case: UC-XX <Tên use case> | |
|---|---|
| **Mô tả:** | Chức năng "…" cho phép … |
| **Actor:** | |
| **Tiền điều kiện:** | Người dùng đã đăng nhập (UC-03) với vai trò …<br>(UC thiết lập khung, thực đơn tuần) Hợp đồng giữa doanh nghiệp và NCC đã được xác nhận (Chờ hiệu lực, Hiệu lực hoặc Sắp chấm dứt).<br>(UC đặt món, chốt đơn, giao nhận) Ngày phục vụ nằm trong thời hạn hợp đồng giữa doanh nghiệp và NCC. |
| **Hậu điều kiện:** | … |
| **Luồng sự kiện chính (Basic flows)** | |
| **<Actor>** | **Hệ thống** |
| 1. <Actor> chọn "…" | 2. Hệ thống hiển thị … |
| 3. <Actor> … | 4. Hệ thống … |
| | 5. Hệ thống … |
| **Luồng sự kiện thay thế (Alternative Flows)** | |
| **<Actor>** | **Hệ thống** |
| 3a.1 <Actor> … | 3a.2 Hệ thống …, quay lại bước 4. |
| **Luồng sự kiện ngoại lệ (Exception Flows)** | |
| | 4.1 Nếu …. Hệ thống thông báo: "…" và kết thúc use case. |

## Các trạng thái

> Bỏ mục này nếu UC không đổi trạng thái đối tượng nào. Dùng đúng mã trạng thái trong `analysis/scenario.md`.

| Trạng thái | Ý nghĩa |
|---|---|
| DRAFT | … |

## Bổ sung (chỉ trong file làm việc)

### Yêu cầu chức năng

| Mã | Mô tả |
|---|---|
| FR-XX.1 | Hệ thống cho phép … |

### Dữ liệu

Các trường chính (tên tiếng Việt, kiểu, bắt buộc, ràng buộc), để làm đầu vào cho ERD.

| Trường | Kiểu | Bắt buộc | Ghi chú |
|---|---|---|---|
| | | | |

### Câu hỏi còn mở

- Q-..: …
