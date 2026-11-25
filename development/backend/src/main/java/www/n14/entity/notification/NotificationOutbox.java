package www.n14.entity.notification;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.account.UserAccount;

/** Một email chờ gửi (0.6): ghi cùng giao dịch nghiệp vụ, tác vụ nền gửi sau. */
@Entity
@Table(name = "notification_outbox")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationOutbox {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String eventType;
    private String recipientEmail;
    private String subject;
    private String body;
    private String dedupeKey;
    private int attempts;
    private Instant sentAt;
    private String lastError;
    /** File đính kèm đọc khi gửi (thiết kế đợt 5 mục 8, đề xuất 14). */
    private String attachmentFileKey;
    private String attachmentName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_account_id")
    private UserAccount userAccount;

    public NotificationOutbox(String eventType, UserAccount to, String subject, String body, String dedupeKey) {
        this.eventType = eventType;
        this.userAccount = to;
        this.recipientEmail = to.getEmail();
        this.subject = subject;
        this.body = body;
        this.dedupeKey = dedupeKey;
    }

    public NotificationOutbox attach(String fileKey, String name) {
        this.attachmentFileKey = fileKey;
        this.attachmentName = name;
        return this;
    }

    public void markSent(Instant now) {
        this.sentAt = now;
        this.lastError = null;
    }

    public void markFailed(String error) {
        this.attempts++;
        this.lastError = error;
    }
}
