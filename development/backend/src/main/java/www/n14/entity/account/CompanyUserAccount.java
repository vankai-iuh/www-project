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
