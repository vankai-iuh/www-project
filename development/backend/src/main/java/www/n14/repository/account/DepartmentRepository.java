package www.n14.repository.account;

import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.account.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
