package www.n14.repository.contract;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.contract.Contract;
import www.n14.entity.contract.ContractStatus;

/** Hợp đồng; đọc theo id luôn kèm supplierId hoặc companyId của người gọi (0.5, chống IDOR). */
public interface ContractRepository extends JpaRepository<Contract, Long> {

    @Query("""
            select c from Contract c join fetch c.partnership p join fetch p.company
            where p.supplier.id = :supplierId and (:status is null or c.status = :status) order by c.id desc""")
    List<Contract> findForSupplier(Long supplierId, ContractStatus status);

    /** Doanh nghiệp chỉ thấy hợp đồng đã từng gửi (thiết kế đợt 5 mục 8, đề xuất 8). */
    @Query("""
            select c from Contract c join fetch c.partnership p join fetch p.supplier
            where p.company.id = :companyId and c.sentAt is not null and (:status is null or c.status = :status)
            order by c.id desc""")
    List<Contract> findForCompany(Long companyId, ContractStatus status);

    @Query("select c from Contract c where c.id = :id and c.partnership.supplier.id = :supplierId")
    Optional<Contract> findForSupplier(Long id, Long supplierId);

    @Query("select c from Contract c where c.id = :id and c.partnership.company.id = :companyId and c.sentAt is not null")
    Optional<Contract> findForCompany(Long id, Long companyId);

    /** Gọi sau khi đã kiểm quyền sở hữu: các thao tác đổi trạng thái chạy lần lượt (NFR-14). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Contract c where c.id = :id")
    Optional<Contract> lockById(Long id);

    List<Contract> findByPartnershipIdOrderByIdDesc(Long partnershipId);

    /**
     * BR-19.3, BR-21.1, BR-21.2, BR-21.7 (tác vụ, thiết kế đợt 7 mục 2.2): tới ngày bắt đầu, quá ngày kết thúc hoặc ngày
     * chấm dứt, hoặc còn tới remindBy mà chưa nhắc hết hạn.
     */
    @Query("""
            select c.id from Contract c
            where (c.status = www.n14.entity.contract.ContractStatus.CONFIRMED and c.startDate <= :today)
               or (c.status = www.n14.entity.contract.ContractStatus.ACTIVE
                   and (c.endDate < :today or (c.expiryRemindedAt is null and c.endDate <= :remindBy)))
               or (c.status = www.n14.entity.contract.ContractStatus.TERMINATING and c.terminationDate < :today)
            order by c.id""")
    List<Long> findDueTransitions(LocalDate today, LocalDate remindBy);

    /** BR-29.4: hợp đồng đã xác nhận, chưa kết thúc, có thời hạn giao với khoảng [from, to]. */
    @Query("""
            select c from Contract c where c.status in :statuses and c.startDate <= :to and c.endDate >= :from
            order by c.id""")
    List<Contract> findOverlapping(Collection<ContractStatus> statuses, LocalDate from, LocalDate to);

    List<Contract> findByPartnershipIdIn(Collection<Long> partnershipIds);

    long countByPartnershipSupplierIdAndStatus(Long supplierId, ContractStatus status);

    long countByPartnershipCompanyIdAndStatus(Long companyId, ContractStatus status);

    /** UC-42 bước 4, ngoại lệ 6.2: hợp đồng chưa kết thúc của doanh nghiệp, kể cả bản nháp chưa gửi. */
    @Query("""
            select c from Contract c join fetch c.partnership p join fetch p.supplier
            where p.company.id = :companyId and c.status in :statuses order by c.id""")
    List<Contract> findForCompanyIn(Long companyId, Collection<ContractStatus> statuses);
}
