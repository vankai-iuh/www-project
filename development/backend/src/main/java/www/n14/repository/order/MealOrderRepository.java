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
}
