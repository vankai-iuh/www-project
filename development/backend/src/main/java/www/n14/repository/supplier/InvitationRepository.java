package www.n14.repository.supplier;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.supplier.Invitation;
import www.n14.entity.supplier.InvitationStatus;

/**
 * Mọi truy vấn đều kèm companyId hoặc supplierId của người gọi (0.5, chống
 * IDOR).
 */
public interface InvitationRepository extends JpaRepository<Invitation, Long> {

        /**
         * Lời mời đang chờ giữa hai bên (UC-13 ngoại lệ 2.1); chỉ mục
         * ux_invitation_pending bảo đảm có tối đa một.
         */
        Optional<Invitation> findFirstByCompanyIdAndSupplierIdAndStatusIn(Long companyId, Long supplierId,
                        Collection<InvitationStatus> statuses);

        @EntityGraph(attributePaths = "supplier")
        List<Invitation> findByCompanyIdAndStatusInOrderByCreatedAtDescIdDesc(Long companyId,
                        Collection<InvitationStatus> statuses);

        @EntityGraph(attributePaths = "company")
        List<Invitation> findBySupplierIdAndStatusInOrderByCreatedAtDescIdDesc(Long supplierId,
                        Collection<InvitationStatus> statuses);

        @EntityGraph(attributePaths = { "company", "company.address" })
        Optional<Invitation> findByIdAndSupplierId(Long id, Long supplierId);

        /**
         * Hủy, chấp nhận, từ chối khóa dòng lời mời: hai thao tác cùng lúc chạy lần
         * lượt, người sau đọc trạng thái mới.
         */
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("select i from Invitation i where i.id = :id and i.company.id = :companyId")
        Optional<Invitation> lockForCompany(Long id, Long companyId);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("select i from Invitation i where i.id = :id and i.supplier.id = :supplierId")
        Optional<Invitation> lockForSupplier(Long id, Long supplierId);

        /**
         * BR-14.1: đổi trạng thái có điều kiện nên không xung đột với lần hủy chạy cùng
         * lúc.
         */
        @Modifying(flushAutomatically = true, clearAutomatically = true)
        @Query("""
                        update Invitation i set i.status = www.n14.entity.supplier.InvitationStatus.VIEWED, i.version = i.version + 1
                        where i.id = :id and i.supplier.id = :supplierId
                          and i.status = www.n14.entity.supplier.InvitationStatus.SENT""")
        int markViewed(Long id, Long supplierId);

        /** BR-13.7: UC-42 gọi khi khóa doanh nghiệp. */
        @Modifying(flushAutomatically = true, clearAutomatically = true)
        @Query("""
                        update Invitation i set i.status = www.n14.entity.supplier.InvitationStatus.CANCELLED,
                            i.version = i.version + 1
                        where i.company.id = :companyId and i.status in :statuses""")
        int cancelAll(Long companyId, Collection<InvitationStatus> statuses);

        long countBySupplierIdAndStatus(Long supplierId, InvitationStatus status);

        long countByCompanyIdAndStatusIn(Long companyId, Collection<InvitationStatus> statuses);
}
