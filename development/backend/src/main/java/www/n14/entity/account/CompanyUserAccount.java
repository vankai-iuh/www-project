package www.n14.entity.account;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("COMPANY")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CompanyUserAccount extends UserAccount {

    @Enumerated(EnumType.STRING)
    private CompanyRole role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    /** Tài khoản chờ kích hoạt của người đăng ký doanh nghiệp (UC-01 bước 5); chưa có hồ sơ nhân viên. */
    public static CompanyUserAccount pendingAdmin(String email, String passwordHash, String fullName, String phone) {
        CompanyUserAccount a = new CompanyUserAccount();
        a.setEmail(email);
        a.setPasswordHash(passwordHash);
        a.setFullName(fullName);
        a.setPhone(phone);
        a.setStatus(AccountStatus.PENDING_ACTIVATION);
        a.role = CompanyRole.COMPANY_ADMIN;
        return a;
    }

    /** Kích hoạt: gắn hồ sơ nhân viên, trở thành Admin doanh nghiệp (UC-01 bước 7, BR-01.5). */
    public void activateAsAdmin(Employee employee) {
        this.employee = employee;
        this.role = CompanyRole.COMPANY_ADMIN;
        setStatus(AccountStatus.ACTIVE);
    }

    @Override
    public List<String> roles() {
        return role == CompanyRole.COMPANY_ADMIN ? List.of("COMPANY_ADMIN", "EMPLOYEE") : List.of("EMPLOYEE");
    }

    @Override
    public String organizationName() {
        return employee.getCompany().getLegalName();
    }

    @Override
    public boolean organizationDisabled() {
        return employee.getCompany().getStatus() == CompanyStatus.DISABLED;
    }

    public Long companyId() {
        return employee.getCompany().getId();
    }
}
