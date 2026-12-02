package www.n14.service.account;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import www.n14.dto.account.CompanyRegistrationRequest;
import www.n14.dto.account.RegistrationResponse;
import www.n14.dto.account.SupplierRegistrationRequest;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.Address;
import www.n14.entity.account.AccountToken;
import www.n14.entity.account.Company;
import www.n14.entity.account.CompanyStatus;
import www.n14.entity.account.CompanyUserAccount;
import www.n14.entity.account.Department;
import www.n14.entity.account.Employee;
import www.n14.entity.account.OrganizationType;
import www.n14.entity.account.PendingRegistration;
import www.n14.entity.account.PlatformAdminAccount;
import www.n14.entity.account.RegistrationForm;
import www.n14.entity.account.RegistrationStatus;
import www.n14.entity.account.SupplierUserAccount;
import www.n14.entity.account.TokenPurpose;
import www.n14.entity.account.UserAccount;
import www.n14.entity.account.Ward;
import www.n14.entity.menu.DishCategory;
import www.n14.entity.supplier.Kitchen;
import www.n14.entity.supplier.Supplier;
import www.n14.entity.supplier.VerificationSubmission;
import www.n14.exception.BusinessException;
import www.n14.file.FileStorage;
import www.n14.file.StoredFile;
import www.n14.repository.account.AccountTokenRepository;
import www.n14.repository.account.CompanyRepository;
import www.n14.repository.account.DepartmentRepository;
import www.n14.repository.account.EmployeeRepository;
import www.n14.repository.account.PendingRegistrationRepository;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.account.WardRepository;
import www.n14.repository.menu.DishCategoryRepository;
import www.n14.repository.notification.NotificationOutboxRepository;
import www.n14.repository.supplier.KitchenRepository;
import www.n14.repository.supplier.SupplierRepository;
import www.n14.repository.supplier.VerificationSubmissionRepository;
import www.n14.security.SecureTokens;
import www.n14.service.notification.EmailService;

/**
 * UC-01 Đăng ký tài khoản doanh nghiệp, UC-02 Đăng ký tài khoản nhà cung cấp
 * (hướng dẫn uc-01, uc-02).
 * Phần chung (bản chờ, email, token, gửi lại, hủy) dùng cho cả hai; rẽ nhánh
 * theo loại tổ chức ở phần kiểm
 * mã số thuế và phần tạo tổ chức lúc kích hoạt.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RegistrationService {

    static final String CHECK_EMAIL = "Vui lòng kiểm tra email để kích hoạt tài khoản.";
    static final String ACTIVATED = "Kích hoạt tài khoản thành công.";
    static final String SUPPLIER_ACTIVATED = "Tài khoản đang chờ xác minh. Bạn có thể chuẩn bị hồ sơ, ngân hàng món và gói suất trong lúc chờ.";
    static final String TAX_CODE_TAKEN = "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu.";
    static final String EMAIL_TAKEN = "Email đã được sử dụng.";
    static final String TAX_CODE_PENDING = "Mã số thuế đang chờ kích hoạt. Link kích hoạt đã gửi tới %s.";
    static final String LINK_INVALID = "Link kích hoạt không còn hiệu lực.";
    static final String RESEND_TOO_SOON = "Vui lòng đợi %d giây rồi gửi lại.";
    static final String WARD_NOT_FOUND = "Vui lòng chọn Phường/Xã.";
    static final String FILE_INVALID = "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB."; // UC-02 ngoại lệ 4.3
    static final String EXPIRY_BEFORE_ISSUE = "Ngày hết hạn phải sau ngày cấp."; // UC-02 ngoại lệ 4.4

    static final String ACTIVATION_EVENT = "ACCOUNT_ACTIVATION";
    private static final String ACTIVATION_TEMPLATE = "account-activation";
    private static final Map<OrganizationType, String> ACTIVATION_SUBJECT = Map.of(
            OrganizationType.COMPANY, "Kích hoạt tài khoản doanh nghiệp",
            OrganizationType.SUPPLIER, "Kích hoạt tài khoản nhà cung cấp");
    private static final Map<OrganizationType, String> ORGANIZATION_KIND = Map.of(
            OrganizationType.COMPANY, "doanh nghiệp", OrganizationType.SUPPLIER, "nhà cung cấp");
    static final String VERIFICATION_EVENT = "SUPPLIER_VERIFICATION_REQUEST";
    static final String VERIFICATION_SUBJECT = "Yêu cầu xác minh nhà cung cấp mới";
    static final String VERIFICATION_TEMPLATE = "supplier-verification-request";
    private static final String FILE_CATEGORY = "registration";
    static final long MAX_FILE_BYTES = 5L * 1024 * 1024; // BR-02.7
    static final Duration LINK_VALIDITY = Duration.ofHours(24); // BR-01.7
    static final Duration PENDING_LIFETIME = Duration.ofDays(7); // BR-01.8, BR-02.1
    static final Duration RESEND_COOLDOWN = Duration.ofSeconds(60); // chặn dội email qua API công khai

    private final UserAccountRepository accounts;
    private final CompanyRepository companies;
    private final DepartmentRepository departments;
    private final EmployeeRepository employees;
    private final SupplierRepository suppliers;
    private final KitchenRepository kitchens;
    private final DishCategoryRepository dishCategories;
    private final VerificationSubmissionRepository submissions;
    private final WardRepository wards;
    private final PendingRegistrationRepository registrations;
    private final AccountTokenRepository tokens;
    private final NotificationOutboxRepository outbox;
    private final EmailService email;
    private final FileStorage files;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    /**
     * UC-01 bước 4, 5: kiểm theo thứ tự ngoại lệ 4.2, 4.4, 4.3; lưu bản đăng ký,
     * tài khoản chờ, gửi link.
     */
    @Transactional
    public RegistrationResponse register(CompanyRegistrationRequest r) {
        if (companies.existsByTaxCodeAndStatusNot(r.taxCode(), CompanyStatus.DISABLED)) {
            throw new BusinessException(HttpStatus.CONFLICT, TAX_CODE_TAKEN);
        }
        checkPendingEmailAndWard(OrganizationType.COMPANY, r.taxCode(), r.email(), r.wardId());
        var account = CompanyUserAccount.pendingAdmin(
                r.email(), passwordEncoder.encode(r.password()), r.contactName(), r.phone());
        var form = RegistrationForm.company(r.legalName(), r.address().strip(), r.wardId(), r.workforceSize());
        return createPending(OrganizationType.COMPANY, r.taxCode(), form, account);
    }

    /**
     * UC-02 bước 4, 5: sau kiểm trường (4.1, ở DTO) là file (4.3), ngày ATTP (4.4),
     * mã số thuế (4.2, 4.6),
     * email (4.5). Chỉ lưu file khi mọi kiểm tra đạt; giao dịch rollback thì
     * FileStorage xóa file.
     */
    @Transactional
    public RegistrationResponse register(SupplierRegistrationRequest r) {
        Map<String, String> badFiles = new LinkedHashMap<>();
        if (!acceptable(r.businessLicense())) {
            badFiles.put("businessLicense", FILE_INVALID);
        }
        if (r.foodSafetyCert() != null && !acceptable(r.foodSafetyCert())) {
            badFiles.put("foodSafetyCert", FILE_INVALID);
        }
        if (!badFiles.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, FILE_INVALID, Map.of("errors", badFiles));
        }
        if (r.foodSafetyCert() != null && !r.foodSafetyExpiresOn().isAfter(r.foodSafetyIssuedOn())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, EXPIRY_BEFORE_ISSUE,
                    Map.of("errors", Map.of("foodSafetyExpiresOn", EXPIRY_BEFORE_ISSUE)));
        }
        if (suppliers.existsByTaxCode(r.taxCode())) {
            throw new BusinessException(HttpStatus.CONFLICT, TAX_CODE_TAKEN);
        }
        checkPendingEmailAndWard(OrganizationType.SUPPLIER, r.taxCode(), r.email(), r.wardId());
        var account = SupplierUserAccount.pendingAdmin(
                r.email(), passwordEncoder.encode(r.password()), r.contactName(), r.phone());
        StoredFile license = files.save(r.businessLicense(), FILE_CATEGORY);
        StoredFile foodSafety = r.foodSafetyCert() == null ? null : files.save(r.foodSafetyCert(), FILE_CATEGORY);
        var form = new RegistrationForm(r.legalName(), r.address().strip(), r.wardId(), null, license, foodSafety,
                r.foodSafetyIssuedOn(), r.foodSafetyExpiresOn());
        return createPending(OrganizationType.SUPPLIER, r.taxCode(), form, account);
    }

    /**
     * UC-01, UC-02 bước 7. noRollbackFor: ở ngoại lệ 7.2 bản đăng ký bị hủy và việc
     * hủy phải được ghi.
     * shortcut: hai bản đăng ký cùng mã số thuế kích hoạt đúng cùng lúc thì bản sau
     * vướng chỉ mục
     * ux_company_tax_code_active hoặc ux_supplier_tax_code và nhận câu 409 chung
     * thay vì câu 7.2;
     * đổi khi có báo cáo thực tế.
     */
    @Transactional(noRollbackFor = BusinessException.class)
    public String activate(String rawToken) {
        Instant now = Instant.now(clock);
        AccountToken token = tokens.findByTokenHashAndPurpose(SecureTokens.sha256(rawToken), TokenPurpose.ACTIVATION)
                .orElseThrow(() -> new BusinessException(HttpStatus.GONE, LINK_INVALID));
        PendingRegistration registration = registrations
                .findByUserAccountIdAndStatus(token.getUserAccount().getId(), RegistrationStatus.PENDING)
                .orElseThrow(() -> new BusinessException(HttpStatus.GONE, LINK_INVALID));
        if (!token.usableAt(now)) {
            throw new BusinessException(HttpStatus.GONE, LINK_INVALID, Map.of("registrationId", registration.getId()));
        }
        boolean supplier = registration.getOrganizationType() == OrganizationType.SUPPLIER;
        boolean taken = supplier
                ? suppliers.existsByTaxCode(registration.getTaxCode())
                : companies.existsByTaxCodeAndStatusNot(registration.getTaxCode(), CompanyStatus.DISABLED);
        if (taken) {
            cancel(registration);
            throw new BusinessException(HttpStatus.CONFLICT, TAX_CODE_TAKEN);
        }
        RegistrationForm form = registration.getFormData();
        Ward ward = wards.findById(form.wardId()).orElseThrow();
        // Liên kết lười trỏ tới proxy của lớp cha UserAccount; bóc proxy để có lớp con
        // đúng loại.
        UserAccount account = (UserAccount) Hibernate.unproxy(registration.getUserAccount());
        if (supplier) {
            activateSupplier(registration.getTaxCode(), form, ward, (SupplierUserAccount) account, now);
        } else {
            activateCompany(registration.getTaxCode(), form, ward, (CompanyUserAccount) account);
        }
        token.markUsed(now);
        registration.markActivated();
        return supplier ? SUPPLIER_ACTIVATED : ACTIVATED;
    }

    /**
     * Luồng 6a và nút "Gửi lại link" của UC-01 ngoại lệ 4.4, 7.1, UC-02 ngoại lệ
     * 4.6. Chỉ gửi tới email đã khai.
     */
    @Transactional
    public void resend(long registrationId) {
        PendingRegistration registration = registrations.findForUpdate(registrationId)
                .filter(p -> p.getStatus() == RegistrationStatus.PENDING)
                .orElseThrow(() -> new BusinessException(HttpStatus.GONE, LINK_INVALID));
        Instant now = Instant.now(clock);
        var lastSent = tokens.latestExpiry(registration.getUserAccount().getId(), TokenPurpose.ACTIVATION)
                .map(expiry -> expiry.minus(LINK_VALIDITY));
        // Làm tròn lên theo mili giây: thời điểm gửi lưu trong cơ sở dữ liệu chỉ tới
        // micro giây, cắt theo giây
        // sẽ báo "44 giây" thay cho 45 khi lệch vài trăm nano giây.
        long wait = lastSent.map(sent -> (Duration.between(now, sent.plus(RESEND_COOLDOWN)).toMillis() + 999) / 1000)
                .orElse(0L);
        if (wait > 0) {
            throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS, RESEND_TOO_SOON.formatted(wait),
                    Map.of("retryAfterSeconds", wait));
        }
        tokens.expireAll(registration.getUserAccount().getId(), TokenPurpose.ACTIVATION, now);
        sendActivationLink(registration.getUserAccount(), registration.getOrganizationType(),
                registration.getFormData().legalName(), now);
    }

    /**
     * Luồng 6b: bản đăng ký quá 7 ngày chưa kích hoạt thì hủy; mã số thuế và email
     * dùng lại được.
     */
    @Transactional
    public int cancelExpired() {
        var expired = registrations.findByStatusAndCreatedAtBefore(RegistrationStatus.PENDING,
                Instant.now(clock).minus(PENDING_LIFETIME));
        expired.forEach(this::cancel);
        return expired.size();
    }

    /**
     * Ngoại lệ bản chờ cùng loại (UC-01 4.4, UC-02 4.6), email (UC-01 4.3, UC-02
     * 4.5), Phường/Xã.
     */
    private void checkPendingEmailAndWard(OrganizationType type, String taxCode, String emailAddress, Long wardId) {
        var pending = registrations.findByOrganizationTypeAndTaxCodeAndStatus(type, taxCode,
                RegistrationStatus.PENDING);
        if (pending.isPresent()) {
            String masked = maskEmail(pending.get().getUserAccount().getEmail());
            throw new BusinessException(HttpStatus.CONFLICT, TAX_CODE_PENDING.formatted(masked),
                    Map.of("registrationId", pending.get().getId()));
        }
        if (accounts.emailTaken(emailAddress)) {
            throw new BusinessException(HttpStatus.CONFLICT, EMAIL_TAKEN);
        }
        if (!wards.existsById(wardId)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, WARD_NOT_FOUND);
        }
    }

    private RegistrationResponse createPending(OrganizationType type, String taxCode, RegistrationForm form,
            UserAccount account) {
        Instant now = Instant.now(clock);
        accounts.save(account);
        PendingRegistration registration = registrations
                .save(new PendingRegistration(type, taxCode, form, account, now));
        sendActivationLink(account, type, form.legalName(), now);
        return new RegistrationResponse(CHECK_EMAIL, registration.getId());
    }

    /**
     * UC-01 bước 7: doanh nghiệp, phòng ban mặc định, hồ sơ nhân viên tạm của Admin
     * (BR-01.5).
     */
    private void activateCompany(String taxCode, RegistrationForm form, Ward ward, CompanyUserAccount account) {
        Company company = companies.saveAndFlush(new Company(form.legalName(), taxCode,
                new Address(form.address(), ward), form.workforceSize(), clock.instant()));
        Department department = departments.save(new Department(Department.DEFAULT_NAME, company));
        Employee employee = employees.save(new Employee(Employee.TEMP_ADMIN_CODE, account.getFullName(),
                account.getPhone(), department));
        account.activateAsAdmin(employee);
    }

    /**
     * UC-02 bước 7: nhà cung cấp chờ xác minh, bếp B01, nhóm món mặc định, lần gửi
     * xác minh, báo quản trị.
     */
    private void activateSupplier(String taxCode, RegistrationForm form, Ward ward, SupplierUserAccount account,
            Instant now) {
        Supplier supplier = suppliers.saveAndFlush(new Supplier(form.legalName(), taxCode, form.foodSafetyCert(),
                form.foodSafetyIssuedOn(), form.foodSafetyExpiresOn()));
        kitchens.save(Kitchen.first(form.address(), ward, supplier));
        dishCategories.saveAll(DishCategory.defaults(supplier));
        VerificationSubmission submission = submissions.save(
                VerificationSubmission.first(supplier, form.businessLicense(), now));
        account.activateAsAdmin(supplier);
        // BR-02.11. shortcut: chỉ báo qua email; thông báo trong hệ thống (chuông,
        // UC-41) thêm khi làm 0.6 cách B.
        for (PlatformAdminAccount admin : accounts.findPlatformAdmins(AccountStatus.ACTIVE)) {
            email.enqueue(VERIFICATION_EVENT, admin, VERIFICATION_SUBJECT, VERIFICATION_TEMPLATE,
                    Map.of("legalName", supplier.getLegalName(), "taxCode", taxCode),
                    VERIFICATION_EVENT + ":" + submission.getId() + ":" + admin.getId());
        }
    }

    /**
     * UC-02 ngoại lệ 4.3: đúng PDF, JPG, PNG theo byte đầu và không quá 5 MB
     * (BR-02.7).
     */
    private boolean acceptable(MultipartFile file) {
        return file.getSize() <= MAX_FILE_BYTES && files.detect(file) != null;
    }

    private void cancel(PendingRegistration registration) {
        Long accountId = registration.getUserAccount().getId();
        files.deleteAfterCommit(registration.getFormData().fileKeys());
        tokens.deleteByAccount(accountId);
        outbox.deleteByAccount(accountId);
        registrations.delete(registration);
        accounts.deleteById(accountId);
    }

    private void sendActivationLink(UserAccount account, OrganizationType type, String organizationName, Instant now) {
        String raw = SecureTokens.newToken();
        // Tạo token cho activation có hạn 24h
        AccountToken token = tokens.save(
            new AccountToken(SecureTokens.sha256(raw), 
            TokenPurpose.ACTIVATION,
            now.plus(LINK_VALIDITY), account)
        );

        // Lưu mail kích hoạt vào Notification Outbox để tính năng @Scheduled outbox chạy 5s/1 lần quét sẽ send thông báo
        email.enqueue(
            ACTIVATION_EVENT,
            account,
            ACTIVATION_SUBJECT.get(type),
            ACTIVATION_TEMPLATE,
            Map.of(
                "organizationKind", ORGANIZATION_KIND.get(type), 
                "organizationName", organizationName,
                "link", email.link("/activate", raw)
            ),
            ACTIVATION_EVENT + ":" + token.getId()
        );
    }

    /**
     * "lan@anphat.vn" thành "l***@anphat.vn" (UC-01 ngoại lệ 4.4, UC-02 ngoại lệ
     * 4.6).
     */
    static String maskEmail(String address) {
        int at = address.indexOf('@');
        return at <= 0 ? "***" : address.charAt(0) + "***" + address.substring(at);
    }
}
