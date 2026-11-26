package www.n14.repository.account;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.account.Company;
import www.n14.entity.account.CompanyStatus;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    /** Mã số thuế đã thuộc doanh nghiệp đã kích hoạt; doanh nghiệp bị khóa không tính (BR-01.1, Q-75). */
    boolean existsByTaxCodeAndStatusNot(String taxCode, CompanyStatus status);

    long countByStatus(CompanyStatus status);

    /** BR-04.4: khóa dòng doanh nghiệp trước khi đếm Admin, hai lần hạ quyền hoặc vô hiệu hóa chạy lần lượt. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Company c where c.id = :id")
    Optional<Company> findForUpdate(Long id);

    /** UC-42 bước 2: pattern là "%từ khóa%" đã thoát ký tự đại diện và viết thường; null là không lọc. */
    @Query("""
            select c from Company c
            where (:pattern is null or lower(c.legalName) like :pattern escape '\\' or c.taxCode like :pattern escape '\\')
              and (:status is null or c.status = :status)
            order by c.legalName, c.id""")
    List<Company> search(String pattern, CompanyStatus status);
}
