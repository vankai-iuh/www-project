package www.n14.repository.contract;

import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.contract.ContractTemplate;

public interface ContractTemplateRepository extends JpaRepository<ContractTemplate, Long> {
}
