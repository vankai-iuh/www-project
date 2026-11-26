# Handoff 2026-11-25, Mai Văn Khai: đợt 8 (UC-22 bảng kê và thanh toán, Q-94) và đợt 9 phần UC-41

> Tiếp theo `2026-11-25-mai-van-khai-dot-7c-giao-nhan.md`. Hai nhánh nối tiếp, đã commit, **chưa push**: `khai/dot-8-thanh-toan` (c5be805, f3d5ffe, 8a9ab71) và `khai/dot-9-tai-khoan` tách từ đó (6be6259). Chi tiết từng lượt ở `docs/progress.md`.

## Đã làm

- **Q-94** (chốt theo yêu cầu, bổ sung sau `/ponytail-review`): chu kỳ Tuần, Tháng, Quý do nhà cung cấp lập bảng kê ở trạng thái Nháp rồi gửi; hạn thanh toán ghi trên bảng kê, sửa được khi còn Nháp (không trước ngày lập, không sau ngày kết thúc hợp đồng cộng số ngày thanh toán, khi gửi không trước ngày gửi), khóa khi đã gửi; lập muộn thì hạn tính từ ngày lập; bảng kê chỉ gom đơn có ngày phục vụ trong kỳ, đơn hoàn thành muộn thì lập thêm bảng kê cho chính kỳ đó; chu kỳ Ngày giữ tự lập khi đơn hoàn thành; lần thu nhận sau hạn gắn nhãn "Trễ hạn". Đã sửa `scenario.md`, `scenario-narrative.md`, `uc-specs.md` (UC-22 thêm bước gửi nên các bước sau lùi 2 số; BR-21.8, BR-37.7, BR-38.6), glossary, actors, nfr, sitemap, CLAUDE.md, kế hoạch.
- **Đợt 8** theo `design/ui/dot-8-bang-ke-thanh-toan.md` (đã xác nhận):
  - 8a (V20): danh mục 31 ngân hàng kèm BIN, phương thức thanh toán, lập nháp, sửa hạn, gửi bảng kê (số BK), chu kỳ Ngày tự lập, khung "Kỳ chờ lập bảng kê", danh sách và chi tiết hai bên.
  - 8b (V21): phiếu thanh toán (mã PM) kèm mã VietQR tự tạo (thư viện `qrcode.react` ở frontend), chế độ demo `app.payment.demo-mode` (bật trong `application-local.yaml`), xác nhận và hủy lần thu, quá hạn và nhắc 7 ngày một lần, sổ đối soát; bảng kê 0đ coi như đã thu đủ.
- **Đợt 9 phần UC-41** theo `design/ui/dot-9-tai-khoan-thong-bao.md` (**làm trước theo yêu cầu, chưa xác nhận**; mục 6 là đề xuất đã áp dụng): `/account` (sửa họ tên, số điện thoại; đổi mật khẩu giữ phiên hiện tại, thu hồi phiên khác), `/forgot-password`, `/reset-password` (token 24 giờ dùng một lần), chuông thông báo trên thanh đầu trang (dùng chung `notification_outbox`, V22).
- Kiểm tra lần cuối: backend 340/340; `tsc`, lint, Vitest 132/132, build đạt; Playwright toàn bộ 113 đạt, 2 bỏ qua có chủ đích, 1 hỏng chập chờn (`meal-package.spec.ts` thẻ Cơ cấu món trên mobile, chạy lại 3 lần đều đạt). Đã xem ảnh các trang mới ở 375 x 812 và 1280 x 800 (`development/frontend/test-results/shots/`). Tự kiểm QA, Security theo chế độ một phiên: không lỗi Critical, Major; Security PASS. **Chưa có kiểm tra độc lập** (`qa-reviewer`, `security-reviewer`).

## File thay đổi chính

- `development/backend`: V20, V21, V22; `entity|repository|service|dto|controller/payment/**`; `MealOrder`, `DeliveryService`, `ScheduledJobs`; `NotificationOutbox`, `EmailService`, `NotificationService`, `ProfileService`, `AuthController`, `PasswordController`, `AccountController`; mẫu `password-reset.html`; `application.yaml`, `application-local.example.yaml`; test `BillingPeriodsTests`, `VietQrTests`, `PaymentMethodTests`, `StatementFixture`, `StatementTests`, `PaymentTests`, `ProfileTests`.
- `development/frontend`: `features/payment/**`, `features/account/{api/profile.ts,profile-schema.ts,components/*}`, `app/routes/{statements-page,account-page,public/password-reset-pages}.tsx`, `router.tsx`, `navigation.ts`, `app-layout.tsx`, `lib/auth/*`, `schema.d.ts`, `package.json`; E2E `statements.spec.ts`, `account.spec.ts`, `delivery.spec.ts`, `responsive.spec.ts`, `db.ts`.
- Tài liệu: hai file thiết kế mới, `design/api.md`, `design/tools/domain_model.py`, `design/database/schema.sql` và ảnh ERD, `analysis/*` nêu trên, `docs/backlog-loi-nho.md` (5 dòng 8a, 4 dòng 8b, 3 dòng 9), `docs/STATUS.md`, `docs/progress.md`.

## Quyết định mới

- Q-94 (trong `analysis/scenario.md` mục 5). Không có ADR mới.
- Lệch thiết kế đợt 8 ghi ở mục 12.1, 12.2 của file thiết kế (vd BR-22.5 sửa câu hạn đề xuất khi viết test; `StatementDetail` có `summary`; không thêm mục menu riêng cho phương thức thanh toán).

## Vấn đề còn mở

- Cần Mai Văn Khai review: Q-94 và các điểm tự quyết sau review; thiết kế UC-41 mục 6 (dùng chung outbox cho thông báo, đổi mật khẩu giữ phiên, đặt lại mật khẩu mở khóa đăng nhập, số điện thoại không bắt buộc trừ tài khoản nhân viên).
- Danh mục ngân hàng và mã BIN nạp theo trí nhớ, chưa đối chiếu NAPAS (sandbox chặn mạng).
- Sơ đồ Activity UC-22 và báo cáo 3.3.2 còn theo luồng cũ (cần vẽ lại, chạy `build_uc_section.py`); ảnh Class Diagram chưa sinh lại.
- Hướng dẫn tự code còn nợ UC-22, UC-41 cùng các UC nợ từ đợt 4 đến 7.
- `.claude/settings.json` có thay đổi không thuộc phiên này, chưa commit.
- Môi trường: Maven, `gen:api`, Playwright, `git push`, `gh`, `npm install` chạy ngoài sandbox; `JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home`; E2E cần `E2E_DATABASE_URL=postgresql://localhost:5678/mealplatform`. Cơ sở dữ liệu máy đã chạy tới V22.

## Bước tiếp theo

1. Review hai file thiết kế và Q-94; `git push` hai nhánh, mở pull request `khai/dot-8-thanh-toan` trước, `khai/dot-9-tai-khoan` sau (nhánh sau chứa cả commit của nhánh trước).
2. Nếu cần kiểm tra độc lập: `/orchestrate đợt 8 dùng agent` phần kiểm tra, hoặc gọi `qa-reviewer`, `security-reviewer` trên `git diff main...khai/dot-9-tai-khoan`.
3. Phiên mới: `/start`, rồi đợt 9 phần còn lại (UC-21 kèm ngày chấm dứt cho bảng kê và backlog chốt đơn hợp đồng bị hủy; UC-42).
