package www.n14.repository.contract;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.contract.PriceListStatus;
import www.n14.entity.contract.PriceListVersion;

/** Phiên bản bảng giá; đọc theo id luôn kèm supplierId hoặc companyId của người gọi (0.5, chống IDOR). */
public interface PriceListVersionRepository extends JpaRepository<PriceListVersion, Long> {

    @Query("""
            select v from PriceListVersion v join fetch v.partnership p join fetch p.company
            where p.supplier.id = :supplierId and (:status is null or v.status = :status) order by v.id desc""")
    List<PriceListVersion> findForSupplier(Long supplierId, PriceListStatus status);

    /** Doanh nghiệp không thấy bản nháp (thiết kế đợt 5 mục 8, đề xuất 8). */
    @Query("""
            select v from PriceListVersion v join fetch v.partnership p join fetch p.supplier
            where p.company.id = :companyId and v.status <> www.n14.entity.contract.PriceListStatus.DRAFT
              and (:status is null or v.status = :status) order by v.id desc""")
    List<PriceListVersion> findForCompany(Long companyId, PriceListStatus status);

    @Query("select v from PriceListVersion v where v.id = :id and v.partnership.supplier.id = :supplierId")
    Optional<PriceListVersion> findForSupplier(Long id, Long supplierId);

    @Query("select v from PriceListVersion v where v.id = :id and v.partnership.company.id = :companyId")
    Optional<PriceListVersion> findForCompany(Long id, Long companyId);

    /** Gọi sau khi đã kiểm quyền sở hữu: các thao tác đổi trạng thái chạy lần lượt (NFR-14). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from PriceListVersion v where v.id = :id")
    Optional<PriceListVersion> lockById(Long id);

    List<PriceListVersion> findByPartnershipId(Long partnershipId);

    List<PriceListVersion> findByPartnershipIdIn(Collection<Long> partnershipIds);

    @Query("select coalesce(max(v.versionNo), 0) from PriceListVersion v where v.partnership.id = :partnershipId")
    int maxVersionNo(Long partnershipId);

    /** PriceLookup.versionFor: phiên bản đã xác nhận có ngày hiệu lực lớn nhất không sau ngày phục vụ. */
    Optional<PriceListVersion> findFirstByPartnershipIdAndStatusInAndEffectiveDateLessThanEqualOrderByEffectiveDateDescVersionNoDesc(
            Long partnershipId, Collection<PriceListStatus> statuses, LocalDate date);

    long countByPartnershipCompanyIdAndStatus(Long companyId, PriceListStatus status);

    /** Thiết kế đợt 5 mục 6.1: số cặp đang hợp tác có phiên bản được cấp số mới nhất bị từ chối. */
    @Query(value = """
            select count(*) from partnership pa
            where pa.supplier_id = :supplierId and pa.status = 'ACTIVE'
              and (select v.status from price_list_version v where v.partnership_id = pa.id and v.version_no is not null
                   order by v.version_no desc limit 1) = 'REJECTED'""", nativeQuery = true)
    long countRejectedPairs(Long supplierId);

    /** BR-16.9: quan hệ hợp tác kết thúc thì phiên bản chờ xác nhận bị hủy. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update PriceListVersion v set v.status = www.n14.entity.contract.PriceListStatus.CANCELLED,
                v.version = v.version + 1
            where v.partnership.id = :partnershipId and v.status = www.n14.entity.contract.PriceListStatus.PENDING""")
    int cancelPending(Long partnershipId);

    /**
     * BR-17.4 (nút thay tác vụ 00:00): phiên bản đang áp dụng và phiên bản đã xác nhận cũ hơn của cặp sang đã thay
     * thế. Không xóa bộ nhớ đệm để phiên bản đang chuyển ACTIVE vẫn được quản lý.
     */
    @Modifying(flushAutomatically = true)
    @Query("""
            update PriceListVersion v set v.status = www.n14.entity.contract.PriceListStatus.SUPERSEDED,
                v.version = v.version + 1
            where v.partnership.id = :partnershipId and v.id <> :id and v.effectiveDate <= :effectiveDate
              and v.status in (www.n14.entity.contract.PriceListStatus.ACTIVE,
                               www.n14.entity.contract.PriceListStatus.CONFIRMED)""")
    int supersedeBefore(Long partnershipId, Long id, LocalDate effectiveDate);

    /** BR-17.4 (tác vụ, thiết kế đợt 7 mục 2.2): phiên bản đã xác nhận tới ngày hiệu lực, cũ trước. */
    @Query("""
            select v.id from PriceListVersion v
            where v.status = www.n14.entity.contract.PriceListStatus.CONFIRMED and v.effectiveDate <= :today
            order by v.effectiveDate, v.versionNo""")
    List<Long> findDueActivations(LocalDate today);
}
