package www.n14.repository.supplier;

import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.supplier.Supplier;
import www.n14.entity.supplier.SupplierStatus;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    /** Mọi dòng supplier đều là nhà cung cấp đã kích hoạt (BR-02.1, chỉ mục ux_supplier_tax_code). */
    boolean existsByTaxCode(String taxCode);

    long countByStatus(SupplierStatus status);
}
