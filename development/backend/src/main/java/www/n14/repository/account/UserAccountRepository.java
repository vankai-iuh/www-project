package www.n14.repository.account;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.CompanyUserAccount;
import www.n14.entity.account.PlatformAdminAccount;
import www.n14.entity.account.SupplierUserAccount;
import www.n14.entity.account.UserAccount;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    /** lower(email) khớp chỉ mục ux_user_account_email (V3). */
    @Query("select u from UserAccount u where lower(u.email) = lower(:email)")
    Optional<UserAccount> findByEmail(String email);

    /** Một truy vấn nạp kèm nhân viên, doanh nghiệp hoặc nhà cung cấp; gọi ở mỗi yêu cầu có token (0.4). */
    @Query("""
            select u from UserAccount u
            left join fetch treat(u as CompanyUserAccount).employee e
            left join fetch e.company
            left join fetch treat(u as SupplierUserAccount).supplier
            where u.id = :id""")
    Optional<UserAccount> findWithOrganization(Long id);

    /** Email đã có tài khoản, kể cả tài khoản bị vô hiệu hóa hoặc chờ kích hoạt (BR-01.6). */
    @Query("select count(u) > 0 from UserAccount u where lower(u.email) = lower(:email)")
    boolean emailTaken(String email);

    @Query("select count(u) > 0 from PlatformAdminAccount u")
    boolean existsPlatformAdmin();

    @Query("select u from PlatformAdminAccount u where u.status = :status")
    List<PlatformAdminAccount> findPlatformAdmins(AccountStatus status);

    /** Tài khoản của nhà cung cấp (giai đoạn 1 chỉ có Admin NCC, ADR-006). */
    @Query("select u from SupplierUserAccount u where u.supplier.id = :supplierId order by u.id")
    List<SupplierUserAccount> findSupplierAccounts(Long supplierId);

    /** Đọc thẳng từ cơ sở dữ liệu, không qua bản đã nạp trong phiên (BookingService kiểm lại sau khi khóa). */
    @Query("select u.status from UserAccount u where u.id = :id")
    AccountStatus statusOf(Long id);

    /** Tăng trực tiếp trong SQL để hai lần sai cùng lúc không đếm thiếu; khóa dòng tới hết giao dịch. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update UserAccount u set u.failedLoginCount = u.failedLoginCount + 1 where u.id = :id")
    void incrementFailedLogins(Long id);

    @Query("select u.failedLoginCount from UserAccount u where u.id = :id")
    int failedLoginCount(Long id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update UserAccount u set u.failedLoginCount = 0, u.lockedUntil = :until where u.id = :id")
    void resetFailedLogins(Long id, Instant until);

    /** UC-04 bước 2: nhân viên của doanh nghiệp kèm tài khoản, sắp theo mã NV; departmentId null là mọi phòng ban. */
    @Query("""
            select a from CompanyUserAccount a join fetch a.employee e join fetch e.department
            where e.company.id = :companyId and (:departmentId is null or e.department.id = :departmentId)
            order by e.employeeCode, e.id""")
    List<CompanyUserAccount> findEmployees(Long companyId, Long departmentId);

    /** Tài khoản của một nhân viên, chỉ trong doanh nghiệp của người gọi (chống IDOR). */
    @Query("""
            select a from CompanyUserAccount a join fetch a.employee e join fetch e.department
            where e.id = :employeeId and e.company.id = :companyId""")
    Optional<CompanyUserAccount> findEmployeeAccount(Long companyId, Long employeeId);

    /** BR-04.4: gọi sau khi đã khóa dòng doanh nghiệp. */
    @Query("""
            select count(a) from CompanyUserAccount a where a.employee.company.id = :companyId
            and a.role = www.n14.entity.account.CompanyRole.COMPANY_ADMIN
            and a.status = www.n14.entity.account.AccountStatus.ACTIVE""")
    long countActiveAdmins(Long companyId);

    /** Người nhận thông báo phía doanh nghiệp (UC-14 bước 6, luồng 5a). */
    @Query("""
            select a from CompanyUserAccount a where a.employee.company.id = :companyId
            and a.role = www.n14.entity.account.CompanyRole.COMPANY_ADMIN
            and a.status = www.n14.entity.account.AccountStatus.ACTIVE order by a.id""")
    List<CompanyUserAccount> findActiveCompanyAdmins(Long companyId);

    /** UC-29 bước 7: Admin doanh nghiệp và nhân viên đang hoạt động của doanh nghiệp. */
    @Query("""
            select a from CompanyUserAccount a where a.employee.company.id = :companyId
            and a.status = www.n14.entity.account.AccountStatus.ACTIVE order by a.id""")
    List<CompanyUserAccount> findActiveCompanyAccounts(Long companyId);

    /** UC-42 bước 4: mọi Admin của doanh nghiệp, kể cả đã vô hiệu hóa. */
    @Query("""
            select a from CompanyUserAccount a where a.employee.company.id = :companyId
            and a.role = www.n14.entity.account.CompanyRole.COMPANY_ADMIN order by a.fullName, a.id""")
    List<CompanyUserAccount> findCompanyAdmins(Long companyId);
}
