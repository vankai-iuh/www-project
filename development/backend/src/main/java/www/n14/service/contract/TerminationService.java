package www.n14.service.contract;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.contract.ContractResult;
import www.n14.dto.contract.TerminationInput;
import www.n14.entity.account.OrganizationType;
import www.n14.entity.account.UserAccount;
import www.n14.entity.contract.Contract;
import www.n14.entity.contract.ContractStatus;
import www.n14.entity.contract.ContractTerminationRequest;
import www.n14.entity.contract.PriceListStatus;
import www.n14.entity.contract.PriceListVersion;
import www.n14.entity.contract.TerminationKind;
import www.n14.entity.contract.TerminationStatus;
import www.n14.entity.supplier.Partnership;
import www.n14.entity.supplier.PartnershipStatus;
import www.n14.exception.BusinessException;
import www.n14.exception.GlobalExceptionHandler;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.contract.ContractRepository;
import www.n14.repository.contract.ContractTerminationRequestRepository;
import www.n14.repository.contract.PriceListVersionRepository;
import www.n14.repository.supplier.PartnershipRepository;
import www.n14.service.order.BookingCancellation;

/**
 * UC-21 Kết thúc hợp đồng (thiết kế design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md mục 2, 4, 8): chấm dứt theo thỏa thuận
 * hoặc đơn phương, hủy hợp đồng chưa hiệu lực, kết thúc quan hệ hợp tác. side là bên gọi (doanh nghiệp hoặc nhà cung
 * cấp), orgId lấy từ CurrentUser; hợp đồng của tổ chức khác trả 404. Mọi thao tác khóa dòng hợp đồng (NFR-14).
 * Chuyển TERMINATED, EXPIRED và nhắc 30 ngày ở ContractService.transitionScheduled.
 */
@Service
@RequiredArgsConstructor
public class TerminationService {

    static final String REASON_REQUIRED = "Vui lòng nhập lý do chấm dứt.";                                // 4.1
    static final String REASON_TOO_LONG = "Lý do tối đa 1000 ký tự.";
    static final String DATE_RANGE =
            "Ngày chấm dứt phải từ ngày mai trở đi và trước ngày kết thúc hợp đồng (%s).";                // 4.2
    static final String NOTICE_TOO_SHORT = "Hợp đồng quy định báo trước %d ngày. Ngày chấm dứt sớm nhất là %s."; // 4.3
    static final String OPEN_REQUEST = "Hợp đồng đang có một yêu cầu chấm dứt chưa xử lý. Bạn chỉ gửi được yêu cầu "
            + "khác khi yêu cầu đó đã được rút hoặc bị từ chối.";                                          // 4.4
    static final String PROPOSED_DATE_PASSED = "Ngày chấm dứt đề xuất đã qua. Bên đề xuất cần rút và gửi đề xuất mới.";
    static final String ALREADY_ACTIVE =
            "Hợp đồng đã có hiệu lực nên không hủy được. Vui lòng dùng chức năng chấm dứt hợp đồng.";       // 1b.4.1
    static final String OPEN_CONTRACTS = "Hai bên còn hợp đồng chưa kết thúc (%s). Chỉ kết thúc quan hệ hợp tác khi "
            + "không còn hợp đồng nào đang soạn, chờ xác nhận, chờ hiệu lực hoặc hiệu lực.";             // 1d.2.1
    static final String REQUEST_NOT_FOUND = "Không tìm thấy yêu cầu chấm dứt.";
    static final String TERMINATING = "Hợp đồng %s sẽ chấm dứt sau ngày %s.";                           // bước 5, 3a.4
    static final String PROPOSED = "Đã gửi đề xuất chấm dứt hợp đồng %s.";
    static final String CANCEL_PROPOSED = "Đã gửi đề xuất hủy hợp đồng %s.";
    static final String REJECTED = "Đã từ chối đề xuất.";
    static final String WITHDRAWN = "Đã rút đề xuất.";
    static final String NOTICE_WITHDRAWN = "Đã rút lại thông báo chấm dứt. Hợp đồng %s tiếp tục hiệu lực.";
    static final String PARTNERSHIP_ENDED = "Đã kết thúc quan hệ hợp tác với %s.";

    static final String NOTICE_EVENT = "CONTRACT_TERMINATION_NOTICE";
    static final String PROPOSED_EVENT = "CONTRACT_TERMINATION_PROPOSED";
    static final String CANCEL_PROPOSED_EVENT = "CONTRACT_CANCEL_PROPOSED";
    static final String ACCEPTED_EVENT = "CONTRACT_TERMINATION_ACCEPTED";
    static final String REJECTED_EVENT = "CONTRACT_TERMINATION_REJECTED";
    static final String WITHDRAWN_EVENT = "CONTRACT_TERMINATION_WITHDRAWN";
    static final String PARTNERSHIP_ENDED_EVENT = "PARTNERSHIP_ENDED";

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ContractRepository contracts;
    private final ContractTerminationRequestRepository requests;
    private final PartnershipRepository partnerships;
    private final PriceListVersionRepository versions;
    private final UserAccountRepository accounts;
    private final ContractService contractService;
    private final ContractNotices notices;
    private final BookingCancellation bookings;
    private final Clock clock;

    /** Bước 3 đến 5, luồng 3a.1, 3a.2, 1b.1, 1b.2: lý do (4.1), trạng thái và yêu cầu đang mở (4.4), ngày (4.2, 4.3). */
    @Transactional
    public ContractResult request(OrganizationType side, long orgId, long accountId, long contractId,
            TerminationInput in) {
        TerminationKind kind = in == null ? null : in.kind();
        if (kind == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, GlobalExceptionHandler.INVALID_VALUE);
        }
        String reason = kind == TerminationKind.CANCEL
                ? ContractService.reason(in.reason(), ContractService.CANCEL_REASON_REQUIRED, REASON_TOO_LONG)
                : ContractService.reason(in.reason(), REASON_REQUIRED, REASON_TOO_LONG);
        Contract c = locked(side, orgId, contractId);
        boolean running = c.getStatus() == ContractStatus.ACTIVE || c.getStatus() == ContractStatus.TERMINATING;
        if (kind == TerminationKind.CANCEL ? c.getStatus() != ContractStatus.CONFIRMED : !running) {
            throw new BusinessException(HttpStatus.CONFLICT, ContractService.STATE_CHANGED);
        }
        if (c.getStatus() == ContractStatus.TERMINATING
                || requests.existsByContractIdAndStatus(c.getId(), TerminationStatus.OPEN)) {
            throw new BusinessException(HttpStatus.CONFLICT, OPEN_REQUEST);
        }
        LocalDate today = LocalDate.now(clock);
        LocalDate date = null;
        if (kind != TerminationKind.CANCEL) {
            date = in.terminationDate();
            if (date == null || !date.isAfter(today) || !date.isBefore(c.getEndDate())) {
                throw ContractService.field(DATE_RANGE.formatted(DATE.format(c.getEndDate())), "terminationDate");
            }
            LocalDate earliest = today.plusDays(c.getNoticeDays());
            if (kind == TerminationKind.UNILATERAL && date.isBefore(earliest)) {
                throw ContractService.field(NOTICE_TOO_SHORT.formatted(c.getNoticeDays(), DATE.format(earliest)),
                        "terminationDate");
            }
        }
        Instant now = clock.instant();
        ContractTerminationRequest r = requests.save(new ContractTerminationRequest(c, kind, side,
                accounts.getReferenceById(accountId), reason, date, now));
        String party = partyName(c, side);
        String no = c.getContractNo();
        String message;
        switch (kind) {
            case UNILATERAL -> {
                c.startTerminating(date);
                notifyOther(c, side, NOTICE_EVENT, party + " thông báo chấm dứt hợp đồng " + no + " sau ngày "
                        + DATE.format(date), r, reason);
                message = TERMINATING.formatted(no, DATE.format(date));
            }
            case AGREEMENT -> {
                notifyOther(c, side, PROPOSED_EVENT, party + " đề xuất chấm dứt hợp đồng " + no + " sau ngày "
                        + DATE.format(date), r, reason);
                message = PROPOSED.formatted(no);
            }
            default -> {
                notifyOther(c, side, CANCEL_PROPOSED_EVENT, party + " đề xuất hủy hợp đồng " + no, r, reason);
                message = CANCEL_PROPOSED.formatted(no);
            }
        }
        return new ContractResult(contractService.detail(c), message, null);
    }

    /** Luồng 3a.3, 3a.4 (G-28, 3a.4.1) và 1b.3, 1b.4 (1b.4.1). Bên gửi không tự xác nhận được. */
    @Transactional
    public ContractResult accept(OrganizationType side, long orgId, long accountId, long contractId, long requestId) {
        Contract c = locked(side, orgId, contractId);
        ContractTerminationRequest r = openFromOther(side, c, requestId);
        Instant now = clock.instant();
        UserAccount by = accounts.getReferenceById(accountId);
        String no = c.getContractNo();
        if (r.getKind() == TerminationKind.CANCEL) {
            if (c.getStatus() == ContractStatus.ACTIVE || c.getStatus() == ContractStatus.TERMINATING) {
                throw new BusinessException(HttpStatus.CONFLICT, ALREADY_ACTIVE);
            }
            if (c.getStatus() != ContractStatus.CONFIRMED) {
                throw new BusinessException(HttpStatus.CONFLICT, ContractService.STATE_CHANGED);
            }
            r.accept(by, now);
            c.cancel(r.getReason());
            int cancelled = bookings.cancelAfter(c, c.getStartDate().minusDays(1), "đã bị hủy");
            List<String> lines = cancelled == 0 ? List.of("Lý do: " + r.getReason())
                    : List.of("Lý do: " + r.getReason(), "Đã hủy " + cancelled + " lượt đặt chưa chốt.");
            notices.toBoth(c, ContractService.CANCELLED_EVENT, "Hợp đồng " + no + " đã bị hủy theo thỏa thuận", lines,
                    ContractService.CANCELLED_EVENT + ":" + r.getId());
            return new ContractResult(contractService.detail(c), ContractService.CANCELLED.formatted(no), null);
        }
        if (c.getStatus() != ContractStatus.ACTIVE) {
            throw new BusinessException(HttpStatus.CONFLICT, ContractService.STATE_CHANGED);
        }
        if (!r.getTerminationDate().isAfter(LocalDate.now(clock))) {
            throw new BusinessException(HttpStatus.CONFLICT, PROPOSED_DATE_PASSED);
        }
        r.accept(by, now);
        c.startTerminating(r.getTerminationDate());
        String date = DATE.format(r.getTerminationDate());
        notices.toSide(c, r.getRequestedBy(), ACCEPTED_EVENT, partyName(c, side) + " đã xác nhận chấm dứt hợp đồng " + no
                + " sau ngày " + date, List.of(), ACCEPTED_EVENT + ":" + r.getId());
        return new ContractResult(contractService.detail(c), TERMINATING.formatted(no, date), null);
    }

    /** Luồng 3b, 1c: bắt buộc lý do. */
    @Transactional
    public ContractResult reject(OrganizationType side, long orgId, long accountId, long contractId, long requestId,
            String rawReason) {
        String reason = ContractService.reason(rawReason, ContractService.REJECT_REASON_REQUIRED, REASON_TOO_LONG);
        Contract c = locked(side, orgId, contractId);
        ContractTerminationRequest r = openFromOther(side, c, requestId);
        r.reject(accounts.getReferenceById(accountId), reason, clock.instant());
        String what = r.getKind() == TerminationKind.CANCEL ? " đã từ chối đề xuất hủy hợp đồng "
                : " đã từ chối đề xuất chấm dứt hợp đồng ";
        notices.toSide(c, r.getRequestedBy(), REJECTED_EVENT, partyName(c, side) + what + c.getContractNo(),
                List.of("Lý do: " + reason), REJECTED_EVENT + ":" + r.getId());
        return new ContractResult(contractService.detail(c), REJECTED, null);
    }

    /** Luồng 3c (đề xuất chưa được phản hồi) và 6a (thông báo đơn phương, trước ngày chấm dứt). */
    @Transactional
    public ContractResult withdraw(OrganizationType side, long orgId, long contractId, long requestId) {
        Contract c = locked(side, orgId, contractId);
        ContractTerminationRequest r = find(c, requestId);
        Instant now = clock.instant();
        String party = partyName(c, side);
        String no = c.getContractNo();
        if (r.getRequestedBy() == side && r.getStatus() == TerminationStatus.OPEN) {
            r.withdraw(now);
            notifyOther(c, side, WITHDRAWN_EVENT, party + " đã rút đề xuất "
                    + (r.getKind() == TerminationKind.CANCEL ? "hủy" : "chấm dứt") + " hợp đồng " + no, r, null);
            return new ContractResult(contractService.detail(c), WITHDRAWN, null);
        }
        boolean notice = r.getKind() == TerminationKind.UNILATERAL && r.getStatus() == TerminationStatus.ACCEPTED
                && c.getStatus() == ContractStatus.TERMINATING && r.getTerminationDate().equals(c.getTerminationDate());
        if (r.getRequestedBy() != side || !notice || !LocalDate.now(clock).isBefore(c.getTerminationDate())) {
            throw new BusinessException(HttpStatus.CONFLICT, ContractService.STATE_CHANGED);
        }
        r.withdraw(now);
        c.resumeActive();
        notifyOther(c, side, WITHDRAWN_EVENT, party + " đã rút lại thông báo chấm dứt hợp đồng " + no
                + ". Hợp đồng tiếp tục hiệu lực", r, null);
        return new ContractResult(contractService.detail(c), NOTICE_WITHDRAWN.formatted(no), null);
    }

    /** Luồng 1d (BR-21.11): khóa dòng quan hệ hợp tác, cùng khóa với lập hợp đồng (UC-18) nên không chen được. */
    @Transactional
    public MessageResponse endPartnership(OrganizationType side, long orgId, long partnershipId) {
        (side == OrganizationType.COMPANY ? partnerships.findByIdAndCompanyId(partnershipId, orgId)
                : partnerships.findByIdAndSupplierId(partnershipId, orgId))
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, PriceListService.PARTNER_NOT_FOUND));
        Partnership p = partnerships.lockById(partnershipId).orElseThrow();
        if (p.getStatus() != PartnershipStatus.ACTIVE) {
            throw new BusinessException(HttpStatus.CONFLICT, ContractService.STATE_CHANGED);
        }
        List<String> open = contracts.findByPartnershipIdOrderByIdDesc(partnershipId).stream()
                .filter(c -> ContractRules.UNFINISHED.contains(c.getStatus())).map(Contract::getContractNo).toList();
        if (!open.isEmpty()) {
            throw new BusinessException(HttpStatus.CONFLICT, OPEN_CONTRACTS.formatted(String.join(", ", open)));
        }
        p.end();
        for (PriceListVersion v : versions.findByPartnershipId(partnershipId)) {
            if (v.getStatus() == PriceListStatus.PENDING) {
                v.cancel();
            }
        }
        boolean company = side == OrganizationType.COMPANY;
        String me = company ? p.getCompany().getLegalName() : p.getSupplier().getDisplayName();
        String other = company ? p.getSupplier().getDisplayName() : p.getCompany().getLegalName();
        notices.toSide(p, company ? OrganizationType.SUPPLIER : OrganizationType.COMPANY, PARTNERSHIP_ENDED_EVENT,
                me + " đã kết thúc quan hệ hợp tác", List.of("Lịch sử bảng giá, hợp đồng, đơn hàng và bảng kê vẫn được giữ."),
                "/company/partners/" + p.getId(), "/supplier/customers/" + p.getId(), PARTNERSHIP_ENDED_EVENT + ":" + p.getId());
        return new MessageResponse(PARTNERSHIP_ENDED.formatted(other));
    }

    private Contract locked(OrganizationType side, long orgId, long contractId) {
        (side == OrganizationType.COMPANY ? contracts.findForCompany(contractId, orgId)
                : contracts.findForSupplier(contractId, orgId))
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, ContractService.NOT_FOUND));
        return contracts.lockById(contractId).orElseThrow();
    }

    private ContractTerminationRequest find(Contract c, long requestId) {
        return requests.findByIdAndContractId(requestId, c.getId())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, REQUEST_NOT_FOUND));
    }

    /** Đề xuất đang chờ do bên kia gửi; đã xử lý, đã rút, hoặc chính mình gửi thì 409. */
    private ContractTerminationRequest openFromOther(OrganizationType side, Contract c, long requestId) {
        ContractTerminationRequest r = find(c, requestId);
        if (r.getStatus() != TerminationStatus.OPEN || r.getRequestedBy() == side) {
            throw new BusinessException(HttpStatus.CONFLICT, ContractService.STATE_CHANGED);
        }
        return r;
    }

    private void notifyOther(Contract c, OrganizationType side, String event, String subject,
            ContractTerminationRequest r, String reason) {
        notices.toSide(c, side == OrganizationType.COMPANY ? OrganizationType.SUPPLIER : OrganizationType.COMPANY,
                event, subject, reason == null ? List.of() : List.of("Lý do: " + reason), event + ":" + r.getId());
    }

    private static String partyName(Contract c, OrganizationType side) {
        return side == OrganizationType.COMPANY ? c.getPartnership().getCompany().getLegalName()
                : c.getPartnership().getSupplier().getDisplayName();
    }
}
