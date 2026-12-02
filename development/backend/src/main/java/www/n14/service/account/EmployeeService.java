package www.n14.service.account;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import www.n14.dto.account.CompanyDashboard;
import www.n14.dto.account.DepartmentResponse;
import www.n14.dto.account.EmployeeRequest;
import www.n14.dto.account.EmployeeResult;
import www.n14.dto.account.EmployeeRow;
import www.n14.dto.account.EmployeeUpdateRequest;
import www.n14.dto.account.MessageResponse;
import www.n14.entity.account.AccountStatus;
import www.n14.entity.account.AccountToken;
import www.n14.entity.account.Company;
import www.n14.entity.account.CompanyRole;
import www.n14.entity.account.CompanyUserAccount;
import www.n14.entity.account.Department;
import www.n14.entity.account.Employee;
import www.n14.entity.account.TokenPurpose;
import www.n14.entity.contract.ContractStatus;
import www.n14.entity.contract.PriceListStatus;
import www.n14.entity.supplier.InvitationStatus;
import www.n14.exception.BusinessException;
import www.n14.repository.account.AccountTokenRepository;
import www.n14.repository.account.CompanyRepository;
import www.n14.repository.account.DepartmentRepository;
import www.n14.repository.account.EmployeeRepository;
import www.n14.repository.account.RefreshTokenRepository;
import www.n14.repository.account.UserAccountRepository;
import www.n14.repository.contract.ContractRepository;
import www.n14.repository.contract.PriceListVersionRepository;
import www.n14.repository.supplier.InvitationRepository;
import www.n14.repository.order.MealRegistrationRepository;
import www.n14.security.SecureTokens;
import www.n14.service.notification.EmailService;

/**
 * UC-04 Quản lý nhân viên doanh nghiệp và trang đặt mật khẩu (BR-04.9). companyId luôn là doanh nghiệp của Admin
 * đang đăng nhập; nhân viên của doanh nghiệp khác trả 404 (0.5). Đổi quyền và vô hiệu hóa khóa dòng doanh nghiệp
 * trước khi đếm Admin (BR-04.4).
 */
@Service
@RequiredArgsConstructor
public class EmployeeService {

    static final String DUPLICATE = "Mã NV đã tồn tại trong doanh nghiệp hoặc email đã được sử dụng.";   // 4.1
    static final String LAST_ADMIN = "Doanh nghiệp phải còn ít nhất một Admin đang hoạt động.";       // 3b.2.1, 3c.2.1
    static final String SELF_CHANGE = "Không thể tự vô hiệu hóa hoặc hạ quyền chính mình.";          // đề xuất 10
    static final String NOT_FOUND = "Không tìm thấy nhân viên.";
    static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";                  // NFR-14
    static final String ADDED = "Đã thêm nhân viên %s (%s).";
    static final String ENABLED = "Đã kích hoạt lại tài khoản %s (%s).";                              // 3d.2
    static final String PASSWORD_SET = "Đã đặt mật khẩu. Bạn có thể đăng nhập.";
    static final String LINK_INVALID =
            "Link đặt mật khẩu không hợp lệ hoặc đã hết hạn. Vui lòng liên hệ Admin doanh nghiệp để được gửi lại.";
    static final String SET_PASSWORD_EVENT = "EMPLOYEE_SET_PASSWORD";
    static final String ROLE_EVENT = "EMPLOYEE_ROLE_CHANGED";
    private static final List<String> DUPLICATE_INDEXES = List.of("ux_employee_company_code", "ux_user_account_email");

    private final UserAccountRepository accounts;
    private final EmployeeRepository employees;
    private final DepartmentRepository departments;
    private final CompanyRepository companies;
    private final AccountTokenRepository tokens;
    private final RefreshTokenRepository refreshTokens;
    private final InvitationRepository invitations;
    private final PriceListVersionRepository priceLists;
    private final ContractRepository contracts;
    private final MealRegistrationRepository registrations;
    private final EmailService email;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    /** UC-04 bước 2; departmentId null là mọi phòng ban. */
    @Transactional(readOnly = true)
    public List<EmployeeRow> list(long companyId, long currentAccountId, Long departmentId) {
        return accounts.findEmployees(companyId, departmentId).stream()
                .map(a -> EmployeeRow.from(a, currentAccountId)).toList();
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> departments(long companyId) {
        return departments.findByCompanyIdOrderByName(companyId).stream()
                .map(d -> new DepartmentResponse(d.getId(), d.getName())).toList();
    }

    /** UC-04 bước 4, 5: kiểm 4.1, tạo phòng ban nếu chưa có, hồ sơ, tài khoản chờ, link đặt mật khẩu. */
    @Transactional
    public EmployeeResult create(long companyId, long currentAccountId, EmployeeRequest r) {
        if (employees.existsByCompanyIdAndEmployeeCode(companyId, r.employeeCode()) || accounts.emailTaken(r.email())) {
            throw duplicate();
        }
        Employee employee = new Employee(r.employeeCode(), r.fullName(), r.phone(),
                department(companyId, r.departmentName()));
        CompanyUserAccount account = CompanyUserAccount.pendingEmployee(r.email(), employee);
        flushOrDuplicate(() -> {
            employees.save(employee);
            accounts.saveAndFlush(account);
        });
        sendSetPasswordLink(account, clock.instant());
        return new EmployeeResult(EmployeeRow.from(account, currentAccountId),
                ADDED.formatted(employee.getFullName(), employee.getEmployeeCode()));
    }

    /** UC-04 luồng 3a: email không đổi (Q-72); họ tên, số điện thoại cập nhật cả tài khoản. */
    @Transactional
    public EmployeeRow update(long companyId, long currentAccountId, long employeeId, EmployeeUpdateRequest r) {
        CompanyUserAccount account = own(companyId, employeeId);
        if (employees.existsByCompanyIdAndEmployeeCodeAndIdNot(companyId, r.employeeCode(), employeeId)) {
            throw duplicate();
        }
        account.getEmployee().update(r.employeeCode(), r.fullName(), r.phone(),
                department(companyId, r.departmentName()));
        account.setFullName(r.fullName());
        account.setPhone(r.phone());
        flushOrDuplicate(employees::flush);
        return EmployeeRow.from(account, currentAccountId);
    }

    /** UC-04 luồng 3b (BR-04.4, BR-04.11): có hiệu lực ngay vì vai trò đọc lại ở mỗi yêu cầu. */
    @Transactional
    public EmployeeRow changeRole(long companyId, long currentAccountId, long employeeId, CompanyRole role) {
        Company company = companies.findForUpdate(companyId).orElseThrow();
        CompanyUserAccount account = own(companyId, employeeId);
        if (account.getRole() == role) {
            return EmployeeRow.from(account, currentAccountId);
        }
        if (role == CompanyRole.EMPLOYEE) {
            requireNotSelf(account, currentAccountId);
            requireAnotherAdmin(account, companyId);
        }
        account.setRole(role);
        Instant now = clock.instant();
        email.enqueue(ROLE_EVENT, account, "Quyền của bạn trên " + company.getLegalName() + " đã thay đổi",
                "employee-role-changed", Map.of("companyName", company.getLegalName(),
                        "roleName", role == CompanyRole.COMPANY_ADMIN ? "Admin doanh nghiệp" : "Nhân viên"),
                ROLE_EVENT + ":" + account.getId() + ":" + role + ":" + now.toEpochMilli());
        return EmployeeRow.from(account, currentAccountId);
    }

    /**
     * UC-04 luồng 3c (BR-04.7, BR-04.11): chuyển DISABLED, thu hồi mọi refresh token và link đặt mật khẩu; access
     * token còn hạn bị chặn ở yêu cầu kế tiếp (CurrentUserConverter). Đã DISABLED thì không làm gì.
     */
    @Transactional
    public EmployeeRow disable(long companyId, long currentAccountId, long employeeId) {
        companies.findForUpdate(companyId).orElseThrow();
        CompanyUserAccount account = own(companyId, employeeId);
        if (account.getStatus() == AccountStatus.DISABLED) {
            return EmployeeRow.from(account, currentAccountId);
        }
        requireNotSelf(account, currentAccountId);
        requireAnotherAdmin(account, companyId);
        account.setStatus(AccountStatus.DISABLED);
        Instant now = clock.instant();
        refreshTokens.revokeAll(account.getId(), now);
        tokens.expireAll(account.getId(), TokenPurpose.SET_PASSWORD, now);
        cancelOpenBookings(employeeId);
        return EmployeeRow.from(account, currentAccountId);
    }

    /**
     * UC-04 luồng 3d (BR-04.13): ACTIVE và link đặt mật khẩu mới; link cũ hết hiệu lực. Khóa dòng doanh nghiệp như
     * disable để hai lần bấm cùng lúc chỉ một lần thành công và chỉ gửi một link.
     */
    @Transactional
    public EmployeeResult enable(long companyId, long currentAccountId, long employeeId) {
        companies.findForUpdate(companyId).orElseThrow();
        CompanyUserAccount account = own(companyId, employeeId);
        if (account.getStatus() != AccountStatus.DISABLED) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        account.setStatus(AccountStatus.ACTIVE);
        account.setPasswordHash(null);   // mật khẩu cũ không còn dùng được; chỉ đăng nhập sau khi đặt bằng link mới
        Instant now = clock.instant();
        tokens.expireAll(account.getId(), TokenPurpose.SET_PASSWORD, now);
        sendSetPasswordLink(account, now);
        Employee e = account.getEmployee();
        return new EmployeeResult(EmployeeRow.from(account, currentAccountId),
                ENABLED.formatted(e.getFullName(), e.getEmployeeCode()));
    }

    /** BR-04.9: gửi lại link cho tài khoản chưa đặt mật khẩu; khóa như enable để chỉ còn một link dùng được. */
    @Transactional
    public void resendSetup(long companyId, long employeeId) {
        companies.findForUpdate(companyId).orElseThrow();
        CompanyUserAccount account = own(companyId, employeeId);
        if (account.getStatus() != AccountStatus.PENDING_ACTIVATION) {
            throw new BusinessException(HttpStatus.CONFLICT, STATE_CHANGED);
        }
        Instant now = clock.instant();
        tokens.expireAll(account.getId(), TokenPurpose.SET_PASSWORD, now);
        sendSetPasswordLink(account, now);
    }

    /** Trang đặt mật khẩu: token SET_PASSWORD còn hạn, chưa dùng, tài khoản chưa bị vô hiệu hóa; không thì 410. */
    @Transactional
    public MessageResponse setPassword(String rawToken, String password) {
        Instant now = clock.instant();
        AccountToken token = tokens.findByTokenHashAndPurpose(SecureTokens.sha256(rawToken), TokenPurpose.SET_PASSWORD)
                .filter(t -> t.usableAt(now) && t.getUserAccount().getStatus() != AccountStatus.DISABLED)
                .orElseThrow(() -> new BusinessException(HttpStatus.GONE, LINK_INVALID));
        var account = token.getUserAccount();
        account.setPasswordHash(passwordEncoder.encode(password));
        if (account.getStatus() == AccountStatus.PENDING_ACTIVATION) {
            account.setStatus(AccountStatus.ACTIVE);
        }
        token.markUsed(now);
        return new MessageResponse(PASSWORD_SET);
    }

    /** Trang tổng quan (thiết kế đợt 4 mục 5.4): nhắc mã NV tạm của chính mình, số lời mời đang chờ. */
    @Transactional(readOnly = true)
    public CompanyDashboard dashboard(long companyId, long currentAccountId) {
        boolean temp = accounts.findById(currentAccountId).orElseThrow() instanceof CompanyUserAccount a
                && a.getEmployee() != null && Employee.TEMP_ADMIN_CODE.equals(a.getEmployee().getEmployeeCode());
        return new CompanyDashboard(temp, invitations.countByCompanyIdAndStatusIn(companyId, InvitationStatus.PENDING),
                priceLists.countByPartnershipCompanyIdAndStatus(companyId, PriceListStatus.PENDING),
                contracts.countByPartnershipCompanyIdAndStatus(companyId, ContractStatus.SENT));
    }

    /** BR-04.7: hủy các lượt đặt PLACED (ca chưa chốt) trong cùng giao dịch vô hiệu hóa (thiết kế đợt 7 mục 3.2). */
    void cancelOpenBookings(long employeeId) {
        // Chờ lượt đặt đang ghi (BookingService khóa cùng dòng) xong rồi mới hủy; lượt đặt tới sau thấy tài khoản DISABLED.
        employees.findForUpdate(employeeId).orElseThrow();
        registrations.cancelPlaced(employeeId, clock.instant());
    }

    private CompanyUserAccount own(long companyId, long employeeId) {
        return accounts.findEmployeeAccount(companyId, employeeId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, NOT_FOUND));
    }

    /**
     * Tên phòng ban so không phân biệt hoa thường; chưa có thì tạo cho doanh nghiệp (đề xuất 2). Tạo bằng câu chèn bỏ
     * qua khi trùng để hai nhân viên cùng phòng ban mới thêm cùng lúc không làm một yêu cầu lỗi.
     */
    private Department department(long companyId, String name) {
        return departments.findByName(companyId, name).orElseGet(() -> {
            departments.insertIfAbsent(companyId, name);
            return departments.findByName(companyId, name).orElseThrow();
        });
    }

    private static void requireNotSelf(CompanyUserAccount account, long currentAccountId) {
        if (account.getId() == currentAccountId) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, SELF_CHANGE);
        }
    }

    /** Gọi sau khi đã khóa dòng doanh nghiệp (BR-04.4). */
    private void requireAnotherAdmin(CompanyUserAccount account, long companyId) {
        if (account.activeAdmin() && accounts.countActiveAdmins(companyId) <= 1) {
            throw new BusinessException(HttpStatus.CONFLICT, LAST_ADMIN);
        }
    }

    /** Hai yêu cầu cùng mã NV hoặc email đến cùng lúc: chỉ mục duy nhất chặn, báo như 4.1. */
    private static void flushOrDuplicate(Runnable write) {
        try {
            write.run();
        } catch (DataIntegrityViolationException e) {
            String cause = String.valueOf(e.getMostSpecificCause().getMessage());
            if (DUPLICATE_INDEXES.stream().noneMatch(cause::contains)) {
                throw e;
            }
            throw duplicate();
        }
    }

    private void sendSetPasswordLink(CompanyUserAccount account, Instant now) {
        String raw = SecureTokens.newToken();
        AccountToken token = tokens.save(new AccountToken(SecureTokens.sha256(raw), TokenPurpose.SET_PASSWORD,
                now.plus(RegistrationService.LINK_VALIDITY), account));
        String companyName = account.getEmployee().getCompany().getLegalName();
        email.enqueue(SET_PASSWORD_EVENT, account, "Đặt mật khẩu tài khoản " + companyName, "employee-set-password",
                Map.of("companyName", companyName, "link", email.link("/set-password", raw)),
                SET_PASSWORD_EVENT + ":" + token.getId());
    }

    private static BusinessException duplicate() {
        return new BusinessException(HttpStatus.CONFLICT, DUPLICATE);
    }
}
