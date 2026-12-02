package www.n14.scheduler;

import jakarta.mail.MessagingException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import www.n14.config.MailProperties;
import www.n14.entity.notification.NotificationOutbox;
import www.n14.file.FileStorage;
import www.n14.repository.notification.NotificationOutboxRepository;

/**
 * Gửi email trong hàng đợi (0.6 bước 5). Gửi SMTP nằm ngoài giao dịch; mỗi dòng ghi kết quả trong
 * giao dịch ngắn riêng, nên một email lỗi không ảnh hưởng các email khác. Thử tối đa 5 lần (NFR-13), lần sau
 * cách lần trước 30 giây, 1, 2, 4 phút (V27) để hàng đợi quét mỗi 5 giây mà lỗi SMTP ngắn không làm hết lượt thử.
 * shortcut: không khóa dòng (SKIP LOCKED) vì ứng dụng chạy một tiến trình (ADR-004) và fixedDelay
 * không cho hai lần chạy chồng nhau; chạy nhiều tiến trình thì phải khóa dòng.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxSender {

    static final int MAX_ATTEMPTS = 5;
    static final Duration RETRY_BASE = Duration.ofSeconds(30);
    private static final Pageable BATCH = PageRequest.of(0, 20);
    private static final int ERROR_MAX_LENGTH = 500;

    private final NotificationOutboxRepository outbox;
    private final JavaMailSender mailSender;
    private final MailProperties mail;
    private final TransactionTemplate tx;
    private final Clock clock;
    private final FileStorage files;

    @Scheduled(fixedDelayString = "${app.mail.send-delay:PT5S}", initialDelayString = "${app.mail.send-delay:PT5S}")
    public void sendPending() {
        for (NotificationOutbox email : outbox.findDue(MAX_ATTEMPTS, Instant.now(clock), BATCH)) {
            String error = send(email);
            tx.executeWithoutResult(s -> {
                NotificationOutbox row = outbox.findById(email.getId()).orElseThrow();
                if (error == null) {
                    row.markSent(Instant.now(clock));
                } else {
                    // Lần lỗi thứ n chờ RETRY_BASE x 2^(n-1).
                    row.markFailed(error, Instant.now(clock).plus(RETRY_BASE.multipliedBy(1L << row.getAttempts())));
                }
            });
        }
    }

    /**
     * Trả null khi gửi được, ngược lại là câu lỗi ngắn để ghi vào dòng hàng đợi.
     */
    private String send(NotificationOutbox email) {
        try {
            var message = mailSender.createMimeMessage();
            boolean attachment = email.getAttachmentFileKey() != null;
            // MimeMessageHelper hỗ trợ định dạng nội dung mail phức tạp như: HTML, attachment, image...
            var helper = new MimeMessageHelper(message, attachment, "UTF-8"); // helper giữ một THAM CHIẾU đến chính đối tượng message
            if (email.getSenderName() == null) {
                helper.setFrom(mail.from());
            } else {
                // Địa chỉ vẫn của nền tảng (không giả tên miền tổ chức), chỉ tên hiển thị và Reply-To là của tổ chức.
                String name = (email.getSenderName() + " qua " + mail.platformName()).replaceAll("[\\r\\n]+", " ");
                helper.setFrom(mail.from(), name);
            }
            if (email.getReplyTo() != null) {
                helper.setReplyTo(email.getReplyTo());
            }
            helper.setTo(email.getRecipientEmail());
            helper.setSubject(email.getSubject().replaceAll("[\\r\\n]+", " "));   // tên tổ chức có xuống dòng không tách header
            helper.setText(email.getBody(), true);

            // Gửi mail với file đính kèm
            if (attachment) {
                // File thiếu trên đĩa làm send ném MailException: ghi lỗi, thử lại như lỗi SMTP.
                helper.addAttachment(email.getAttachmentName(),
                        new FileSystemResource(files.resolve(email.getAttachmentFileKey())));
            }
            mailSender.send(message);
            return null;
        } catch (MailException | MessagingException | java.io.UnsupportedEncodingException e) {
            log.warn("Sending outbox email {} failed (attempt {}): {}", email.getId(), email.getAttempts() + 1,
                    e.getMessage());
            String msg = String.valueOf(e.getMessage());
            return msg.length() > ERROR_MAX_LENGTH ? msg.substring(0, ERROR_MAX_LENGTH) : msg;
        }
    }
}
