package www.n14.dto.notification;

import java.time.Instant;
import java.util.List;

/** UC-41 luồng 1b, 1c (thiết kế đợt 9 mục 4, 8). */
public final class NotificationViews {

    private NotificationViews() {}

    public record NotificationItem(Long id, String title, String link, Instant createdAt, boolean read) {}

    public record NotificationList(long unread, List<NotificationItem> items) {}

    public record UnreadCount(long unread) {}
}
