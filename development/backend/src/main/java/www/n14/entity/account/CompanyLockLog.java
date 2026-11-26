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
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Lịch sử khóa, mở khóa doanh nghiệp (BR-42.8, G-26): trạng thái mới, thời điểm, lý do, quản trị thực hiện.
 */
@Entity
@Table(name = "company_lock_log")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CompanyLockLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private CompanyStatus newStatus;

    private Instant occurredAt;
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_account_id")
    private UserAccount performedBy;

    public CompanyLockLog(Company company, CompanyStatus newStatus, String reason, UserAccount performedBy,
            Instant occurredAt) {
        this.company = company;
        this.newStatus = newStatus;
        this.reason = reason;
        this.performedBy = performedBy;
        this.occurredAt = occurredAt;
    }
}
