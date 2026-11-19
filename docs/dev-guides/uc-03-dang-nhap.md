# UC-03 Đăng nhập

> Giai đoạn 1, module `account`, mức Must. Cần có trước: 0.4 (API xác thực), 0.9 (khung frontend). Đặc tả: `analysis/uc/uc-specs.md` UC-03; Activity: `design/activity/UC-03-dang-nhap.md`.

## 1. Mục tiêu

Người dùng đã có tài khoản đăng nhập bằng email và mật khẩu, vào đúng trang chủ theo vai trò; đăng xuất được ở mọi trang; hết phiên sau 30 phút không thao tác. Mọi câu thông báo đúng đặc tả.

## 2. Tổng quan

Phần lõi (cấp token, làm mới, thu hồi) đã làm ở mục 0.4. UC này hoàn thiện phần nghiệp vụ còn lại:

- các điều kiện không cho đăng nhập (chưa kích hoạt, bị vô hiệu hóa, doanh nghiệp bị khóa, sai quá 5 lần);
- trang đăng nhập, chuyển trang theo vai trò, đăng xuất, hết phiên;
- liên kết "Quên mật khẩu" sang UC-41.

Bốn loại người dùng: Admin doanh nghiệp, Nhân viên, nhà cung cấp, Quản trị nền tảng. Một email chỉ có một tài khoản nên không có bước chọn tổ chức (BR-03.1).

## 3. Các vấn đề cần giải quyết

1. **Thứ tự kiểm tra và câu thông báo.** Đặc tả có năm ngoại lệ (4.1 đến 4.5). Nếu báo "tài khoản bị vô hiệu hóa" trước khi kiểm mật khẩu thì người lạ dò được email nào tồn tại; BR-03.6 cấm điều này.
2. **Khóa tạm sau 5 lần sai liên tiếp** trong 15 phút (BR-03.5): cần lưu số lần sai và thời điểm hết khóa; hai lần sai gửi cùng lúc không được đếm thiếu.
3. **Trang chủ theo vai trò** (luồng chính bước 5).
4. **Hết phiên và đăng xuất** với đúng câu của luồng 5a, 5b.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết |
|---|---|
| 1 | Thứ tự: đang bị khóa tạm? (4.4) rồi đúng mật khẩu? (4.1, chung cho sai email và sai mật khẩu) rồi chưa kích hoạt? (4.2) rồi bị vô hiệu hóa? (4.3) rồi doanh nghiệp bị khóa? (4.5). Chỉ người biết đúng mật khẩu mới thấy các câu 4.2, 4.3, 4.5 |
| 2 | Hai cột trên `user_account`: số lần sai liên tiếp, khóa tới thời điểm. Tăng bằng câu `UPDATE … SET failed = failed + 1` để không đếm thiếu khi đồng thời |
| 3 | Frontend chọn trang theo `role` trả về từ `/api/account/me` |
| 4 | Dùng cơ chế refresh token của 0.4: quá 30 phút không dùng thì làm mới thất bại, frontend chuyển trang với câu 5b |

## 5. Các bước thực hiện

### Bước 1. Dữ liệu

Thêm vào `UserAccount` trong `design/tools/domain_model.py` hai thuộc tính `failedLoginCount : Integer`, `lockedUntil : DateTime` (nguồn BR-03.5, G-03). Sinh lại sơ đồ, chạy kiểm tra, thêm migration.

### Bước 2. Hoàn thiện `POST /api/account/auth/login`

Theo thứ tự ở mục 4:

1. Tìm tài khoản theo `lower(email)`. Không có: trả 401 câu 4.1 "Email hoặc mật khẩu không đúng."
2. `lockedUntil` còn trong tương lai: trả câu 4.4 "Bạn đã nhập sai quá số lần cho phép. Vui lòng thử lại sau 15 phút."
3. Sai mật khẩu: tăng bộ đếm; đạt 5 thì đặt `lockedUntil = now + 15 phút` và đặt lại bộ đếm; trả câu 4.1. Việc tăng bộ đếm phải được ghi kể cả khi trả lỗi (giao dịch riêng hoặc không ném ngoại lệ làm rollback).
4. Đúng mật khẩu: đặt lại bộ đếm về 0.
5. `PENDING_ACTIVATION`: câu 4.2. `DISABLED`: câu 4.3. Tài khoản doanh nghiệp mà doanh nghiệp `DISABLED`: câu 4.5.
6. Cấp token như 0.4.

Mã HTTP: 401 cho 4.1; 403 cho 4.2, 4.3, 4.5; 429 hoặc 403 cho 4.4 (nhóm chọn một và ghi vào `design/api.md`).

### Bước 3. `GET /api/account/me`

Trả: id tài khoản, họ tên, email, loại tài khoản, vai trò, tên tổ chức, `mustUpdateProfile` (true khi mã nhân viên còn là mã tạm `ADMIN-01`, để nhắc cập nhật ở lần đăng nhập đầu, BR-01.9).

### Bước 4. Trang đăng nhập (frontend)

- Biểu mẫu email, mật khẩu (Zod: email đúng định dạng, mật khẩu không trống).
- Gửi `/login`; lỗi thì hiện `detail` của phản hồi dưới biểu mẫu.
- Thành công: lưu access token (0.9), gọi `/me`, chuyển trang:

| Vai trò | Trang chủ (luồng chính bước 5) |
|---|---|
| Admin doanh nghiệp | Trang quản lý doanh nghiệp |
| Nhân viên | Thực đơn (UC-32) |
| Nhà cung cấp | Trang tổng quan của nhà cung cấp |
| Quản trị nền tảng | Trang quản trị (danh sách chờ xác minh, UC-06) |

- Liên kết "Quên mật khẩu" sang trang của UC-41 (luồng 3a).

### Bước 5. Đăng xuất và hết phiên

- Nút "Đăng xuất" trên thanh đầu trang của mọi bố cục: gọi `/logout`, xóa token, chuyển `/login` với câu "Bạn đã đăng xuất." (5a.2).
- Hết phiên: khi làm mới token thất bại (0.9 `onSessionExpired`), chuyển `/login` với câu "Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại." (5b.2).

## 6. Kiểm thử

| Trường hợp | Mong đợi |
|---|---|
| Đúng email, mật khẩu, tài khoản `ACTIVE` | Đăng nhập, `/me` trả đúng vai trò |
| Email không tồn tại; mật khẩu sai | Cùng câu 4.1 |
| Sai 5 lần liên tiếp, lần 6 đúng mật khẩu | Câu 4.4; sau 15 phút (đổi `Clock`) đăng nhập được |
| Tài khoản `PENDING_ACTIVATION`, đúng mật khẩu | Câu 4.2 |
| Tài khoản `DISABLED`, đúng mật khẩu | Câu 4.3 |
| Doanh nghiệp `DISABLED` | Câu 4.5 |
| Đăng xuất rồi làm mới | Bị từ chối |

Điều kiện hoàn thành: các trường hợp trên đạt; bốn vai trò vào đúng trang chủ; quy trình chung ở mục 1.2 của kế hoạch.

## Ghi chú khi dựng bản tham khảo (19/11/2026)

Đã làm UC-03 trong dự án tham khảo `development/` (nhánh `khai/UC-03-dang-nhap`), đối chiếu khi tự triển khai:

- Quyết định: ngoại lệ 4.4 trả 429 (ghi ở `design/api.md`); giá trị cột `account_type` là `COMPANY`, `SUPPLIER`, `PLATFORM_ADMIN`; token chỉ mang `sub`, vai trò và tổ chức đọc lại từ cơ sở dữ liệu ở mỗi yêu cầu (`security/CurrentUserConverter`, `service/account/AccountService.loadActiveUser`).
- Migration `V3__login_lockout.sql`: hai cột khóa đăng nhập, chỉ mục duy nhất `lower(email)`, chỉ mục duy nhất `refresh_token.token_hash`.
- `AuthService.login` dùng `@Transactional(noRollbackFor = BusinessException.class)` để lần sai mật khẩu vẫn được ghi khi ném lỗi; tăng bộ đếm bằng câu `UPDATE` trực tiếp. Email không tồn tại vẫn chạy một lần so BCrypt để thời gian phản hồi như khi có tài khoản (BR-03.6).
- Làm mới token khóa dòng `refresh_token` (`@Lock(PESSIMISTIC_WRITE)`), nên hai yêu cầu làm mới cùng lúc với cùng token thì yêu cầu sau bị từ chối.
- Tài khoản quản trị đầu tiên tạo lúc khởi động từ `app.admin.email`, `app.admin.password` (`config/AdminBootstrap`).
- Frontend: `lib/auth/token.ts` (làm mới một lần cho cả tab, `navigator.locks` giữa các tab), `lib/api/client.ts` (`authFetch`: gặp 401 thì làm mới rồi gửi lại, thất bại thì báo hết phiên), `lib/auth/auth-provider.tsx` (khôi phục phiên khi tải lại trang bằng cookie), `app/routes/require-role.tsx` (chặn trang theo vai trò).
- Kiểm thử: `AuthTests` 11 trường hợp ở mục 6 của hướng dẫn này và của 0.4 (đồng hồ tua được `support/MutableClock`); frontend 6 test cho token, gửi lại, hết phiên, trang chủ theo vai trò, biểu mẫu.
- Chưa làm: `mustUpdateProfile` của `/me` (cần UC-01), dọn token cũ theo lịch (0.4 bước 7, cần 0.7), trang quên mật khẩu (UC-41).

## 7. Tài liệu liên quan

- `docs/dev-guides/0-4-xac-thuc-phan-quyen.md`, `0-9-khung-frontend.md`
- BR-03.1 đến BR-03.10; NFR-01; Q-45, Q-61, Q-64
