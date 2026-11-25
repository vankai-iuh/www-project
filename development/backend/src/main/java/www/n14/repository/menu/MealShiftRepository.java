package www.n14.repository.menu;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.menu.MealShift;

/** Ca ăn; đọc theo id luôn kèm supplierId của người gọi (0.5, chống IDOR). */
public interface MealShiftRepository extends JpaRepository<MealShift, Long> {

    List<MealShift> findByContractIdOrderById(Long contractId);

    @Query("select s from MealShift s where s.id = :id and s.contract.partnership.supplier.id = :supplierId")
    Optional<MealShift> findForSupplier(Long id, Long supplierId);

    /** BR-26.9: ca đã có trong thực đơn tuần đã khởi tạo thì không xóa được. */
    @Query(value = "select exists (select 1 from shift_day where meal_shift_id = :shiftId)", nativeQuery = true)
    boolean usedInWeeklyMenu(Long shiftId);
}
