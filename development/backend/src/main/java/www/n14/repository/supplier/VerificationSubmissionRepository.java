package www.n14.repository.supplier;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.supplier.VerificationSubmission;

public interface VerificationSubmissionRepository extends JpaRepository<VerificationSubmission, Long> {

    /**
     * BR-06.5: lần gửi mới nhất (theo submittedAt, rồi id) của mỗi nhà cung cấp PENDING_VERIFICATION,
     * nếu đang SUBMITTED hoặc RESUBMITTED; cũ nhất lên trước.
     */
    @Query("""
            select v from VerificationSubmission v join fetch v.supplier s
            where s.status = www.n14.entity.supplier.SupplierStatus.PENDING_VERIFICATION
              and v.status in (www.n14.entity.supplier.SubmissionStatus.SUBMITTED,
                               www.n14.entity.supplier.SubmissionStatus.RESUBMITTED)
              and not exists (select 1 from VerificationSubmission n where n.supplier = s
                  and (n.submittedAt > v.submittedAt or (n.submittedAt = v.submittedAt and n.id > v.id)))
            order by v.submittedAt, v.id""")
    List<VerificationSubmission> findAwaitingReview();

    /** Lịch sử các lần gửi, mới nhất trước (UC-06 bước 4, BR-06.4). */
    @EntityGraph(attributePaths = "reviewer")
    List<VerificationSubmission> findBySupplierIdOrderBySubmittedAtDescIdDesc(Long supplierId);

    Optional<VerificationSubmission> findFirstBySupplierIdOrderBySubmittedAtDescIdDesc(Long supplierId);

    Optional<VerificationSubmission> findByIdAndSupplierId(Long id, Long supplierId);
}
