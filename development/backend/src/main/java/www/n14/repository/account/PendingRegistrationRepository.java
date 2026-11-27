package www.n14.repository.account;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.account.OrganizationType;
import www.n14.entity.account.PendingRegistration;
import www.n14.entity.account.RegistrationStatus;

public interface PendingRegistrationRepository extends JpaRepository<PendingRegistration, Long> {

    @EntityGraph(attributePaths = "userAccount")
    Optional<PendingRegistration> findByOrganizationTypeAndTaxCodeAndStatus(
            OrganizationType type, String taxCode, RegistrationStatus status);

    /** Khóa dòng: hai lần gửi lại cùng lúc chạy lần lượt, lần sau thấy link vừa gửi và bị chặn. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PendingRegistration p where p.id = :id")
    Optional<PendingRegistration> findForUpdate(Long id);

    Optional<PendingRegistration> findByUserAccountIdAndStatus(Long accountId, RegistrationStatus status);

    List<PendingRegistration> findByStatusAndCreatedAtBefore(RegistrationStatus status, Instant before);
}
