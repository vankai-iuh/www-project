package www.n14.repository.payment;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.payment.Statement;

public interface StatementRepository extends JpaRepository<Statement, Long> {

    @Query("""
            select s from Statement s join fetch s.contract c join fetch c.partnership p join fetch p.company
              join fetch p.supplier where s.supplier.id = :supplierId order by s.createdAt desc, s.id desc""")
    List<Statement> findForSupplier(Long supplierId);

    /** BR-22.4: doanh nghiệp không thấy bảng kê nháp. */
    @Query("""
            select s from Statement s join fetch s.contract c join fetch c.partnership p join fetch p.company
              join fetch p.supplier where p.company.id = :companyId
              and s.status <> www.n14.entity.payment.StatementStatus.DRAFT order by s.createdAt desc, s.id desc""")
    List<Statement> findForCompany(Long companyId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Statement s where s.id = :id")
    Optional<Statement> lockById(Long id);

    boolean existsByContractIdAndPeriodStart(Long contractId, java.time.LocalDate periodStart);

    /** BR-22.8: bảng kê đã gửi chưa thu đủ, qua hạn (hạn trước hôm nay). */
    @Query("""
            select s from Statement s where s.dueDate < :today and s.status in
              (www.n14.entity.payment.StatementStatus.UNPAID, www.n14.entity.payment.StatementStatus.PARTIALLY_PAID)""")
    List<Statement> findOverdue(java.time.LocalDate today);
}
