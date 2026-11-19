package www.n14.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import www.n14.service.account.RegistrationService;

/** UC-01 luồng 6b: hủy bản đăng ký quá 7 ngày, chạy 00:30 hằng ngày. Chạy lại không gây hại (NFR-06). */
@Slf4j
@Component
@RequiredArgsConstructor
class RegistrationCleanupJob {

    private final RegistrationService registrations;

    @Scheduled(cron = "0 30 0 * * *", zone = "Asia/Ho_Chi_Minh")
    void cancelExpiredRegistrations() {
        int cancelled = registrations.cancelExpired();
        if (cancelled > 0) {
            log.info("Cancelled {} expired company registrations", cancelled);
        }
    }
}
