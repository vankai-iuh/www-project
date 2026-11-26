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
import java.time.Instant;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import www.n14.entity.account.OrganizationType;
import www.n14.entity.account.UserAccount;

/** Yêu cầu chấm dứt hoặc hủy hợp đồng (UC-21, BR-21.3 đến BR-21.5, BR-21.9); cũng là lịch sử yêu cầu của hợp đồng. */
@Entity
@Table(name = "contract_termination_request")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ContractTerminationRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TerminationKind kind;

    @Enumerated(EnumType.STRING)
    private OrganizationType requestedBy;

    private String reason;
    private LocalDate terminationDate;

    @Enumerated(EnumType.STRING)
    private TerminationStatus status;

    private String responseReason;
    private Instant createdAt;
    private Instant respondedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id")
    private Contract contract;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requested_by_account_id")
    private UserAccount requestedByAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responded_by_account_id")
    private UserAccount respondedByAccount;

    public ContractTerminationRequest(Contract contract, TerminationKind kind, OrganizationType requestedBy,
            UserAccount by, String reason, LocalDate terminationDate, Instant now) {
        this.contract = contract;
        this.kind = kind;
        this.requestedBy = requestedBy;
        this.requestedByAccount = by;
        this.reason = reason;
        this.terminationDate = terminationDate;
        this.createdAt = now;
        // Thông báo đơn phương không cần bên kia đồng ý nên có hiệu lực ngay (thiết kế mục 9, đề xuất 2).
        this.status = kind == TerminationKind.UNILATERAL ? TerminationStatus.ACCEPTED : TerminationStatus.OPEN;
    }

    public void accept(UserAccount by, Instant now) {
        respond(TerminationStatus.ACCEPTED, by, null, now);
    }

    public void reject(UserAccount by, String reason, Instant now) {
        respond(TerminationStatus.REJECTED, by, reason, now);
    }

    public void withdraw(Instant now) {
        respond(TerminationStatus.WITHDRAWN, null, null, now);
    }

    private void respond(TerminationStatus status, UserAccount by, String reason, Instant now) {
        this.status = status;
        this.respondedByAccount = by;
        this.responseReason = reason;
        this.respondedAt = now;
    }
}
