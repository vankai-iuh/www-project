package www.n14.repository.menu;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.menu.DishCategory;

public interface DishCategoryRepository extends JpaRepository<DishCategory, Long> {

    List<DishCategory> findBySupplierIdOrderByCode(Long supplierId);

    /** Nhóm chỉ đọc, sửa được qua đúng nhà cung cấp sở hữu (chống IDOR). */
    Optional<DishCategory> findByIdAndSupplierId(Long id, Long supplierId);

    List<DishCategory> findBySupplierIdAndIdIn(Long supplierId, Collection<Long> ids);

    boolean existsBySupplierIdAndCode(Long supplierId, String code);
}
