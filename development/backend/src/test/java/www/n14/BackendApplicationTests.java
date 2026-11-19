package www.n14;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Ngữ cảnh khởi động được: Flyway chạy migration, Hibernate đối chiếu entity với bảng (ddl-auto: validate). */
@SpringBootTest
@ActiveProfiles("test")
class BackendApplicationTests {

    @Test
    void contextLoads() {
    }
}
