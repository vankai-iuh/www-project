package www.n14.repository.account;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.account.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    List<Department> findByCompanyIdOrderByName(Long companyId);

    /** So tên không phân biệt hoa thường, khớp chỉ mục ux_department_company_name (V12). */
    @Query("select d from Department d where d.company.id = :companyId and lower(d.name) = lower(:name)")
    Optional<Department> findByName(Long companyId, String name);
}
