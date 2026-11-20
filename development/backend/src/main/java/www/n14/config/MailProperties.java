package www.n14.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Nhóm cấu hình app.mail (0.6). linkBaseUrl là địa chỉ frontend dùng để ghép link trong email
 * (khi phát triển http://localhost:5173).
 */
@ConfigurationProperties("app.mail")
public record MailProperties(String from, String linkBaseUrl) {
}
