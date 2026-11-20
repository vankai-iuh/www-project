package www.n14.repository.supplier;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.supplier.Partnership;
import www.n14.entity.supplier.PartnershipStatus;

public interface PartnershipRepository extends JpaRepository<Partnership, Long> {

    /** Chỉ mục ux_partnership_active bảo đảm mỗi cặp có tối đa một quan hệ ACTIVE. */
    Optional<Partnership> findByCompanyIdAndSupplierIdAndStatus(Long companyId, Long supplierId,
            PartnershipStatus status);

    boolean existsByCompanyIdAndSupplierIdAndStatus(Long companyId, Long supplierId, PartnershipStatus status);
}
