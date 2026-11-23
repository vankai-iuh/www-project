package www.n14.repository.account;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.account.Ward;

public interface WardRepository extends JpaRepository<Ward, Long> {

    List<Ward> findByProvinceIdOrderByName(Long provinceId);
}
