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
import jakarta.persistence.Version;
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

    private String reason;
    private Instant reviewedAt;

    /** Người xử lý (quan hệ "reviews" của quản trị nền tảng, BR-06.4); null khi chưa xét. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_account_id")
    private UserAccount reviewer;

    /** NFR-14: hai quản trị xử lý cùng lúc, người sau nhận 409. */
    @Version
    private long version;

    /** Lần gửi đầu tiên lúc kích hoạt (UC-02 bước 7), kèm giấy chứng nhận đăng ký kinh doanh (BR-02.2). */
    public static VerificationSubmission first(Supplier supplier, StoredFile businessLicense, Instant now) {
        VerificationSubmission s = new VerificationSubmission();
        s.supplier = supplier;
        s.status = SubmissionStatus.SUBMITTED;
        s.submittedAt = now;
        s.businessLicenseFileKey = businessLicense.key();
        s.businessLicenseFileName = businessLicense.originalName();
        return s;
    }

    /** UC-11 luồng 1a: lần gửi lại sau NEEDS_INFO, kèm giấy phép mới hoặc giấy phép của lần gửi trước (BR-11.10). */
    public static VerificationSubmission resubmitted(Supplier supplier, StoredFile businessLicense, Instant now) {
        VerificationSubmission s = first(supplier, businessLicense, now);
        s.status = SubmissionStatus.RESUBMITTED;
        return s;
    }

    /** Lần gửi đang chờ xét: SUBMITTED hoặc RESUBMITTED của nhà cung cấp chưa xác minh (BR-06.5). */
    public boolean awaitingReview() {
        return (status == SubmissionStatus.SUBMITTED || status == SubmissionStatus.RESUBMITTED)
                && supplier.getStatus() == SupplierStatus.PENDING_VERIFICATION;
    }

    /** UC-06 bước 6 (Q-85): lần gửi và nhà cung cấp cùng sang VERIFIED. */
    public void verify(UserAccount by, Instant now) {
        review(SubmissionStatus.VERIFIED, by, null, now);
        supplier.verify(now);
    }

    /** UC-06 luồng 5a: lần gửi sang NEEDS_INFO kèm lý do, nhà cung cấp giữ PENDING_VERIFICATION (BR-06.3). */
    public void requestInfo(UserAccount by, String reason, Instant now) {
        review(SubmissionStatus.NEEDS_INFO, by, reason, now);
    }

    private void review(SubmissionStatus result, UserAccount by, String reason, Instant now) {
        this.status = result;
        this.reviewer = by;
        this.reason = reason;
        this.reviewedAt = now;
    }
}
