package www.n14.repository.contract;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.contract.ContractTerminationRequest;
import www.n14.entity.contract.TerminationStatus;

public interface ContractTerminationRequestRepository extends JpaRepository<ContractTerminationRequest, Long> {

    /** Gọi sau khi đã khóa và kiểm quyền với hợp đồng. */
    Optional<ContractTerminationRequest> findByIdAndContractId(Long id, Long contractId);

    boolean existsByContractIdAndStatus(Long contractId, TerminationStatus status);

    List<ContractTerminationRequest> findByContractIdOrderByIdDesc(Long contractId);
}
