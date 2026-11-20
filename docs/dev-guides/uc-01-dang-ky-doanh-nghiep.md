# UC-01 Đăng ký tài khoản doanh nghiệp

> Giai đoạn 1, module `account`, mức Must. Cần có trước: 0.2 (bảng token, Phường/Xã), 0.6 (email). Đặc tả: UC-01 trong `analysis/uc/uc-specs.md`; Activity: `design/activity/UC-01-dang-ky-tai-khoan-doanh-nghiep.md`.

## 1. Mục tiêu

Khách tự đăng ký cho công ty của mình; sau khi bấm link kích hoạt trong email, doanh nghiệp được tạo ở trạng thái `ACTIVE`, người đăng ký là Admin đầu tiên, có hồ sơ nhân viên tạm và dùng hệ thống được ngay. Doanh nghiệp không cần quản trị duyệt (BR-01.4).

## 2. Tổng quan

UC chia hai pha cách nhau bởi email:

| Pha | Người dùng làm | Hệ thống làm |
|---|---|---|
| Đăng ký | Khai thông tin công ty và người liên hệ (BR-01.10) | Kiểm tra; lưu bản đăng ký chờ kích hoạt; tạo tài khoản `PENDING_ACTIVATION`; gửi link kích hoạt (24 giờ) |
| Kích hoạt | Bấm link | Kiểm lại mã số thuế trong cùng giao dịch; tạo doanh nghiệp, phòng ban "Chưa phân loại", hồ sơ nhân viên `ADMIN-01`; kích hoạt tài khoản với vai trò Admin |

Điểm mấu chốt (BR-01.8): **bản ghi doanh nghiệp chỉ tạo lúc kích hoạt**. Trong thời gian chờ, thông tin công ty nằm ở bản đăng ký chờ kích hoạt. Bản đăng ký quá 7 ngày chưa kích hoạt tự hủy, mã số thuế và email dùng lại được (luồng 6b).

## 3. Các vấn đề cần giải quyết

1. **Chỗ lưu bản đăng ký chờ kích hoạt.** `company` chưa được tạo, nhưng phải giữ tên pháp lý, mã số thuế, địa chỉ, quy mô.
2. **Mã số thuế: hai lần kiểm.** Lúc đăng ký (ngoại lệ 4.2, 4.4) và lúc kích hoạt (7.2), vì hai người có thể cùng đăng ký một mã số thuế và cùng chờ.
3. **Kiểm định dạng mã số thuế** (BR-01.1): 10 chữ số, hoặc 10 chữ số kèm hậu tố 3 chữ số; lưu dạng chuẩn hóa không dấu cách. Duy nhất theo loại tổ chức, chỉ tính tổ chức đã kích hoạt, không tính doanh nghiệp đang bị khóa (Q-75).
4. **Email duy nhất toàn nền tảng**, kể cả tài khoản bị vô hiệu hóa (BR-01.6); email đang có bản đăng ký chờ cũng coi là đã dùng vì tài khoản `PENDING_ACTIVATION` đã được tạo ở bước 5.
5. **Link kích hoạt:** hết hạn 24 giờ, gửi lại được, gửi lại thì link cũ hết hiệu lực (6a), dùng một lần (7.1).
6. **Che email** trong câu 4.4 (ví dụ `l***@anphat.vn`).
7. **Hủy bản đăng ký quá 7 ngày** (6b).

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Bảng kỹ thuật `pending_registration` (loại tổ chức, mã số thuế chuẩn hóa, dữ liệu khai dạng `jsonb`, tài khoản, thời điểm tạo, trạng thái); dùng chung cho UC-02 |
| 2 | Lúc đăng ký: tra `company` (đã kích hoạt, chưa khóa) và `pending_registration` (đang chờ). Lúc kích hoạt: tra lại `company` trong cùng giao dịch; ràng buộc duy nhất có điều kiện `ux_company_tax_code_active` (0.2) là chốt chặn cuối |
| 3 | Hàm chuẩn hóa: bỏ khoảng trắng và dấu gạch, kiểm biểu thức `^\d{10}(\d{3})?$` |
| 4 | Ràng buộc `ux_user_account_email` trên `lower(email)` (0.2) |
| 5 | Bảng `account_token` (0.2): lưu băm token, mục đích `ACTIVATION`, hạn, `used_at`; gửi lại thì đánh dấu token cũ đã dùng rồi tạo token mới |
| 6 | Hàm `maskEmail`: giữ ký tự đầu của phần trước `@`, thay phần còn lại bằng `***` |
| 7 | Tác vụ hằng ngày (0.7) hủy bản đăng ký quá 7 ngày và xóa tài khoản `PENDING_ACTIVATION` đi kèm |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

Bổ sung `pending_registration` và `account_token` vào `TECH_TABLES` (nếu mục 0.2 chưa làm). Kiểm `company` có đủ cột của BR-01.10: tên pháp lý, mã số thuế, địa chỉ (số nhà, đường), Phường/Xã, quy mô nhân sự. Tỉnh/Thành phố suy ra từ Phường/Xã (`ward.province`).

### Bước 2. API đăng ký `POST /api/public/registrations/company`

DTO theo BR-01.10, kiểm định dạng ở DTO (trường bắt buộc, email, số điện thoại, độ mạnh mật khẩu). Service, theo thứ tự luồng chính bước 4 và các ngoại lệ:

1. Chuẩn hóa mã số thuế; sai định dạng: 400 câu 4.1 "Vui lòng kiểm tra lại các trường được đánh dấu." kèm danh sách trường lỗi.
2. Mã số thuế thuộc doanh nghiệp đã kích hoạt và chưa bị khóa: câu 4.2, kết thúc.
3. Mã số thuế đang có bản đăng ký doanh nghiệp chờ: câu 4.4 với email đã che, trả kèm id bản đăng ký để frontend hiện nút "Gửi lại link".
4. Email đã có tài khoản: câu 4.3 "Email đã được sử dụng."
5. Ghi trong một giao dịch: `user_account` (`PENDING_ACTIVATION`, loại tài khoản doanh nghiệp, mật khẩu băm BCrypt, chưa gắn nhân viên); `pending_registration`; token kích hoạt; thông báo "chỉ email" có link (0.6).
6. Trả câu "Vui lòng kiểm tra email để kích hoạt tài khoản."

### Bước 3. API kích hoạt `POST /api/public/registrations/activate`

Nhận token từ link. Trong một giao dịch:

1. Tìm token theo băm, mục đích `ACTIVATION`; không có, hết hạn, hoặc đã dùng: câu 7.1 "Link kích hoạt không còn hiệu lực."
2. Đọc `pending_registration`; tra lại mã số thuế trong `company`. Đã có doanh nghiệp kích hoạt: hủy bản đăng ký (và tài khoản chờ), câu 7.2.
3. Tạo `company` (`ACTIVE`); `department` "Chưa phân loại"; `employee` mã `ADMIN-01`, phòng ban đó, họ tên và số điện thoại người liên hệ; gắn tài khoản với nhân viên, vai trò `COMPANY_ADMIN`, trạng thái `ACTIVE`.
4. Đánh dấu token đã dùng, bản đăng ký đã kích hoạt.
5. Bắt lỗi vi phạm `ux_company_tax_code_active` (hai bản đăng ký cùng mã kích hoạt cùng lúc): trả câu 7.2.

Frontend chuyển trang đăng nhập với câu "Kích hoạt tài khoản thành công."

### Bước 4. Gửi lại link `POST /api/public/registrations/{id}/resend`

Đánh dấu token kích hoạt cũ là đã dùng, tạo token mới, gửi email tới email đã khai (không nhận email mới từ người gọi, để người lạ không chuyển link về email của mình). Dùng cho nút ở câu 4.4 và luồng 6a, 7.1.

### Bước 5. Tác vụ hủy bản đăng ký quá hạn

Mỗi ngày (khuôn 0.7): bản đăng ký `PENDING` tạo quá 7 ngày thì chuyển hủy, xóa tài khoản `PENDING_ACTIVATION` đi kèm và token. Mã số thuế, email dùng lại được (6b).

### Bước 6. Frontend

- Trang chọn loại đăng ký ("Dành cho công ty", "Nhà cung cấp").
- Biểu mẫu doanh nghiệp: hai nhóm thông tin công ty và người liên hệ; chọn Tỉnh/Thành phố rồi Phường/Xã từ danh mục (BR-01.2, API công khai đọc danh mục Phường/Xã).
- Câu 4.4 hiện kèm nút "Gửi lại link".
- Trang kích hoạt: đọc token từ URL, gọi API, hiện kết quả; lỗi 7.1 hiện nút gửi lại.

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Đăng ký đủ, đúng | Mailpit nhận link; tài khoản `PENDING_ACTIVATION`; chưa có `company` |
| Kích hoạt | Có `company` `ACTIVE`, phòng ban "Chưa phân loại", nhân viên `ADMIN-01`, tài khoản Admin `ACTIVE`; đăng nhập được |
| Mã số thuế `0312 345 678` | Lưu `0312345678` |
| Mã số thuế 9 chữ số | Câu 4.1, trường mã số thuế bị đánh dấu |
| Trùng mã với doanh nghiệp đã kích hoạt | Câu 4.2 |
| Trùng mã với doanh nghiệp đang bị khóa | Đăng ký được (Q-75) |
| Trùng mã với bản đăng ký đang chờ | Câu 4.4, email đã che |
| Email đã dùng (kể cả tài khoản bị vô hiệu hóa) | Câu 4.3 |
| Link quá 24 giờ, link đã dùng, link cũ sau khi gửi lại | Câu 7.1 |
| Hai bản đăng ký cùng mã (tạo trước khi có ràng buộc chờ, hoặc qua thời gian) kích hoạt lần lượt | Bản sau nhận câu 7.2 |
| Bản đăng ký quá 7 ngày | Bị hủy; mã và email đăng ký lại được |

## Ghi chú khi dựng bản tham khảo (19/11/2026)

Backend UC-01 đã làm trong `development/` (nhánh `khai/UC-01-dang-ky-doanh-nghiep`); giao diện chờ xác nhận `design/ui/UC-01-dang-ky-doanh-nghiep.md`.

- Mô hình: `TECH_TABLES` thêm `account_token`, `pending_registration`; `NotificationOutbox` thêm `subject`, `body`, `lastError`, `dedupeKey`. Migration `V4__registration_and_outbox.sql` thêm cả chỉ mục `ux_company_tax_code_active` (doanh nghiệp không `DISABLED`) và `ux_pending_registration_tax_code` (một bản đăng ký chờ cho mỗi mã số thuế).
- Quyết định: mật khẩu 8 đến 72 ký tự có chữ và số (Q-89); số điện thoại 10 chữ số bắt đầu bằng 0 (Q-90); ngoại lệ 7.1 trả 410 (`design/api.md`); câu chung của mọi lỗi kiểm dữ liệu là câu 4.1.
- Chuẩn hóa mã số thuế và số điện thoại trong constructor của `record` `CompanyRegistrationRequest`, nên `@Pattern` kiểm trên giá trị đã chuẩn hóa.
- Email (0.6, phần tối thiểu): `EmailService.enqueue` (bắt buộc trong giao dịch, dựng HTML bằng Thymeleaf lúc ghi, chống trùng bằng `dedupe_key`), `scheduler/OutboxSender` gửi ngoài giao dịch, thử tối đa 5 lần. Chưa làm thông báo trong hệ thống (chuông, cách B của 0.6) vì UC-01 chỉ cần email.
- `activate` dùng `noRollbackFor = BusinessException.class` để việc hủy bản đăng ký ở ngoại lệ 7.2 được ghi. Trường hợp hai bản đăng ký cùng mã kích hoạt đúng cùng lúc trả câu 409 chung (ghi `shortcut` trong mã).
- Hủy bản đăng ký quá 7 ngày: `scheduler/RegistrationCleanupJob` lúc 00:30, xóa bản đăng ký, token, email trong hàng đợi và tài khoản chờ.
- Tiện ích dùng chung `security/SecureTokens` (token ngẫu nhiên, SHA-256), `AuthService` của UC-03 dùng lại.
- Kiểm thử: `RegistrationTests` 11 trường hợp (mục 6 ở trên, gửi email thành công và thử lại khi lỗi với `JavaMailSender` giả, danh mục công khai); toàn bộ backend 33/33.
- Danh mục Phường/Xã: `V5__seed_wards.sql` sinh bằng `python3 design/database/tools/gen_ward_seed.py <file .sql>` từ `design/database/data/vietnam-sap-nhap-phuong-xa.xlsx` (bảng đối chiếu cũ sang mới từ 1/7/2025; lấy cột Tỉnh/TP mới, Phường/Xã mới, Mã phường/xã mới): 3.321 Phường/Xã, 34 Tỉnh/Thành phố; `ward.id` là mã của nhà nước. Chạy với `--stats` để kiểm dữ liệu trước khi sinh. Danh mục đổi thì sinh migration mới, không sửa V5.
- Giao diện (đợt 1, theo `design/ui/UC-01-dang-ky-doanh-nghiep.md`): `/register`, `/register/company`, `/activate`; `features/account/api/registration.ts` (danh mục, đăng ký, kích hoạt, gửi lại link), `company-registration-form.tsx` (zod chuẩn hóa mã số thuế, số điện thoại như backend; lỗi theo trường từ `errors` của ProblemDetail; câu 4.3 dưới ô Email; câu 4.2, 4.4 dưới biểu mẫu, 4.4 có nút gửi lại), `activate-page.tsx` (gọi kích hoạt đúng một lần dù StrictMode, chuyển `/login` kèm câu bước 7). `ApiError` trong `lib/api/client.ts` giữ `errors`, `registrationId`.
- Kiểm thử: Vitest 3 trường hợp biểu mẫu; Playwright `e2e/register-company.spec.ts` 4 kịch bản ở hai cỡ màn hình (đăng ký, kích hoạt, đăng nhập; 4.4; 4.3; 7.1), link kích hoạt đọc từ `notification_outbox` qua `e2e/db.ts` (đặt `E2E_DATABASE_URL`).

## 7. Tài liệu liên quan

- `docs/dev-guides/0-2-co-so-du-lieu.md` (bước 2, 3), `0-6-thong-bao-email.md`, `0-7-tac-vu-theo-lich.md`
- BR-01.1 đến BR-01.10; Q-44, Q-45, Q-60, Q-62, Q-71, Q-75
