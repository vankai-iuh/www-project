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
import www.n14.entity.account.Company;

/** Lời mời hợp tác doanh nghiệp gửi nhà cung cấp (UC-13), nhà cung cấp phản hồi (UC-14). */
@Entity
@Table(name = "invitation")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Invitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private boolean requestSampleMenu;
    private boolean requestPriceList;
    private String message;

    @Enumerated(EnumType.STRING)
    private InvitationStatus status;

    private Instant createdAt;
    private Instant respondedAt;
    private String declineReason;

    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    public Invitation(Company company, Supplier supplier, String contactName, String contactPhone, String contactEmail,
            boolean requestSampleMenu, boolean requestPriceList, String message, Instant now) {
        this.company = company;
        this.supplier = supplier;
        this.contactName = contactName;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.requestSampleMenu = requestSampleMenu;
        this.requestPriceList = requestPriceList;
        this.message = message;
        this.status = InvitationStatus.SENT;
        this.createdAt = now;
    }

    public boolean pending() {
        return InvitationStatus.PENDING.contains(status);
    }

    /** UC-13 luồng 1a. */
    public void cancel() {
        this.status = InvitationStatus.CANCELLED;
    }

    /** UC-14 bước 6. */
    public void accept(Instant now) {
        this.status = InvitationStatus.ACCEPTED;
        this.respondedAt = now;
    }

    /** UC-14 luồng 5a (BR-14.3). */
    public void decline(String reason, Instant now) {
        this.status = InvitationStatus.DECLINED;
        this.declineReason = reason;
        this.respondedAt = now;
    }
}
