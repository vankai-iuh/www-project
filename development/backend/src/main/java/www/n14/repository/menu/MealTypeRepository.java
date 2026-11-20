package www.n14.repository.menu;

import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.menu.MealType;

public interface MealTypeRepository extends JpaRepository<MealType, Long> {

    boolean existsByNameIgnoreCase(String name);
}
