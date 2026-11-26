package www.n14.entity.account;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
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
    private Integer workforceSize;

    @Enumerated(EnumType.STRING)
    private CompanyStatus status;

    private Instant activatedAt;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "address_id")
    private Address address;

    public Company(String legalName, String taxCode, Address address, Integer workforceSize, Instant activatedAt) {
        this.legalName = legalName;
        this.taxCode = taxCode;
        this.address = address;
        this.workforceSize = workforceSize;
        this.status = CompanyStatus.ACTIVE;
        this.activatedAt = activatedAt;
    }

    /** UC-42: khóa và mở khóa chỉ đổi trạng thái doanh nghiệp, không đổi trạng thái từng tài khoản (BR-42.6). */
    public void changeStatus(CompanyStatus status) {
        this.status = status;
    }
}
