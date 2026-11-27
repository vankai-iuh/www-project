package www.n14.repository.notification;

import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.notification.NotificationOutbox;

public interface NotificationOutboxRepository extends JpaRepository<NotificationOutbox, Long> {

    boolean existsByDedupeKey(String dedupeKey);

    /** Email chưa gửi, còn lượt thử và đã tới giờ thử lại. */
    @Query("""
            select o from NotificationOutbox o
            where o.sentAt is null and o.attempts < :maxAttempts and (o.nextAttemptAt is null or o.nextAttemptAt <= :now)
            order by o.id""")
    List<NotificationOutbox> findDue(int maxAttempts, Instant now, Pageable page);

    @Modifying
    @Query("delete from NotificationOutbox o where o.userAccount.id = :accountId")
    void deleteByAccount(Long accountId);

    /** UC-41 BR-41.5: 30 thông báo mới nhất của người dùng. */
    List<NotificationOutbox> findTop30ByUserAccountIdAndInAppTrueOrderByIdDesc(Long userAccountId);

    long countByUserAccountIdAndInAppTrueAndReadAtIsNull(Long userAccountId);

    java.util.Optional<NotificationOutbox> findByIdAndUserAccountIdAndInAppTrue(Long id, Long userAccountId);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("""
            update NotificationOutbox n set n.readAt = :now
            where n.userAccount.id = :userAccountId and n.inApp = true and n.readAt is null""")
    int markAllRead(Long userAccountId, java.time.Instant now);
}
