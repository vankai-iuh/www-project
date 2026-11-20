package www.n14.repository.menu;

import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.menu.DishCategory;

public interface DishCategoryRepository extends JpaRepository<DishCategory, Long> {
}
