package www.n14.service.notification;

import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.notification.NotificationViews.NotificationItem;
import www.n14.dto.notification.NotificationViews.NotificationList;
import www.n14.dto.notification.NotificationViews.UnreadCount;
import www.n14.exception.BusinessException;
import www.n14.repository.notification.NotificationOutboxRepository;

/** UC-41 luồng 1b, 1c, BR-41.5: thông báo trong hệ thống của chính người dùng (thiết kế đợt 9 mục 4). */
@Service
@RequiredArgsConstructor
public class NotificationService {

    static final String NOT_FOUND = "Không tìm thấy thông báo.";

    private final NotificationOutboxRepository outbox;
    private final Clock clock;

    @Transactional(readOnly = true)
    public NotificationList list(long accountId) {
        return new NotificationList(unread(accountId), outbox.findTop30ByUserAccountIdAndInAppTrueOrderByIdDesc(accountId)
                .stream().map(n -> new NotificationItem(n.getId(), n.getSubject(), n.getLinkPath(), n.getCreatedAt(),
                        n.getReadAt() != null)).toList());
    }

    @Transactional
    public UnreadCount read(long accountId, long id) {
        outbox.findByIdAndUserAccountIdAndInAppTrue(id, accountId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND)).markRead(clock.instant());
        outbox.flush();
        return new UnreadCount(unread(accountId));
    }

    @Transactional
    public UnreadCount readAll(long accountId) {
        outbox.markAllRead(accountId, clock.instant());
        return new UnreadCount(0);
    }

    private long unread(long accountId) {
        return outbox.countByUserAccountIdAndInAppTrueAndReadAtIsNull(accountId);
    }
}
