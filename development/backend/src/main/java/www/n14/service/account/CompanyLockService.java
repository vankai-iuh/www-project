package www.n14.service.account;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.account.AdminCompanyDtos.AdminCompanyDetail;
import www.n14.dto.account.AdminCompanyDtos.AdminCompanyRow;
import www.n14.dto.account.AdminCompanyDtos.CompanyAdminRow;
import www.n14.dto.account.AdminCompanyDtos.CompanyLockResult;
import www.n14.dto.account.AdminCompanyDtos.LockLogRow;
import www.n14.dto.account.AdminCompanyDtos.OpenContractRow;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.Company;
import www.n14.entity.account.CompanyLockLog;
import www.n14.entity.account.CompanyStatus;
import www.n14.entity.account.CompanyUserAccount;
import www.n14.entity.contract.Contract;
import www.n14.entity.supplier.Supplier;
import www.n14.exception.BusinessException;
import www.n14.repository.account.CompanyLockLogRepository;
import www.n14.repository.account.CompanyRepository;
import www.n14.repository.account.RefreshTokenRepository;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.contract.ContractRepository;
import www.n14.service.contract.ContractRules;
import www.n14.service.notification.EmailService;
import www.n14.service.supplier.InvitationService;

/**
 * UC-42 Khóa và mở khóa doanh nghiệp. API dưới /api/admin nên chỉ quản trị nền tảng gọi được (SecurityConfig);
 * người thực hiện lấy từ người đang đăng nhập (BR-42.8).
 */
@Service
@RequiredArgsConstructor
public class CompanyLockService {

    static final String NOT_FOUND = "Không tìm thấy doanh nghiệp.";
    static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";   // NFR-14
    static final String LOCK_REASON_REQUIRED = "Vui lòng nhập lý do khóa.";                // 6.1
    static final String UNLOCK_REASON_REQUIRED = "Vui lòng nhập lý do mở khóa.";           // 3a.2.1
    static final String OPEN_CONTRACTS = "Doanh nghiệp còn %d hợp đồng chưa kết thúc (%s). "
            + "Giai đoạn 1 chỉ khóa được doanh nghiệp không có hợp đồng chưa kết thúc.";   // 6.2
    static final String TAX_CODE_USED = "Mã số thuế đã được doanh nghiệp khác sử dụng nên không mở khóa được.";   // 3a.2.2
    static final String LOCKED = "Đã khóa doanh nghiệp %s.";
    static final String UNLOCKED = "Đã mở khóa doanh nghiệp %s.";
    static final String LOCKED_EVENT = "COMPANY_LOCKED";
    static final String UNLOCKED_EVENT = "COMPANY_UNLOCKED";
    private static final String TEMPLATE = "company-lock-changed";
    private static final String TAX_CODE_INDEX = "ux_company_tax_code_active";

    private final CompanyRepository companies;
    private final CompanyLockLogRepository lockLogs;
    private final UserAccountRepository accounts;
    private final RefreshTokenRepository refreshTokens;
    private final ContractRepository contracts;
    private final InvitationService invitations;
    private final EmailService email;
    private final Clock clock;

    /** UC-42 bước 2; q tìm trong tên pháp lý (không phân biệt hoa thường) hoặc mã số thuế. */
    @Transactional(readOnly = true)
    public List<AdminCompanyRow> list(String q, CompanyStatus status) {
        // shortcut: chưa phân trang; thêm Pageable khi số doanh nghiệp lên hàng nghìn.
        String pattern = q == null || q.isBlank() ? null
                : "%" + likeEscape(q.strip().toLowerCase(Locale.ROOT)) + "%";
        return companies.search(pattern, status).stream().map(AdminCompanyRow::from).toList();
    }

    /** UC-42 bước 4. */
    @Transactional(readOnly = true)
    public AdminCompanyDetail detail(long companyId) {
        return detailOf(companies.findById(companyId).orElseThrow(CompanyLockService::notFound));
    }

    /** UC-42 bước 6, 7. Khóa dòng doanh nghiệp nên hai lần khóa, mở khóa chạy lần lượt. */
    @Transactional
    public CompanyLockResult lock(long companyId, String reason, long adminAccountId) {
        Company c = companies.findForUpdate(companyId).orElseThrow(CompanyLockService::notFound);
        String why = required(reason, LOCK_REASON_REQUIRED);
        if (c.getStatus() != CompanyStatus.ACTIVE) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        // shortcut: lập hợp đồng (UC-18) không khóa dòng doanh nghiệp, nên hợp đồng tạo đúng lúc này có thể lọt;
        // thêm kiểm trạng thái doanh nghiệp khi nhà cung cấp lập hợp đồng nếu cần chặn tuyệt đối.
        List<String> open = contracts.findForCompanyIn(companyId, ContractRules.UNFINISHED).stream()
                .map(Contract::getContractNo).toList();
        if (!open.isEmpty()) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    OPEN_CONTRACTS.formatted(open.size(), String.join(", ", open)));
        }
        Instant now = clock.instant();
        refreshTokens.revokeCompany(companyId, now);
        invitations.cancelPendingByCompany(companyId);
        c = companies.getReferenceById(companyId);   // câu cập nhật hàng loạt ở trên đã xóa bộ nhớ đệm của phiên
        c.changeStatus(CompanyStatus.DISABLED);
        record(c, CompanyStatus.DISABLED, why, adminAccountId, now, LOCKED_EVENT);
        return new CompanyLockResult(detailOf(c), LOCKED.formatted(c.getLegalName()));
    }

    /** UC-42 luồng 3a. Tài khoản không đổi trạng thái khi khóa nên tự trở về như trước (BR-42.6). */
    @Transactional
    public CompanyLockResult unlock(long companyId, String reason, long adminAccountId) {
        Company c = companies.findForUpdate(companyId).orElseThrow(CompanyLockService::notFound);
        String why = required(reason, UNLOCK_REASON_REQUIRED);
        if (c.getStatus() != CompanyStatus.DISABLED) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        if (companies.existsByTaxCodeAndStatusNot(c.getTaxCode(), CompanyStatus.DISABLED)) {
            throw new BusinessException(HttpStatus.CONFLICT, TAX_CODE_USED);
        }
        c.changeStatus(CompanyStatus.ACTIVE);
        try {
            // Doanh nghiệp khác vừa kích hoạt cùng mã số thuế sau bước kiểm trên: chỉ mục duy nhất chặn (BR-42.7).
            companies.flush();
        } catch (DataIntegrityViolationException e) {
            if (!String.valueOf(e.getMostSpecificCause().getMessage()).contains(TAX_CODE_INDEX)) {
                throw e;
            }
            throw new BusinessException(HttpStatus.CONFLICT, TAX_CODE_USED);
        }
        record(c, CompanyStatus.ACTIVE, why, adminAccountId, clock.instant(), UNLOCKED_EVENT);
        return new CompanyLockResult(detailOf(c), UNLOCKED.formatted(c.getLegalName()));
    }

    /** Ghi lịch sử (BR-42.8) và gửi email kèm lý do cho Admin đang hoạt động, chỉ qua email (BR-42.3, Q-71). */
    private void record(Company c, CompanyStatus newStatus, String reason, long adminAccountId, Instant now,
            String event) {
        CompanyLockLog log = lockLogs.save(new CompanyLockLog(c, newStatus, reason,
                accounts.getReferenceById(adminAccountId), now));
        boolean locked = newStatus == CompanyStatus.DISABLED;
        String subject = (locked ? "Doanh nghiệp đã bị khóa: " : "Doanh nghiệp đã được mở khóa: ") + c.getLegalName();
        for (CompanyUserAccount to : accounts.findActiveCompanyAdmins(c.getId())) {
            email.enqueue(event, to, subject, TEMPLATE,
                    Map.of("companyName", c.getLegalName(), "locked", locked, "reason", reason),
                    event + ":" + log.getId() + ":" + to.getId());
        }
    }

    private AdminCompanyDetail detailOf(Company c) {
        List<CompanyAdminRow> admins = accounts.findCompanyAdmins(c.getId()).stream()
                .map(a -> new CompanyAdminRow(a.getId(), a.getFullName(), a.getEmail(), a.getStatus())).toList();
        List<OpenContractRow> open = contracts.findForCompanyIn(c.getId(), ContractRules.UNFINISHED).stream()
                .map(k -> new OpenContractRow(k.getId(), k.getContractNo(), supplierName(k.getPartnership().getSupplier()),
                        k.getStatus()))
                .toList();
        List<LockLogRow> log = lockLogs.findByCompanyIdOrderByOccurredAtDescIdDesc(c.getId()).stream()
                .map(l -> new LockLogRow(l.getId(), l.getNewStatus(), l.getOccurredAt(), l.getPerformedBy().getFullName(),
                        l.getReason()))
                .toList();
        return new AdminCompanyDetail(AdminCompanyRow.from(c), c.getAddress().fullText(), c.getWorkforceSize(), admins,
                open, log);
    }

    private static String supplierName(Supplier s) {
        return s.getDisplayName() != null ? s.getDisplayName() : s.getLegalName();
    }

    private static String required(String reason, String message) {
        if (reason == null || reason.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, message);
        }
        return reason.strip();
    }

    /** Ký tự đại diện của LIKE trong từ khóa được so như chữ thường (thoát mặc định của PostgreSQL là \\). */
    private static String likeEscape(String key) {
        return key.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static BusinessException notFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND);
    }
}
