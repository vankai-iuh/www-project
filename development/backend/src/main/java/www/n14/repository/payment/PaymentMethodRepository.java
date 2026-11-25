package www.n14.repository.payment;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.payment.PaymentMethod;
import www.n14.entity.payment.PaymentMethodType;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {

    @Query("select m from PaymentMethod m left join fetch m.bank where m.supplier.id = :supplierId order by m.id")
    List<PaymentMethod> findForSupplier(Long supplierId);

    @Query("select m from PaymentMethod m left join fetch m.bank where m.id = :id and m.supplier.id = :supplierId")
    Optional<PaymentMethod> findForSupplier(Long id, Long supplierId);

    boolean existsBySupplierIdAndType(Long supplierId, PaymentMethodType type);

    @Query("""
            select count(m) > 0 from PaymentMethod m where m.supplier.id = :supplierId and m.bank.id = :bankId
              and m.accountNo = :accountNo and m.id <> :exceptId""")
    boolean accountTaken(Long supplierId, Long bankId, String accountNo, Long exceptId);

    /** BR-22.12: phương thức đã dùng cho lần thu (phiếu bất kỳ trạng thái nào trỏ tới). */
    @Query(value = "select exists (select 1 from payment where payment_method_id = :id)", nativeQuery = true)
    boolean used(Long id);
}
