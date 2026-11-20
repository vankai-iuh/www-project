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
import www.n14.entity.account.UserAccount;
import www.n14.file.StoredFile;

/** Lần gửi xác minh (BR-02.9, Q-65); UC-06 xét, UC-11 gửi lại. */
@Entity
@Table(name = "verification_submission")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VerificationSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Instant submittedAt;

    @Enumerated(EnumType.STRING)
    private SubmissionStatus status;

    private String businessLicenseFileKey;
    private String businessLicenseFileName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_account_id")
    private UserAccount userAccount;

    /** Lần gửi đầu tiên lúc kích hoạt (UC-02 bước 7), kèm giấy chứng nhận đăng ký kinh doanh (BR-02.2). */
    public static VerificationSubmission first(Supplier supplier, UserAccount by, StoredFile businessLicense,
            Instant now) {
        VerificationSubmission s = new VerificationSubmission();
        s.supplier = supplier;
        s.userAccount = by;
        s.status = SubmissionStatus.SUBMITTED;
        s.submittedAt = now;
        s.businessLicenseFileKey = businessLicense.key();
        s.businessLicenseFileName = businessLicense.originalName();
        return s;
    }
}
