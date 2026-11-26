# 0.4 Xác thực và phân quyền

> Giai đoạn 0. Cần có trước: 0.1, 0.2, 0.3. Mục sau dùng kết quả này: UC-03 (trang đăng nhập), 0.5, mọi UC của người đã đăng nhập.

## 1. Mục tiêu

- Người dùng đăng nhập bằng email và mật khẩu, nhận access token JWT; mọi API (trừ API công khai) chỉ chạy khi có token hợp lệ.
- Đáp ứng ba yêu cầu mà JWT thuần không tự đáp ứng: hết phiên sau 30 phút không thao tác (BR-03.8, NFR-01); đổi quyền, vô hiệu hóa tài khoản, khóa doanh nghiệp có hiệu lực ngay (BR-03.8, Q-64); đăng xuất hủy phiên ngay (BR-03.10).
- Phân quyền theo vai trò: Admin doanh nghiệp, Nhân viên, Admin nhà cung cấp, Quản trị nền tảng.

## 2. Tổng quan

Thiết kế đã chốt ở ADR-004 mục "Xác thực bằng JWT". Có hai loại token:

| | Access token | Refresh token |
|---|---|---|
| Là gì | JWT ký bằng khóa bí mật của server (HS256) | Chuỗi ngẫu nhiên, server chỉ lưu bản băm trong bảng `refresh_token` |
| Hạn | 15 phút | Bị từ chối nếu quá 30 phút không dùng; hạn tuyệt đối do nhóm đặt (ví dụ 12 giờ) |
| Nằm ở đâu phía trình duyệt | Bộ nhớ của ứng dụng React (biến trong JavaScript) | Cookie HttpOnly, `SameSite=Strict`, đường dẫn `/api/account/auth` |
| Gửi kèm khi nào | Mọi API, trong header `Authorization: Bearer …` | Chỉ khi gọi `/api/account/auth/refresh` và `/logout` |

Luồng:

1. Đăng nhập: gửi email, mật khẩu; server kiểm, trả access token trong thân phản hồi và đặt cookie refresh token.
2. Gọi API: frontend gắn access token; server kiểm chữ ký, hạn, rồi đọc lại tài khoản trong cơ sở dữ liệu.
3. Access token hết hạn: API trả 401; frontend gọi `/refresh` (trình duyệt tự gửi cookie); server kiểm refresh token, cấp access token mới và refresh token mới (xoay vòng). Token vừa xoay vòng còn dùng lại được trong 10 giây nếu phiên nối tiếp chưa bị thu hồi (cột `replaced_by_id`, V23), để tải lại trang giữa chừng không mất phiên; đăng xuất, đổi mật khẩu hay khóa tài khoản thì token cũ hết dùng ngay.
4. Đăng xuất: gọi `/logout`; server thu hồi refresh token và xóa cookie.

## 3. Các vấn đề cần giải quyết

1. **JWT không thu hồi được.** Token đã ký thì hợp lệ tới khi hết hạn; khóa doanh nghiệp lúc 10:00 mà token còn tới 10:14 thì nhân viên vẫn thao tác được.
2. **Hết phiên theo thời gian không thao tác,** không phải theo thời gian từ lúc đăng nhập.
3. **Vai trò đổi giữa chừng.** Admin bị hạ quyền thành Nhân viên (UC-04) phải mất quyền ngay, trong khi token cũ vẫn ghi vai trò Admin.
4. **Lộ token.** Access token lưu ở `localStorage` thì mã độc chạy trên trang đọc được; refresh token gửi kèm mọi yêu cầu thì dễ bị lợi dụng giả mạo yêu cầu (CSRF).
5. **Dò mật khẩu.** BR-03.5: sai 5 lần liên tiếp thì khóa đăng nhập 15 phút; BR-03.6: không cho biết email hay mật khẩu sai.

## 4. Cách tiếp cận

| Vấn đề | Cách giải quyết | Giải thích |
|---|---|---|
| 1, 3 | Sau khi kiểm chữ ký, mỗi yêu cầu đọc tài khoản theo id (kèm trạng thái tổ chức) và lấy vai trò từ cơ sở dữ liệu, không lấy từ token | Một truy vấn theo khóa chính mỗi yêu cầu, rất nhẹ; đổi gì trong cơ sở dữ liệu có hiệu lực ở yêu cầu kế tiếp |
| 1 | Khi vô hiệu hóa tài khoản hay khóa doanh nghiệp: đặt `revoked_at` cho mọi refresh token liên quan | Không làm mới được nữa, kể cả khi access token đã hết hạn |
| 2 | Refresh token có `last_used_at`; quá 30 phút thì từ chối. Access token 15 phút nên người dùng ngồi yên quá 30 phút chắc chắn phải đăng nhập lại | Thao tác liên tục thì frontend làm mới đều đặn, `last_used_at` được cập nhật |
| 4 | Access token trong bộ nhớ; refresh token trong cookie HttpOnly chỉ gửi tới nhóm đường dẫn xác thực | Mã JavaScript không đọc được cookie HttpOnly; `SameSite=Strict` không gửi cookie từ trang khác |
| 5 | Đếm số lần sai và thời điểm khóa trên tài khoản; một câu thông báo chung cho sai email và sai mật khẩu | Đúng câu ngoại lệ 4.1 và 4.4 của UC-03 |

## 5. Các bước thực hiện

### Bước 1. Cấu hình bảo mật

```java
@Configuration
@EnableMethodSecurity
class SecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http, CurrentUserConverter converter) throws Exception {
        http
            .csrf(csrf -> csrf.disable())          // API dùng header Authorization, không dùng cookie phiên
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/api/account/auth/**", "/api/public/**",
                                 "/v3/api-docs/**", "/swagger-ui/**", "/actuator/health").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(converter)));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}
```

Giải thích `csrf.disable()`: tấn công CSRF lợi dụng việc trình duyệt tự gửi cookie. API nghiệp vụ không đọc cookie mà đọc header do JavaScript gắn, nên không bị. Riêng `/refresh`, `/logout` có đọc cookie, nhưng cookie `SameSite=Strict` không được gửi từ trang khác.

Giải thích đường dẫn công khai: đăng ký, kích hoạt, tìm kiếm nhà cung cấp cho Khách (UC-12) đặt dưới `/api/public/...` hoặc trong danh sách `permitAll` tương ứng.

### Bước 2. Ký và kiểm JWT

- Khóa bí mật đọc từ `app.jwt.secret` (tối thiểu 32 byte, đặt trong `application-local.yml`).
- Bean `JwtEncoder` và `JwtDecoder` dùng thuật toán HS256 với khóa này (Spring Security có sẵn lớp Nimbus cho cả hai).
- Nội dung token: `sub` là id tài khoản, `iat`, `exp` (15 phút). Không đưa vai trò hay id tổ chức vào token như nguồn tin cậy; nếu đưa để frontend hiển thị thì backend vẫn đọc lại từ cơ sở dữ liệu.

### Bước 3. Đọc người dùng hiện tại từ cơ sở dữ liệu

`CurrentUserConverter` nhận JWT đã kiểm chữ ký, đọc `user_account` theo `sub`:

1. Không có tài khoản, hoặc tài khoản không `ACTIVE`, hoặc tài khoản doanh nghiệp mà doanh nghiệp `DISABLED`: ném lỗi xác thực, trả 401.
2. Tạo đối tượng người dùng hiện tại gồm: id tài khoản, loại tài khoản, vai trò, `companyId` hoặc `supplierId`, `employeeId` nếu có.
3. Gán quyền Spring: `ROLE_COMPANY_ADMIN`, `ROLE_EMPLOYEE`, `ROLE_SUPPLIER_ADMIN`, `ROLE_PLATFORM_ADMIN`. Admin doanh nghiệp đồng thời là nhân viên (BR-01.5), nên có cả `ROLE_EMPLOYEE`.

Giải thích: đây là chỗ đáp ứng "có hiệu lực ngay" của BR-03.8. Truy vấn theo khóa chính, có thể nạp kèm tổ chức bằng một câu `JOIN FETCH`.

### Bước 4. API đăng nhập, làm mới, đăng xuất

`AuthController` dưới `/api/account/auth`:

- `POST /login`:
  1. Tìm tài khoản theo `lower(email)`.
  2. Nếu đang bị khóa đăng nhập (chưa qua 15 phút): trả câu ngoại lệ 4.4.
  3. Sai mật khẩu hoặc không có tài khoản: tăng bộ đếm (nếu có tài khoản), đủ 5 lần thì đặt thời điểm khóa; trả câu ngoại lệ 4.1 "Email hoặc mật khẩu không đúng." cho cả hai trường hợp (BR-03.6).
  4. Đúng mật khẩu: kiểm chưa kích hoạt (4.2), bị vô hiệu hóa (4.3), doanh nghiệp bị khóa (4.5); đặt lại bộ đếm về 0.
  5. Cấp access token; tạo refresh token: 32 byte ngẫu nhiên từ `SecureRandom`, mã hóa base64url; lưu SHA-256 của nó vào `refresh_token` cùng `expires_at`, `last_used_at = now`; đặt cookie.
- `POST /refresh`:
  1. Đọc cookie, băm, tìm dòng `refresh_token`.
  2. Từ chối (401) nếu không có, đã thu hồi, quá hạn, hoặc `last_used_at` cách hiện tại quá 30 phút.
  3. Kiểm lại tài khoản và tổ chức như bước 3.
  4. Thu hồi dòng cũ, tạo dòng mới, đặt cookie mới, trả access token mới.
- `POST /logout`: thu hồi refresh token trong cookie, xóa cookie (đặt `Max-Age=0`), trả 204.

Cookie:

```java
ResponseCookie.from("refresh_token", raw)
        .httpOnly(true)
        .secure(false)            // true khi chạy HTTPS (demo trên server)
        .sameSite("Strict")
        .path("/api/account/auth")
        .maxAge(Duration.ofHours(12))
        .build();
```

Bộ đếm sai mật khẩu cần hai cột trên `user_account` (số lần sai liên tiếp, khóa tới thời điểm); bổ sung qua `domain_model.py` và migration (quy trình ở `0-2-co-so-du-lieu.md`), làm cùng UC-03.

### Bước 5. Thu hồi hàng loạt

Service dùng chung `TokenRevocation`:

- `revokeAccount(accountId)`: đặt `revoked_at` cho mọi refresh token chưa thu hồi của tài khoản. Dùng ở UC-04 (vô hiệu hóa, đổi quyền nếu muốn buộc đăng nhập lại), UC-41 (đổi mật khẩu).
- `revokeCompany(companyId)`: như trên cho mọi tài khoản của doanh nghiệp. Dùng ở UC-42.

Một câu `UPDATE … WHERE revoked_at IS NULL AND user_account_id IN (…)`; không cần đọc từng dòng.

### Bước 6. Phân quyền ở controller

```java
@PreAuthorize("hasRole('SUPPLIER_ADMIN')")
@PostMapping("/api/menu/dishes")
DishResponse create(...) { ... }
```

Phân quyền theo vai trò chỉ trả lời "loại người dùng này có được gọi API này không". Câu hỏi "đối tượng này có thuộc tổ chức của người dùng không" thuộc mục 0.5.

### Bước 7. Dọn token cũ

Tác vụ theo lịch (mục 0.7) mỗi ngày xóa các dòng `refresh_token` đã thu hồi hoặc hết hạn quá một số ngày, để bảng không lớn mãi.

## 6. Kiểm thử và điều kiện hoàn thành

Kiểm thử tích hợp (gọi HTTP thật vào ứng dụng chạy trên cơ sở dữ liệu kiểm thử):

1. Đăng nhập đúng nhận access token và cookie; gọi API cần đăng nhập thành công.
2. Sai mật khẩu và sai email nhận cùng một câu; sai 5 lần thì lần thứ 6 (dù đúng mật khẩu) nhận câu khóa 15 phút; sau 15 phút (đổi `Clock`) đăng nhập được.
3. Làm mới thành công; dùng lại refresh token cũ bị từ chối.
4. Đăng xuất rồi làm mới bị từ chối.
5. Vô hiệu hóa tài khoản: yêu cầu kế tiếp với access token còn hạn nhận 401.
6. Hạ quyền Admin: yêu cầu kế tiếp vào API của Admin nhận 403.
7. `last_used_at` cũ hơn 30 phút (đổi `Clock`) thì làm mới bị từ chối.

Hoàn thành khi bảy kiểm thử trên đạt.

## 7. Tài liệu liên quan

- `docs/decisions/004-tech-stack.md` mục "Xác thực bằng JWT"
- `analysis/uc/uc-specs.md` UC-03 (BR-03.1 đến BR-03.10, ngoại lệ 4.1 đến 4.5), UC-42 (BR-42.4)
- `analysis/nfr.md` NFR-01
- `design/api.md` (đường dẫn `/api/account/auth`, mã 401, 403)
