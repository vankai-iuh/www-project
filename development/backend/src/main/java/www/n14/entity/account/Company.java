package www.n14.entity.account;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Doanh nghiệp, chỉ tạo lúc kích hoạt đăng ký (BR-01.8). */
@Entity
@Table(name = "company")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String legalName;
    private String taxCode;
    private String address;
    private Integer workforceSize;

    @Enumerated(EnumType.STRING)
    private CompanyStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ward_id")
    private Ward ward;

    public Company(String legalName, String taxCode, String address, Integer workforceSize, Ward ward) {
        this.legalName = legalName;
        this.taxCode = taxCode;
        this.address = address;
        this.workforceSize = workforceSize;
        this.ward = ward;
        this.status = CompanyStatus.ACTIVE;
    }
}
