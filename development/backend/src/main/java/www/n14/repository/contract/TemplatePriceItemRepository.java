package www.n14.repository.contract;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.contract.TemplatePriceItem;

/** Bảng giá mẫu (BR-16.10); mọi truy vấn kèm supplierId của người gọi. */
public interface TemplatePriceItemRepository extends JpaRepository<TemplatePriceItem, Long> {

    @EntityGraph(attributePaths = "mealPackage")
    List<TemplatePriceItem> findBySupplierIdOrderById(Long supplierId);

    Optional<TemplatePriceItem> findBySupplierIdAndMealPackageId(Long supplierId, Long mealPackageId);
}
