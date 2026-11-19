package www.n14.repository.notification;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.notification.NotificationOutbox;

public interface NotificationOutboxRepository extends JpaRepository<NotificationOutbox, Long> {

    boolean existsByDedupeKey(String dedupeKey);

    List<NotificationOutbox> findTop20BySentAtIsNullAndAttemptsLessThanOrderByIdAsc(int maxAttempts);

    @Modifying
    @Query("delete from NotificationOutbox o where o.userAccount.id = :accountId")
    void deleteByAccount(Long accountId);
}
