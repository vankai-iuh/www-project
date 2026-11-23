# Handoff 2026-11-20, Mai Văn Khai: UC-28 gói suất mẫu và cơ cấu suất (đợt 3 xong)

> Tiếp theo `2026-11-20-mai-van-khai-uc-25-che-do-theo-dot.md`. Nhánh `khai/UC-25-ngan-hang-mon`, commit `0f0d214` (UC-28) và `22f8b03` (graph), chưa push. Chi tiết ở `docs/progress.md` (mục mới nhất ngày 20/11).

## Đã làm

- `/orchestrate` UC-28 theo chế độ theo đợt (ADR-008 cập nhật 20/11), phần còn lại của đợt 3:
  - Thiết kế giao diện kèm hợp đồng API `design/ui/UC-28-goi-suat-mau.md`. Mai Văn Khai xác nhận và chốt mục 8 như đề xuất: mã gói sửa được khi chưa dùng trong bảng giá; xóa gói ghi `deleted_at` để giữ mã (BR-28.7, BR-28.11); gói ngừng dùng có "Dùng lại"; luồng 9a là khung báo không chặn; hàng liên kết "Ngân hàng món", "Gói suất mẫu"; thứ tự theo thứ tự nhập. Riêng mục 4 chọn quản lý đầy đủ danh mục cơ cấu món (thẻ "Cơ cấu món", BR-28.9).
  - Backend (backend-developer): V10, entity `MealPackage`, `Portion`, `PortionDishGroup`, `DishStructureItem`, hàm thuần `PackageStructureValidator` (lỗi theo đường dẫn `portions[i].groups[j]…`), 13 endpoint `/api/menu/packages/**`, `/api/menu/structure-items/**` chỉ cho `SUPPLIER_ADMIN`, 17 test mới.
  - Frontend (frontend-developer): `/supplier/packages`, `/supplier/packages/new`, `/supplier/packages/:id`, component `PackageEditor` nhận dữ liệu qua props để UC-16 dùng lại, cây tóm tắt, luồng 8a, khung 9a, thẻ "Cơ cấu món", `e2e/meal-package.spec.ts`.
  - Gộp: Orchestrator đổi tên record lồng của `PackageSummary` (`SummaryPortion`, `SummaryGroup`) vì springdoc gộp nhầm với `PackageResponse`.
  - Kiểm tra: QA APPROVED, Security PASS, không vòng sửa. Nghiệm thu: backend 123/123; `tsc`, lint, Vitest 78/78, build đạt; Playwright 68 đạt, 2 bỏ qua có chủ đích; ảnh hai cỡ màn hình đã xem.

## File thay đổi

- `design/ui/UC-28-goi-suat-mau.md` (mới), `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql` và ảnh ERD 0, 2, 3
- `development/backend`: `V10__meal_package_structure.sql`, module menu (entity, repository, dto, service, controller), `SecurityConfig`, test `MealPackageTests`, `MealPackageCodeRaceTests`, `PackageStructureValidatorTests`, sửa `DishBankTests`
- `development/frontend`: `src/features/menu/**` (api packages, structure-items, `package-schema.ts`, components package-*, structure-item-tab, menu-links), `src/app/routes/supplier/{packages-page,package-edit-page,dishes-page}.tsx`, `router.tsx`, `navigation.ts`, `app-layout.tsx`, `schema.d.ts`, `e2e/meal-package.spec.ts`, `e2e/responsive.spec.ts`
- `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md` (đợt 3 xong), `docs/backlog-loi-nho.md`, `docs/STATUS.md`, `docs/progress.md`, file handoff này

## Quyết định mới

- Không có ADR mới. Các mục đã chốt của UC-28 ở mục 8 của file thiết kế; điểm backend làm khác hợp đồng ghi ở cuối mục 9 (cơ cấu món trong nhóm sắp theo id, tối đa 50 phần tử mỗi danh sách, kiểm mã trùng trước kiểm cơ cấu).

## Vấn đề còn mở

- Bốn mục UC-28 trong `docs/backlog-loi-nho.md`: request quá lớn trả 500; sửa đồng thời một gói không có `@Version`; thiếu test gói đã xóa với `PUT`, `deactivate`, `activate`; chưa có `beforeunload`.
- Hướng dẫn tự code `docs/dev-guides/uc-28-goi-suat-co-cau.md` vẫn là bản thiết kế cũ, chưa khớp mã (viết lại sau khi xong hết tính năng).
- UC-16 khi làm: `usedInPriceList`, `samplePrice` đã đọc từ `template_price_item` và bản chép; sửa cơ cấu của bản chép dùng lại `PackageEditor`. Bản chép không được dùng cách "xóa phần rồi tạo lại" khi đã có `meal_registration.portion_id` trỏ tới.
- E2E `responsive.spec.ts` thỉnh thoảng mất phiên (refresh token xoay vòng, đã có trong backlog).
- Cơ sở dữ liệu E2E cục bộ ở cổng 5678: chạy Playwright cần `E2E_DATABASE_URL=postgresql://localhost:5678/mealplatform`.
- Nhánh chưa push; PR #13 (Class, ERD) vẫn chờ duyệt.

## Bước tiếp theo (cho người kế tiếp)

1. Mở phiên mới, `/start`.
2. `/orchestrate đợt 4` (UC-12 Tìm nhà cung cấp, UC-13 Mời hợp tác, UC-14 Phản hồi lời mời, UC-04 Nhân viên) theo chế độ theo đợt: một file thiết kế `design/ui/dot-4-<ten>.md` cho cả đợt.
3. Push nhánh và mở pull request khi nhóm sẵn sàng (`git push -u origin khai/UC-25-ngan-hang-mon`).
