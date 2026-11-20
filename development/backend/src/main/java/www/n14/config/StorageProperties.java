package www.n14.config;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Nhóm cấu hình app.storage (0.8): thư mục gốc lưu file tải lên, không phục vụ tĩnh. */
@ConfigurationProperties("app.storage")
public record StorageProperties(Path root) {
}
