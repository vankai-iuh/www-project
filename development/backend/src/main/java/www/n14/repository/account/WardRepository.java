package www.n14.repository.account;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.account.Ward;

public interface WardRepository extends JpaRepository<Ward, Long> {

    @Query("select distinct w.province from Ward w order by w.province")
    List<String> findProvinces();

    List<Ward> findByProvinceOrderByName(String province);
}
