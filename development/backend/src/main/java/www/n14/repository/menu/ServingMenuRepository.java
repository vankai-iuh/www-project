package www.n14.repository.menu;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.contract.ContractStatus;
import www.n14.entity.menu.ServingMenu;

/** Thực đơn phục vụ; bản đã xóa mềm coi như không có (thiết kế đợt 6 mục 8, đề xuất 4). */
public interface ServingMenuRepository extends JpaRepository<ServingMenu, Long> {

    @Query("""
            select m from ServingMenu m
            where m.id = :id and m.deletedAt is null and m.mealShift.contract.partnership.supplier.id = :supplierId""")
    Optional<ServingMenu> findForSupplier(Long id, Long supplierId);

    /** BR-16.13: thực đơn phục vụ chưa xóa của các hợp đồng thuộc cặp ở các trạng thái cho trước. */
    @Query("""
            select m from ServingMenu m join fetch m.mealShift s
            where m.deletedAt is null and s.contract.partnership.id = :partnershipId and s.contract.status in :statuses
            order by m.id""")
    List<ServingMenu> findActiveForPartnership(Long partnershipId, Collection<ContractStatus> statuses);
}
