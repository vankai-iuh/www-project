package www.n14.service.account;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.account.CompanyRegistrationRequest;
import www.n14.dto.account.RegistrationResponse;
import www.n14.entity.account.AccountToken;
import www.n14.entity.account.Company;
import www.n14.entity.account.CompanyForm;
import www.n14.entity.account.CompanyStatus;
import www.n14.entity.account.CompanyUserAccount;
import www.n14.entity.account.Department;
import www.n14.entity.account.Employee;
import www.n14.entity.account.OrganizationType;
import www.n14.entity.account.PendingRegistration;
import www.n14.entity.account.RegistrationStatus;
import www.n14.entity.account.TokenPurpose;
import www.n14.entity.account.Ward;
import www.n14.exception.BusinessException;
import www.n14.repository.account.AccountTokenRepository;
import www.n14.repository.account.CompanyRepository;
import www.n14.repository.account.DepartmentRepository;
import www.n14.repository.account.EmployeeRepository;
import www.n14.repository.account.PendingRegistrationRepository;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.account.WardRepository;
import www.n14.repository.notification.NotificationOutboxRepository;
import www.n14.security.SecureTokens;
import www.n14.service.notification.EmailService;

/** UC-01 Đăng ký tài khoản doanh nghiệp (hướng dẫn uc-01). */
@Slf4j
@Service
@RequiredArgsConstructor
public class RegistrationService {

    static final String CHECK_EMAIL = "Vui lòng kiểm tra email để kích hoạt tài khoản.";
    static final String ACTIVATED = "Kích hoạt tài khoản thành công.";
    static final String TAX_CODE_TAKEN =
            "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu.";
    static final String EMAIL_TAKEN = "Email đã được sử dụng.";
    static final String TAX_CODE_PENDING = "Mã số thuế đang chờ kích hoạt. Link kích hoạt đã gửi tới %s.";
    static final String LINK_INVALID = "Link kích hoạt không còn hiệu lực.";
    static final String WARD_NOT_FOUND = "Vui lòng chọn Phường/Xã.";

    static final String ACTIVATION_EVENT = "ACCOUNT_ACTIVATION";
    private static final String ACTIVATION_SUBJECT = "Kích hoạt tài khoản doanh nghiệp";
    private static final String ACTIVATION_TEMPLATE = "account-activation";
    static final Duration LINK_VALIDITY = Duration.ofHours(24);   // BR-01.7
    static final Duration PENDING_LIFETIME = Duration.ofDays(7);  // BR-01.8

    private final UserAccountRepository accounts;
    private final CompanyRepository companies;
    private final DepartmentRepository departments;
    private final EmployeeRepository employees;
    private final WardRepository wards;
    private final PendingRegistrationRepository registrations;
    private final AccountTokenRepository tokens;
    private final NotificationOutboxRepository outbox;
    private final EmailService email;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    /** Bước 4, 5: kiểm theo thứ tự ngoại lệ 4.2, 4.4, 4.3; lưu bản đăng ký, tài khoản chờ, gửi link. */
    @Transactional
    public RegistrationResponse register(CompanyRegistrationRequest r) {
        if (companies.existsByTaxCodeAndStatusNot(r.taxCode(), CompanyStatus.DISABLED)) {
            throw new BusinessException(HttpStatus.CONFLICT, TAX_CODE_TAKEN);
        }
        var pending = registrations.findByOrganizationTypeAndTaxCodeAndStatus(
                OrganizationType.COMPANY, r.taxCode(), RegistrationStatus.PENDING);
        if (pending.isPresent()) {
            String masked = maskEmail(pending.get().getUserAccount().getEmail());
            throw new BusinessException(HttpStatus.CONFLICT, TAX_CODE_PENDING.formatted(masked),
                    Map.of("registrationId", pending.get().getId()));
        }
        if (accounts.emailTaken(r.email())) {
            throw new BusinessException(HttpStatus.CONFLICT, EMAIL_TAKEN);
        }
        if (!wards.existsById(r.wardId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, WARD_NOT_FOUND);
        }
        Instant now = Instant.now(clock);
        CompanyUserAccount account = accounts.save(CompanyUserAccount.pendingAdmin(
                r.email(), passwordEncoder.encode(r.password()), r.contactName(), r.phone()));
        var form = new CompanyForm(r.legalName(), r.address().strip(), r.wardId(), r.workforceSize());
        PendingRegistration registration = registrations.save(new PendingRegistration(r.taxCode(), form, account, now));
        sendActivationLink(account, r.legalName(), now);
        return new RegistrationResponse(CHECK_EMAIL, registration.getId());
    }

    /**
     * Bước 7. noRollbackFor: ở ngoại lệ 7.2 bản đăng ký bị hủy và việc hủy phải được ghi.
     * shortcut: hai bản đăng ký cùng mã số thuế kích hoạt đúng cùng lúc thì bản sau vướng chỉ mục
     * ux_company_tax_code_active và nhận câu 409 chung thay vì câu 7.2; đổi khi có báo cáo thực tế.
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
        if (companies.existsByTaxCodeAndStatusNot(registration.getTaxCode(), CompanyStatus.DISABLED)) {
            cancel(registration);
            throw new BusinessException(HttpStatus.CONFLICT, TAX_CODE_TAKEN);
        }
        CompanyForm form = registration.getFormData();
        Ward ward = wards.findById(form.wardId()).orElseThrow();
        CompanyUserAccount account = registration.getUserAccount();
        Company company = companies.saveAndFlush(new Company(form.legalName(), registration.getTaxCode(),
                form.address(), form.workforceSize(), ward));
        Department department = departments.save(new Department(Department.DEFAULT_NAME, company));
        Employee employee = employees.save(new Employee(Employee.TEMP_ADMIN_CODE, account.getFullName(),
                account.getPhone(), department));
        account.activateAsAdmin(employee);
        token.markUsed(now);
        registration.markActivated();
        return ACTIVATED;
    }

    /** Luồng 6a và nút "Gửi lại link" của ngoại lệ 4.4, 7.1. Chỉ gửi tới email đã khai. */
    @Transactional
    public void resend(long registrationId) {
        PendingRegistration registration = registrations.findById(registrationId)
                .filter(p -> p.getStatus() == RegistrationStatus.PENDING)
                .orElseThrow(() -> new BusinessException(HttpStatus.GONE, LINK_INVALID));
        Instant now = Instant.now(clock);
        tokens.expireAll(registration.getUserAccount().getId(), TokenPurpose.ACTIVATION, now);
        sendActivationLink(registration.getUserAccount(), registration.getFormData().legalName(), now);
    }

    /** Luồng 6b: bản đăng ký quá 7 ngày chưa kích hoạt thì hủy; mã số thuế và email dùng lại được. */
    @Transactional
    public int cancelExpired() {
        var expired = registrations.findByStatusAndCreatedAtBefore(RegistrationStatus.PENDING,
                Instant.now(clock).minus(PENDING_LIFETIME));
        expired.forEach(this::cancel);
        return expired.size();
    }

    private void cancel(PendingRegistration registration) {
        Long accountId = registration.getUserAccount().getId();
        tokens.deleteByAccount(accountId);
        outbox.deleteByAccount(accountId);
        registrations.delete(registration);
        accounts.deleteById(accountId);
    }

    private void sendActivationLink(CompanyUserAccount account, String companyName, Instant now) {
        String raw = SecureTokens.newToken();
        AccountToken token = tokens.save(new AccountToken(SecureTokens.sha256(raw), TokenPurpose.ACTIVATION,
                now.plus(LINK_VALIDITY), account));
        email.enqueue(ACTIVATION_EVENT, account, ACTIVATION_SUBJECT, ACTIVATION_TEMPLATE,
                Map.of("companyName", companyName, "link", email.link("/activate", raw)),
                ACTIVATION_EVENT + ":" + token.getId());
    }

    /** "lan@anphat.vn" thành "l***@anphat.vn" (UC-01 ngoại lệ 4.4). */
    static String maskEmail(String address) {
        int at = address.indexOf('@');
        return at <= 0 ? "***" : address.charAt(0) + "***" + address.substring(at);
    }
}
