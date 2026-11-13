# UC-XX: <Tên use case>

> Chép file này thành `UC-XX-ten-khong-dau.md`, rồi cập nhật trạng thái trong `analysis/use-cases.md`.
> Khung theo mẫu `analysis/references/Mẫu Phân Tích Đặc Tả UseCase.docx`; quy tắc viết ở mục **Khung đặc tả Use Case** trong `CLAUDE.md`.
> Thứ tự mục đúng như báo cáo: Quy trình → Quy tắc nghiệp vụ → Đặc tả use case → Các trạng thái. Phần **Bổ sung** cuối file chỉ dùng trong file làm việc, không chép vào bảng đặc tả của báo cáo.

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

- **BR-XX.1**: … Giúp … (Q-..)
- **BR-XX.2**: …

## Đặc tả use case

| Use case: UC-XX <Tên use case> | |
|---|---|
| **Mô tả:** | Chức năng "…" cho phép … |
| **Actor:** | |
| **Tiền điều kiện:** | Người dùng đã đăng nhập với vai trò …<br>(Nếu là giao dịch) Hợp đồng giữa Doanh nghiệp và NCC đang **Hiệu lực**. |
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

---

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
