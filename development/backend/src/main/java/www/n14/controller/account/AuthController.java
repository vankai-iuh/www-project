package www.n14.controller.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import www.n14.config.JwtProperties;
import www.n14.dto.account.LoginRequest;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.account.ProfileRequests.ChangePassword;
import www.n14.exception.BusinessException;
import www.n14.security.CurrentUser;
import www.n14.service.account.ProfileService;
import www.n14.dto.account.TokenResponse;
import www.n14.service.account.AuthService;

/**
 * UC-03. Refresh token chỉ nằm trong cookie HttpOnly gửi tới /api/account/auth
 * (ADR-004).
 */
@Tag(name = "account")
@RestController
@RequestMapping("/api/account/auth")
@RequiredArgsConstructor
public class AuthController {

    static final String COOKIE = "refresh_token";
    private static final String COOKIE_PATH = "/api/account/auth";

    private final AuthService auth;
    private final JwtProperties jwt;
    private final ProfileService profiles;

    @Operation(summary = "UC-03 Đăng nhập")
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return withCookie(auth.login(request.email(), request.password()));
    }

    @Operation(summary = "UC-03 Làm mới access token bằng cookie refresh token")
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@CookieValue(name = COOKIE, required = false) String refreshToken) {
        return withCookie(auth.refresh(refreshToken));
    }

    @Operation(summary = "UC-03 Đăng xuất")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = COOKIE, required = false) String refreshToken) {
        auth.logout(refreshToken);
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO)).build();
    }

    /**
     * UC-41 luồng 3a. Nằm dưới /api/account/auth để nhận cookie refresh token (giữ
     * phiên đang dùng, thu hồi phiên khác);
     * nhóm này mở cho khách nên tự đòi người dùng đã đăng nhập.
     */
    @Operation(summary = "UC-41 luồng 3a Đổi mật khẩu")
    @PostMapping("/change-password")
    public MessageResponse changePassword(@Valid @RequestBody ChangePassword request,
            @CookieValue(name = COOKIE, required = false) String refreshToken) {
        CurrentUser user = CurrentUser.find().orElseThrow(() -> new BusinessException(
                org.springframework.http.HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập."));
        return profiles.changePassword(user.accountId(), refreshToken, request);
    }

    private ResponseEntity<TokenResponse> withCookie(AuthService.Tokens tokens) {
        return ResponseEntity.ok()
                .header(
                    HttpHeaders.SET_COOKIE, 
                    cookie(tokens.refreshToken(), Duration.ofHours(jwt.refreshMaxHours()))
                )
                .body(new TokenResponse(tokens.accessToken()));
    }

    private String cookie(String value, Duration maxAge) {
        return ResponseCookie.from(COOKIE, value)
                .httpOnly(true).secure(jwt.cookieSecure()).sameSite("Strict")
                .path(COOKIE_PATH).maxAge(maxAge).build().toString();
    }
}
