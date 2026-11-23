# Handoff 2026-11-20, Mai Văn Khai: UC-25 ngân hàng món, chế độ theo đợt cho `/orchestrate`

> Tiếp theo `2026-11-20-mai-van-khai-orchestrate-dot-2.md`. Nhánh `khai/UC-25-ngan-hang-mon` (tách từ `main` sau PR #15), commit `6078a32`, `68dba04`, `5b5c214`, chưa push. Chi tiết từng thay đổi ở `docs/progress.md` (hai mục mới nhất ngày 20/11).

## Đã làm

- Báo cáo tiến độ: bản tham khảo có 6/26 UC giai đoạn 1 (UC-01, 02, 03, 06, 11, 25), còn 20 UC theo các đợt 3 đến 10 của sitemap mục 5.2.
- `/orchestrate UC-25` Quản lý ngân hàng món và nhóm món (đợt 3), theo quy trình đầy đủ:
  - Thiết kế giao diện `design/ui/UC-25-ngan-hang-mon.md` kèm hợp đồng API mục 9; Mai Văn Khai xác nhận, chốt sáu mục (mã chữ hoa tối đa 20 ký tự không sửa được, chặn xóa món đang là món mặc định, nhóm món có "Dùng lại", không phân trang, ảnh JPG, PNG 5 MB, câu thông báo mới).
  - Backend: V9 (chỉ mục duy nhất mã món, cột `image_file_key`), entity `Dish`, 13 endpoint `/api/menu/dishes/**`, `/api/menu/dish-categories/**` chỉ cho `SUPPLIER_ADMIN`, `DishService.usageFrom(supplierId, …)` để UC-27, UC-29 dùng lại.
  - Frontend: trang `/supplier/dishes` hai thẻ Món, Nhóm món; nhãn menu "Món và gói suất" giữ nguyên (dùng chung với UC-28).
  - QA REJECTED lần 1 (E2E chập chờn do điều hướng cắt ngang lần làm mới phiên), Security PASS kèm ba rủi ro; hai vòng sửa; cuối cùng QA APPROVED, Security PASS.
  - Kết quả: backend 106/106, Vitest 68/68, `tsc`, lint, build đạt, Playwright toàn bộ 60 đạt, 2 bỏ qua có chủ đích.
  - Hướng dẫn tự code `docs/dev-guides/uc-25-ngan-hang-mon.md` viết lại 13 bước theo mã.
- Chế độ theo đợt (UC-25 tốn gần 900 nghìn token): sáu mục giảm token, ghi ở ADR-008 mục cập nhật và skill `/orchestrate` mục "Chế độ theo đợt"; model agent đổi (QA sonnet medium, Security và backend effort medium); `docs/backlog-loi-nho.md` cho lỗi nhỏ; rút gọn `CLAUDE.md`, chuyển quy tắc sơ đồ, định dạng báo cáo, khung đặc tả UC sang `docs/quy-uoc-tai-lieu.md`.
- Gửi Mai Văn Khai tài khoản quản trị nền tảng để chạy thử (`application-local.yaml`, `app.admin.*`).

## File thay đổi

- `design/ui/UC-25-ngan-hang-mon.md` (mới), `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql` và ảnh ERD 0, 2, 4, `design/ui/sitemap-va-phan-quyen.md`
- `development/backend`: V9, module `menu` (entity, repository, dto, service, controller), `SecurityConfig`, `GlobalExceptionHandler`, test `www/n14/menu/`
- `development/frontend`: `src/features/menu/**`, `src/app/routes/supplier/dishes-page.tsx`, `src/app/router.tsx`, `src/components/image-upload-button.tsx` (chuyển từ feature supplier), `src/lib/api/schema.d.ts`, `e2e/dish-bank.spec.ts`, `e2e/responsive.spec.ts`
- `docs/dev-guides/uc-25-ngan-hang-mon.md`, `docs/dev-guides/9-hoan-thien-demo.md` (bước 6 chống lạm dụng API công khai), `analysis/use-cases.md`
- `.claude/skills/orchestrate/SKILL.md`, `.claude/agents/*.md`, `.claude/skills/elicit/SKILL.md`, `docs/decisions/008-quy-trinh-phat-trien-voi-agent.md`, `docs/backlog-loi-nho.md` (mới), `docs/quy-uoc-tai-lieu.md` (mới), `CLAUDE.md`, `analysis/uc/{_template.md, uc-specs.md, writing-rules.md}`
- `docs/STATUS.md`, `docs/progress.md`, file handoff này

## Quyết định mới

- ADR-008 cập nhật 20/11/2026: chế độ theo đợt (gom theo đợt, một vòng sửa cho lỗi nặng, hoãn hướng dẫn tự code tới khi xong hết tính năng, đổi model agent, mỗi đợt một phiên, báo cáo ngắn).
- Sáu mục đã chốt của UC-25 (thiết kế mục 8).

## Vấn đề còn mở

- Món mặc định của hợp đồng đã kết thúc vẫn chặn bỏ nhóm và xóa món: quyết khi làm UC-27 (`docs/backlog-loi-nho.md`).
- UC-29 phải kiểm món thuộc nhà cung cấp và thuộc nhóm của dòng khi điền ô; thêm CSP cho ảnh món trước khi mở cho doanh nghiệp, nhân viên (UC-29, UC-32).
- E2E cũ có thể mất phiên khi tải lại trang quá nhanh (refresh token xoay vòng, UC-03); đã ghi vào backlog.
- Hướng dẫn tự code của các UC từ UC-28 trở đi sẽ viết sau khi xong hết tính năng.
- Nhánh chưa push; PR #13 (Class, ERD) vẫn chờ duyệt.

## Bước tiếp theo (cho người kế tiếp)

1. Mở phiên mới, `/start`, đọc file này và mục "Chế độ theo đợt" của `.claude/skills/orchestrate/SKILL.md`.
2. `/orchestrate đợt 3` (UC-28 Thiết lập gói suất mẫu và cơ cấu suất) trên nhánh `khai/UC-25-ngan-hang-mon` hoặc nhánh mới tách từ đó; chạy tiếp đợt 4 đến 10, mỗi đợt một phiên.
3. Push nhánh và mở pull request khi nhóm sẵn sàng (`git push -u origin khai/UC-25-ngan-hang-mon`).
4. Sau khi xong hết tính năng: đợt dọn `docs/backlog-loi-nho.md`, viết hướng dẫn tự code còn nợ.
