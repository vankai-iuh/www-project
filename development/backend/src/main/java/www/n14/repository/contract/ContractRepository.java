package www.n14.repository.contract;

import jakarta.persistence.LockModeType;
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

    List<Contract> findByPartnershipIdIn(Collection<Long> partnershipIds);

    long countByPartnershipSupplierIdAndStatus(Long supplierId, ContractStatus status);

    long countByPartnershipCompanyIdAndStatus(Long companyId, ContractStatus status);
}
