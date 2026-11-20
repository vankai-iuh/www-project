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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Bản đăng ký chờ kích hoạt (BR-01.8, BR-02.1); doanh nghiệp, nhà cung cấp chỉ được tạo khi kích hoạt. */
@Entity
@Table(name = "pending_registration")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PendingRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private OrganizationType organizationType;

    private String taxCode;

    @JdbcTypeCode(SqlTypes.JSON)
    private RegistrationForm formData;

    @Enumerated(EnumType.STRING)
    private RegistrationStatus status;

    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_account_id")
    private UserAccount userAccount;

    public PendingRegistration(OrganizationType organizationType, String taxCode, RegistrationForm formData,
            UserAccount userAccount, Instant now) {
        this.organizationType = organizationType;
        this.taxCode = taxCode;
        this.formData = formData;
        this.userAccount = userAccount;
        this.status = RegistrationStatus.PENDING;
        this.createdAt = now;
    }

    public void markActivated() {
        this.status = RegistrationStatus.ACTIVATED;
    }
}
