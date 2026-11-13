# ADR-004: Tech stack

- **Ngày**: 2026-11-10 (đề xuất)
- **Người quyết định**: Nhóm 14 (chốt trong buổi họp phân công)
- **Trạng thái**: **Đề xuất**, chờ nhóm chốt. Chốt xong thì đổi trạng thái, ghi ngày và cập nhật mục *Tech stack* trong `CLAUDE.md`.

## Bối cảnh

- Môn **Lập trình WWW Java**: ứng dụng web viết bằng Java.
- Kiến trúc **Multi-tenant SaaS** (ADR-001): mọi dữ liệu gắn tenant, mọi truy vấn lọc tenant (NFR-01, NFR-10).
- Nghiệp vụ cần: tác vụ theo giờ chạy đúng, idempotent, chạy bù (chốt đơn 09:00, bảng kê 00:00 — NFR-03, NFR-06); xuất **PDF** hợp đồng (UC-18); import/xuất **Excel** (UC-04, UC-33, UC-23, UC-24, UC-40); **mã QR** ký số (UC-40, Q-51); gửi **email** (Q-43); nhật ký thao tác (NFR-09); nhiều vai trò (`actors.md`).
- Nhóm 5 người, 42 UC (giai đoạn 1 gồm 26 UC, 23 Must), thời gian một học kỳ: cần một stack ít cấu hình, một codebase, nhiều tài liệu.

## Quyết định (đề xuất)

**Phương án A — Spring Boot, render phía server**

| Lớp | Công nghệ | Dùng cho |
|---|---|---|
| Ngôn ngữ / runtime | Java 21 (LTS) | |
| Framework | Spring Boot 3.x (bản ổn định mới nhất lúc khởi tạo project) | |
| Web | Spring MVC + **Thymeleaf** + Bootstrap 5; JavaScript thuần / htmx cho vài màn hình động (lưới thực đơn tuần, quét QR) | Giao diện |
| Bảo mật | Spring Security (form login, phân quyền theo vai trò; một email một tài khoản, không chọn tổ chức — Q-45) | NFR-01 |
| Dữ liệu | Spring Data JPA (Hibernate 6) · **MySQL 8** · Flyway (migration) | |
| Multi-tenant | Chung một DB, cột `tenant_id` trên bảng nghiệp vụ, lọc tự động bằng `@TenantId` / Hibernate filter | ADR-001, NFR-10 |
| Tác vụ theo giờ | Spring `@Scheduled` + bảng nhật ký lần chạy (idempotent, chạy bù khi khởi động) | NFR-06 |
| PDF | Thymeleaf template → PDF (OpenHTMLtoPDF) | UC-18 |
| Excel | Apache POI | UC-04, UC-23, UC-24, UC-33, UC-40 |
| QR | ZXing; mã định danh ngẫu nhiên + HMAC | UC-40, Q-51 |
| Email | Spring Mail (SMTP; Mailpit khi chạy local) | Q-43 |
| Build | **Maven** | |
| Test | JUnit 5, Spring Boot Test, Testcontainers (MySQL) | |
| Môi trường | Docker Compose (MySQL + Mailpit) | Chương 4.1 |

Package theo module nghiệp vụ: `account`, `supplier`, `contract`, `menu`, `order`, `payment`, `report` (CLAUDE.md).

## Lý do & phương án đã loại

- **A (đề xuất)**: một codebase; Spring Boot có sẵn bảo mật, lập lịch, mail, JPA; Thymeleaf dùng chung cho trang web và mẫu PDF hợp đồng; tài liệu tiếng Việt nhiều, dễ chia việc cho 5 người.
- **B — Jakarta EE (Servlet/JSP hoặc JSF) trên WildFly/GlassFish**: đúng "chuẩn" Java EE, nhưng phải tự cấu hình nhiều hơn (bảo mật, lập lịch, migration); ít ví dụ cho multi-tenant. Chọn B nếu giảng viên yêu cầu Jakarta EE.
- **C — Spring Boot REST API + SPA (React/Vue)**: giao diện linh hoạt, nhưng hai codebase, phải làm thêm xác thực token, CORS, build frontend; tốn công với 40 UC. Chỉ đáng chọn nếu nhóm đã quen React/Vue.
- **PostgreSQL thay MySQL**: kỹ thuật tương đương cho đề tài này; chọn theo việc nhóm quen DB nào.
- **Gradle thay Maven**: Maven phổ biến hơn trong môn và dễ đọc hơn cho người mới.

## Cần nhóm xác nhận trong buổi họp

1. Giảng viên có bắt buộc Jakarta EE / JSP / JSF không? (Nếu có → phương án B.)
2. Nhóm quen MySQL hay PostgreSQL?
3. Có ai đã quen React/Vue để cân nhắc phương án C?
4. Nơi demo/triển khai: chạy local bằng Docker Compose hay cần deploy lên server?

## Hệ quả

- Chốt xong mới viết được Chương 2 (`analysis/theory.md`) và mục 1.5 báo cáo.
- `design/architecture.md` (DS-01), `design/database/erd.md` (DS-02, kiểu dữ liệu theo DB đã chọn), `design/api.md` (DS-03: với phương án A là danh sách URL/controller, không phải REST API đầy đủ).
- `development/README.md` (Chương 4.1): hướng dẫn cài JDK 21, Maven, Docker.
