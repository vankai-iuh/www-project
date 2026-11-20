package www.n14.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Tài khoản quản trị nền tảng đầu tiên (BR-03.9); không khai thì không tạo. */
@ConfigurationProperties("app.admin")
public record AdminProperties(String email, String password) {
}
