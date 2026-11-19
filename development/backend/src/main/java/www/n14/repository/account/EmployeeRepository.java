package www.n14.repository.account;

import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.account.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
