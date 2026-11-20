package www.n14.repository.account;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.account.CompanyLockLog;

public interface CompanyLockLogRepository extends JpaRepository<CompanyLockLog, Long> {

    @EntityGraph(attributePaths = "company")
    List<CompanyLockLog> findTop5ByOrderByOccurredAtDescIdDesc();
}
