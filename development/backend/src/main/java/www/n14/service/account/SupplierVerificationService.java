package www.n14.service.account;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import www.n14.dto.account.AdminSupplierRow;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.account.PendingVerificationResponse;
import www.n14.dto.account.ResubmitVerificationRequest;
import www.n14.dto.account.SupplierVerificationDetailResponse;
import www.n14.dto.account.SupplierVerificationDetailResponse.Contact;
import www.n14.dto.account.SupplierVerificationDetailResponse.FoodSafetyCert;
import www.n14.dto.account.SupplierVerificationDetailResponse.KitchenInfo;
import www.n14.dto.account.SupplierVerificationDetailResponse.Submission;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.PlatformAdminAccount;
import www.n14.entity.account.SupplierUserAccount;
import www.n14.entity.account.UserAccount;
import www.n14.entity.supplier.Kitchen;
import www.n14.entity.supplier.SubmissionStatus;
import www.n14.entity.supplier.Supplier;
import www.n14.entity.supplier.SupplierStatus;
import www.n14.entity.supplier.VerificationSubmission;
import www.n14.exception.BusinessException;
import www.n14.exception.GlobalExceptionHandler;
import www.n14.file.FileStorage;
import www.n14.file.StoredFile;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.supplier.KitchenRepository;
import www.n14.repository.supplier.SupplierRepository;
import www.n14.repository.supplier.VerificationSubmissionRepository;
import www.n14.service.notification.EmailService;
import www.n14.service.supplier.SupplierSearchDataChanged;

/**
 * UC-06 Xác minh tài khoản nhà cung cấp. Quản trị nền tảng xem hồ sơ của mọi nhà cung cấp (API dưới /api/admin);
 * người xử lý lấy từ người đang đăng nhập, không nhận từ request (BR-06.4).
 */
@Service
@RequiredArgsConstructor
public class SupplierVerificationService {

    static final String SUPPLIER_NOT_FOUND = "Không tìm thấy nhà cung cấp.";
    static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";   // NFR-14
    static final String VERIFIED = "Đã xác minh nhà cung cấp.";
    static final String INFO_REQUESTED = "Đã gửi yêu cầu bổ sung.";
    static final String VERIFIED_EVENT = "SUPPLIER_VERIFIED";
    private static final String VERIFIED_SUBJECT = "Tài khoản nhà cung cấp đã được xác minh";
    private static final String VERIFIED_TEMPLATE = "supplier-verified";
    static final String NEEDS_INFO_EVENT = "SUPPLIER_NEEDS_INFO";
    private static final String NEEDS_INFO_SUBJECT = "Hồ sơ nhà cung cấp cần bổ sung";
    private static final String NEEDS_INFO_TEMPLATE = "supplier-needs-info";
    static final String RESUBMITTED = "Đã gửi lại hồ sơ xác minh.";
    static final String TAX_CODE_USED = "Mã số thuế đã được đăng ký.";   // UC-11 ngoại lệ 1a.2.1
    private static final String TAX_CODE_INDEX = "ux_supplier_tax_code";
    private static final String RESUBMIT_FILE_CATEGORY = "verification";
    private static final Pattern TRAILING_PUNCTUATION = Pattern.compile("[.!?…\\s]+$");

    private final VerificationSubmissionRepository submissions;
    private final SupplierRepository suppliers;
    private final KitchenRepository kitchens;
    private final UserAccountRepository accounts;
    private final FileStorage files;
    private final EmailService email;
    private final Clock clock;
    private final ApplicationEventPublisher events;

    /** Trang Nhà cung cấp: tìm theo tên pháp lý (không phân biệt hoa thường) hoặc mã số thuế, lọc trạng thái. */
    @Transactional(readOnly = true)
    public List<AdminSupplierRow> list(String q, SupplierStatus status) {
        // shortcut: chưa phân trang như danh sách doanh nghiệp; thêm Pageable khi số nhà cung cấp lên hàng nghìn.
        String pattern = q == null || q.isBlank() ? null
                : "%" + CompanyLockService.likeEscape(q.strip().toLowerCase(Locale.ROOT)) + "%";
        return suppliers.adminSearch(pattern, status).stream().map(AdminSupplierRow::from).toList();
    }

    /** UC-06 bước 2 (BR-06.5); rỗng thì frontend hiện câu ngoại lệ 2.1. */
    @Transactional(readOnly = true)
    public List<PendingVerificationResponse> awaitingReview() {
        return submissions.findAwaitingReview().stream().map(PendingVerificationResponse::from).toList();
    }

    /** UC-06 bước 4. */
    @Transactional(readOnly = true)
    public SupplierVerificationDetailResponse detail(long supplierId) {
        Supplier s = suppliers.findById(supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, SUPPLIER_NOT_FOUND));
        KitchenInfo kitchen = kitchens.findBySupplierIdAndCode(supplierId, Kitchen.FIRST_CODE)
                .map(k -> new KitchenInfo(k.getAddress().getStreet(), k.getAddress().getWard().getName(),
                        k.getAddress().getWard().getProvince().getName()))
                .orElse(null);
        Contact contact = accounts.findSupplierAccounts(supplierId).stream().findFirst()
                .map(a -> new Contact(a.getFullName(), a.getEmail(), a.getPhone())).orElse(null);
        FoodSafetyCert cert = s.getFoodSafetyCertFileKey() == null ? null : new FoodSafetyCert(
                s.getFoodSafetyCertFileName(), s.getFoodSafetyCertIssuedOn(), s.getFoodSafetyCertExpiry());
        List<Submission> history = submissions.findBySupplierIdOrderBySubmittedAtDescIdDesc(supplierId).stream()
                .map(v -> new Submission(v.getId(), v.getStatus(), v.getSubmittedAt(), v.getReason(),
                        v.getReviewedAt(), v.getReviewer() == null ? null : v.getReviewer().getFullName(),
                        v.getBusinessLicenseFileName()))
                .toList();
        return new SupplierVerificationDetailResponse(s.getId(), s.getLegalName(), s.getTaxCode(), s.getStatus(),
                kitchen, contact, cert, history);
    }

    /** Giấy chứng nhận đăng ký kinh doanh của một lần gửi; lần gửi phải thuộc đúng nhà cung cấp. */
    @Transactional(readOnly = true)
    public ResponseEntity<Resource> businessLicense(long supplierId, long submissionId) {
        VerificationSubmission v = submissions.findByIdAndSupplierId(submissionId, supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, FileStorage.NOT_FOUND));
        return download(v.getBusinessLicenseFileKey(), v.getBusinessLicenseFileName());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> foodSafetyCert(long supplierId) {
        Supplier s = suppliers.findById(supplierId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, FileStorage.NOT_FOUND));
        return download(s.getFoodSafetyCertFileKey(), s.getFoodSafetyCertFileName());
    }

    /** UC-06 bước 6. */
    @Transactional
    public MessageResponse verify(long supplierId, long submissionId, long reviewerId) {
        VerificationSubmission v = awaitingReview(supplierId, submissionId);
        v.verify(accounts.getReferenceById(reviewerId), clock.instant());
        notifySupplier(v, VERIFIED_EVENT, VERIFIED_SUBJECT, VERIFIED_TEMPLATE, Map.of());
        // Phát sự kiện update vector db
        events.publishEvent(new SupplierSearchDataChanged(supplierId));
        return new MessageResponse(VERIFIED);
    }

    /** UC-06 luồng 5a. */
    @Transactional
    public MessageResponse requestInfo(long supplierId, long submissionId, String reason, long reviewerId) {
        VerificationSubmission v = awaitingReview(supplierId, submissionId);
        String cleaned = reason.strip();
        v.requestInfo(accounts.getReferenceById(reviewerId), cleaned, clock.instant());
        // Mẫu email tự thêm dấu chấm cuối câu: bỏ dấu câu cuối của lý do để không thành "..". CSDL giữ nguyên.
        notifySupplier(v, NEEDS_INFO_EVENT, NEEDS_INFO_SUBJECT, NEEDS_INFO_TEMPLATE,
                Map.of("reason", TRAILING_PUNCTUATION.matcher(cleaned).replaceAll("")));
        return new MessageResponse(INFO_REQUESTED);
    }

    /**
     * UC-11 luồng 1a (BR-11.10): chỉ khi nhà cung cấp còn PENDING_VERIFICATION và lần gửi mới nhất ở NEEDS_INFO,
     * không thì 409 (NFR-14). Khóa dòng nhà cung cấp nên hai lần gửi lại cùng lúc chạy lần lượt: lần sau thấy lần
     * gửi RESUBMITTED vừa tạo và nhận 409. Không gửi file thì lần gửi mới tham chiếu file của lần trước.
     */
    @Transactional
    public MessageResponse resubmit(long supplierId, ResubmitVerificationRequest r) {
        Supplier s = suppliers.findForUpdate(supplierId).orElseThrow();
        VerificationSubmission last = submissions.findFirstBySupplierIdOrderBySubmittedAtDescIdDesc(supplierId)
                .filter(v -> v.getStatus() == SubmissionStatus.NEEDS_INFO
                        && s.getStatus() == SupplierStatus.PENDING_VERIFICATION)
                .orElseThrow(() -> new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED));
        Map<String, String> errors = new LinkedHashMap<>();
        if (suppliers.existsByTaxCodeAndIdNot(r.taxCode(), supplierId)) {
            errors.put("taxCode", TAX_CODE_USED);
        }
        MultipartFile license = r.businessLicense();
        if (license != null && (license.getSize() > RegistrationService.MAX_FILE_BYTES
                || files.detect(license) == null)) {   // PDF, JPG, PNG như UC-02
            errors.put("businessLicense", RegistrationService.FILE_INVALID);
        }
        if (!errors.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, GlobalExceptionHandler.INVALID_FIELDS,
                    Map.of("errors", errors));
        }
        s.changeLegalInfo(r.legalName(), r.taxCode());
        try {
            // Nhà cung cấp khác vừa nhận cùng mã số thuế sau bước kiểm trên: chỉ mục duy nhất chặn, báo như 1a.2.1.
            // Ghi xuống trước khi lưu file nên không để lại file mồ côi.
            suppliers.flush();
        } catch (DataIntegrityViolationException e) {
            if (!String.valueOf(e.getMostSpecificCause().getMessage()).contains(TAX_CODE_INDEX)) {
                throw e;
            }
            throw new BusinessException(HttpStatus.BAD_REQUEST, GlobalExceptionHandler.INVALID_FIELDS,
                    Map.of("errors", Map.of("taxCode", TAX_CODE_USED)));
        }
        StoredFile file = license == null
                ? new StoredFile(last.getBusinessLicenseFileKey(), last.getBusinessLicenseFileName())
                : files.save(license, RESUBMIT_FILE_CATEGORY);
        VerificationSubmission next = submissions.save(VerificationSubmission.resubmitted(s, file, clock.instant()));
        // Báo quản trị như UC-02 (BR-02.11); shortcut: chỉ email, chưa có thông báo trong hệ thống.
        for (PlatformAdminAccount admin : accounts.findPlatformAdmins(AccountStatus.ACTIVE)) {
            email.enqueue(RegistrationService.VERIFICATION_EVENT, admin, RegistrationService.VERIFICATION_SUBJECT,
                    RegistrationService.VERIFICATION_TEMPLATE,
                    Map.of("legalName", s.getLegalName(), "taxCode", s.getTaxCode(), "resubmitted", true),
                    RegistrationService.VERIFICATION_EVENT + ":" + next.getId() + ":" + admin.getId());
        }
        return new MessageResponse(RESUBMITTED);
    }

    /**
     * Chỉ xét lần gửi mới nhất, còn chờ xét, của nhà cung cấp chưa xác minh; không thì 409 (NFR-14).
     * Hai quản trị đọc cùng lúc: @Version trên lần gửi làm người commit sau nhận 409 (GlobalExceptionHandler).
     */
    private VerificationSubmission awaitingReview(long supplierId, long submissionId) {
        return submissions.findFirstBySupplierIdOrderBySubmittedAtDescIdDesc(supplierId)
                .filter(v -> v.getId() == submissionId && v.awaitingReview())
                .orElseThrow(() -> new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED));
    }

    private void notifySupplier(VerificationSubmission v, String event, String subject, String template,
            Map<String, Object> variables) {
        for (SupplierUserAccount to : accounts.findSupplierAccounts(v.getSupplier().getId())) {
            email.enqueue(event, to, subject, template, variables, event + ":" + v.getId() + ":" + to.getId());
        }
    }

    private ResponseEntity<Resource> download(String key, String name) {
        if (key == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, FileStorage.NOT_FOUND);
        }
        return files.download(new StoredFile(key, name));
    }
}
