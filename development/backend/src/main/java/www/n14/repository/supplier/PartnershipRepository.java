package www.n14.repository.supplier;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.supplier.Partnership;
import www.n14.entity.supplier.PartnershipStatus;

public interface PartnershipRepository extends JpaRepository<Partnership, Long> {

    /** Chỉ mục ux_partnership_active bảo đảm mỗi cặp có tối đa một quan hệ ACTIVE. */
    Optional<Partnership> findByCompanyIdAndSupplierIdAndStatus(Long companyId, Long supplierId,
            PartnershipStatus status);

    boolean existsByCompanyIdAndSupplierIdAndStatus(Long companyId, Long supplierId, PartnershipStatus status);

    /** UC-16 trang đối tác: đọc theo id luôn kèm tổ chức của người gọi (0.5). */
    @EntityGraph(attributePaths = {"company", "company.address"})
    Optional<Partnership> findByIdAndSupplierId(Long id, Long supplierId);

    @EntityGraph(attributePaths = "supplier")
    Optional<Partnership> findByIdAndCompanyId(Long id, Long companyId);

    @EntityGraph(attributePaths = "company")
    List<Partnership> findBySupplierIdAndStatusOrderByCompanyLegalNameAscIdAsc(Long supplierId,
            PartnershipStatus status);

    @EntityGraph(attributePaths = "supplier")
    List<Partnership> findByCompanyIdAndStatusOrderBySupplierDisplayNameAscIdAsc(Long companyId,
            PartnershipStatus status);

    /** Tạo, gửi, áp dụng bảng giá của một cặp chạy lần lượt (UC-16, BR-16.6). Gọi sau khi đã kiểm quyền sở hữu. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Partnership p where p.id = :id")
    Optional<Partnership> lockById(Long id);
}
