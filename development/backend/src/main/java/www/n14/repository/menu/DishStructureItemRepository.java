package www.n14.repository.menu;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.menu.DishStructureItem;
import www.n14.entity.menu.RecordStatus;

/** Nhà cung cấp sở hữu cơ cấu món lấy qua dish_category.supplier_id (NFR-10). */
public interface DishStructureItemRepository extends JpaRepository<DishStructureItem, Long> {

    @Query("""
            select i from DishStructureItem i join fetch i.dishCategory c
            where c.supplier.id = :supplierId
              and (:categoryId is null or c.id = :categoryId)
              and (:status is null or i.status = :status)
            order by c.code, i.id""")
    List<DishStructureItem> findForList(Long supplierId, Long categoryId, RecordStatus status);

    Optional<DishStructureItem> findByIdAndDishCategorySupplierId(Long id, Long supplierId);

    List<DishStructureItem> findByDishCategorySupplierIdAndIdIn(Long supplierId, Collection<Long> ids);

    @Query("""
            select count(i) > 0 from DishStructureItem i
            where i.dishCategory.id = :categoryId and lower(i.displayName) = lower(:name)
              and (:exceptId is null or i.id <> :exceptId)""")
    boolean nameTaken(Long categoryId, String name, Long exceptId);

    /** BR-28.9: đã dùng trong gói suất (mọi gói, cả bản chép), món mặc định hoặc thực đơn tuần thì không xóa. */
    @Query(value = """
            select exists (select 1 from portion_item where dish_structure_item_id = :id)
                or exists (select 1 from default_dish where dish_structure_item_id = :id)
                or exists (select 1 from menu_cell where dish_structure_item_id = :id)""", nativeQuery = true)
    boolean inUse(Long id);
}
