package www.n14.service.account;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.account.MessageResponse;
import www.n14.dto.account.PendingVerificationResponse;
import www.n14.dto.account.SupplierVerificationDetailResponse;
import www.n14.dto.account.SupplierVerificationDetailResponse.Contact;
import www.n14.dto.account.SupplierVerificationDetailResponse.FoodSafetyCert;
import www.n14.dto.account.SupplierVerificationDetailResponse.KitchenInfo;
import www.n14.dto.account.SupplierVerificationDetailResponse.Submission;
import www.n14.entity.account.SupplierUserAccount;
import www.n14.entity.account.UserAccount;
import www.n14.entity.supplier.Kitchen;
import www.n14.entity.supplier.Supplier;
import www.n14.entity.supplier.VerificationSubmission;
import www.n14.exception.BusinessException;
import www.n14.file.FileStorage;
import www.n14.file.StoredFile;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.supplier.KitchenRepository;
import www.n14.repository.supplier.SupplierRepository;
import www.n14.repository.supplier.VerificationSubmissionRepository;
import www.n14.service.notification.EmailService;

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
    private static final Pattern TRAILING_PUNCTUATION = Pattern.compile("[.!?…\\s]+$");

    private final VerificationSubmissionRepository submissions;
    private final SupplierRepository suppliers;
    private final KitchenRepository kitchens;
    private final UserAccountRepository accounts;
    private final FileStorage files;
    private final EmailService email;
    private final Clock clock;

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
                .map(k -> new KitchenInfo(k.getAddress(), k.getWard() == null ? null : k.getWard().getName(),
                        k.getWard() == null ? null : k.getWard().getProvince()))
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
