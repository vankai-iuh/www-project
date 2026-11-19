package www.n14.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Tác vụ theo lịch và đồng hồ giờ Việt Nam (hướng dẫn 0.7). Kiểm thử thay bean Clock để giả lập giờ. */
@Configuration
@EnableScheduling
public class SchedulingConfig {

    public static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @Bean
    Clock clock() {
        return Clock.system(ZONE);
    }
}
