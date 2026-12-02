package www.n14.repository.order;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.order.MealRegistration;
import www.n14.entity.order.RegistrationStatus;

public interface MealRegistrationRepository extends JpaRepository<MealRegistration, Long> {

    /** BR-32.4: lượt chưa hủy của nhân viên cho một loại bữa trong ngày (mọi nhà cung cấp). */
    @Query("""
            select r from MealRegistration r where r.employee.id = :employeeId and r.serviceDate = :date
            and r.mealType.id = :mealTypeId and r.status <> www.n14.entity.order.RegistrationStatus.CANCELLED""")
    Optional<MealRegistration> findActive(Long employeeId, LocalDate date, Long mealTypeId);

    /** Bước 2: lượt chưa hủy của nhân viên trong khoảng ngày đang xem. */
    @Query("""
            select r from MealRegistration r where r.employee.id = :employeeId and r.serviceDate between :from and :to
            and r.status <> www.n14.entity.order.RegistrationStatus.CANCELLED""")
    List<MealRegistration> findActiveBetween(Long employeeId, LocalDate from, LocalDate to);

    Optional<MealRegistration> findByIdAndEmployeeId(Long id, Long employeeId);

    /** BR-32.14: mọi lượt của nhân viên trong khoảng ngày, kể cả đã chốt và đã hủy, mới nhất trước. */
    @Query("""
            select r from MealRegistration r join fetch r.mealType join fetch r.portion p join fetch p.mealPackage
            join fetch r.shiftDay d join fetch d.weeklyMenu w join fetch w.contract c join fetch c.partnership pa
            join fetch pa.supplier
            where r.employee.id = :employeeId and r.serviceDate between :from and :to
            order by r.serviceDate desc, r.id desc""")
    List<MealRegistration> findForEmployee(Long employeeId, LocalDate from, LocalDate to);

    /** BR-38.7: các lượt đã chốt vào một đơn, theo mã nhân viên. */
    @Query("""
            select r from MealRegistration r join fetch r.employee e join fetch e.department
            join fetch r.portion p join fetch p.mealPackage
            where r.mealOrder.id = :orderId order by e.employeeCode, r.id""")
    List<MealRegistration> findForOrder(Long orderId);

    List<MealRegistration> findByShiftDayIdAndStatusOrderById(Long shiftDayId, RegistrationStatus status);

    /** BR-04.7: vô hiệu hóa nhân viên thì hủy các lượt PLACED (ca chưa chốt); lượt LOCKED giữ nguyên. */
    @Modifying
    @Query("""
            update MealRegistration r set r.status = www.n14.entity.order.RegistrationStatus.CANCELLED, r.updatedAt = :now
            where r.employee.id = :employeeId and r.status = www.n14.entity.order.RegistrationStatus.PLACED""")
    int cancelPlaced(Long employeeId, Instant now);

    /** BR-21.7, BR-21.9: lượt chưa chốt của hợp đồng có ngày phục vụ sau after. */
    @Query("""
            select r from MealRegistration r join fetch r.employee join fetch r.mealType
            where r.shiftDay.weeklyMenu.contract.id = :contractId and r.serviceDate > :after
            and r.status = www.n14.entity.order.RegistrationStatus.PLACED order by r.serviceDate, r.id""")
    List<MealRegistration> findPlacedForContractAfter(Long contractId, LocalDate after);
}
