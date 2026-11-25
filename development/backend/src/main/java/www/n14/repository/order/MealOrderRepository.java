package www.n14.repository.order;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.order.MealOrder;

public interface MealOrderRepository extends JpaRepository<MealOrder, Long> {

    /** BR-34.9: số thứ tự lớn nhất đã cấp cho hợp đồng trong ngày phục vụ; số không tái sử dụng. */
    @Query("select coalesce(max(o.seqNo), 0) from MealOrder o where o.contract.id = :contractId and o.serviceDate = :date")
    int maxSeq(Long contractId, LocalDate date);

    /** Thiết kế đợt 7 mục 8 đề xuất 11: mọi thao tác giao nhận khóa dòng đơn rồi mới kiểm trạng thái. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from MealOrder o where o.id = :id")
    Optional<MealOrder> lockById(Long id);

    @Query("""
            select distinct o from MealOrder o join fetch o.contract c join fetch c.partnership p left join fetch o.lines
            where p.supplier.id = :supplierId and o.serviceDate = :date""")
    List<MealOrder> findForSupplier(Long supplierId, LocalDate date);

    @Query("""
            select distinct o from MealOrder o join fetch o.contract c join fetch c.partnership p left join fetch o.lines
            where p.company.id = :companyId and o.serviceDate = :date""")
    List<MealOrder> findForCompany(Long companyId, LocalDate date);

    /** BR-37.9: đơn chưa hoàn thành sau ngày phục vụ. */
    @Query("""
            select distinct o from MealOrder o join fetch o.contract c join fetch c.partnership p left join fetch o.lines
            where o.serviceDate < :today and o.status <> www.n14.entity.order.OrderStatus.COMPLETED
            order by o.orderCode""")
    List<MealOrder> findOverdue(LocalDate today);

    @Query("""
            select distinct o from MealOrder o join fetch o.contract c join fetch c.partnership p left join fetch o.lines
            where p.supplier.id = :supplierId and o.serviceDate < :today
              and o.status <> www.n14.entity.order.OrderStatus.COMPLETED""")
    List<MealOrder> findOverdueForSupplier(Long supplierId, LocalDate today);

    /** UC-22 BR-22.2: đơn hoàn thành chưa vào bảng kê của một hợp đồng. */
    @Query("""
            select o from MealOrder o where o.contract.id = :contractId and o.statement is null
              and o.status = www.n14.entity.order.OrderStatus.COMPLETED order by o.serviceDate, o.orderCode""")
    List<MealOrder> findUnbilled(Long contractId);

    /** UC-22 khung "Kỳ chờ lập bảng kê": đơn hoàn thành chưa vào bảng kê của mọi hợp đồng của nhà cung cấp. */
    @Query("""
            select o from MealOrder o join fetch o.contract c join fetch c.partnership p join fetch p.company
            where p.supplier.id = :supplierId and o.statement is null
              and o.status = www.n14.entity.order.OrderStatus.COMPLETED order by c.id, o.serviceDate""")
    List<MealOrder> findUnbilledForSupplier(Long supplierId);

    @Query("""
            select distinct o from MealOrder o left join fetch o.lines join fetch o.shiftDay sd join fetch sd.mealShift ms
              join fetch ms.mealType where o.statement.id = :statementId order by o.serviceDate, o.orderCode""")
    List<MealOrder> findByStatement(Long statementId);

    /** Sổ đối soát (luồng 5a): mọi đơn của hợp đồng tới hết ngày to, kèm dòng để cộng số đặt, giao, nhận. */
    @Query("""
            select distinct o from MealOrder o left join fetch o.lines where o.contract.id = :contractId
              and o.serviceDate <= :to order by o.serviceDate""")
    List<MealOrder> findForLedger(Long contractId, LocalDate to);
}
