package www.n14.repository.account;

import org.springframework.data.jpa.repository.JpaRepository;
import www.n14.entity.account.Company;
import www.n14.entity.account.CompanyStatus;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    /** Mã số thuế đã thuộc doanh nghiệp đã kích hoạt; doanh nghiệp bị khóa không tính (BR-01.1, Q-75). */
    boolean existsByTaxCodeAndStatusNot(String taxCode, CompanyStatus status);

    long countByStatus(CompanyStatus status);
}
