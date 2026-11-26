package www.n14.repository.payment;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.payment.Bank;

public interface BankRepository extends JpaRepository<Bank, Long> {

    List<Bank> findAllByOrderByShortName();
}
