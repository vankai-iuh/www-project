package www.n14.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import www.n14.entity.account.PlatformAdminAccount;
import www.n14.repository.account.UserAccountRepository;

/**
 * Tạo tài khoản quản trị nền tảng đầu tiên lúc khởi động nếu chưa có (BR-03.9, hướng dẫn 0.2 bước 5).
 * Email, mật khẩu đọc từ application-local.yaml, không nằm trong git; không khai thì bỏ qua.
 */
@Slf4j
@Component
@RequiredArgsConstructor
class AdminBootstrap implements ApplicationRunner {

    private final UserAccountRepository accounts;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String email;

    @Value("${app.admin.password:}")
    private String password;

    @Override
    public void run(ApplicationArguments args) {
        if (!StringUtils.hasText(email) || !StringUtils.hasText(password) || accounts.existsPlatformAdmin()) {
            return;
        }
        accounts.save(new PlatformAdminAccount(email.strip(), passwordEncoder.encode(password), "Quản trị nền tảng"));
        log.info("Created platform admin account {}", email);
    }
}
