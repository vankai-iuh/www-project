package www.n14.repository.supplier;

import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.supplier.Kitchen;

public interface KitchenRepository extends JpaRepository<Kitchen, Long> {
}
