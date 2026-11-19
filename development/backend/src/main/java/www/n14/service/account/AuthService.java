package www.n14.service.account;

import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.RefreshToken;
import www.n14.entity.account.UserAccount;
import www.n14.exception.BusinessException;
import www.n14.repository.account.RefreshTokenRepository;
import www.n14.repository.account.UserAccountRepository;
import www.n14.security.JwtService;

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

    private static final int MAX_FAILED = 5;                          // BR-03.5
    private static final Duration LOCK_DURATION = Duration.ofMinutes(15);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserAccountRepository accounts;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Clock clock;

    @Value("${app.jwt.refresh-idle-minutes}")
    private long refreshIdleMinutes;

    @Value("${app.jwt.refresh-max-hours}")
    private long refreshMaxHours;

    /** Hai token cấp cho người dùng; refresh token gốc chỉ trả về để đặt cookie, cơ sở dữ liệu giữ bản băm. */
    public record Tokens(String accessToken, String refreshToken) {
    }

    /** noRollbackFor: lần sai mật khẩu vẫn được ghi dù phương thức ném lỗi. */
    @Transactional(noRollbackFor = BusinessException.class)
    public Tokens login(String email, String password) {
        Instant now = Instant.now(clock);
        UserAccount account = accounts.findByEmail(email.strip()).orElse(null);
        if (account == null) {
            passwordEncoder.matches(password, dummyHash);           // cùng thời gian phản hồi như khi có tài khoản (BR-03.6)
            throw new BusinessException(HttpStatus.UNAUTHORIZED, WRONG_CREDENTIALS);
        }
        if (account.getLockedUntil() != null && account.getLockedUntil().isAfter(now)) {
            throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS, LOCKED);
        }
        if (account.getPasswordHash() == null || !passwordEncoder.matches(password, account.getPasswordHash())) {
            accounts.incrementFailedLogins(account.getId());
            if (accounts.failedLoginCount(account.getId()) >= MAX_FAILED) {
                accounts.resetFailedLogins(account.getId(), now.plus(LOCK_DURATION));
            }
            throw new BusinessException(HttpStatus.UNAUTHORIZED, WRONG_CREDENTIALS);
        }
        if (account.getFailedLoginCount() > 0 || account.getLockedUntil() != null) {
            accounts.resetFailedLogins(account.getId(), null);
            account = accounts.findById(account.getId()).orElseThrow();
        }
        if (account.getStatus() == AccountStatus.PENDING_ACTIVATION) {
            throw new BusinessException(HttpStatus.FORBIDDEN, NOT_ACTIVATED);
        }
        if (account.getStatus() == AccountStatus.DISABLED) {
            throw new BusinessException(HttpStatus.FORBIDDEN, DISABLED);
        }
        if (account.organizationDisabled()) {
            throw new BusinessException(HttpStatus.FORBIDDEN, ORG_LOCKED);
        }
        return issue(account, now);
    }

    /** Xoay vòng: thu hồi token cũ, cấp token mới. Token cũ dùng lại thì bị từ chối. */
    @Transactional(noRollbackFor = BusinessException.class)
    public Tokens refresh(String rawRefreshToken) {
        Instant now = Instant.now(clock);
        RefreshToken token = rawRefreshToken == null ? null
                : refreshTokens.findByTokenHash(hash(rawRefreshToken)).orElse(null);
        boolean usable = token != null
                && token.getRevokedAt() == null
                && token.getExpiresAt().isAfter(now)
                && !token.getLastUsedAt().plus(Duration.ofMinutes(refreshIdleMinutes)).isBefore(now) // NFR-01
                && AccountService.canUse(token.getUserAccount());
        if (!usable) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, SESSION_EXPIRED);
        }
        token.setRevokedAt(now);
        return issue(token.getUserAccount(), now);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null) {
            return;
        }
        refreshTokens.findByTokenHash(hash(rawRefreshToken))
                .filter(t -> t.getRevokedAt() == null)
                .ifPresent(t -> t.setRevokedAt(Instant.now(clock)));
    }

    private Tokens issue(UserAccount account, Instant now) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokens.save(new RefreshToken(hash(raw), account, now, now.plus(Duration.ofHours(refreshMaxHours))));
        return new Tokens(jwtService.issueAccessToken(account.getId()), raw);
    }

    static String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Băm BCrypt của một chuỗi ngẫu nhiên, chỉ dùng để so khi email không tồn tại. */
    private String dummyHash;

    @PostConstruct
    void initDummyHash() {
        dummyHash = passwordEncoder.encode(Long.toString(RANDOM.nextLong()));
    }
}
