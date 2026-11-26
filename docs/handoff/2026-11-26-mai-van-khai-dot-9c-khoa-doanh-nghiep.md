# Handoff 2026-11-26, Mai Văn Khai: đợt 9 lượt 9c, UC-42 khóa và mở khóa doanh nghiệp

> Tiếp theo `2026-11-26-mai-van-khai-dot-9b-ket-thuc-hop-dong.md`. Nhánh `khai/dot-9-khoa-doanh-nghiep` (từ `main` sau PR #26), commit `6aa74b8`, **chưa push**. Chi tiết từng thay đổi ở `docs/progress.md` (hai mục 9c ngày 26/11).

## Đã làm

- `/start`: PR #26 (lượt 9b) đã merge trước phiên; STATUS cũ còn ghi "chưa push", đã sửa.
- `/orchestrate đợt 9` lượt 9c, chế độ một phiên, theo `design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md` mục 5, 7, 8 (đã xác nhận 26/11); ghi chú khi làm ở mục 11. UC-42, BR-42.1 đến BR-42.8, G-26, G-27, BR-03.7, BR-13.7, Q-61, Q-64, Q-71, Q-73, Q-75.
  - Backend: `CompanyLockService`, `AdminCompanyController` (`GET /api/admin/companies?q=&status=`, `GET /{id}`, `POST /{id}/lock`, `POST /{id}/unlock`), `AdminCompanyDtos`, mẫu email `company-lock-changed`. Khóa dòng doanh nghiệp; kiểm hợp đồng chưa kết thúc kể cả bản nháp (`ContractRules.UNFINISHED`); thu hồi refresh token của mọi tài khoản; hủy lời mời `SENT`, `VIEWED`; ghi `company_lock_log` kèm người thực hiện; email chỉ cho Admin đang hoạt động, không vào chuông. Mở khóa chặn mã số thuế trùng, chỉ mục `ux_company_tax_code_active` làm chốt chặn.
  - Lệch thiết kế mục 8: thêm V25 `company.activated_at` (danh sách cần ngày kích hoạt); dữ liệu cũ điền gần đúng từ `pending_registration.created_at`.
  - Frontend: `/admin/companies` (tìm, lọc, thẻ trên điện thoại), `/admin/companies/:id` (thông tin, Admin, hợp đồng chưa kết thúc, lịch sử, hộp thoại lý do); ô "Doanh nghiệp đang bị khóa" mở danh sách lọc `DISABLED`; bỏ hàm `todo` và `RoleHomePage` (không còn trang chờ).
  - Kiểm tra: backend 373/373 (`CompanyLockTests` 9 test, T9-57 gắn vào `RegistrationTests`); `tsc`, lint, Vitest 143/143, build đạt; Playwright toàn bộ 120 đạt, 2 hỏng (`navigation.spec.ts` còn chờ trang tạm UC-42), 2 bỏ qua có chủ đích; đã sửa và chạy lại `navigation.spec.ts`, `admin-companies.spec.ts`: 7 đạt, 1 bỏ qua. Đã xem ảnh ở 375 x 812 và 1280 x 800. Tự kiểm QA không lỗi Critical, Major; Security PASS. Kiểm tra không độc lập.
- Viết lại `docs/dev-guides/uc-42-khoa-doanh-nghiep.md` theo mã (11 bước, bảng kiểm thử theo mã ca, ghi chú khi dựng).

## File thay đổi

- Backend: `V25__company_activated_at.sql`, `entity/account/{Company,CompanyLockLog}`, `repository/account/{CompanyRepository,CompanyLockLogRepository,RefreshTokenRepository,UserAccountRepository}`, `repository/contract/ContractRepository`, `service/account/{CompanyLockService,RegistrationService}`, `controller/account/AdminCompanyController`, `dto/account/AdminCompanyDtos`, `templates/mail/company-lock-changed.html`; test `CompanyLockTests`, `RegistrationTests`.
- Frontend: `features/account/api/admin-companies.ts`, `features/account/components/{company-list,company-detail-view,company-admin.test}.tsx`, `app/routes/admin/companies-page.tsx`, `app/router.tsx`, `app/routes/admin/dashboard-page.tsx`, xóa `app/routes/role-home-page.tsx`, `lib/api/schema.d.ts`; E2E `admin-companies.spec.ts`, `navigation.spec.ts`.
- Tài liệu: `design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md` (mục 11), `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql` và ảnh ERD 0, 1, `design/review/2026-11-16-kiem-tra-so-do.md` (sinh lại), `design/ui/sitemap-va-phan-quyen.md`, `analysis/use-cases.md`, `docs/dev-guides/uc-42-khoa-doanh-nghiep.md`, `docs/backlog-loi-nho.md` (3 dòng 9c), `docs/progress.md`, `docs/STATUS.md`.

## Quyết định mới

- Không có ADR mới. Lệch thiết kế (V25, chi tiết trả thêm `address`, `workforceSize`) ghi ở mục 11 file thiết kế đợt 9.

## Vấn đề còn mở

- Nhánh chưa push, chưa có pull request.
- Backlog 9c: hợp đồng lập đúng lúc quản trị khóa có thể lọt bước kiểm BR-42.2 (`shortcut` trong `CompanyLockService`); danh sách doanh nghiệp chưa phân trang; câu lỗi của `ReasonDialog` còn hiện sau khi đã gõ lý do.
- Chưa chạy lại Playwright toàn bộ sau khi sửa `navigation.spec.ts` (chỉ chạy lại hai file liên quan).
- Thiết kế UC-41 mục 6 chưa ghi "Đã xác nhận"; chưa kiểm tra độc lập (`qa-reviewer`, `security-reviewer`) cho đợt 8, 9.
- Working tree còn `.claude/settings.json` và `graphify-out/` thay đổi, không thuộc commit lượt 9c.
- Môi trường: Maven, `gen:api`, Playwright, `git push` chạy ngoài sandbox; `JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home`; E2E cần `E2E_DATABASE_URL=postgresql://localhost:5678/mealplatform`; Playwright toàn bộ mất khoảng 18 phút. Cơ sở dữ liệu máy đã chạy tới V25.

## Bước tiếp theo (cho người kế tiếp)

1. `! git push -u origin khai/dot-9-khoa-doanh-nghiep`, mở pull request lượt 9c vào `main`.
2. Phiên mới: `/start`, rồi đợt dọn cuối theo `docs/development-plan.md` mục 11 (kiểm thử theo kịch bản, dữ liệu demo, hiệu năng chốt đơn, đóng gói) và `docs/backlog-loi-nho.md` (ưu tiên: mã BIN ngân hàng với NAPAS, giới hạn số phần tử gói, BR-17.4 tự áp dụng bảng giá 00:00, hai lỗi bảo mật nhỏ đợt 5).
3. Hướng dẫn tự code còn nợ: UC-21, UC-22, UC-32, UC-34, UC-37, UC-38, UC-41. Cân nhắc chạy `qa-reviewer`, `security-reviewer` cho đợt 8, 9 trước demo.
