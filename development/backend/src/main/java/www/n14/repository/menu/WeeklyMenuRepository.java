package www.n14.repository.menu;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.menu.WeeklyMenu;

/** Thực đơn tuần; đọc theo id luôn kèm supplierId của người gọi (0.5, chống IDOR). */
public interface WeeklyMenuRepository extends JpaRepository<WeeklyMenu, Long> {

    @Query("select w from WeeklyMenu w where w.id = :id and w.contract.partnership.supplier.id = :supplierId")
    Optional<WeeklyMenu> findForSupplier(Long id, Long supplierId);

    List<WeeklyMenu> findByContractIdOrderByWeekStartDateDesc(Long contractId);

    Optional<WeeklyMenu> findByContractIdAndWeekStartDate(Long contractId, LocalDate weekStartDate);

    /** Gọi sau khi đã kiểm quyền sở hữu: công bố chạy lần lượt (NFR-14). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from WeeklyMenu w where w.id = :id")
    Optional<WeeklyMenu> lockById(Long id);
}
