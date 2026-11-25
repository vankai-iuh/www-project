package www.n14.repository.payment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.payment.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("""
            select p from Payment p join fetch p.method m left join fetch m.bank left join fetch p.receivedMethod
            where p.statement.id = :statementId order by p.id""")
    List<Payment> findForStatement(Long statementId);

    boolean existsByStatementIdAndStatus(Long statementId, www.n14.entity.payment.PaymentStatus status);

    @Query("""
            select coalesce(sum(p.amount), 0) from Payment p where p.statement.id = :statementId
              and p.status = www.n14.entity.payment.PaymentStatus.RECORDED""")
    BigDecimal recordedTotal(Long statementId);

    /** Sổ đối soát (luồng 5a): lần thu đã ghi nhận của hợp đồng tới hết ngày to. */
    @Query("""
            select p from Payment p where p.statement.contract.id = :contractId and p.paidDate <= :to
              and p.status = www.n14.entity.payment.PaymentStatus.RECORDED""")
    List<Payment> findRecordedForContract(Long contractId, LocalDate to);
}
