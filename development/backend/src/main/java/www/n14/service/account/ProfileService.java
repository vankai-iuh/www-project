package www.n14.service.account;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.account.ProfileRequests.ChangePassword;
import www.n14.dto.account.ProfileRequests.ProfileResult;
import www.n14.dto.account.ProfileRequests.ProfileUpdate;
import www.n14.dto.account.ProfileRequests.ResetPassword;
import www.n14.entity.account.AccountToken;
import www.n14.entity.account.CompanyUserAccount;
import www.n14.entity.account.Employee;
import www.n14.entity.account.TokenPurpose;
import www.n14.entity.account.UserAccount;
import www.n14.exception.BusinessException;
import www.n14.repository.account.AccountTokenRepository;
import www.n14.repository.account.RefreshTokenRepository;
import www.n14.repository.account.UserAccountRepository;
import www.n14.security.SecureTokens;
import www.n14.service.notification.EmailService;

/**
 * UC-41 tài khoản cá nhân: sửa họ tên, số điện thoại; đổi mật khẩu; quên và đặt lại mật khẩu (thiết kế đợt 9 mục 2, 3,
 * mục 6 đề xuất 2 đến 4). Chỉ thao tác trên tài khoản của chính người gọi (BR-41.1).
 */
@Service
@RequiredArgsConstructor
public class ProfileService {

    static final String PROFILE_SAVED = "Đã cập nhật thông tin cá nhân.";                                       // bước 4
    static final String PROFILE_INVALID = "Vui lòng kiểm tra lại họ tên và số điện thoại.";                    // 4.1
    static final String PASSWORD_CHANGED = "Đã đổi mật khẩu.";                                                // 3a.2
    static final String CURRENT_WRONG = "Mật khẩu hiện tại không đúng.";                                       // 3a.2.1
    static final String PASSWORD_WEAK = "Mật khẩu mới chưa đạt yêu cầu hoặc hai lần nhập không khớp.";          // 3a.2.2, 1a.4.2
    static final String FORGOT_SENT = "Nếu email có tài khoản, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu.";   // 1a.2
    static final String RESET_DONE = "Đặt lại mật khẩu thành công.";                                          // 1a.4
    static final String RESET_INVALID = "Link đặt lại mật khẩu không còn hiệu lực. Vui lòng yêu cầu lại.";     // 1a.4.1
    static final String RESET_EVENT = "PASSWORD_RESET";
    static final Duration RESET_TTL = Duration.ofHours(24);                                                   // BR-41.4
    static final int MAX_RESETS_PER_HOUR = 3;                                         // backlog đợt 9: chống gửi thư rác
    /** Q-89, như SetPasswordRequest: tối thiểu 8 ký tự, có chữ và số; tối đa 72 byte (giới hạn của BCrypt). */
    private static final Pattern PASSWORD = Pattern.compile("(?=.*\\p{L})(?=.*\\d).{8,72}");
    private static final Pattern PHONE = Pattern.compile("0\\d{9}");                                          // Q-90
    private static final String PHONE_SEPARATORS = "[\\s.\\-]";

    private final UserAccountRepository accounts;
    private final AccountTokenRepository tokens;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final AccountService accountService;
    private final EmailService email;
    private final Clock clock;

    @Transactional
    public ProfileResult update(long accountId, ProfileUpdate r) {
        UserAccount u = accounts.findWithOrganization(accountId).orElseThrow();
        String name = r.fullName() == null ? "" : r.fullName().strip();
        String phone = r.phone() == null ? "" : r.phone().replaceAll(PHONE_SEPARATORS, "");
        Employee employee = u instanceof CompanyUserAccount c ? c.getEmployee() : null;
        if (name.isEmpty() || (!phone.isEmpty() && !PHONE.matcher(phone).matches()) || (employee != null && phone.isEmpty())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, PROFILE_INVALID);
        }
        u.setFullName(name);
        u.setPhone(phone.isEmpty() ? null : phone);
        if (employee != null) {        // UC-04: hồ sơ nhân viên giữ cùng họ tên, số điện thoại (đề xuất 4)
            employee.update(employee.getEmployeeCode(), name, phone, employee.getDepartment());
        }
        return new ProfileResult(accountService.me(accountId), PROFILE_SAVED);
    }

    /** Luồng 3a: giữ phiên đang dùng (cookie refresh token), thu hồi mọi phiên khác (đề xuất 2). */
    @Transactional
    public MessageResponse changePassword(long accountId, String rawRefreshToken, ChangePassword r) {
        UserAccount u = accounts.findById(accountId).orElseThrow();
        if (r.currentPassword() == null || !passwordEncoder.matches(r.currentPassword(), u.getPasswordHash())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, CURRENT_WRONG);
        }
        requireStrong(r.newPassword(), r.confirmPassword());
        u.setPasswordHash(passwordEncoder.encode(r.newPassword()));
        refreshTokens.revokeOthers(accountId, rawRefreshToken == null ? null : SecureTokens.sha256(rawRefreshToken),
                clock.instant());
        return new MessageResponse(PASSWORD_CHANGED);
    }

    /**
     * Luồng 1a.1, 1a.2 (BR-41.4): luôn trả cùng câu; chỉ tài khoản ACTIVE của tổ chức không bị khóa nhận link 24 giờ,
     * link cũ chưa dùng hết hiệu lực. Mỗi email nhận tối đa 3 link mỗi giờ, quá thì vẫn trả cùng câu nhưng không gửi.
     * shortcut: chưa giới hạn theo IP, thêm khi mở cho Internet.
     */
    @Transactional
    public MessageResponse forgot(String rawEmail) {
        String mail = rawEmail == null ? "" : rawEmail.strip();
        accounts.findByEmail(mail).filter(AccountService::canUse).ifPresent(u -> {
            Instant now = clock.instant();
            // Hạn của link luôn là lúc tạo cộng RESET_TTL, nên link tạo trong 1 giờ qua có hạn sau mốc này.
            if (tokens.countExpiringAfter(u.getId(), TokenPurpose.RESET_PASSWORD,
                    now.plus(RESET_TTL).minus(Duration.ofHours(1))) >= MAX_RESETS_PER_HOUR) {
                return;
            }
            tokens.expireAll(u.getId(), TokenPurpose.RESET_PASSWORD, now);
            String raw = SecureTokens.newToken();
            AccountToken token = tokens.save(new AccountToken(SecureTokens.sha256(raw), TokenPurpose.RESET_PASSWORD,
                    now.plus(RESET_TTL), u));
            email.enqueue(RESET_EVENT, u, "Đặt lại mật khẩu", "password-reset",
                    Map.of("link", email.link("/reset-password", raw)), RESET_EVENT + ":" + token.getId());
        });
        return new MessageResponse(FORGOT_SENT);
    }

    /** Luồng 1a.3, 1a.4: link dùng một lần; đặt xong thu hồi mọi phiên và mở khóa đăng nhập (đề xuất 3). */
    @Transactional
    public MessageResponse reset(ResetPassword r) {
        Instant now = clock.instant();
        AccountToken token = r.token() == null ? null : tokens.findByTokenHashAndPurpose(SecureTokens.sha256(r.token()),
                TokenPurpose.RESET_PASSWORD).filter(t -> t.usableAt(now) && AccountService.canUse(t.getUserAccount()))
                .orElse(null);
        if (token == null) {
            throw new BusinessException(HttpStatus.GONE, RESET_INVALID);
        }
        requireStrong(r.password(), r.confirmPassword());
        UserAccount u = token.getUserAccount();
        u.setPasswordHash(passwordEncoder.encode(r.password()));
        token.markUsed(now);
        refreshTokens.revokeOthers(u.getId(), null, now);
        accounts.resetFailedLogins(u.getId(), null);
        return new MessageResponse(RESET_DONE);
    }

    private static void requireStrong(String password, String confirm) {
        if (password == null || !PASSWORD.matcher(password).matches()
                || password.getBytes(StandardCharsets.UTF_8).length > 72 || !password.equals(confirm)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, PASSWORD_WEAK);
        }
    }
}
