package www.n14.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Nhóm cấu hình app.mail (0.6). linkBaseUrl là địa chỉ frontend dùng để ghép link trong email
 * (khi phát triển http://localhost:5173). platformName là tên nền tảng trong tên hiển thị người gửi.
 */
@ConfigurationProperties("app.mail")
public record MailProperties(String from, String linkBaseUrl, @DefaultValue("E-Catering") String platformName) {
}
