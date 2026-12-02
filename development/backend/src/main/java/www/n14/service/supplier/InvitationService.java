package www.n14.service.supplier;

import java.time.Clock;
import java.time.Instant;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.supplier.ContactInfo;
import www.n14.dto.supplier.DeclineInvitationRequest;
import www.n14.dto.supplier.InvitationCreated;
import www.n14.dto.supplier.InvitationDetail;
import www.n14.dto.supplier.InvitationDetail.DetailCompany;
import www.n14.dto.supplier.InvitationPrefill;
import www.n14.dto.supplier.InvitationPrefill.PrefillCompany;
import www.n14.dto.supplier.InvitationPrefill.PrefillSupplier;
import www.n14.dto.supplier.InvitationRequest;
import www.n14.dto.supplier.NewInvitationCount;
import www.n14.dto.supplier.ReceivedInvitation;
import www.n14.dto.supplier.SentInvitation;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.Company;
import www.n14.entity.account.CompanyUserAccount;
import www.n14.entity.account.SupplierUserAccount;
import www.n14.entity.account.UserAccount;
import www.n14.entity.supplier.Invitation;
import www.n14.entity.supplier.InvitationStatus;
import www.n14.entity.supplier.Partnership;
import www.n14.entity.supplier.PartnershipStatus;
import www.n14.entity.supplier.Supplier;
import www.n14.exception.BusinessException;
import www.n14.exception.GlobalExceptionHandler;
import www.n14.repository.account.CompanyRepository;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.supplier.InvitationRepository;
import www.n14.repository.supplier.PartnershipRepository;
import www.n14.repository.supplier.SupplierRepository;
import www.n14.service.notification.EmailService;

/**
 * UC-13 Gửi lời mời hợp tác (Admin doanh nghiệp) và UC-14 Phản hồi lời mời hợp tác (nhà cung cấp). companyId và
 * supplierId luôn lấy từ người đang đăng nhập; lời mời của tổ chức khác trả 404 (0.5).
 * shortcut: chỉ báo qua email; thông báo trong hệ thống (chuông) làm ở UC-41 (thiết kế đợt 4, đề xuất 1).
 */
@Service
@RequiredArgsConstructor
public class InvitationService {

    static final String PENDING_EXISTS = "Đã có lời mời đang chờ giữa hai bên.";               // UC-13 2.1
    static final String ALREADY_PARTNER = "Doanh nghiệp đang hợp tác với nhà cung cấp này.";    // UC-13 2.2
    static final String NOT_FOUND = "Không tìm thấy lời mời.";
    static final String NOT_PENDING = "Lời mời không còn ở trạng thái chờ phản hồi.";
    static final String CANCELLED = "Lời mời đã bị hủy.";                                       // UC-14 6.1
    static final String ALREADY_RESPONDED = "Lời mời đã được phản hồi.";
    static final String REASON_REQUIRED = "Vui lòng nhập lý do từ chối.";                       // UC-14 5a.2.1
    static final String REASON_TOO_LONG = "Lý do từ chối tối đa 1000 ký tự.";
    static final String SENT_MESSAGE = "Đã gửi lời mời hợp tác tới %s.";
    static final int MAX_REASON = 1000;
    private static final String PENDING_INDEX = "ux_invitation_pending";

    static final String RECEIVED_EVENT = "INVITATION_RECEIVED";
    static final String CANCELLED_EVENT = "INVITATION_CANCELLED";
    static final String ACCEPTED_EVENT = "INVITATION_ACCEPTED";
    static final String DECLINED_EVENT = "INVITATION_DECLINED";

    private final InvitationRepository invitations;
    private final PartnershipRepository partnerships;
    private final SupplierRepository suppliers;
    private final CompanyRepository companies;
    private final UserAccountRepository accounts;
    private final EmailService email;
    private final Clock clock;

    /** UC-13 bước 2: kiểm điều kiện (BR-13.4, 2.1, 2.2) rồi điền sẵn doanh nghiệp và người liên hệ. */
    @Transactional(readOnly = true)
    public InvitationPrefill prefill(long companyId, long accountId, long supplierId) {
        Supplier s = invitable(companyId, supplierId);
        Company c = companies.findById(companyId).orElseThrow();
        UserAccount me = accounts.findById(accountId).orElseThrow();
        return new InvitationPrefill(new PrefillSupplier(s.getId(), s.getDisplayName()),
                new PrefillCompany(c.getLegalName(), c.getTaxCode(), c.getAddress().fullText()),
                new ContactInfo(me.getFullName(), me.getPhone(), me.getEmail()));
    }

    /** UC-13 bước 4. Kiểm lại trong giao dịch; hai lời mời gửi cùng lúc thì chỉ mục ux_invitation_pending chặn. */
    @Transactional
    public InvitationCreated send(long companyId, InvitationRequest r) {
        Supplier s = invitable(companyId, r.supplierId());
        Invitation invitation = new Invitation(companies.getReferenceById(companyId), s, r.contactName(),
                r.contactPhone(), r.contactEmail(), r.requestSampleMenu(), r.requestPriceList(), r.message(),
                clock.instant());
        try {
            invitations.saveAndFlush(invitation);
        } catch (DataIntegrityViolationException e) {
            if (!String.valueOf(e.getMostSpecificCause().getMessage()).contains(PENDING_INDEX)) {
                throw e;
            }
            // Giao dịch đã hỏng nên không đọc được id lời mời kia; frontend tải lại danh sách.
            throw new BusinessException(HttpStatus.CONFLICT, PENDING_EXISTS);
        }
        String companyName = invitation.getCompany().getLegalName();
        for (SupplierUserAccount to : activeSupplierAccounts(s.getId())) {
            email.enqueue(RECEIVED_EVENT, to, "Lời mời hợp tác mới từ " + companyName, "invitation-received",
                    Map.of("companyName", companyName,
                            "link", email.page("/supplier/invitations/" + invitation.getId())),
                    RECEIVED_EVENT + ":" + invitation.getId() + ":" + to.getId(),
                    new EmailService.OnBehalf(companyName, invitation.getContactEmail()));
        }
        return new InvitationCreated(invitation.getId(), SENT_MESSAGE.formatted(s.getDisplayName()));
    }

    /** UC-13 luồng 1a: danh sách lời mời đã gửi, mới nhất trước. */
    @Transactional(readOnly = true)
    public List<SentInvitation> sent(long companyId, String status) {
        return invitations.findByCompanyIdAndStatusInOrderByCreatedAtDescIdDesc(companyId, statuses(status)).stream()
                .map(InvitationService::sentRow).toList();
    }

    /** UC-13 luồng 1a, BR-13.5: chỉ hủy khi nhà cung cấp chưa phản hồi. */
    @Transactional
    public SentInvitation cancel(long companyId, long invitationId) {
        Invitation i = invitations.lockForCompany(invitationId, companyId).orElseThrow(InvitationService::notFound);
        if (!i.pending()) {
            throw new BusinessException(HttpStatus.CONFLICT, NOT_PENDING);
        }
        i.cancel();
        String companyName = i.getCompany().getLegalName();
        for (SupplierUserAccount to : activeSupplierAccounts(i.getSupplier().getId())) {
            email.enqueue(CANCELLED_EVENT, to, companyName + " đã hủy lời mời hợp tác", "invitation-cancelled",
                    Map.of("companyName", companyName), CANCELLED_EVENT + ":" + i.getId() + ":" + to.getId(),
                    new EmailService.OnBehalf(companyName, i.getContactEmail()));
        }
        return sentRow(i);
    }

    /** BR-13.7: UC-42 gọi khi khóa doanh nghiệp, trong giao dịch của UC-42. Trả số lời mời đã hủy. */
    @Transactional
    public int cancelPendingByCompany(long companyId) {
        return invitations.cancelAll(companyId, InvitationStatus.PENDING);
    }

    /** UC-14 bước 2. */
    @Transactional(readOnly = true)
    public List<ReceivedInvitation> received(long supplierId, String status) {
        return invitations.findBySupplierIdAndStatusInOrderByCreatedAtDescIdDesc(supplierId, statuses(status)).stream()
                .map(i -> new ReceivedInvitation(i.getId(), i.getCompany().getLegalName(), i.getCreatedAt(),
                        i.getStatus()))
                .toList();
    }

    /** UC-14 bước 4; lần mở đầu chuyển SENT sang VIEWED (BR-14.1). */
    @Transactional
    public InvitationDetail detail(long supplierId, long invitationId) {
        invitations.markViewed(invitationId, supplierId);
        return detailOf(invitations.findByIdAndSupplierId(invitationId, supplierId)
                .orElseThrow(InvitationService::notFound));
    }

    @Transactional(readOnly = true)
    public NewInvitationCount newCount(long supplierId) {
        return new NewInvitationCount(invitations.countBySupplierIdAndStatus(supplierId, InvitationStatus.SENT));
    }

    /** UC-14 bước 6 (BR-14.2, BR-14.4): một giao dịch đổi trạng thái, tạo quan hệ ACTIVE, xếp email. */
    @Transactional
    public InvitationDetail accept(long supplierId, long invitationId) {
        Invitation i = respondable(supplierId, invitationId);
        Instant now = clock.instant();
        i.accept(now);
        partnerships.saveAndFlush(new Partnership(i.getCompany(), i.getSupplier(), now));
        notifyCompany(i, ACCEPTED_EVENT, " đã chấp nhận lời mời hợp tác", "invitation-accepted", Map.of());
        return detailOf(i);
    }

    /** UC-14 luồng 5a (BR-14.3): kiểm lý do trước (5a.2.1), rồi trạng thái. */
    @Transactional
    public InvitationDetail decline(long supplierId, long invitationId, DeclineInvitationRequest r) {
        String reason = r == null || r.reason() == null ? "" : r.reason().strip();
        if (reason.isEmpty() || reason.length() > MAX_REASON) {
            String message = reason.isEmpty() ? REASON_REQUIRED : REASON_TOO_LONG;
            throw new BusinessException(HttpStatus.BAD_REQUEST, message, Map.of("errors", Map.of("reason", message)));
        }
        Invitation i = respondable(supplierId, invitationId);
        i.decline(reason, clock.instant());
        notifyCompany(i, DECLINED_EVENT, " đã từ chối lời mời hợp tác", "invitation-declined",
                Map.of("reason", reason));
        return detailOf(i);
    }

    /** BR-13.4 (nhà cung cấp phải đang hiển thị, câu 6.1 của UC-12), ngoại lệ 2.2 rồi 2.1. */
    private Supplier invitable(long companyId, long supplierId) {
        Supplier s = suppliers.findById(supplierId)
                .filter(SupplierSearchService::visible)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, SupplierSearchService.NOT_PUBLIC));
        if (partnerships.existsByCompanyIdAndSupplierIdAndStatus(companyId, supplierId, PartnershipStatus.ACTIVE)) {
            throw new BusinessException(HttpStatus.CONFLICT, ALREADY_PARTNER);
        }
        invitations.findFirstByCompanyIdAndSupplierIdAndStatusIn(companyId, supplierId, InvitationStatus.PENDING)
                .ifPresent(p -> {
                    throw new BusinessException(HttpStatus.CONFLICT, PENDING_EXISTS, Map.of("invitationId", p.getId()));
                });
        return s;
    }

    /** Khóa dòng lời mời: hủy và phản hồi cùng lúc thì thao tác sau thấy trạng thái mới (BR-14.4, NFR-14). */
    private Invitation respondable(long supplierId, long invitationId) {
        Invitation i = invitations.lockForSupplier(invitationId, supplierId).orElseThrow(InvitationService::notFound);
        if (i.getStatus() == InvitationStatus.CANCELLED) {
            throw new BusinessException(HttpStatus.CONFLICT, CANCELLED);
        }
        if (!i.pending()) {
            throw new BusinessException(HttpStatus.CONFLICT, ALREADY_RESPONDED);
        }
        return i;
    }

    private void notifyCompany(Invitation i, String event, String subjectSuffix, String template,
            Map<String, Object> extra) {
        String supplierName = i.getSupplier().getDisplayName();
        Map<String, Object> variables = new HashMap<>(extra);
        variables.put("supplierName", supplierName);
        variables.put("link", email.page("/company/invitations?highlight=" + i.getId()));
        // Giai đoạn 1 NCC có một tài khoản Admin NCC (ADR-006): Reply-To là email tài khoản đó.
        String replyTo = activeSupplierAccounts(i.getSupplier().getId()).stream().findFirst()
                .map(SupplierUserAccount::getEmail).orElse(null);
        for (CompanyUserAccount to : accounts.findActiveCompanyAdmins(i.getCompany().getId())) {
            email.enqueue(event, to, supplierName + subjectSuffix, template, variables,
                    event + ":" + i.getId() + ":" + to.getId(), new EmailService.OnBehalf(supplierName, replyTo));
        }
    }

    private List<SupplierUserAccount> activeSupplierAccounts(long supplierId) {
        return accounts.findSupplierAccounts(supplierId).stream()
                .filter(a -> a.getStatus() == AccountStatus.ACTIVE).toList();
    }

    private InvitationDetail detailOf(Invitation i) {
        Company c = i.getCompany();
        Long partnershipId = i.getStatus() != InvitationStatus.ACCEPTED ? null : partnerships
                .findByCompanyIdAndSupplierIdAndStatus(c.getId(), i.getSupplier().getId(), PartnershipStatus.ACTIVE)
                .map(Partnership::getId).orElse(null);
        return new InvitationDetail(i.getId(), i.getStatus(), i.getCreatedAt(), i.getRespondedAt(),
                i.getDeclineReason(),
                new DetailCompany(c.getLegalName(), c.getTaxCode(), c.getAddress().fullText(), c.getWorkforceSize()),
                new ContactInfo(i.getContactName(), i.getContactPhone(), i.getContactEmail()),
                i.isRequestSampleMenu(), i.isRequestPriceList(), i.getMessage(), partnershipId);
    }

    private static SentInvitation sentRow(Invitation i) {
        return new SentInvitation(i.getId(), i.getSupplier().getId(), i.getSupplier().getDisplayName(),
                i.getCreatedAt(), i.getStatus(), i.getRespondedAt(), i.getDeclineReason());
    }

    /** status: PENDING (SENT, VIEWED), ACCEPTED, DECLINED, CANCELLED; trống là tất cả. */
    private static Set<InvitationStatus> statuses(String status) {
        if (status == null || status.isBlank()) {
            return EnumSet.allOf(InvitationStatus.class);
        }
        return switch (status) {
            case "PENDING" -> InvitationStatus.PENDING;
            case "ACCEPTED" -> EnumSet.of(InvitationStatus.ACCEPTED);
            case "DECLINED" -> EnumSet.of(InvitationStatus.DECLINED);
            case "CANCELLED" -> EnumSet.of(InvitationStatus.CANCELLED);
            default -> throw new BusinessException(HttpStatus.BAD_REQUEST, GlobalExceptionHandler.INVALID_VALUE);
        };
    }

    private static BusinessException notFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND);
    }
}
