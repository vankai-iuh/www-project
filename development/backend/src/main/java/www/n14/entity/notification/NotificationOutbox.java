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
    /** Lần thử kế tiếp sau khi gửi lỗi (V27); null là gửi được ngay. */
    private Instant nextAttemptAt;
    private Instant sentAt;
    private String lastError;
    /** File đính kèm đọc khi gửi (thiết kế đợt 5 mục 8, đề xuất 14). */
    private String attachmentFileKey;
    private String attachmentName;
    /** V29: gửi thay một tổ chức; null là email của nền tảng. */
    private String senderName;
    private String replyTo;

    /** UC-41 (V22): thông báo trong hệ thống khi email có liên kết tới một trang của ứng dụng. */
    private boolean inApp;
    private String linkPath;
    private Instant readAt;

    @jakarta.persistence.Column(insertable = false, updatable = false)
    private Instant createdAt;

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

    public NotificationOutbox onBehalf(String senderName, String replyTo) {
        this.senderName = senderName;
        this.replyTo = replyTo;
        return this;
    }

    /** linkPath null là email không hiện trong hệ thống (vd email chứa token). */
    public NotificationOutbox inApp(String linkPath) {
        this.linkPath = linkPath;
        this.inApp = linkPath != null;
        return this;
    }

    public void markRead(Instant now) {
        if (readAt == null) {
            this.readAt = now;
        }
    }

    public void markSent(Instant now) {
        this.sentAt = now;
        this.lastError = null;
    }

    public void markFailed(String error, Instant nextAttemptAt) {
        this.attempts++;
        this.lastError = error;
        this.nextAttemptAt = nextAttemptAt;
    }
}
