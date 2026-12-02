package www.n14.service.notification;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import www.n14.config.MailProperties;
import www.n14.entity.account.UserAccount;
import www.n14.entity.notification.NotificationOutbox;
import www.n14.repository.notification.NotificationOutboxRepository;

/**
 * Ghi email vào hàng đợi trong cùng giao dịch nghiệp vụ (0.6): nghiệp vụ rollback thì email không gửi;
 * SMTP chậm hay lỗi không làm hỏng nghiệp vụ. Tác vụ OutboxSender gửi sau.
 * shortcut: chưa có thông báo trong hệ thống (chuông, UC-41); thêm khi UC đầu tiên cần, theo cách B của 0.6.
 */
@Service
@RequiredArgsConstructor
public class EmailService {

    private final NotificationOutboxRepository outbox;
    private final TemplateEngine templates;
    private final MailProperties mail;

    /** Bắt buộc gọi trong giao dịch nghiệp vụ. Trùng dedupeKey thì bỏ qua (NFR-13). */
    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueue(String eventType, UserAccount to, String subject, String template,
            Map<String, Object> variables, String dedupeKey) {
        enqueue(eventType, to, subject, template, variables, dedupeKey, null, null);
    }

    /** Tổ chức mà email được gửi thay: tên hiển thị "<name> qua <nền tảng>", Reply-To là replyTo. */
    public record OnBehalf(String name, String replyTo) {}

    /** Như trên, gửi thay một tổ chức (vd lời mời hợp tác của doanh nghiệp). */
    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueue(String eventType, UserAccount to, String subject, String template,
            Map<String, Object> variables, String dedupeKey, OnBehalf sender) {
        save(eventType, to, subject, template, variables, dedupeKey, null, null, sender);
    }

    /** Như trên, kèm một file đã lưu (FileStorage) đọc lúc gửi; attachmentKey null là không đính kèm. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueue(String eventType, UserAccount to, String subject, String template,
            Map<String, Object> variables, String dedupeKey, String attachmentKey, String attachmentName) {
        save(eventType, to, subject, template, variables, dedupeKey, attachmentKey, attachmentName, null);
    }

    private void save(String eventType, UserAccount to, String subject, String template, Map<String, Object> variables,
            String dedupeKey, String attachmentKey, String attachmentName, OnBehalf sender) {
        if (outbox.existsByDedupeKey(dedupeKey)) {
            return;
        }
        Context context = new Context();
        context.setVariables(variables);
        context.setVariable("fullName", to.getFullName());
        String body = templates.process("mail/" + template, context);
        outbox.save(new NotificationOutbox(eventType, to, subject, body, dedupeKey).attach(attachmentKey, attachmentName)
                .inApp(appPath(variables.get("link")))
                .onBehalf(sender == null ? null : sender.name(), sender == null ? null : sender.replyTo()));
    }

    /** UC-41: liên kết tới một trang của ứng dụng thành thông báo trong hệ thống; liên kết chứa token thì không (bảo mật). */
    String appPath(Object link) {
        String base = mail.linkBaseUrl();
        return link instanceof String s && s.startsWith(base) && !s.contains("token=") && s.length() > base.length()
                ? s.substring(base.length()) : null;
    }

    /** Link tới một trang của frontend không kèm token, vd page("/supplier/invitations/5"). */
    public String page(String path) {
        return mail.linkBaseUrl() + path;
    }

    /** Link tới một trang của frontend, vd link("/activate", token). */
    public String link(String path, String token) {
        return mail.linkBaseUrl() + path + "?token=" + token;
    }
}
