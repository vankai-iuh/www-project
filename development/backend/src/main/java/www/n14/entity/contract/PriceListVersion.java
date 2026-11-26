package www.n14.entity.contract;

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
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.account.UserAccount;
import www.n14.entity.supplier.Partnership;

/** Phiên bản bảng giá riêng của một cặp doanh nghiệp và nhà cung cấp (UC-16, UC-17). */
@Entity
@Table(name = "price_list_version")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PriceListVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Cấp khi gửi lần đầu, giữ khi thu hồi (BR-16.12, Q-77). */
    private Integer versionNo;
    private LocalDate proposedEffectiveDate;
    private LocalDate effectiveDate;
    private String note;
    private String adjustmentReason;
    private String rejectReason;

    @Enumerated(EnumType.STRING)
    private PriceListStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "partnership_id")
    private Partnership partnership;

    @Version
    private long version;

    private Instant createdAt;
    private Instant sentAt;
    private Instant respondedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "confirmed_by_id")
    private UserAccount confirmedBy;

    private Boolean structureChanged;

    /** Phiên bản được chép làm nguồn (BR-16.12); null khi chép từ bảng giá mẫu. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_version_id")
    private PriceListVersion sourceVersion;

    public PriceListVersion(Partnership partnership, PriceListVersion sourceVersion, Instant now) {
        this.partnership = partnership;
        this.sourceVersion = sourceVersion;
        this.status = PriceListStatus.DRAFT;
        this.createdAt = now;
    }

    public void edit(LocalDate proposedEffectiveDate, String note, String adjustmentReason) {
        this.proposedEffectiveDate = proposedEffectiveDate;
        this.note = note;
        this.adjustmentReason = adjustmentReason;
    }

    public void send(int versionNo, Instant now) {
        this.versionNo = versionNo;
        this.status = PriceListStatus.PENDING;
        this.sentAt = now;
    }

    public void withdraw() {
        this.status = PriceListStatus.DRAFT;
    }

    public void confirm(LocalDate effectiveDate, boolean structureChanged, UserAccount by, Instant now) {
        this.effectiveDate = effectiveDate;
        this.structureChanged = structureChanged;
        this.confirmedBy = by;
        this.respondedAt = now;
        this.status = PriceListStatus.CONFIRMED;
    }

    public void reject(String reason, Instant now) {
        this.rejectReason = reason;
        this.respondedAt = now;
        this.status = PriceListStatus.REJECTED;
    }

    public void activate() {
        this.status = PriceListStatus.ACTIVE;
    }

    /** BR-16.9, BR-21.11: phiên bản chờ xác nhận bị hủy khi quan hệ hợp tác kết thúc. */
    public void cancel() {
        this.status = PriceListStatus.CANCELLED;
    }
}
