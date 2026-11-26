package www.n14.entity.contract;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.account.UserAccount;
import www.n14.entity.account.Ward;
import www.n14.entity.supplier.Kitchen;
import www.n14.entity.supplier.Partnership;
import www.n14.file.StoredFile;

/** Hợp đồng giữa một cặp doanh nghiệp và nhà cung cấp (UC-18, UC-19): Phần A có cấu trúc, Phần B văn bản. */
@Entity
@Table(name = "contract")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String contractNo;
    private LocalDate startDate;
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private BillingCycle billingCycle;

    private Integer paymentDueDays;
    @Column(name = "representative_a")
    private String representativeA;
    @Column(name = "representative_a_title")
    private String representativeATitle;
    @Column(name = "representative_b")
    private String representativeB;
    @Column(name = "representative_b_title")
    private String representativeBTitle;
    private String servingTarget;
    private Integer noticeDays;
    @Column(name = "part_b_text")
    private String partBText;

    @Enumerated(EnumType.STRING)
    private ContractStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "partnership_id")
    private Partnership partnership;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_template_id")
    private ContractTemplate contractTemplate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kitchen_id")
    private Kitchen kitchen;

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ContractScope> scopes = new ArrayList<>();

    @OneToOne(mappedBy = "contract", cascade = CascadeType.ALL)
    private DeliveryAddress delivery;

    @Version
    private long version;

    private Instant createdAt;
    /** Lần gửi đầu tiên; doanh nghiệp chỉ thấy hợp đồng đã từng gửi (thiết kế đợt 5 mục 8, đề xuất 8). */
    private Instant sentAt;
    /** File PDF đã gửi; thu hồi thì rỗng (mục 8, đề xuất 14). */
    private String sentPdfKey;
    private Instant confirmedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "confirmed_by_id")
    private UserAccount confirmedBy;

    private String scanFileKey;
    private String scanFileName;
    private String rejectReason;
    private String cancelReason;
    /** BR-21.4: ngày phục vụ cuối khi chấm dứt trước hạn; rỗng khi không có. */
    private LocalDate terminationDate;
    /** BR-21.1: lúc đã gửi email nhắc hết hạn. */
    private Instant expiryRemindedAt;

    /** UC-18 bước 4: bản nháp; Phần B chép từ mẫu, địa chỉ giao chép từ công ty. */
    public Contract(String contractNo, Partnership partnership, ContractTemplate template, Kitchen kitchen,
            Contract previous, Instant now) {
        this.contractNo = contractNo;
        this.partnership = partnership;
        this.contractTemplate = template;
        this.kitchen = kitchen;
        this.partBText = template.getPartBText();
        this.status = ContractStatus.DRAFT;
        this.createdAt = now;
        if (previous != null) {
            this.representativeA = previous.representativeA;
            this.representativeATitle = previous.representativeATitle;
            this.representativeB = previous.representativeB;
            this.representativeBTitle = previous.representativeBTitle;
        }
        var company = partnership.getCompany();
        this.delivery = new DeliveryAddress(this, company.getLegalName(), company.getAddress());
    }

    public void edit(String representativeA, String representativeATitle, String representativeB,
            String representativeBTitle, String servingTarget, LocalDate startDate, LocalDate endDate,
            BillingCycle billingCycle, Integer paymentDueDays, Integer noticeDays, String partBText) {
        this.representativeA = representativeA;
        this.representativeATitle = representativeATitle;
        this.representativeB = representativeB;
        this.representativeBTitle = representativeBTitle;
        this.servingTarget = servingTarget;
        this.startDate = startDate;
        this.endDate = endDate;
        this.billingCycle = billingCycle;
        this.paymentDueDays = billingCycle == BillingCycle.DAY ? null : paymentDueDays;
        this.noticeDays = noticeDays;
        this.partBText = partBText;
    }

    public void editDelivery(String pointName, String street, Ward ward, String receiverName, String receiverPhone,
            String note) {
        delivery.update(pointName, street, ward, receiverName, receiverPhone, note);
    }

    public void send(String pdfKey, Instant now) {
        this.status = ContractStatus.SENT;
        this.sentPdfKey = pdfKey;
        if (sentAt == null) {
            this.sentAt = now;
        }
    }

    public void withdraw() {
        this.status = ContractStatus.DRAFT;
        this.sentPdfKey = null;
    }

    public void cancel(String reason) {
        this.status = ContractStatus.CANCELLED;
        this.cancelReason = reason;
    }

    public void reject(String reason) {
        this.status = ContractStatus.REJECTED;
        this.rejectReason = reason;
    }

    /** UC-19 bước 4, 5, luồng 5a.1: active khi đã tới ngày bắt đầu. */
    public void confirm(UserAccount by, Instant now, StoredFile scan, boolean active) {
        this.confirmedBy = by;
        this.confirmedAt = now;
        if (scan != null) {
            this.scanFileKey = scan.key();
            this.scanFileName = scan.originalName();
        }
        this.status = active ? ContractStatus.ACTIVE : ContractStatus.CONFIRMED;
    }

    public void activate() {
        this.status = ContractStatus.ACTIVE;
    }

    /** BR-21.2: quá ngày kết thúc. */
    public void expire() {
        this.status = ContractStatus.EXPIRED;
    }

    /** BR-21.4, BR-21.7: ngày chấm dứt nếu có, không thì ngày kết thúc. */
    public LocalDate lastServiceDate() {
        return terminationDate != null ? terminationDate : endDate;
    }

    /** BR-21.6: có ngày chấm dứt, vẫn hiệu lực tới hết ngày đó. */
    public void startTerminating(LocalDate date) {
        this.status = ContractStatus.TERMINATING;
        this.terminationDate = date;
    }

    /** Luồng 6a (Q-32): rút lại thông báo đơn phương. */
    public void resumeActive() {
        this.status = ContractStatus.ACTIVE;
        this.terminationDate = null;
    }

    /** BR-21.7: từ 00:00 ngày sau ngày chấm dứt. */
    public void terminate() {
        this.status = ContractStatus.TERMINATED;
    }

    public void markExpiryReminded(Instant now) {
        this.expiryRemindedAt = now;
    }
}
