package www.n14.repository.account;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.account.OrganizationType;
import www.n14.entity.account.PendingRegistration;
import www.n14.entity.account.RegistrationStatus;

public interface PendingRegistrationRepository extends JpaRepository<PendingRegistration, Long> {

    @EntityGraph(attributePaths = "userAccount")
    Optional<PendingRegistration> findByOrganizationTypeAndTaxCodeAndStatus(
            OrganizationType type, String taxCode, RegistrationStatus status);

    Optional<PendingRegistration> findByUserAccountIdAndStatus(Long accountId, RegistrationStatus status);

    List<PendingRegistration> findByStatusAndCreatedAtBefore(RegistrationStatus status, Instant before);
}
