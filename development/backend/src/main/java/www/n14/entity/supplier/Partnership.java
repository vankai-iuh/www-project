package www.n14.entity.supplier;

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
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.account.Company;

/** Quan hệ hợp tác giữa doanh nghiệp và nhà cung cấp, tạo khi nhà cung cấp chấp nhận lời mời (UC-14, BR-14.2). */
@Entity
@Table(name = "partnership")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Partnership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Instant startedAt;

    @Enumerated(EnumType.STRING)
    private PartnershipStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    public Partnership(Company company, Supplier supplier, Instant now) {
        this.company = company;
        this.supplier = supplier;
        this.startedAt = now;
        this.status = PartnershipStatus.ACTIVE;
    }

    /** UC-21 luồng 1d (BR-21.11). */
    public void end() {
        this.status = PartnershipStatus.ENDED;
    }
}
