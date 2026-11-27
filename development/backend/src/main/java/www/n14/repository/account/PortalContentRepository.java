package www.n14.repository.account;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.account.PortalContent;

public interface PortalContentRepository extends JpaRepository<PortalContent, Short> {

    /** Hai quản trị cùng lưu thì chạy lần lượt; người sau so phiên bản với bản vừa ghi. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PortalContent p where p.id = :id")
    Optional<PortalContent> findForUpdate(Short id);
}
