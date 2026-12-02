package www.n14.service.account;

import jakarta.annotation.PostConstruct;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.config.JwtProperties;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.RefreshToken;
import www.n14.entity.account.RegistrationStatus;
import www.n14.entity.account.UserAccount;
import www.n14.exception.BusinessException;
import www.n14.repository.account.PendingRegistrationRepository;
import www.n14.repository.account.RefreshTokenRepository;
import www.n14.repository.account.UserAccountRepository;
import www.n14.security.JwtService;
import www.n14.security.SecureTokens;

/** UC-03 Đăng nhập, làm mới token, đăng xuất (hướng dẫn 0.4, uc-03). */
@Service
@RequiredArgsConstructor
public class AuthService {

    static final String WRONG_CREDENTIALS = "Email hoặc mật khẩu không đúng.";
    static final String NOT_ACTIVATED = "Tài khoản chưa được kích hoạt. Vui lòng kiểm tra email.";
    static final String DISABLED = "Tài khoản đã bị vô hiệu hóa. Vui lòng liên hệ quản trị của tổ chức.";
    static final String LOCKED = "Bạn đã nhập sai quá số lần cho phép. Vui lòng thử lại sau 15 phút.";
    static final String ORG_LOCKED = "Tài khoản của tổ chức đã bị khóa. Vui lòng liên hệ quản trị nền tảng.";
    static final String SESSION_EXPIRED = "Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại.";

    private static final int MAX_FAILED = 5; // BR-03.5
    private static final Duration LOCK_DURATION = Duration.ofMinutes(15);
    /**
     * Tải lại trang khi yêu cầu làm mới đang chạy thì trình duyệt mất cookie mới;
     * cho dùng lại cookie cũ trong khoảng này.
     */
    static final Duration ROTATION_GRACE = Duration.ofSeconds(10);

    private final UserAccountRepository accounts;
    private final RefreshTokenRepository refreshTokens;
    private final PendingRegistrationRepository registrations;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Clock clock;
    private final JwtProperties jwt;

    /**
     * Hai token cấp cho người dùng; refresh token gốc chỉ trả về để đặt cookie, cơ
     * sở dữ liệu giữ bản băm.
     */
    public record Tokens(String accessToken, String refreshToken) {
    }

    /**
     * noRollbackFor: lần sai mật khẩu vẫn được ghi dù phương thức ném lỗi. Dòng tài
     * khoản bị khóa từ lúc đọc (BR-03.5).
     */
    @Transactional(noRollbackFor = BusinessException.class)
    public Tokens login(String email, String password) {
        Instant now = Instant.now(clock);
        UserAccount account = accounts.findByEmailForLogin(email.strip()).orElse(null);
        if (account == null) {
            // passwordEncoder.matches(password, dummyHash); // cùng thời gian phản hồi như
            // khi có tài khoản (BR-03.6)
            throw new BusinessException(HttpStatus.UNAUTHORIZED, WRONG_CREDENTIALS);
        }
        if (account.getLockedUntil() != null && account.getLockedUntil().isAfter(now)) {
            throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS, LOCKED);
        }
        if (account.getPasswordHash() == null || !passwordEncoder.matches(password, account.getPasswordHash())) {
            account.setFailedLoginCount(account.getFailedLoginCount() + 1);
            if (account.getFailedLoginCount() >= MAX_FAILED) {
                account.setFailedLoginCount(0);
                account.setLockedUntil(now.plus(LOCK_DURATION));
            }
            throw new BusinessException(HttpStatus.UNAUTHORIZED, WRONG_CREDENTIALS);
        }
        account.setFailedLoginCount(0);
        account.setLockedUntil(null);
        if (account.getStatus() == AccountStatus.PENDING_ACTIVATION) {
            // Đã đúng mật khẩu nên trả mã bản đăng ký để hiện nút gửi lại link (UC-01 luồng
            // 6a) mà không lộ email nào đang chờ.
            Map<String, Object> props = registrations
                    .findByUserAccountIdAndStatus(account.getId(), RegistrationStatus.PENDING)
                    .<Map<String, Object>>map(p -> Map.of("registrationId", p.getId())).orElse(Map.of());
            throw new BusinessException(HttpStatus.FORBIDDEN, NOT_ACTIVATED, props);
        }
        if (account.getStatus() == AccountStatus.DISABLED) {
            throw new BusinessException(HttpStatus.FORBIDDEN, DISABLED);
        }
        if (account.organizationDisabled()) {
            throw new BusinessException(HttpStatus.FORBIDDEN, ORG_LOCKED);
        }
        return issue(account, now);
    }

    /**
     * Xoay vòng: thu hồi token cũ, cấp token mới. Token cũ dùng lại thì bị từ chối,
     * trừ khi vừa xoay vòng trong
     * ROTATION_GRACE và phiên nối tiếp chưa bị thu hồi (không đăng xuất, đổi mật
     * khẩu, khóa tài khoản).
     */
    @Transactional(noRollbackFor = BusinessException.class)
    public Tokens refresh(String rawRefreshToken) {
        Instant now = Instant.now(clock);
        RefreshToken token = rawRefreshToken == null ? null
                : refreshTokens.findByTokenHash(SecureTokens.sha256(rawRefreshToken)).orElse(null);
        boolean usable = token != null
                && (token.getRevokedAt() == null || recentlyRotated(token, now))
                && token.getExpiresAt().isAfter(now)
                && !token.getLastUsedAt().plus(Duration.ofMinutes(jwt.refreshIdleMinutes())).isBefore(now) // NFR-01
                && AccountService.canUse(token.getUserAccount());
        if (!usable) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, SESSION_EXPIRED);
        }
        return issue(token.getUserAccount(), now, token);
    }

    private static boolean recentlyRotated(RefreshToken token, Instant now) {
        if (token.getReplacedBy() == null || token.getRevokedAt().plus(ROTATION_GRACE).isBefore(now)) {
            return false;
        }
        RefreshToken last = token.getReplacedBy();
        while (last.getReplacedBy() != null) {
            last = last.getReplacedBy();
        }
        return last.getRevokedAt() == null;
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null) {
            return;
        }
        refreshTokens.findByTokenHash(SecureTokens.sha256(rawRefreshToken))
                .filter(t -> t.getRevokedAt() == null)
                .ifPresent(t -> t.setRevokedAt(Instant.now(clock)));
    }

    private Tokens issue(UserAccount account, Instant now) {
        return issue(account, now, null);
    }

    /**
     * rotated: token vừa dùng để làm mới; lần đầu thì thu hồi và nối sang token
     * mới, lần dùng lại trong hạn thì giữ nguyên.
     */
    private Tokens issue(UserAccount account, Instant now, RefreshToken rotated) {
        String raw = SecureTokens.newToken();
        RefreshToken saved = refreshTokens.save(
            new RefreshToken(
                SecureTokens.sha256(raw), // Băm token
                account,
                now,
                now.plus(Duration.ofHours(jwt.refreshMaxHours())) // thời gian refresh token hết hạn từ lúc tạo + 12h
            ));
        if (rotated != null && rotated.getRevokedAt() == null) {
            rotated.setRevokedAt(now);
            rotated.setReplacedBy(saved);
        }
        return new Tokens(jwtService.issueAccessToken(account.getId()), raw);
    }

    /**
     * Băm BCrypt của một chuỗi ngẫu nhiên, chỉ dùng để so khi email không tồn tại.
     */
    private String dummyHash;

    @PostConstruct
    void initDummyHash() {
        dummyHash = passwordEncoder.encode(SecureTokens.newToken());
    }
}
