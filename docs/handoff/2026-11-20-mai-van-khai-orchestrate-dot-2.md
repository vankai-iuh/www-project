# Handoff 2026-11-20, Mai Văn Khai: bản tham khảo `development/` tới hết đợt 2, quy trình agent `/orchestrate`

> Phiên kéo dài 19/11 đến 20/11/2026. Chi tiết từng thay đổi ở `docs/progress.md` (các mục ngày 19/11 và 20/11).

## Đã làm

- Thanh toán (đặc tả): Q-86 (VietQR và webhook, giai đoạn 2), Q-87 (phương thức thanh toán do nhà cung cấp khai, không ghi trong hợp đồng; phiếu `PENDING` do doanh nghiệp tạo, nhà cung cấp xác nhận tay thành `RECORDED`), Q-88 (lập bảng kê thủ công); viết lại UC-22, sửa UC-18, UC-37; Q-89 (mật khẩu), Q-90 (số điện thoại) cho UC-01.
- ADR-007: hai repo, backend MVC nhiều tầng chia module trong mỗi tầng, gói `www.n14`.
- Hướng dẫn: `docs/dev-guides/thu-vien.md` (thư viện theo thứ tự, đã dựng thử), `docs/dev-guides/quy-tac-phat-trien.md` (quy tắc phát triển, giao diện, bảy loại kiểm thử).
- Bản tham khảo `development/` (Spring Boot 4.1, React 19): giai đoạn 0 tối thiểu, UC-03, UC-01 (backend, giao diện), danh mục Phường/Xã (V5), hệ thống giao diện kiểu iOS màu Sharebite, sitemap và ma trận phân quyền, khung điều hướng bốn vai trò (đợt 0), trang tổng quan quản trị.
- Quy trình agent: bốn agent trong `.claude/agents/` (backend-developer, frontend-developer, qa-reviewer, security-reviewer, có model và effort) và skill `/orchestrate` (chốt hợp đồng API, phát triển song song, kiểm tra độc lập song song, tối đa hai vòng sửa, nghiệm thu, viết lại hướng dẫn tự code từng bước, cập nhật `STATUS.md` theo mốc). Ghi ở ADR-008.
- Đợt 2 bằng `/orchestrate`, mỗi UC có thiết kế giao diện đã xác nhận, QA APPROVED, Security PASS, hướng dẫn tự code viết lại theo mã:
  - UC-02 Đăng ký nhà cung cấp (V6, lưu file 0.8 tối thiểu).
  - UC-06 Xác minh nhà cung cấp (V7, khóa lạc quan NFR-14, trang tổng quan quản trị dùng dữ liệu thật).
  - UC-11 Hồ sơ công khai nhà cung cấp (V8, `SupplierProfileView` cho UC-12).
- Kết quả cuối: backend 89/89, Vitest 59/59, Playwright 51 đạt (1 bỏ qua có chủ đích).

## File thay đổi

- `analysis/uc/uc-specs.md`, `analysis/scenario.md`, `analysis/scenario-phase2.md`, `analysis/use-cases.md`, `analysis/nfr.md` (NFR-14 "Đang áp dụng")
- `design/tools/domain_model.py`, `design/database/schema.sql` và ảnh ERD, `design/class/*.png`, `design/api.md`
- `design/ui/`: `he-thong-giao-dien.md`, `sitemap-va-phan-quyen.md`, `khung-dieu-huong.md`, `admin-dashboard.md`, `UC-01-…`, `UC-02-…`, `UC-03-…`, `UC-06-…`, `UC-11-….md`
- `design/database/data/vietnam-sap-nhap-phuong-xa.xlsx`, `design/database/tools/gen_ward_seed.py`
- `docs/decisions/007-…`, `008-quy-trinh-phat-trien-voi-agent.md`; `docs/dev-guides/{thu-vien, quy-tac-phat-trien, README, uc-01, uc-02, uc-06, uc-11, 0-8-luu-file}.md`
- `.claude/agents/*.md`, `.claude/skills/orchestrate/SKILL.md`, `CLAUDE.md` (lệnh `/orchestrate`)
- `development/backend/` (V1 đến V8, các module account, menu, supplier, notification, file), `development/frontend/` (app, features account, menu, supplier, components, lib, e2e), `development/README.md`

## Quyết định mới

- ADR-007: repo mã nguồn riêng, cấu trúc code (19/11).
- ADR-008: phát triển bằng agent qua `/orchestrate` (20/11).
- Q-86 đến Q-90 (ghi ở `analysis/scenario.md` mục 5).
- Chốt trong thiết kế giao diện từng UC (mục "Đã chốt" của `design/ui/UC-xx-*.md`): câu thông báo mới, giới hạn ảnh và lý do, các trường hồ sơ chưa rõ trong đặc tả.

## Vấn đề còn mở

- Chờ Mai Văn Khai quyết: giới hạn tần suất các API đăng ký công khai (mỗi lần gửi UC-02 có thể ghi 10 MB xuống đĩa trong 7 ngày); thời gian chờ giữa hai lần gửi lại link kích hoạt.
- Câu thông báo mới chưa có trong đặc tả (ghi ở mục "Ghi chú khi dựng" của hướng dẫn UC-02, UC-06, UC-11); nên đưa vào `uc-specs.md` khi rà lại đặc tả.
- UC-12: phục vụ ảnh công khai cần giữ `nosniff`, `Content-Type` ảnh, thêm `Content-Security-Policy: sandbox`; lọc nhà cung cấp hiển thị bằng `Supplier.missingProfileFields()`.
- `SupplierRegistrationRequest` (UC-02): mã số thuế rỗng vướng cả `@NotBlank` lẫn `@Pattern`, câu báo lỗi không cố định; sửa như `ResubmitVerificationRequest`.
- Câu lỗi chung của trang hồ sơ UC-11 chỉ hiện cuối trang.
- Môi trường: cơ sở dữ liệu mới chưa có loại bữa (quản trị phải tạo trước); E2E cần `E2E_DATABASE_URL`; cơ sở dữ liệu local còn nhiều dữ liệu thử; ba nhà cung cấp cũ (id 1, 2, 3) thiếu Phường/Xã của bếp; Mailpit chưa cài (gửi SMTP thật chưa kiểm).
- Nhánh `khai/adr-004-tech-stack`, `khai/UC-03-dang-nhap`, `khai/UC-01-dang-ky-doanh-nghiep`, `khai/UC-02-…`, `khai/UC-06-…`, `khai/UC-11-ho-so-nha-cung-cap` chưa push; mỗi nhánh tách từ nhánh trước.

## Bước tiếp theo (cho người kế tiếp)

1. Đọc `docs/STATUS.md`, file này, ADR-008 và `.claude/skills/orchestrate/SKILL.md`.
2. Quyết hai rủi ro API công khai ở trên (có thể làm thành một việc chung trước khi lên môi trường thật).
3. Chạy `/orchestrate` cho đợt 3 theo `design/ui/sitemap-va-phan-quyen.md` mục 5.2, làm trên nhánh tách từ `khai/UC-11-ho-so-nha-cung-cap`.
4. Push các nhánh và mở pull request khi nhóm sẵn sàng review; người tự code lại theo `docs/dev-guides/uc-xx-*.md` (mục 5 "Các bước thực hiện").
