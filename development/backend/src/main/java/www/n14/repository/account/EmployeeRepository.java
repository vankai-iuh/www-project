package www.n14.repository.account;

import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.account.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /** BR-04.1: tính cả nhân viên đã vô hiệu hóa. */
    boolean existsByCompanyIdAndEmployeeCode(Long companyId, String employeeCode);

    boolean existsByCompanyIdAndEmployeeCodeAndIdNot(Long companyId, String employeeCode, Long id);
}
