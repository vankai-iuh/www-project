package www.n14.repository.menu;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.menu.DishCategory;

public interface DishCategoryRepository extends JpaRepository<DishCategory, Long> {

    List<DishCategory> findBySupplierIdOrderById(Long supplierId);

    /** Nhóm chỉ đọc, sửa được qua đúng nhà cung cấp sở hữu (chống IDOR). */
    Optional<DishCategory> findByIdAndSupplierId(Long id, Long supplierId);

    List<DishCategory> findBySupplierIdAndIdIn(Long supplierId, Collection<Long> ids);

    /** BR-25.6: tên nhóm duy nhất trong một nhà cung cấp, không phân biệt hoa thường; exceptId null khi tạo mới. */
    @Query("""
            select count(c) > 0 from DishCategory c
            where c.supplier.id = :supplierId and lower(c.name) = lower(:name)
              and (:exceptId is null or c.id <> :exceptId)""")
    boolean nameTaken(Long supplierId, String name, Long exceptId);
}
