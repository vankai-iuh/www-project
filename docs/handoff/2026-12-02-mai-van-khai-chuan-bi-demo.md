# Handoff 2026-12-02 — Mai Văn Khai — Chuẩn bị demo 03/12 và các sửa đổi sau tự kiểm thử

Phiên làm việc ngày 01/12 và 02/12/2026 trên nhánh `khai/semantic-search`. Mọi thay đổi **chưa commit**. Chi tiết từng thay đổi ở `docs/progress.md` (các mục ngày 01/12 và 02/12).

## Đã làm

**Kế hoạch tự kiểm thử và tìm kiếm nhà cung cấp (UC-12)**
- Rà và bổ sung `docs/ke-hoach-tu-test.md` (chạy trên `mealplatform`, dữ liệu mẫu, quy trình, mục 2).
- "Tìm đúng nguyên văn" (`interpret=false`) chỉ khớp chữ, không lấy thêm kết quả gần nghĩa.
- Trang `/company/suppliers` không còn đặt sẵn Tỉnh/Thành phố, Phường/Xã của công ty (lệch BR-12.2, chưa sửa đặc tả).
- Thêm lọc theo tỉnh khi chưa chọn phường (`provinceId`).

**Xác thực (UC-03)**
- API công khai `/api/public/**`: token sai hoặc hết hạn trả 401 để frontend làm mới token; chỉ tài khoản không còn hoạt động mới xem như khách.
- Phân tích cơ chế cấp token (JWT HS256 15 phút, refresh token SHA-256 lưu ở `refresh_token`, token email ở `account_token`); không có API key hay OAuth authorization server. Vẽ ba sơ đồ sequence bằng Archify trong `.archify/`.

**Thực đơn và đặt món (UC-32, UC-38)**
- Thực đơn nhân viên hiển thị theo tuần Thứ Hai đến Chủ Nhật (sửa BR-32.13, Q-80).
- Thêm trang "Suất đã đặt" của nhân viên (`GET /api/employee/bookings`, `/employee/bookings`; BR-32.14, luồng 1a).
- Admin doanh nghiệp xem nhân viên đã đặt theo từng dòng suất trong chi tiết đơn (`GET /api/company/orders/{id}/registrations`; BR-38.7, luồng 2a). Nhà cung cấp không thấy danh sách này.
- Chuyển `features/menu/week.ts` sang `lib/week.ts` để không vi phạm quy tắc import giữa các feature.

**Email (UC-13, UC-14)**
- Email lời mời, hủy lời mời, chấp nhận, từ chối lời mời gửi thay tổ chức: tên hiển thị "<tổ chức> qua E-Catering", Reply-To là email liên hệ (doanh nghiệp) hoặc email tài khoản nhà cung cấp; địa chỉ người gửi vẫn của nền tảng. Migration V29 (`notification_outbox.sender_name`, `reply_to`).

**Thanh toán (UC-22)**
- Viết `docs/huong-dan-lap-bang-ke-thu-cong.md`: lập bảng kê thủ công và các cơ chế tự động (chu kỳ Ngày lập theo sự kiện, tác vụ nhắc quá hạn mỗi phút).

**Demo chính thức 03/12/2026**
- `docs/huong-dan-demo.md`: hướng dẫn từng bước 5 task, dữ liệu mẫu, hộp thư thật của từng thành viên, chuẩn bị máy trình chiếu.
- `development/demo-data/pretest-demo.sql`: dữ liệu tiền kiểm (email bí danh dấu cộng, đơn và lượt đặt tuần 30/11 đủ trạng thái, lượt đặt 03/12 để chốt đơn tự chạy, thực đơn tuần 07/12 điền sẵn chừa 3 dòng). Đã kiểm trên cơ sở dữ liệu tạm và backend tạm (đã xóa).

**Kết quả kiểm thử gần nhất**: backend 404/404 (trước thay đổi giao diện theo dòng suất), `DeliveryTests` 15/15 sau thay đổi đó; Vitest 153/153; `tsc -b`, ESLint qua. E2E chưa chạy.

## File thay đổi

- `analysis/uc/uc-specs.md` — BR-32.13 sửa, BR-32.14, luồng 1a, 1a.2.1 của UC-32; BR-38.7, luồng 2a của UC-38
- `analysis/scenario.md` — đoạn thực đơn nhân viên theo tuần, ghi chú sửa Q-80
- `design/api.md`, `design/ui/dot-7-dat-mon-giao-nhan.md` — endpoint và giao diện mới của UC-32, UC-38
- `development/backend/...` — `BookingService`, `DeliveryService`, `EmployeeMenuController`, `CompanyOrderController`, `MealRegistrationRepository`, DTO đặt món và đơn hàng; `SecurityConfig`; `SupplierSearchService`, `SupplierRepository`, `PublicSupplierController`; `EmailService`, `OutboxSender`, `NotificationOutbox`, `MailProperties`, `InvitationService`; `V29__outbox_on_behalf.sql`; test `BookingTests`, `DeliveryTests`, `InvitationTests`, `SupplierSearchTests`, `SupplierSemanticSearchTests`
- `development/frontend/...` — `employee-menu-view.tsx`, `my-bookings-view.tsx` (mới), `order-detail.tsx`, `bookings-page.tsx` (mới), `menu-page.tsx`, `router.tsx`, `navigation.ts`, `lib/week.ts` (chuyển), `supplier-search.tsx`, `search-format.ts`, `schema.d.ts` (sửa tay); e2e `employee-menu`, `delivery`, `statements`, `scenario`, `supplier-search`
- `development/demo-data/pretest-demo.sql` (mới), `development/demo-data/README.md`
- `docs/huong-dan-demo.md`, `docs/huong-dan-lap-bang-ke-thu-cong.md`, `docs/ke-hoach-tu-test.md` (mới), `docs/demo-plan.md`, `docs/backlog-loi-nho.md`, `docs/progress.md`, `docs/STATUS.md`
- `.gitignore` — bỏ qua skill Archify cài cục bộ

Ngoài phiên này, working tree còn thay đổi của người dùng chưa commit (định dạng lại `AuthService`, `JwtService`, `AuthController`, chú thích `application.yaml`, `RegistrationService`, `OutboxSender`, giao diện `index.html`, `app-layout.tsx`, `public-shell.tsx`, dữ liệu demo).

## Quyết định mới (nếu có)

- Không tạo ADR. Các thay đổi nghiệp vụ đã ghi thẳng vào đặc tả: BR-32.13 (thực đơn theo tuần, sửa Q-80), BR-32.14, BR-38.7.

## Vấn đề còn mở

- `schema.d.ts` có kiểu sửa tay cho `/api/employee/bookings`, `/api/company/orders/{id}/registrations`, `provinceId`, `packageCode`: chạy `npm run gen:api` sau khi khởi động backend mới.
- E2E chưa chạy cho mọi thay đổi trong phiên (thực đơn theo tuần, Suất đã đặt, danh sách nhân viên theo dòng suất, tìm kiếm).
- BR-12.2 (khu vực mặc định của công ty khi tìm nhà cung cấp) lệch với giao diện hiện tại; cần sửa đặc tả hoặc khôi phục hành vi.
- `AuthService.login`: dòng so mật khẩu giả bị comment (dò được email tồn tại qua thời gian phản hồi, BR-03.6).
- Refresh token: hạn 12 giờ tính lại mỗi lần làm mới (không phải giới hạn tổng của phiên), thời gian rảnh tính từ lần làm mới gần nhất; chú thích trong `application.yaml` chưa đúng.
- Khóa `app.jwt.secret` trong `application-local.yaml` đã bị in ra trong phiên làm việc; nên đổi khóa.
- Tên hiển thị và Reply-To của email gửi thay tổ chức chưa kiểm tra trên Gmail thật.
- Đề xuất chưa làm: nhắc nhà cung cấp lập bảng kê sau mỗi kỳ (nghiệp vụ mới, cần sửa UC-22 trước); Reply-To theo người bấm khi nhà cung cấp có nhiều tài khoản (giai đoạn 2).

## Bước tiếp theo (cho người kế tiếp)

1. Trước demo 03/12: năm thành viên gửi Gmail cho người giữ máy trình chiếu; làm `docs/huong-dan-demo.md` mục 3 (dựng `demo-full.sql`, chạy `pretest-demo.sql`, khởi động), chạy thử từng task.
2. Chạy `npm run gen:api`, `npm run e2e` với Mailpit; chạy lại toàn bộ test backend.
3. Commit các thay đổi theo nhóm (tìm kiếm, xác thực, email, đặt món và đơn hàng, tài liệu demo), push `khai/semantic-search`, mở pull request.
4. Quyết BR-12.2 và xử lý các mục bảo mật còn mở ở trên.
