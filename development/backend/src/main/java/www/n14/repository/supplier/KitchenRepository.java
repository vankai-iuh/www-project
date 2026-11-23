package www.n14.repository.supplier;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.supplier.Kitchen;

public interface KitchenRepository extends JpaRepository<Kitchen, Long> {

    @EntityGraph(attributePaths = "address.ward")
    Optional<Kitchen> findBySupplierIdAndCode(Long supplierId, String code);
}
