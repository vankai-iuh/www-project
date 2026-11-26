# Handoff 2026-11-26, Mai Văn Khai: PR đợt 8 và UC-41, ba mục bảo mật, đợt 9 lượt 9b (UC-21)

> Tiếp theo `2026-11-25-mai-van-khai-dot-8-thanh-toan-uc41.md`. Chi tiết từng thay đổi ở `docs/progress.md` (hai mục ngày 26/11).

## Đã làm

- **Pull request:** soạn nội dung, Mai Văn Khai mở và merge PR #23 (đợt 8, `khai/dot-8-thanh-toan`) và PR #24 (UC-41, `khai/dot-9-tai-khoan`, base là nhánh đợt 8).
- **Ba mục bảo mật trong backlog** (nhánh `khai/sua-bao-mat-backlog`, PR #25 đã merge):
  - Ảnh trả kèm `Content-Security-Policy: default-src 'none'; sandbox` (`FileStorage.serve`); PDF giữ nguyên vì sandbox chặn trình xem PDF.
  - Quên mật khẩu (UC-41, BR-41.4): mỗi email tối đa 3 link mỗi giờ, quá thì vẫn trả cùng câu; chưa giới hạn theo IP.
  - Refresh token (UC-03, NFR-01): V23 `refresh_token.replaced_by_id`, token vừa xoay vòng dùng lại được trong 10 giây nếu phiên nối tiếp chưa bị thu hồi.
  - Test chập chờn `meal-package.spec.ts` trên mobile: trace cho thấy thanh tab cố định che nút, không phải mất phiên; thêm `scroll-padding-bottom` cho `html` trên điện thoại.
- **Đợt 9 lượt 9b, UC-21** (nhánh `khai/dot-9-ket-thuc-hop-dong`, commit `3de981e`, **chưa push**), chế độ một phiên:
  - Thiết kế `design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md` cho cả 9b và 9c, đã xác nhận 26/11 gồm 9 đề xuất ở mục 9; ghi chú khi làm ở mục 10.
  - V24: `contract.termination_date`, `contract.expiry_reminded_at`, bảng `contract_termination_request` (một đề xuất `OPEN` mỗi hợp đồng, BR-21.5).
  - `TerminationService`: đơn phương, thỏa thuận (BR-21.3, BR-21.4, G-28), hủy hợp đồng `CONFIRMED` (BR-21.9), xác nhận, từ chối, rút, rút lại thông báo (Q-32), kết thúc quan hệ (BR-21.11).
  - Tác vụ: `TERMINATED` (BR-21.7), nhắc hết hạn 30 ngày một lần (BR-21.1), hủy lượt đặt sau ngày phục vụ cuối và báo nhân viên (BR-32.12).
  - `ContractRules` tính theo ngày phục vụ cuối; chốt đơn bỏ qua hợp đồng bị hủy; bảng kê kỳ cuối kết thúc ở ngày chấm dứt (BR-21.8); bảng giá nháp khóa khi quan hệ kết thúc.
  - Giao diện: khung "Chấm dứt hợp đồng" trên trang hợp đồng hai bên, dải cảnh báo "Hợp đồng sẽ chấm dứt sau ngày …", nút "Kết thúc quan hệ hợp tác" trên trang đối tác.
  - Kiểm tra: backend 364/364; `tsc`, lint, Vitest 138/138, build đạt; Playwright toàn bộ 120 đạt, 2 bỏ qua có chủ đích; mọi mã ca T9-20 đến T9-45, T9-71, T9-74 có test; đã xem ảnh ở 375 x 812 và 1280 x 800. Tự kiểm QA không lỗi Critical, Major; Security PASS. Kiểm tra không độc lập.

## File thay đổi

- Lượt 9b: `development/backend` (V24, `entity/contract/{ContractTerminationRequest,TerminationKind,TerminationStatus,Contract,PriceListVersion}`, `Partnership`, `service/contract/{TerminationService,ContractNotices,ContractService,ContractRules,PriceListService}`, `service/order/{BookingCancellation,OrderCloseService}`, `StatementService`, hai controller `*TerminationController`, repository, `ContractDetail`, `TerminationInput`; test `TerminationTests`, `StatementTests`, `InvitationTests`), `development/frontend` (`termination-panel.tsx`, `termination-rules.ts` và test, `contract-view.tsx`, `partner-detail-view.tsx`, `contracts.ts`, `price-list-schema.ts`, `schema.d.ts`, E2E `termination.spec.ts`).
- Tài liệu: `design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md` (mới), `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql` và ảnh ERD 0, 3, 4, `design/review/2026-11-16-kiem-tra-so-do.md` (sinh lại), `analysis/uc/uc-specs.md` (câu thông báo khi thành công của UC-21), `analysis/use-cases.md`, `design/ui/sitemap-va-phan-quyen.md`, `docs/backlog-loi-nho.md`, `docs/progress.md`, `docs/STATUS.md`, `docs/dev-guides/0-4-xac-thuc-phan-quyen.md` (PR #25).

## Quyết định mới

- Không có ADR mới. Các đề xuất đã xác nhận của UC-21, UC-42 ghi ở mục 9 file thiết kế đợt 9.

## Vấn đề còn mở

- Lượt 9b chưa push, chưa có pull request.
- Hai dòng backlog mới của 9b: nhắc công bố thực đơn tuần còn xét theo `end_date`; câu 1d.2.1 cho doanh nghiệp liệt kê cả số hợp đồng nháp chưa từng gửi (nhóm chốt).
- Thiết kế UC-41 mục 6 chưa ghi "Đã xác nhận".
- Trước demo: mã BIN ngân hàng chưa đối chiếu NAPAS; đơn tối đa 50 dòng suất; chưa đo NFR-04.
- Working tree có hai file không thuộc phiên, chưa commit: `.claude/settings.json` và `GlobalExceptionHandler.java` (chỉ đổi định dạng, có thể do IDE tự format).
- Môi trường: `git pull`, `git push`, `gh`, Maven, `gen:api`, Playwright chạy ngoài sandbox; `JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home`; E2E cần `E2E_DATABASE_URL=postgresql://localhost:5678/mealplatform`. Cơ sở dữ liệu máy đã chạy tới V24.

## Bước tiếp theo (cho người kế tiếp)

1. `! git push -u origin khai/dot-9-ket-thuc-hop-dong`, mở pull request lượt 9b vào `main`.
2. Phiên mới: `/start`, rồi `/orchestrate đợt 9` lượt 9c (UC-42) theo mục 5, 7 (T9-50 đến T9-58, T9-72), 8 của file thiết kế; không đổi schema (`company_lock_log` có từ V1). Thay trang chờ `todo("/admin/companies/*")` trong `router.tsx`.
3. Sau 9c: đợt dọn cuối theo `docs/backlog-loi-nho.md`, hướng dẫn tự code còn nợ, cân nhắc chạy `qa-reviewer`, `security-reviewer` cho đợt 8, 9.
