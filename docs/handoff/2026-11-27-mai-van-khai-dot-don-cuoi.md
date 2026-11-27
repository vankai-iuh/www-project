# Handoff 2026-11-27 — Mai Văn Khai — Đợt dọn cuối, cổng thông tin, gửi lại email kích hoạt

Nhánh `khai/dot-don-cuoi` (tách từ `main` sau PR #27). Toàn bộ thay đổi **chưa commit**.

## Đã làm

1. **Đợt dọn cuối** (`docs/development-plan.md` mục 11, `docs/backlog-loi-nho.md`):
   - Kiểm thử theo kịch bản: `frontend/e2e/scenario.spec.ts` chạy GĐ1 đến GĐ12 của `analysis/scenario.md`.
   - Dữ liệu demo: chạy với `DEMO=1` dùng email cố định supplier01@gmail.com, admin01@gmail.com, employee01@gmail.com, employee02@gmail.com; đã dựng trên cơ sở dữ liệu `mealplatform_demo`; danh sách tài khoản ghi ở `test-results/demo-accounts.txt`.
   - Hiệu năng chốt đơn: `PerformanceTests` với 300 lượt đặt, 100 yêu cầu đồng thời; p95 437 ms, chốt ca 79 ms.
   - Đóng gói (bước 4) hoãn tới sau demo.
   - Các lỗi backlog đã sửa:
     - bản nháp bảng giá chưa gửi trả 404;
     - giới hạn 500 cơ cấu món mỗi gói và 500 dòng mỗi đơn;
     - không lập hợp đồng cho doanh nghiệp bị khóa (UC-18);
     - chặn ký tự điều khiển trong nội dung hợp đồng;
     - không nhắc công bố thực đơn sau ngày kết thúc hợp đồng;
     - tiêu đề email bỏ xuống dòng;
     - file scan hợp đồng tải về dạng đính kèm;
     - hộp thoại lý do xóa lỗi khi sửa.
2. **Cổng thông tin cho khách** (ngoài 26 UC; thiết kế `design/ui/cong-thong-tin-khach.md` đã xác nhận 26/11):
   - Khách mở `/` thấy trang chủ giới thiệu; thêm `/for-companies`, `/for-suppliers`; `/home` để xem trước trang chủ.
   - Thanh đầu trang và chân trang dùng chung cho vùng công khai; bỏ trang mẫu `/meal-types`.
   - Quản trị nền tảng sửa câu chữ ba trang ở `/admin/portal-content`. Lưu bằng V26 `portal_content` (một dòng JSONB, khóa lạc quan).
   - Theo yêu cầu, **chưa** đưa vào đặc tả, kịch bản, ERD, Class Diagram hay báo cáo. Ghi chú để chuyển sang repo `enterprise-catering-platform` và mở rộng nằm ở mục 10 của file thiết kế.
3. **Gửi lại email kích hoạt** (UC-01 luồng 6a, UC-02, UC-03):
   - Hàng đợi email quét mỗi 5 giây. Email lỗi thử lại sau 30 giây, 1, 2, 4 phút (V27 `notification_outbox.next_attempt_at`, `OutboxSender.RETRY_BASE`).
   - Gửi lại trong vòng 60 giây trả 429 "Vui lòng đợi N giây rồi gửi lại." kèm `retryAfterSeconds`; khóa dòng bản đăng ký khi gửi lại.
   - Đăng nhập đúng mật khẩu mà tài khoản chưa kích hoạt thì backend trả kèm `registrationId`; trang đăng nhập hiện nút gửi lại.
   - Nút dùng chung `ResendActivationButton` có đếm ngược, dùng ở trang đăng ký, trang kích hoạt và trang đăng nhập.
   - Chưa bổ sung vào đặc tả UC-01, UC-03.
4. **Kiểm tra ngày 27/11:**

   | Hạng mục | Kết quả |
   |---|---|
   | Backend | 378/378 |
   | Vitest | 152/152 |
   | `tsc`, lint, build | Đạt |
   | Playwright toàn bộ | 128 đạt, 2 bỏ qua có chủ đích, 0 lỗi |

   Không có kiểm tra độc lập (`qa-reviewer`, `security-reviewer`) cho các phần trên.

## File thay đổi

- **Backend**
  - Cổng thông tin: `PortalContent*`, `PortalTexts`, `V26__portal_content.sql`.
  - Gửi lại email kích hoạt: `RegistrationService`, `AuthService`, `AccountTokenRepository`, `PendingRegistrationRepository`, `NotificationOutbox`, `NotificationOutboxRepository`, `OutboxSender`, `V27__outbox_retry_backoff.sql`.
  - Dọn cuối: `PriceListService`, `MealPackageService`, `MenuSetupService`, `MenuScheduleService`, `ContractService`, `ContractFiles`, `OrderViews`, `CompanyLockService`.
  - Test: `PortalContentTests`, `PerformanceTests` (mới), cùng `RegistrationTests`, `SupplierRegistrationTests`, `ContractTests`, `PriceListTests`, `MealPackageTests`, `ScheduledJobsTests`.
- **Frontend**
  - Trang công khai: `portal-pages.tsx`, `public-shell.tsx`, `root-redirect.tsx`, `router.tsx`, `navigation.ts`.
  - Quản trị nội dung: `admin/portal-content-page.tsx`, `features/account/{api/portal-content.ts, portal-content-schema.ts, components/portal-content-form.tsx}`.
  - Gửi lại email kích hoạt: `resend-activation-button.tsx`, `login-form.tsx`, `registration-card.tsx`, `activate-page.tsx`.
  - `supplier-search.tsx` đọc tham số từ URL.
  - Đã xóa `meal-types-page.tsx`, `meal-type-list.tsx`.
  - `schema.d.ts` sinh lại. Chưa sinh lại sau V27 và `retryAfterSeconds`; kiểu không đổi vì là thuộc tính thêm của ProblemDetail.
- **E2E:** `scenario.spec.ts`, `portal.spec.ts` (mới), `db.ts` (`ageActivationLinks`, `openShiftsFrom`), các helper và các spec đăng ký, điều hướng, responsive.
- **Tài liệu:** `design/ui/cong-thong-tin-khach.md`, `xem-truoc-cong-thong-tin.html` cùng 6 ảnh, `design/ui/README.md`, `sitemap-va-phan-quyen.md`, `analysis/use-cases.md` (UC-32), `analysis/conclusion.md` 5.2, `docs/development-plan.md` mục 11, `docs/backlog-loi-nho.md`, `docs/progress.md`, `graphify-out/`.
- **Không commit:** `development/backend/src/main/resources/application.yaml` thêm `server.port: 8089`. Đây là cấu hình máy của Mai Văn Khai; Vite proxy `/api` sang 8080, nên để 8089 thì giao diện không gọi được API.

## Quyết định mới (nếu có)

- Không có ADR mới. Cổng thông tin do người dùng yêu cầu, ngoài 26 UC, ghi ở backlog để bổ sung đặc tả sau.

## Vấn đề còn mở

- Sự cố 26/11: chạy `mvnw test` với `SPRING_DATASOURCE_URL` trỏ `mealplatform` làm bộ test xóa dữ liệu E2E. Đã tạo lại schema `public`, migration nạp lại dữ liệu gốc. Từ nay chạy test backend **không** đặt biến này.
- Mailpit đang tắt (cổng 1025): email không tới hộp thư; E2E không ảnh hưởng vì test đọc link từ cơ sở dữ liệu.
- Nút gửi lại ở trang đăng nhập mới có test Vitest, chưa có ca E2E.
- V26, V27 tự chạy vào `mealplatform_demo` lần tới khởi động backend theo cấu hình local.
- Bổ sung vào đặc tả: cổng thông tin (gộp UC-09 giai đoạn 2), thời gian chờ gửi lại và nút gửi lại ở trang đăng nhập (UC-01, UC-03).

## Bước tiếp theo (cho người kế tiếp)

1. Bỏ `server.port: 8089` khỏi `application.yaml` (hoặc không đưa vào commit), commit nhánh `khai/dot-don-cuoi`, push, mở pull request vào `main`.
2. Bật Mailpit (http://localhost:8025) trước khi demo; khởi động backend với `mealplatform_demo` để V26, V27 chạy; chạy thử luồng demo bằng các tài khoản cố định.
3. Kiểm tra độc lập (`qa-reviewer`, `security-reviewer`) cho cổng thông tin và phần gửi lại email nếu cần trước demo.
4. Sau demo: đóng gói (mục 11 bước 4), chuyển V26, V27 sang repo `enterprise-catering-platform` theo mục 10 của `cong-thong-tin-khach.md` (đánh lại số migration nếu cần).
