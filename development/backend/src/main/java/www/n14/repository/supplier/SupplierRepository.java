package www.n14.repository.supplier;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.supplier.Supplier;
import www.n14.entity.supplier.SupplierStatus;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    /** Mọi dòng supplier đều là nhà cung cấp đã kích hoạt (BR-02.1, chỉ mục ux_supplier_tax_code). */
    boolean existsByTaxCode(String taxCode);

    /** Mã số thuế đã thuộc nhà cung cấp khác (UC-11 ngoại lệ 1a.2.1). */
    boolean existsByTaxCodeAndIdNot(String taxCode, Long id);

    /**
     * Khóa dòng nhà cung cấp tới hết giao dịch khi sửa hồ sơ (UC-11): hai yêu cầu cùng lúc chạy lần lượt, nên
     * giới hạn 10 ảnh và "gửi lại chỉ một lần" kiểm trên dữ liệu mới nhất (NFR-14).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Supplier s where s.id = :id")
    Optional<Supplier> findForUpdate(Long id);

    long countByStatus(SupplierStatus status);
}
