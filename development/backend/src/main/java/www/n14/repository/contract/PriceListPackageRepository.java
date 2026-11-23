package www.n14.repository.contract;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.contract.PriceListPackage;

public interface PriceListPackageRepository extends JpaRepository<PriceListPackage, Long> {

    Optional<PriceListPackage> findByIdAndPriceListVersionId(Long id, Long versionId);
}
