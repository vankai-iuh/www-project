# UC-03 Đăng nhập

> Module `account`, giai đoạn 1, mức Must. Mốc mã: commit `8c880b5` ngày 27/11/2026 cộng bản sửa khóa dòng khi đăng nhập trên nhánh `khai/UC-03-khoa-dong-dang-nhap`, thư mục `development/` (trong repo `enterprise-catering-platform` là `backend/`, `frontend/`). UC liên quan: UC-01, UC-02 (tạo tài khoản), UC-04 (vô hiệu hóa, đổi quyền nhân viên), UC-41 (quên và đổi mật khẩu), UC-42 (khóa doanh nghiệp). Nên đọc trước: [0.3 Khuôn mã backend](0-3-khuon-ma-backend.md) (`BusinessException`, `ProblemDetail`), [0.4 Xác thực và phân quyền](0-4-xac-thuc-phan-quyen.md) (JWT, access token, refresh token, cookie HttpOnly), [0.9 Khung frontend](0-9-khung-frontend.md).

## 1. Tổng quan

Đăng nhập là cửa vào của mọi UC khác: mọi chức năng của người đã đăng nhập «include» UC-03. Chức năng giải quyết ba việc. Thứ nhất, xác nhận người đang gõ email và mật khẩu đúng là chủ tài khoản, đồng thời chặn người dò mật khẩu. Thứ hai, cho người dùng giữ phiên làm việc mà không phải nhập lại mật khẩu ở mỗi thao tác, nhưng phiên phải hết khi người dùng ngồi yên quá lâu, khi đăng xuất, hoặc khi quản trị thu hồi quyền. Thứ ba, đưa người dùng tới đúng trang chủ theo vai trò.

Có bốn loại người dùng: Admin doanh nghiệp, Nhân viên, nhà cung cấp và Quản trị nền tảng. Một email chỉ có một tài khoản trên toàn nền tảng (BR-03.1), nên đăng nhập không có bước chọn tổ chức.

Ví dụ: chị Lan, Trưởng phòng HCNS và Admin doanh nghiệp của Công ty TNHH Công nghệ An Phát, mở `/login`, nhập email (vd `lan@anphat.vn`) và mật khẩu. Hệ thống kiểm mật khẩu, cấp phiên và chuyển chị tới `/company`. Nếu chị gõ sai mật khẩu năm lần liên tiếp, lần thứ sáu dù gõ đúng vẫn bị từ chối trong 15 phút. Nếu chị để máy 30 phút không thao tác, lần bấm kế tiếp đưa chị về trang đăng nhập với câu "Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại."

Mã của UC gồm ba phần: API đăng nhập ở backend (`AuthService.login`), cơ chế giữ và kết thúc phiên (làm mới token, đăng xuất, kiểm lại tài khoản ở mỗi yêu cầu), và trang đăng nhập cùng phần chọn trang chủ ở frontend.

## 2. Khái niệm mới

JWT, access token, refresh token, cookie HttpOnly và `SameSite` đã giải thích ở [0.4](0-4-xac-thuc-phan-quyen.md) mục 2 và 4; mục này chỉ trình bày khái niệm lần đầu dùng ở UC-03.

### 2.1. Băm mật khẩu bằng BCrypt (nền tảng)

Cơ sở dữ liệu không lưu mật khẩu gốc mà lưu bản băm (hash): kết quả của một hàm một chiều, từ mật khẩu tính ra được bản băm nhưng từ bản băm không tính ngược ra mật khẩu. BCrypt là hàm băm dành cho mật khẩu, có hai đặc điểm. Mỗi lần băm trộn thêm một chuỗi ngẫu nhiên (salt), nên cùng một mật khẩu băm hai lần ra hai chuỗi khác nhau; vì thế không so bằng `equals` mà gọi `passwordEncoder.matches(raw, hash)`, hàm này đọc salt nằm sẵn trong `hash` rồi băm lại `raw` để so. BCrypt cũng cố ý chạy chậm (khoảng vài chục mili giây), để kẻ lấy được bảng băm không thử được hàng tỷ mật khẩu mỗi giây.

Dùng ở: bean `PasswordEncoder` trong `config/SecurityConfig`, gọi trong `AuthService.login`.

### 2.2. Dò tài khoản và tấn công đo thời gian (mới)

Dò tài khoản là việc kẻ tấn công thử nhiều email để biết email nào đã đăng ký. Nếu hệ thống báo "Email không tồn tại" và "Sai mật khẩu" bằng hai câu khác nhau, kẻ tấn công biết ngay. BR-03.6 yêu cầu dùng chung câu "Email hoặc mật khẩu không đúng." Nhưng câu giống nhau chưa đủ: khi email không tồn tại, nếu mã trả lỗi ngay mà không chạy BCrypt, phản hồi nhanh hơn vài chục mili giây so với email có thật. Đo thời gian phản hồi cũng dò được tài khoản. Cách chặn là vẫn chạy BCrypt một lần với một bản băm giả (`dummyHash`). Trong mã hiện tại dòng gọi này đang được comment lại (xem mục Điểm cần xem lại); khái niệm giữ ở đây để học.

### 2.3. Transaction và rollback (mới)

Transaction (giao dịch) là một nhóm thao tác với cơ sở dữ liệu được ghi cùng nhau hoặc bỏ cùng nhau. Trong Spring, đặt `@Transactional` lên một method public của service thì Spring mở giao dịch trước khi method chạy, ghi (commit) khi method kết thúc bình thường, và hủy mọi thay đổi (rollback) khi method ném một `RuntimeException`.

Ở UC-03, quy tắc mặc định này gây lỗi: lần sai mật khẩu phải được ghi vào bộ đếm, nhưng cùng lúc method phải ném `BusinessException` để trả câu lỗi cho người dùng. Nếu để mặc định, ngoại lệ làm rollback và bộ đếm không bao giờ tăng. `@Transactional(noRollbackFor = BusinessException.class)` bảo Spring vẫn commit khi ngoại lệ là `BusinessException`.

### 2.4. Đọc rồi quyết định khi có yêu cầu đồng thời (mới)

Nhiều đoạn mã theo mẫu đọc dữ liệu, dựa vào đó quyết định, rồi ghi. Khi hai yêu cầu cùng một tài khoản đến cùng lúc mà không có gì bắt chúng xếp hàng, cả hai đọc cùng một trạng thái cũ. Với bộ đếm sai mật khẩu, cả hai đọc được 3 và cùng ghi 4, mất một lần đếm. Với trạng thái khóa, hậu quả nặng hơn: cả hai đọc thấy "chưa khóa" nên cùng được so mật khẩu. Người dò mật khẩu gửi 50 yêu cầu song song thì cả 50 lần thử đều được xét, vượt giới hạn 5 lần của BR-03.5.

Câu `UPDATE ... SET failed_login_count = failed_login_count + 1` (cập nhật nguyên tử) chỉ chữa được việc đếm thiếu; các yêu cầu đã đọc "chưa khóa" vẫn so mật khẩu tiếp. Bản đầu của UC-03 dùng cách này và có đúng lỗi đó; test `AuthTests.concurrentWrongPasswordsStillLockAfterFive` gửi 10 lần sai cùng lúc và thấy cả 10 lần đều được xét. Cách chữa cả hai là khóa dòng ngay lúc đọc (mục 2.5).

### 2.5. Khóa dòng bi quan (nâng cao)

`@Lock(LockModeType.PESSIMISTIC_WRITE)` trên method repository sinh câu `SELECT ... FOR UPDATE`: dòng được khóa tới khi giao dịch kết thúc, yêu cầu khác đọc cùng dòng với khóa này phải chờ. Dùng ở hai chỗ của UC-03: `UserAccountRepository.findByEmailForLogin`, để các lần đăng nhập cùng một tài khoản xếp hàng và lần sau thấy bộ đếm, mốc khóa do lần trước ghi; `RefreshTokenRepository.findByTokenHash`, để hai yêu cầu làm mới cùng một refresh token không cùng thành công. Cái giá là yêu cầu sau phải chờ yêu cầu trước so BCrypt xong (khoảng 60 ms); chỉ các yêu cầu của cùng một tài khoản chờ nhau, tài khoản khác không bị ảnh hưởng.

### 2.6. React Context (mới, frontend)

Context là cách React chia sẻ một giá trị cho mọi component bên dưới mà không phải truyền qua từng tầng props. `AuthProvider` bọc toàn bộ ứng dụng và đặt vào context đối tượng phiên (`status`, `user`, `login`, `logout`); component nào cần thì gọi `useSession()`.

## 3. Bản đồ mã

| Tầng | File | Thành phần chính | Trách nhiệm | Được gọi bởi |
|---|---|---|---|---|
| Migration | `backend/src/main/resources/db/migration/V3__login_lockout.sql` | cột `failed_login_count`, `locked_until`; chỉ mục `lower(email)`, `token_hash` | Lưu bộ đếm sai mật khẩu; một email một tài khoản | Flyway lúc khởi động |
| Migration | `.../V23__refresh_token_rotation_grace.sql` | cột `replaced_by_id` | Nối token cũ với token thay nó khi xoay vòng | Flyway |
| Entity | `entity/account/UserAccount` và ba lớp con | `roles()`, `organizationDisabled()` | Tài khoản, vai trò, trạng thái tổ chức | Service, converter |
| Entity | `entity/account/RefreshToken` | `tokenHash`, `expiresAt`, `lastUsedAt`, `revokedAt`, `replacedBy` | Một phiên đăng nhập phía server | `AuthService` |
| Repository | `repository/account/UserAccountRepository` | `findByEmailForLogin` (khóa dòng), `findWithOrganization`, `resetFailedLogins` | Truy vấn tài khoản; `resetFailedLogins` dùng khi đổi mật khẩu (UC-41) | `AuthService`, `AccountService` |
| Repository | `repository/account/RefreshTokenRepository` | `findByTokenHash` (khóa dòng) | Tìm phiên theo bản băm | `AuthService` |
| Bảo mật | `security/JwtService` | `issueAccessToken` | Ký access token 15 phút | `AuthService.issue` |
| Bảo mật | `security/SecureTokens` | `newToken`, `sha256` | Sinh refresh token ngẫu nhiên và băm | `AuthService` |
| Bảo mật | `security/CurrentUserConverter`, `security/CurrentUser` | `convert` | Đọc lại tài khoản ở mỗi yêu cầu có token | Spring Security |
| Cấu hình | `config/SecurityConfig`, `config/JwtProperties` | `api(...)`, `jwtEncoder`, `passwordEncoder` | Đường dẫn công khai, phân quyền theo vai trò, khóa ký | Spring lúc khởi động |
| Service | `service/account/AuthService` | `login`, `refresh`, `logout`, `issue` | Toàn bộ quy tắc BR-03.3 đến BR-03.10 | `AuthController` |
| Service | `service/account/AccountService` | `loadActiveUser`, `canUse`, `me` | Kiểm tài khoản còn dùng được | Converter, `AccountController` |
| Controller | `controller/account/AuthController` | `login`, `refresh`, `logout`, `cookie` | Nhận HTTP, đặt và xóa cookie | Frontend |
| Controller | `controller/account/AccountController` | `me` | Trả họ tên, vai trò, tổ chức | `AuthProvider` |
| DTO | `dto/account/LoginRequest`, `TokenResponse`, `MeResponse` | | Dữ liệu vào và ra của API | Controller |
| Hàm gọi API | `frontend/src/lib/api/client.ts` | `authFetch`, `api`, `ApiError` | Gắn token, gặp 401 thì làm mới rồi gửi lại | Mọi hàm gọi API |
| Phiên | `frontend/src/lib/auth/token.ts` | `refreshAccessToken` | Giữ access token trong bộ nhớ; một lần làm mới dùng chung | `authFetch`, `AuthProvider` |
| Phiên | `frontend/src/lib/auth/auth-provider.tsx`, `session.ts`, `session-expired.ts` | `AuthProvider`, `useSession`, `homePath` | Trạng thái phiên, đăng nhập, đăng xuất, trang chủ theo vai trò | Toàn ứng dụng |
| Component | `frontend/src/features/account/components/login-form.tsx` | `LoginForm` | Biểu mẫu, kiểm dữ liệu bằng Zod, hiện câu lỗi | `LoginPage` |
| Route | `frontend/src/app/routes/public/login-page.tsx`, `require-role.tsx`, `root-redirect.tsx`, `app-layout.tsx` | | Trang `/login`, chặn trang theo vai trò, nút "Đăng xuất" | `app/router.tsx` |
| Test | `backend/src/test/java/www/n14/account/AuthTests`; `frontend/src/lib/auth/token.test.ts`; `login-form.test.tsx`; `frontend/e2e/login.spec.ts` | | Kiểm các tình huống ở mục 6 | Maven, Vitest, Playwright |

Đường dẫn backend viết tắt từ `backend/src/main/java/www/n14/`.

## 4. Luồng xử lý

### 4.1. Luồng chính: đăng nhập thành công

```mermaid
sequenceDiagram
    actor U as Người dùng
    participant F as LoginForm / AuthProvider
    participant C as AuthController
    participant S as AuthService
    participant DB as PostgreSQL
    U->>F: Nhập email, mật khẩu, bấm Đăng nhập
    F->>F: Zod kiểm trống, định dạng email
    F->>C: POST /api/account/auth/login
    C->>S: login(email, password)
    S->>DB: findByEmailForLogin (lower(email), FOR UPDATE)
    S->>S: kiểm khóa tạm, BCrypt matches, trạng thái
    S->>DB: INSERT refresh_token (bản băm)
    S-->>C: Tokens(accessToken, refreshToken gốc)
    C-->>F: 200 {accessToken} + Set-Cookie refresh_token
    F->>C: GET /api/account/me (Bearer accessToken)
    C-->>F: MeResponse (roles, organizationName)
    F->>U: Chuyển tới homePath(roles)
```

Bước 1, kiểm dữ liệu ở trình duyệt. Người dùng bấm "Đăng nhập", `form.handleSubmit` của React Hook Form chạy schema Zod trong `login-form.tsx`: email không trống và đúng định dạng, mật khẩu không trống. Sai thì hiện câu dưới ô và không gửi gì. Bước này tồn tại để phản hồi ngay mà không tốn một lượt gọi mạng; backend vẫn kiểm lại bằng `@NotBlank` trên `LoginRequest` vì không tin dữ liệu từ trình duyệt.

Bước 2, gửi yêu cầu. `LoginPage` gọi `session.login(email, password)` của `AuthProvider`, hàm này gọi `api.POST("/api/account/auth/login")`. Đường dẫn `/api/account/auth/**` nằm trong danh sách `permitAll` của `SecurityConfig.api`, nên Spring Security không đòi token.

Bước 3, controller. `AuthController.login` nhận `LoginRequest`; `@Valid` chạy các ràng buộc `@NotBlank`, sai thì `GlobalExceptionHandler` trả 400. Hợp lệ thì gọi `AuthService.login`.

Bước 4, kiểm theo thứ tự trong `AuthService.login` (giải thích chi tiết ở mục 5.1). Toàn bộ chạy trong một giao dịch có `noRollbackFor = BusinessException.class`. Thứ tự: tìm tài khoản theo email không phân biệt hoa thường và khóa dòng tài khoản tới hết giao dịch (mục 5.2); đang trong thời gian khóa tạm thì trả 429; sai mật khẩu thì tăng bộ đếm và trả 401; đúng mật khẩu thì đặt lại bộ đếm, rồi kiểm chưa kích hoạt, bị vô hiệu hóa, tổ chức bị khóa (đều 403).

Bước 5, cấp token. `AuthService.issue` sinh 32 byte ngẫu nhiên (`SecureTokens.newToken`), lưu SHA-256 của chuỗi này vào bảng `refresh_token` với `lastUsedAt = now` và `expiresAt = now + 12 giờ`, rồi gọi `JwtService.issueAccessToken` để ký access token chỉ chứa `sub` là id tài khoản, hạn 15 phút. Kết quả là record `Tokens` gồm access token và refresh token gốc.

Bước 6, trả về. `AuthController.withCookie` đặt refresh token vào cookie `refresh_token` (HttpOnly, `SameSite=Strict`, đường dẫn `/api/account/auth`), access token nằm trong thân phản hồi `TokenResponse`. Giao dịch commit khi method service kết thúc.

Bước 7, lấy thông tin người dùng. `AuthProvider.login` lưu access token vào biến trong bộ nhớ (`setAccessToken`), gọi `GET /api/account/me` để lấy `roles`, `fullName`, `organizationName`. Frontend không tự giải mã JWT vì token không chứa vai trò (BR-03.8, mục 4.2).

Bước 8, chuyển trang. `LoginPage` gọi `navigate(homePath(me.roles))`. `homePath` trong `session.ts` duyệt bảng `HOME` theo thứ tự `PLATFORM_ADMIN`, `SUPPLIER_ADMIN`, `COMPANY_ADMIN`, `EMPLOYEE`; Admin doanh nghiệp có cả `COMPANY_ADMIN` và `EMPLOYEE` nên phải xét `COMPANY_ADMIN` trước để vào `/company` thay vì `/employee/menu`.

### 4.2. Mỗi yêu cầu sau khi đăng nhập

Mọi hàm gọi API đi qua `authFetch`, hàm này gắn header `Authorization: Bearer <access token>`. Phía server, bộ lọc resource server của Spring Security kiểm chữ ký HS256 và hạn của JWT bằng `JwtDecoder`, rồi gọi `CurrentUserConverter.convert`. Converter đọc lại tài khoản bằng `AccountService.loadActiveUser`, một truy vấn `findWithOrganization` nạp kèm doanh nghiệp hoặc nhà cung cấp. Tài khoản không `ACTIVE` hoặc tổ chức bị khóa thì ném `DisabledException` và yêu cầu nhận 401, dù token còn hạn. Hợp lệ thì tạo `CurrentUser` (id tài khoản, vai trò, `companyId` hoặc `supplierId`) và gán quyền `ROLE_...`.

Bước này là chỗ đáp ứng BR-03.2 và BR-03.8: vai trò và tổ chức lấy từ cơ sở dữ liệu ở từng yêu cầu, nên hạ quyền Admin (UC-04), vô hiệu hóa tài khoản hay khóa doanh nghiệp (UC-42) có hiệu lực ngay ở yêu cầu kế tiếp. Service dùng `CurrentUser.get().companyId()` để lọc dữ liệu theo tenant ([0.5](0-5-tach-du-lieu-tenant.md)).

### 4.3. Làm mới token và hết phiên (luồng 5b)

Access token hết hạn sau 15 phút, API trả 401. `authFetch` thấy 401 ở một API không thuộc `/api/account/auth/` thì gọi `refreshAccessToken`. Trình duyệt tự gửi cookie `refresh_token` kèm `POST /api/account/auth/refresh`. `AuthService.refresh` băm cookie, tìm dòng `refresh_token` có khóa dòng, và chấp nhận khi đủ bốn điều kiện: chưa thu hồi (hoặc vừa xoay vòng trong 10 giây, mục 5.4), chưa quá hạn 12 giờ, `lastUsedAt` chưa cách hiện tại quá 30 phút, tài khoản còn dùng được (`AccountService.canUse`). Đạt thì `issue` tạo token mới, đánh dấu token cũ `revokedAt` và `replacedBy` (xoay vòng), trả access token mới; `authFetch` gửi lại yêu cầu ban đầu.

Không đạt thì trả 401 với câu "Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại."; `authFetch` gọi `emitSessionExpired`, `AuthProvider` đang nghe qua `onSessionExpired` nên gọi `endSession` với câu 5b.2, trạng thái chuyển `anonymous`, `RequireRole` đưa người dùng về `/login` và trang hiện câu thông báo.

### 4.4. Đăng xuất (luồng 5a)

Nút "Đăng xuất" ở `app-layout.tsx` gọi `logout` của `AuthProvider`. Hàm này gọi `POST /api/account/auth/logout`; `AuthService.logout` đặt `revokedAt` cho refresh token trong cookie, controller trả 204 kèm cookie rỗng `Max-Age=0` để trình duyệt xóa cookie. Frontend xóa access token trong bộ nhớ, đặt câu "Bạn đã đăng xuất." và chuyển về `/login`. Lỗi mạng khi gọi `/logout` bị bỏ qua (`.catch(() => undefined)`) để người dùng vẫn ra được khỏi phiên trên giao diện.

### 4.5. Tải lại trang

Access token chỉ nằm trong biến JavaScript nên mất khi tải lại trang. `AuthProvider` lúc khởi động gọi `refreshAccessToken`; cookie còn hợp lệ thì có access token mới, gọi tiếp `/me` và trạng thái thành `authenticated`. Trong lúc chờ, `RequireRole` và `RootRedirect` hiện "Đang tải…" thay vì đá người dùng về trang đăng nhập.

## 5. Đoạn code then chốt

### 5.1. Thứ tự kiểm tra trong AuthService.login

```java
@Transactional(noRollbackFor = BusinessException.class)
public Tokens login(String email, String password) {
    Instant now = Instant.now(clock);
    UserAccount account = accounts.findByEmailForLogin(email.strip()).orElse(null);   // khóa dòng, mục 5.2
    if (account == null) {
        // passwordEncoder.matches(password, dummyHash);        // đang tắt, xem Điểm cần xem lại
        throw new BusinessException(HttpStatus.UNAUTHORIZED, WRONG_CREDENTIALS);
    }
    if (account.getLockedUntil() != null && account.getLockedUntil().isAfter(now)) {
        throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS, LOCKED);
    }
    if (account.getPasswordHash() == null || !passwordEncoder.matches(password, account.getPasswordHash())) {
        // tăng bộ đếm, mục 5.2
        throw new BusinessException(HttpStatus.UNAUTHORIZED, WRONG_CREDENTIALS);
    }
    // ... đặt lại bộ đếm nếu cần
    if (account.getStatus() == AccountStatus.PENDING_ACTIVATION) { /* 403 NOT_ACTIVATED, kèm registrationId */ }
    if (account.getStatus() == AccountStatus.DISABLED) { /* 403 DISABLED */ }
    if (account.organizationDisabled()) { /* 403 ORG_LOCKED */ }
    return issue(account, now);
}
```

Mục đích: quyết định người gọi có được cấp phiên không, và nếu không thì trả câu nào trong năm ngoại lệ 4.1 đến 4.5.

Thứ tự là điểm mấu chốt. Các câu 4.2, 4.3, 4.5 đặt sau bước kiểm mật khẩu, nên chỉ người biết đúng mật khẩu mới thấy "tài khoản chưa kích hoạt" hay "bị vô hiệu hóa". Nếu đảo lại, người lạ gõ bừa mật khẩu cũng biết được email đó có tài khoản và đang ở trạng thái nào, trái BR-03.6. Kiểm khóa tạm đặt trước mật khẩu vì BR-03.5 yêu cầu từ chối cả khi mật khẩu đúng.

Cú pháp và API đáng chú ý: `Instant.now(clock)` lấy giờ từ bean `Clock` thay vì `Instant.now()`, để test thay bằng `MutableClock` và tua giờ (mục 6). `email.strip()` bỏ khoảng trắng hai đầu; truy vấn `findByEmailForLogin` so `lower(u.email) = lower(:email)` nên "LAN@anphat.vn" vẫn khớp, và câu này dùng đúng chỉ mục `ux_user_account_email` tạo ở V3. Hằng số câu thông báo (`WRONG_CREDENTIALS`, `LOCKED`…) chép nguyên văn đặc tả và để mức `static final` cùng gói, để test và các service khác dùng lại mà không gõ lại chuỗi.

Với tài khoản chưa kích hoạt, ngoại lệ mang thêm `registrationId` trong `properties`; `GlobalExceptionHandler.business` chép các thuộc tính này vào `ProblemDetail`, frontend đọc để hiện nút gửi lại email kích hoạt (UC-01 luồng 6a). Vì chỉ trả khi đã đúng mật khẩu nên không làm lộ email.

### 5.2. Bộ đếm sai mật khẩu

```java
// UserAccountRepository
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select u from UserAccount u where lower(u.email) = lower(:email)")
Optional<UserAccount> findByEmailForLogin(String email);

// AuthService.login, nhánh sai mật khẩu
account.setFailedLoginCount(account.getFailedLoginCount() + 1);
if (account.getFailedLoginCount() >= MAX_FAILED) {
    account.setFailedLoginCount(0);
    account.setLockedUntil(now.plus(LOCK_DURATION));
}
throw new BusinessException(HttpStatus.UNAUTHORIZED, WRONG_CREDENTIALS);

// AuthService.login, sau khi đúng mật khẩu
account.setFailedLoginCount(0);
account.setLockedUntil(null);
```

Mục đích: đếm số lần sai liên tiếp, đủ 5 lần thì khóa 15 phút (BR-03.5).

Thực thi: `findByEmailForLogin` sinh `SELECT ... FOR UPDATE`, khóa dòng tài khoản tới hết giao dịch (mục 2.5). Yêu cầu thứ hai của cùng email chờ ở câu này cho tới khi yêu cầu thứ nhất commit, rồi đọc được bộ đếm và `locked_until` mới. Vì dòng đã khóa, chỉ cần sửa trường của entity; JPA tự sinh câu `UPDATE` khi commit (dirty checking). Đạt 5 lần thì bộ đếm về 0 và `locked_until = now + 15 phút`; hết khóa, người dùng có lại đủ 5 lần thử. Đăng nhập đúng thì đặt lại cả hai trường, nên các lần sai phải liên tiếp mới bị khóa.

Phương án đã bỏ: đọc không khóa rồi tăng bộ đếm bằng câu `UPDATE` nguyên tử. Cách này không đếm thiếu nhưng để lọt các lần thử song song (mục 2.4).

Vì sao ném lỗi mà bộ đếm vẫn được ghi: nhờ `noRollbackFor = BusinessException.class` trên `login` (mục 2.3). Đây là bẫy dễ gặp nhất của UC: thiếu tham số này thì mọi test về khóa tạm đều hỏng mà mã trông vẫn đúng.

### 5.3. Đọc lại người dùng ở mỗi yêu cầu

```java
@Override
public AbstractAuthenticationToken convert(Jwt jwt) {
    CurrentUser user = accounts.loadActiveUser(Long.parseLong(jwt.getSubject()))
            .orElseThrow(() -> new DisabledException("Account is not active"));
    var authorities = user.roles().stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r)).toList();
    return UsernamePasswordAuthenticationToken.authenticated(user, jwt, authorities);
}
```

Mục đích: biến một JWT đã kiểm chữ ký thành người dùng hiện tại của yêu cầu, với vai trò lấy từ cơ sở dữ liệu.

`CurrentUserConverter` hiện thực `Converter<Jwt, AbstractAuthenticationToken>` của Spring; `SecurityConfig` gắn nó bằng `jwt(j -> j.jwtAuthenticationConverter(currentUser))`. Spring gọi `convert` sau khi `JwtDecoder` đã kiểm chữ ký và hạn, nên converter chỉ lo phần nghiệp vụ. `loadActiveUser` trả `Optional` rỗng khi tài khoản không dùng được (`AccountService.canUse`: `ACTIVE` và tổ chức không bị khóa); `orElseThrow` ném `DisabledException`, một lỗi xác thực của Spring Security, nên kết quả là 401. Tiền tố `ROLE_` là quy ước của Spring: `hasRole("PLATFORM_ADMIN")` trong `SecurityConfig` thực chất so với quyền `ROLE_PLATFORM_ADMIN`.

Phương án không chọn: đưa vai trò vào JWT và tin token. Cách đó tiết kiệm một truy vấn, nhưng JWT đã ký thì không sửa hay thu hồi được, nên Admin bị hạ quyền vẫn giữ quyền tới khi token hết hạn, trái BR-03.8. Một truy vấn theo khóa chính mỗi yêu cầu là cái giá chấp nhận được.

### 5.4. Làm mới có xoay vòng và thời gian ân hạn

```java
@Transactional(noRollbackFor = BusinessException.class)
public Tokens refresh(String rawRefreshToken) {
    Instant now = Instant.now(clock);
    RefreshToken token = rawRefreshToken == null ? null
            : refreshTokens.findByTokenHash(SecureTokens.sha256(rawRefreshToken)).orElse(null);
    boolean usable = token != null
            && (token.getRevokedAt() == null || recentlyRotated(token, now))
            && token.getExpiresAt().isAfter(now)
            && !token.getLastUsedAt().plus(Duration.ofMinutes(jwt.refreshIdleMinutes())).isBefore(now)
            && AccountService.canUse(token.getUserAccount());
    if (!usable) {
        throw new BusinessException(HttpStatus.UNAUTHORIZED, SESSION_EXPIRED);
    }
    return issue(token.getUserAccount(), now, token);
}
```

Mục đích: đổi refresh token cũ lấy cặp token mới, hoặc kết thúc phiên.

Cơ sở dữ liệu chỉ giữ SHA-256 của refresh token, nên phải băm cookie rồi mới tìm; người đọc được bảng `refresh_token` cũng không dùng được các bản băm để đăng nhập. `findByTokenHash` khóa dòng (mục 2.5): hai tab cùng làm mới bằng một cookie thì tab sau chờ, rồi thấy token đã bị thu hồi.

Biểu thức `usable` dùng `&&` ngắn mạch: `token != null` đứng đầu để các điều kiện sau không gặp `NullPointerException`. Bốn hằng thời gian đọc từ `JwtProperties` (`application.yaml`: `access-token-minutes: 15`, `refresh-idle-minutes: 30`, `refresh-max-hours: 12`).

Xoay vòng nghĩa là mỗi lần làm mới, token cũ bị thu hồi và một token mới được cấp. Kẻ đánh cắp một refresh token cũ không dùng lại được. Nhưng xoay vòng nghiêm ngặt gây lỗi khi người dùng tải lại trang đúng lúc yêu cầu làm mới đang chạy: server đã thu hồi token cũ, trình duyệt chưa kịp nhận cookie mới. `recentlyRotated` cho dùng lại token cũ trong 10 giây (`ROTATION_GRACE`) nếu nó bị thay do xoay vòng (`replacedBy` khác null) và token cuối cùng của chuỗi chưa bị thu hồi. Đăng xuất, đổi mật khẩu hay khóa tài khoản đặt `revokedAt` mà không đặt `replacedBy`, nên trường hợp đó không có thời gian ân hạn.

### 5.5. Làm mới một lần cho nhiều yêu cầu ở frontend

```ts
// lib/auth/token.ts
export function refreshAccessToken(): Promise<boolean> {
  if (!refreshing) {
    const run = () => callRefresh().catch(() => false);
    const locked = typeof navigator !== "undefined" && navigator.locks
      ? navigator.locks.request("refresh-token", run)
      : run();
    refreshing = locked.finally(() => {
      refreshing = null;
    });
  }
  return refreshing;
}

// lib/api/client.ts, trong authFetch
const res = await send(request);
if (res.status !== 401 || new URL(request.url).pathname.startsWith(AUTH_PATH)) return res;
if (await refreshAccessToken()) return send(retry);
emitSessionExpired();
return res;
```

Mục đích: khi access token hết hạn, một trang thường gửi nhiều yêu cầu cùng lúc và cùng nhận 401. Nếu mỗi yêu cầu tự làm mới, yêu cầu làm mới thứ hai dùng cookie đã bị xoay vòng và có thể bị từ chối.

Kỹ thuật: biến `refreshing` giữ một Promise đang chạy; yêu cầu đến sau nhận lại đúng Promise đó thay vì tạo lần làm mới mới. `finally` xóa biến khi xong để lần hết hạn sau làm mới lại được. Giữa các tab của cùng trình duyệt, `navigator.locks.request` xếp hàng các lần làm mới theo tên khóa `"refresh-token"`. `request.clone()` được gọi trước khi gửi vì thân của một `Request` chỉ đọc được một lần. Điều kiện `startsWith(AUTH_PATH)` chặn vòng lặp: chính `/refresh` hay `/login` trả 401 thì không làm mới nữa.

## 6. Tình huống và kiểm thử

| Tình huống | Nguồn | Nơi xử lý | Kết quả | Test |
|---|---|---|---|---|
| Đúng email (khác hoa thường), đúng mật khẩu, `ACTIVE` | Luồng chính | `AuthService.login`, `issue` | 200, cookie HttpOnly `SameSite=Strict`; `/me` trả `COMPANY_ADMIN`, `EMPLOYEE` | `AuthTests.loginIssuesAccessTokenAndHttpOnlyCookieThenMeReturnsRoles` |
| Bỏ trống email hoặc mật khẩu | Kiểm dữ liệu | `LoginForm` (Zod); `LoginRequest` (`@NotBlank`) | "Vui lòng nhập email.", "Vui lòng nhập mật khẩu.", không gửi | `login-form.test.tsx` "bỏ trống thì báo thiếu email và mật khẩu, không gửi"; `login.spec.ts` "bỏ trống thì báo ngay tại trình duyệt" |
| Email không tồn tại; sai mật khẩu | 4.1, BR-03.6 | `AuthService.login` | 401 cùng câu "Email hoặc mật khẩu không đúng." | `AuthTests.unknownEmailAndWrongPasswordGiveTheSameMessage` |
| Sai 5 lần liên tiếp, lần 6 đúng mật khẩu; sau 15 phút | 4.4, BR-03.5 | `AuthService.login`, `UserAccountRepository` | 429; sau 15 phút 1 giây đăng nhập được, bộ đếm về 0 | `AuthTests.fiveWrongPasswordsLockFor15MinutesEvenWithCorrectPassword` |
| Sai 4 lần, đúng, rồi sai tiếp | BR-03.5 (liên tiếp) | nhánh đặt lại bộ đếm | Không bị khóa | `AuthTests.correctPasswordResetsCounterSoFailuresMustBeConsecutive` |
| Chưa kích hoạt; bị vô hiệu hóa; doanh nghiệp bị khóa | 4.2, 4.3, 4.5 | `AuthService.login` | 403 với từng câu của đặc tả | `AuthTests.pendingDisabledAndLockedCompanyAreRejectedWithTheirMessages` |
| Chưa kích hoạt, hiện nút gửi lại link | UC-01 luồng 6a | `LoginForm`, `ResendActivationButton` | Nút gửi lại, đếm ngược khi gửi quá sớm | `login-form.test.tsx` "chưa kích hoạt: hiện nút gửi lại link…"; chưa có ca Playwright |
| Backend trả lỗi bất kỳ | 4.1 đến 4.5 | `LoginForm` | Hiện đúng `detail` của backend | `login-form.test.tsx` "backend từ chối thì hiện đúng câu thông báo của backend" |
| Làm mới; dùng lại token cũ | 0.4, xoay vòng | `AuthService.refresh` | Token mới; token cũ bị từ chối | `AuthTests.refreshRotatesTokenAndOldTokenIsRejected` |
| Dùng lại token vừa xoay vòng trong 10 giây; sau khi đăng xuất | V23 | `recentlyRotated` | Được trong 10 giây; đã đăng xuất thì bị từ chối | `AuthTests.justRotatedTokenWorksAgainWithin10SecondsUnlessTheSessionWasLoggedOut` |
| Đăng xuất rồi làm mới | 5a, BR-03.10 | `AuthService.logout` | 401; cookie bị xóa | `AuthTests.logoutRevokesRefreshTokenAndClearsCookie`; `login.spec.ts` "sai mật khẩu, rồi đăng nhập đúng, tải lại vẫn giữ phiên, đăng xuất" |
| Quá 30 phút không làm mới | 5b, BR-03.8 | `AuthService.refresh` | 401 "Phiên làm việc đã hết hạn…" | `AuthTests.idleOver30MinutesEndsSession` |
| Làm mới thất bại ở frontend | 5b | `authFetch`, `emitSessionExpired` | Về `/login` với câu 5b.2 | `token.test.ts` "làm mới thất bại thì báo hết phiên (UC-03 5b)" |
| Nhiều yêu cầu cùng gặp 401 | Đồng thời | `refreshAccessToken` | Chỉ một lần gọi `/refresh` | `token.test.ts` "nhiều yêu cầu cùng làm mới thì chỉ gọi /refresh một lần", "gặp 401 thì làm mới rồi gửi lại với token mới" |
| Vô hiệu hóa tài khoản hoặc khóa doanh nghiệp khi token còn hạn | BR-03.8, Q-64 | `CurrentUserConverter` | Yêu cầu kế tiếp nhận 401 | `AuthTests.disablingAccountOrLockingCompanyTakesEffectOnNextRequest` |
| Hạ quyền Admin doanh nghiệp | BR-03.8 | `CurrentUserConverter` | API của Admin trả 403 | `AuthTests.demotedAdminLosesAdminRoleOnNextRequest` |
| Admin doanh nghiệp gọi API quản trị | BR-03.2 | `SecurityConfig.api` | 403 | `AuthTests.platformAdminCanUseAdminApiButCompanyAdminCannot` |
| Trang chủ theo vai trò | Bước 5 | `homePath` | Admin doanh nghiệp vào `/company` | `token.test.ts` "trang chủ theo vai trò; Admin doanh nghiệp vào trang quản lý dù có cả EMPLOYEE" |
| Chưa đăng nhập mở `/admin` | BR-03.2 | `RequireRole` | Về `/login` | `login.spec.ts` "chưa đăng nhập mở trang quản trị thì về trang đăng nhập" |
| Tải lại trang khi phiên còn hiệu lực | Thiết kế giao diện mục 2 | `AuthProvider` | Giữ đăng nhập | `login.spec.ts` (cùng ca đăng xuất ở trên) |
| Bấm "Quên mật khẩu" | 3a | `LoginPage` | Sang `/forgot-password` | `login.spec.ts` "liên kết Quên mật khẩu chuyển sang trang của UC-41" |
| 10 lần sai mật khẩu gửi cùng lúc | Đồng thời, BR-03.5 | `UserAccountRepository.findByEmailForLogin` (khóa dòng) | Đúng 5 lần 401, 5 lần 429, `locked_until` được đặt | `AuthTests.concurrentWrongPasswordsStillLockAfterFive` |
| Mất kết nối cơ sở dữ liệu khi đăng nhập | Lỗi hạ tầng | không có bộ xử lý riêng trong `GlobalExceptionHandler` | Giao dịch không mở được hoặc bị rollback; dự kiến trả 500 theo xử lý lỗi mặc định của Spring Boot (chưa kiểm chứng) | Chưa có test |

## 7. Tự dựng lại

Các bước theo thứ tự dựng, giả định đã có khung của 0.1 đến 0.4 và 0.9 (bảng `user_account`, `refresh_token`, `SecurityConfig` cơ bản, `AuthProvider` rỗng).

### Bước 1. Migration bộ đếm sai mật khẩu

- Mục đích: có chỗ lưu số lần sai và thời điểm hết khóa.
- File: tạo `db/migration/V3__login_lockout.sql`; sửa `entity/account/UserAccount`.
- Làm: thêm cột `failed_login_count integer not null default 0`, `locked_until timestamptz`; chỉ mục duy nhất `lower(email)`; chỉ mục duy nhất `refresh_token(token_hash)`. Thêm hai trường tương ứng vào entity. Thêm hai thuộc tính vào `UserAccount` trong `design/tools/domain_model.py` và sinh lại sơ đồ theo quy trình ở [0.2](0-2-co-so-du-lieu.md).
- Vì sao: chỉ mục `lower(email)` vừa bảo đảm BR-03.1 ở mức cơ sở dữ liệu, vừa giúp truy vấn `findByEmailForLogin` không quét cả bảng.
- Kiểm tra: khởi động backend, `psql` chạy `\d user_account` thấy hai cột mới.

### Bước 2. Truy vấn trong UserAccountRepository

- Mục đích: tìm tài khoản theo email và khóa dòng để các lần đăng nhập cùng tài khoản xếp hàng.
- File: `repository/account/UserAccountRepository`.
- Làm: `findByEmailForLogin` với `lower(u.email) = lower(:email)` và `@Lock(LockModeType.PESSIMISTIC_WRITE)`.
- Vì sao: mục 2.4 và 5.2. Bẫy đã gặp: bản đầu đọc không khóa và tăng bộ đếm bằng câu `UPDATE` nguyên tử; test đồng thời cho thấy 10 lần thử song song đều được xét.
- Kiểm tra: biên dịch được (`./mvnw compile`).

### Bước 3. AuthService.login

- Mục đích: hiện thực đủ năm ngoại lệ theo đúng thứ tự.
- File: `service/account/AuthService`.
- Làm: khai báo hằng câu thông báo chép từ đặc tả; `MAX_FAILED = 5`, `LOCK_DURATION = 15 phút`; viết `login` theo mục 5.1 và 5.2; thêm `dummyHash` khởi tạo trong method `@PostConstruct` (lời gọi so với `dummyHash` hiện đang được comment lại); đặt `@Transactional(noRollbackFor = BusinessException.class)`.
- Vì sao: thứ tự kiểm ở mục 5.1; `noRollbackFor` ở mục 2.3. `dummyHash` tạo một lần lúc khởi động vì băm BCrypt tốn thời gian.
- Kiểm tra: `./mvnw test -Dtest=AuthTests`, bốn ca đầu của mục 6 và ca `concurrentWrongPasswordsStillLockAfterFive` đạt.

### Bước 4. Cấp token và cookie

- Mục đích: trả access token trong thân phản hồi và refresh token trong cookie.
- File: `AuthService.issue`, `controller/account/AuthController` (`login`, `withCookie`, `cookie`).
- Làm: `issue` sinh token bằng `SecureTokens.newToken`, lưu `sha256`; controller dựng `ResponseCookie` HttpOnly, `secure(jwt.cookieSecure())`, `sameSite("Strict")`, `path("/api/account/auth")`, `maxAge` 12 giờ.
- Vì sao: đường dẫn cookie hẹp để trình duyệt chỉ gửi cookie tới nhóm API xác thực; `cookieSecure` đọc từ cấu hình vì chạy cục bộ bằng HTTP.
- Kiểm tra: ca `loginIssuesAccessTokenAndHttpOnlyCookieThenMeReturnsRoles` đạt.

### Bước 5. Làm mới và đăng xuất

- Mục đích: duy trì và kết thúc phiên.
- File: `AuthService.refresh`, `recentlyRotated`, `logout`; `AuthController.refresh`, `logout`; `RefreshTokenRepository.findByTokenHash` có `@Lock(PESSIMISTIC_WRITE)`; migration `V23__refresh_token_rotation_grace.sql` và trường `replacedBy`.
- Làm: theo mục 5.4; `logout` đặt `revokedAt`, controller trả 204 kèm `cookie("", Duration.ZERO)`.
- Vì sao: thời gian ân hạn 10 giây sửa lỗi mất phiên khi tải lại trang giữa lúc làm mới (backlog bảo mật ngày 26/11/2026).
- Kiểm tra: các ca `refresh...`, `justRotated...`, `logout...`, `idleOver30MinutesEndsSession` đạt.

### Bước 6. Kiểm lại tài khoản ở mỗi yêu cầu

- Mục đích: BR-03.8, đổi quyền và khóa có hiệu lực ngay.
- File: `security/CurrentUserConverter`, `security/CurrentUser`, `AccountService.loadActiveUser`, `UserAccountRepository.findWithOrganization`.
- Làm: theo mục 5.3; `findWithOrganization` dùng `left join fetch treat(u as CompanyUserAccount).employee e left join fetch e.company` và tương tự cho nhà cung cấp, để chỉ một câu truy vấn.
- Vì sao: không có `join fetch`, việc đọc `employee.company.status` trong `organizationDisabled()` sinh thêm truy vấn (lỗi N+1) ở mọi yêu cầu.
- Kiểm tra: ba ca cuối của `AuthTests` đạt. Chạy cả lớp: 12 test đạt.

### Bước 7. Phiên ở frontend

- Mục đích: giữ access token, làm mới tự động, báo hết phiên.
- File: `lib/auth/token.ts`, `lib/api/client.ts`, `lib/auth/session-expired.ts`, `lib/auth/session.ts`, `lib/auth/auth-provider.tsx`.
- Làm: theo mục 4.3 đến 4.5 và 5.5; `homePath` duyệt bảng `HOME` với `COMPANY_ADMIN` đứng trước `EMPLOYEE`.
- Vì sao: access token không lưu `localStorage` để mã độc trên trang không đọc được ([0.4](0-4-xac-thuc-phan-quyen.md) vấn đề 4).
- Kiểm tra: `npx vitest run src/lib/auth/token.test.ts`, 4 test đạt.

### Bước 8. Trang đăng nhập và nút đăng xuất

- Mục đích: giao diện theo `design/ui/UC-03-dang-nhap.md`.
- File: `features/account/components/login-form.tsx`, `app/routes/public/login-page.tsx`, `app/routes/require-role.tsx`, `app/routes/app-layout.tsx`.
- Làm: schema Zod với câu thông báo giống backend; `serverError` hiện trong `<p role="alert">`; `LoginPage` đã đăng nhập thì `<Navigate>` về trang chủ; câu sau đăng xuất hoặc hết phiên lấy từ `session.notice` và hiện trong `<p role="status">`.
- Vì sao: `role="alert"` và `role="status"` để trình đọc màn hình đọc câu thông báo, đồng thời là cách Playwright tìm phần tử (`getByRole("alert")`).
- Kiểm tra: `npx vitest run src/features/account/components/login-form.test.tsx` (3 test); `npx playwright test e2e/login.spec.ts` (4 ca).

Lệnh chạy test backend cần `JAVA_HOME` trỏ JDK 21 và **không** đặt `SPRING_DATASOURCE_URL`: bộ test xóa sạch dữ liệu của cơ sở dữ liệu nó kết nối (`IntegrationTest.resetState` chạy `truncate`).

## 8. Thực hành và gỡ lỗi

### 8.1. Theo dõi một lần đăng nhập

Đặt breakpoint ở dòng đầu của `AuthService.login` và ở `CurrentUserConverter.convert`, chạy backend ở chế độ debug trong IntelliJ. Đăng nhập trên giao diện: ở `login` theo dõi `account.getStatus()`, `account.getFailedLoginCount()`, `account.getLockedUntil()`; bấm Step Over qua từng `if` để thấy nhánh nào được chọn. Sau khi chuyển trang, breakpoint ở `convert` dừng ở lần gọi `/api/account/me`; xem `jwt.getSubject()` và `user.roles()`.

Trên trình duyệt, mở tab Network: yêu cầu `login` có phản hồi `{"accessToken": "..."}` và header `Set-Cookie: refresh_token=...; Path=/api/account/auth; HttpOnly; SameSite=Strict`. Dán access token vào trang giải mã JWT bất kỳ để thấy token chỉ có `sub`, `iat`, `exp`. Ở tab Application, mục Cookies, cookie có dấu HttpOnly; gõ `document.cookie` trong Console không thấy nó.

Xem dữ liệu bằng `psql`:

```sql
select id, email, status, failed_login_count, locked_until from user_account where lower(email) = 'lan@anphat.vn';
select id, user_account_id, last_used_at, revoked_at, replaced_by_id from refresh_token order by id desc limit 5;
```

### 8.2. Bài tập

1. Dễ: sai mật khẩu ba lần, xem `failed_login_count` trong `psql` tăng lên 3; đăng nhập đúng, thấy về 0. Tự kiểm tra: ca `correctPasswordResetsCounterSoFailuresMustBeConsecutive` mô tả đúng điều bạn thấy.
2. Trung bình: tạm xóa `noRollbackFor = BusinessException.class` khỏi `login`, chạy `./mvnw test -Dtest=AuthTests`. Tự kiểm tra: ca `fiveWrongPasswordsLockFor15MinutesEvenWithCorrectPassword` hỏng vì bộ đếm không tăng; giải thích bằng mục 2.3, rồi trả lại mã.
3. Khó: tạm bỏ `@Lock(LockModeType.PESSIMISTIC_WRITE)` khỏi `UserAccountRepository.findByEmailForLogin`, chạy `./mvnw test -Dtest=AuthTests#concurrentWrongPasswordsStillLockAfterFive`. Tự kiểm tra: test hỏng vì có hơn 5 lần 401; giải thích bằng mục 2.4, rồi trả lại mã. Mở rộng: mở hai phiên `psql`, phiên đầu chạy `begin; select id from user_account where email = '...' for update;`, phiên sau chạy cùng câu và thấy phải chờ tới khi phiên đầu `commit`.

## 9. Tổng kết

Người dùng gửi email và mật khẩu; `AuthService.login` kiểm theo thứ tự khóa tạm, mật khẩu, trạng thái tài khoản, trạng thái tổ chức, ghi bộ đếm kể cả khi từ chối, rồi cấp access token 15 phút và refresh token lưu dạng băm. Mỗi yêu cầu sau đó đọc lại tài khoản trong cơ sở dữ liệu nên mọi thay đổi quyền có hiệu lực ngay. Frontend giữ access token trong bộ nhớ, gặp 401 thì làm mới một lần dùng chung, làm mới thất bại thì đưa về trang đăng nhập với câu hết phiên.

Thành phần cần nhớ: `AuthService` (quy tắc), `CurrentUserConverter` (kiểm lại mỗi yêu cầu), `authFetch` và `refreshAccessToken` (làm mới phía trình duyệt), `homePath` (trang chủ theo vai trò).

Nên tìm hiểu tiếp: Spring Security Reference, mục OAuth2 Resource Server JWT; Spring Framework Reference, mục Declarative Transaction Management (rollback rules); Hibernate ORM User Guide, mục Locking; MDN Web Docs, mục Using HTTP cookies và Web Locks API; tài liệu React, mục Passing Data Deeply with Context.

## Điểm cần xem lại

1. Hết phiên sau 30 phút không thao tác (BR-03.8) được đo từ lần làm mới gần nhất, không phải từ thao tác gần nhất: `lastUsedAt` chỉ đặt khi tạo refresh token và không được cập nhật khi người dùng gọi API. Với access token 15 phút, người dùng thao tác đến phút 14 sau lần làm mới rồi ngồi yên, lần thao tác sau phút 30 sẽ bị hết phiên dù mới ngồi yên khoảng 16 phút. Hướng dẫn [0.4](0-4-xac-thuc-phan-quyen.md) mục 4 ghi "`last_used_at` được cập nhật" là chưa khớp mã. Chưa xác định: nhóm chấp nhận sai lệch này hay cần sửa (ví dụ frontend làm mới chủ động khi người dùng có thao tác).
2. Câu 4.4 chỉ xuất hiện với email có tài khoản, nên người lạ sai 5 lần với một email rồi thấy câu khóa là biết email đó đã đăng ký; người lạ cũng khóa được tài khoản của người khác trong 15 phút. Đây là đánh đổi giữa BR-03.5 và BR-03.6 theo đặc tả, không phải lỗi mã; ghi lại để nhóm biết.
3. Dòng `passwordEncoder.matches(password, dummyHash)` trong `AuthService.login` được comment lại ngày 27/11/2026 để mã đơn giản trong phạm vi đồ án. Hệ quả: email không tồn tại được trả 401 nhanh hơn email có thật khoảng 60 ms, nên đo thời gian phản hồi dò được email đã đăng ký; phần chống đo thời gian của BR-03.6 không còn được bảo đảm (câu thông báo vẫn giống nhau). Muốn bật lại chỉ cần bỏ dấu comment. `dummyHash` và `initDummyHash` vẫn giữ nên lúc khởi động vẫn băm một lần.
4. Đăng xuất thu hồi refresh token, còn access token đã cấp vẫn hợp lệ ở phía server tới khi hết 15 phút nếu bị sao chép ra ngoài; frontend đã xóa token của mình nên người dùng bình thường không bị ảnh hưởng.
5. `design/ui/UC-03-dang-nhap.md` còn ghi `/` chưa đăng nhập thì tới `/login` và `/forgot-password` là trang giữ chỗ; mã hiện tại cho khách thấy trang chủ giới thiệu (`RootRedirect`, cổng thông tin 27/11/2026) và trang quên mật khẩu đã làm ở UC-41.

## Tài liệu liên quan

- `analysis/uc/uc-specs.md` UC-03 (BR-03.1 đến BR-03.10, ngoại lệ 4.1 đến 4.5); `design/activity/UC-03-dang-nhap.md`; `design/ui/UC-03-dang-nhap.md`; `design/api.md` (nhóm `/api/account/auth`)
- `docs/decisions/004-tech-stack.md` mục "Xác thực bằng JWT"; `analysis/nfr.md` NFR-01; Q-45, Q-61, Q-64
- [0.4 Xác thực và phân quyền](0-4-xac-thuc-phan-quyen.md), [0.5 Tách dữ liệu theo tenant](0-5-tach-du-lieu-tenant.md), [0.9 Khung frontend](0-9-khung-frontend.md), [UC-41](uc-41-tai-khoan-ca-nhan.md), [UC-42](uc-42-khoa-doanh-nghiep.md)
