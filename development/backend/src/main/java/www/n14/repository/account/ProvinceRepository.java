package www.n14.repository.account;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.account.Province;

public interface ProvinceRepository extends JpaRepository<Province, Long> {

    List<Province> findAllByOrderByName();
}
