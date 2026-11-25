package www.n14.repository.account;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.account.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /** BR-04.1: tính cả nhân viên đã vô hiệu hóa. */
    boolean existsByCompanyIdAndEmployeeCode(Long companyId, String employeeCode);

    boolean existsByCompanyIdAndEmployeeCodeAndIdNot(Long companyId, String employeeCode, Long id);

    /** BR-32.4: các thao tác đặt món của một nhân viên chạy lần lượt (hai ca khác nhà cung cấp không cùng khóa ngày). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Employee e where e.id = :id")
    Optional<Employee> findForUpdate(Long id);
}
