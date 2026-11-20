package www.n14.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import www.n14.support.IntegrationTest;

/** UC-04: thêm, sửa, phân quyền, vô hiệu hóa, kích hoạt lại, đặt mật khẩu; ngoại lệ, tách tenant, phân quyền. */
class EmployeeTests extends IntegrationTest {

    static final String BASE = "/api/company/employees";
    static final String DUPLICATE = "Mã NV đã tồn tại trong doanh nghiệp hoặc email đã được sử dụng.";
    static final String LAST_ADMIN = "Doanh nghiệp phải còn ít nhất một Admin đang hoạt động.";
    static final String SELF = "Không thể tự vô hiệu hóa hoặc hạ quyền chính mình.";
    static final String LINK_INVALID =
            "Link đặt mật khẩu không hợp lệ hoặc đã hết hạn. Vui lòng liên hệ Admin doanh nghiệp để được gửi lại.";
    static final Pattern LINK = Pattern.compile("/set-password\\?token=([A-Za-z0-9_-]+)");

    long adminAccount;
    String admin;
    long adminEmployee;

    @BeforeEach
    void setUp() {
        adminAccount = companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        admin = bearer(adminAccount);
        adminEmployee = jdbc.queryForObject("select employee_id from user_account where id = ?", Long.class, adminAccount);
    }

    ResultActions as(String token, MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.header(HttpHeaders.AUTHORIZATION, token));
    }

    String employeeJson(String code, String department, String email) {
        return """
                {"employeeCode":"%s","fullName":"Trần Văn Bình","departmentName":"%s","email":"%s",
                 "phone":"0912 345 678"}""".formatted(code, department, email);
    }

    long create(String code, String email) throws Exception {
        MvcResult r = as(admin, post(BASE).contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson(code, "Kế toán", email))).andExpect(status().isCreated()).andReturn();
        return ((Number) JsonPath.read(r.getResponse().getContentAsString(), "$.employee.id")).longValue();
    }

    long accountOf(long employeeId) {
        return jdbc.queryForObject("select id from user_account where employee_id = ?", Long.class, employeeId);
    }

    String latestLinkToken() {
        String body = jdbc.queryForObject("select body from notification_outbox where event_type = 'EMPLOYEE_SET_PASSWORD' "
                + "order by id desc limit 1", String.class);
        Matcher m = LINK.matcher(body);
        assertThat(m.find()).isTrue();
        return m.group(1);
    }

    ResultActions setPassword(String token, String password) throws Exception {
        return mvc.perform(post("/api/public/password/set").contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + token + "\",\"password\":\"" + password + "\"}"));
    }

    ResultActions login(String email) throws Exception {
        return mvc.perform(post("/api/account/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"MatKhau123\"}"));
    }

    @Test
    void addEmployeeThenEmployeeSetsPasswordAndLogsIn() throws Exception {
        as(admin, post(BASE).contentType(MediaType.APPLICATION_JSON).content(employeeJson("NV002", "Kế toán", "binh@anphat.vn")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Đã thêm nhân viên Trần Văn Bình (NV002)."))
                .andExpect(jsonPath("$.employee.status").value("PENDING_ACTIVATION"))
                .andExpect(jsonPath("$.employee.role").value("EMPLOYEE"))
                .andExpect(jsonPath("$.employee.phone").value("0912345678"));
        assertThat(jdbc.queryForObject("select subject from notification_outbox", String.class))
                .isEqualTo("Đặt mật khẩu tài khoản Công ty An Phát");
        as(admin, get(BASE)).andExpect(jsonPath("$[*].employeeCode").value(contains("NV001", "NV002")))
                .andExpect(jsonPath("$[0].self").value(true))
                .andExpect(jsonPath("$[1].self").value(false));
        long kt = jdbc.queryForObject("select id from department where name = 'Kế toán'", Long.class);
        as(admin, get(BASE).param("departmentId", String.valueOf(kt))).andExpect(jsonPath("$[*].employeeCode").value(contains("NV002")));
        as(admin, get("/api/company/departments")).andExpect(jsonPath("$[*].name").value(contains("Chưa phân loại", "Kế toán")));

        String token = latestLinkToken();
        setPassword(token, "ngan").andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.password").exists());
        setPassword(token, "MatKhau123").andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã đặt mật khẩu. Bạn có thể đăng nhập."));
        login("binh@anphat.vn").andExpect(status().isOk());
        setPassword(token, "MatKhau456").andExpect(status().isGone()).andExpect(jsonPath("$.detail").value(LINK_INVALID));
        setPassword("khong-co", "MatKhau456").andExpect(status().isGone());
    }

    @Test
    void setPasswordLinkExpiresAfter24Hours() throws Exception {
        create("NV002", "binh@anphat.vn");
        String token = latestLinkToken();
        clock.advance(Duration.ofHours(25));
        setPassword(token, "MatKhau123").andExpect(status().isGone());
    }

    @Test
    void duplicateCodeOrEmailAndMissingFieldsAreRejected() throws Exception {
        create("NV002", "binh@anphat.vn");
        as(admin, post(BASE).contentType(MediaType.APPLICATION_JSON).content(employeeJson("NV002", "Kế toán", "moi@anphat.vn")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(DUPLICATE));
        as(admin, post(BASE).contentType(MediaType.APPLICATION_JSON).content(employeeJson("NV003", "Kế toán", "BINH@anphat.vn")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(DUPLICATE));
        as(admin, post(BASE).contentType(MediaType.APPLICATION_JSON).content("{\"employeeCode\":\" \",\"email\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.employeeCode").value("Vui lòng nhập mã nhân viên."))
                .andExpect(jsonPath("$.errors.departmentName").value("Vui lòng nhập phòng ban."))
                .andExpect(jsonPath("$.errors.email").value("Email không đúng định dạng."));
        // Mã NV của doanh nghiệp khác không tính trùng.
        String other = bearer(companyAccount("an@hoaphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        as(other, post(BASE).contentType(MediaType.APPLICATION_JSON).content(employeeJson("NV002", "kế toán", "c@hoaphat.vn")))
                .andExpect(status().isCreated());
    }

    @Test
    void updateChangesTemporaryCodeAndReusesDepartmentIgnoringCase() throws Exception {
        as(admin, get("/api/company/dashboard")).andExpect(jsonPath("$.tempEmployeeCode").value(false));
        jdbc.update("update employee set employee_code = 'ADMIN-01' where id = ?", adminEmployee);
        as(admin, get("/api/company/dashboard")).andExpect(jsonPath("$.tempEmployeeCode").value(true));
        long id = create("NV002", "binh@anphat.vn");

        as(admin, put(BASE + "/{id}", adminEmployee).contentType(MediaType.APPLICATION_JSON).content("""
                {"employeeCode":"NV002","fullName":"Nguyễn Thị Lan","departmentName":"Kế toán","phone":"0901234567"}"""))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(DUPLICATE));
        as(admin, put(BASE + "/{id}", adminEmployee).contentType(MediaType.APPLICATION_JSON).content("""
                {"employeeCode":"NV100","fullName":"Nguyễn Thị Lan Anh","departmentName":"KẾ TOÁN","phone":"0901234567"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeCode").value("NV100"))
                .andExpect(jsonPath("$.departmentName").value("Kế toán"));
        assertThat(jdbc.queryForObject("select count(*) from department", Integer.class)).isEqualTo(2);
        assertThat(jdbc.queryForObject("select full_name || phone from user_account where id = ?", String.class,
                adminAccount)).isEqualTo("Nguyễn Thị Lan Anh0901234567");
        as(admin, get("/api/company/dashboard")).andExpect(jsonPath("$.tempEmployeeCode").value(false));
        as(admin, put(BASE + "/{id}", 999999).contentType(MediaType.APPLICATION_JSON).content("""
                {"employeeCode":"NV9","fullName":"X","departmentName":"Y","phone":"0901234567"}"""))
                .andExpect(status().isNotFound());
        assertThat(id).isPositive();
    }

    @Test
    void promoteDemoteAndSelfProtection() throws Exception {
        long id = create("NV002", "binh@anphat.vn");
        as(admin, post(BASE + "/{id}/role", id).contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"COMPANY_ADMIN\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("COMPANY_ADMIN"));
        assertThat(jdbc.queryForObject("select count(*) from notification_outbox where event_type = 'EMPLOYEE_ROLE_CHANGED'",
                Integer.class)).isEqualTo(1);
        as(admin, post(BASE + "/{id}/role", id).contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"EMPLOYEE\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("EMPLOYEE"));
        as(admin, post(BASE + "/{id}/role", adminEmployee).contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"EMPLOYEE\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(SELF));
        as(admin, post(BASE + "/{id}/disable", adminEmployee))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(SELF));
    }

    @Test
    void disableRevokesSessionsAndEnableSendsNewLink() throws Exception {
        long id = create("NV002", "binh@anphat.vn");
        setPassword(latestLinkToken(), "MatKhau123").andExpect(status().isOk());
        login("binh@anphat.vn").andExpect(status().isOk());
        String employee = bearer(accountOf(id));
        as(employee, get("/api/account/me")).andExpect(status().isOk());

        as(admin, post(BASE + "/{id}/disable", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISABLED"));
        assertThat(jdbc.queryForObject("select count(*) from refresh_token where user_account_id = ? and revoked_at is null",
                Integer.class, accountOf(id))).isZero();
        as(employee, get("/api/account/me")).andExpect(status().isUnauthorized());
        login("binh@anphat.vn").andExpect(status().isForbidden());

        as(admin, post(BASE + "/{id}/resend-setup", id)).andExpect(status().isConflict());
        as(admin, post(BASE + "/{id}/enable", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã kích hoạt lại tài khoản Trần Văn Bình (NV002)."))
                .andExpect(jsonPath("$.employee.status").value("ACTIVE"));
        as(admin, post(BASE + "/{id}/enable", id)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Trạng thái đã thay đổi, vui lòng tải lại."));
        // Mật khẩu cũ không dùng được sau khi kích hoạt lại (BR-04.13): phải đặt lại bằng link mới.
        login("binh@anphat.vn").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email hoặc mật khẩu không đúng."));
        assertThat(jdbc.queryForObject("select status from user_account where id = ?", String.class, accountOf(id)))
                .isEqualTo("ACTIVE");
        setPassword(latestLinkToken(), "MatKhau123").andExpect(status().isOk());
        login("binh@anphat.vn").andExpect(status().isOk());
    }

    @Test
    void resendInvalidatesOldLink() throws Exception {
        long id = create("NV002", "binh@anphat.vn");
        String first = latestLinkToken();
        as(admin, post(BASE + "/{id}/resend-setup", id)).andExpect(status().isNoContent());
        String second = latestLinkToken();
        assertThat(second).isNotEqualTo(first);
        setPassword(first, "MatKhau123").andExpect(status().isGone());
        setPassword(second, "MatKhau123").andExpect(status().isOk());
    }

    @Test
    void disabledAccountCannotUseSetPasswordLink() throws Exception {
        long id = create("NV002", "binh@anphat.vn");
        String token = latestLinkToken();
        as(admin, post(BASE + "/{id}/disable", id)).andExpect(status().isOk());
        setPassword(token, "MatKhau123").andExpect(status().isGone()).andExpect(jsonPath("$.detail").value(LINK_INVALID));
    }

    @Test
    void twoAdminsDemotingEachOtherKeepOneAdmin() throws Exception {
        long id = create("NV002", "binh@anphat.vn");
        as(admin, post(BASE + "/{id}/role", id).contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"COMPANY_ADMIN\"}"))
                .andExpect(status().isOk());
        jdbc.update("update user_account set status = 'ACTIVE' where id = ?", accountOf(id));
        String other = bearer(accountOf(id));
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Callable<MvcResult> a = () -> as(admin, post(BASE + "/{id}/disable", id)).andReturn();
            Callable<MvcResult> b = () -> as(other, post(BASE + "/{id}/disable", adminEmployee)).andReturn();
            List<Integer> codes = pool.invokeAll(List.of(a, b)).stream().map(f -> {
                try {
                    MvcResult r = f.get();
                    int code = r.getResponse().getStatus();
                    if (code == 409) {
                        assertThat(r.getResponse().getContentAsString()).contains(LAST_ADMIN);
                    }
                    return code;
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            }).toList();
            assertThat(codes).containsOnlyOnce(200);
            assertThat(codes).containsAnyOf(409, 401);   // 401: yêu cầu sau bắt đầu khi tài khoản đã bị vô hiệu hóa
        } finally {
            pool.shutdownNow();
        }
        assertThat(jdbc.queryForObject("select count(*) from user_account where role = 'COMPANY_ADMIN' and status = 'ACTIVE'",
                Integer.class)).isEqualTo(1);
    }

    @Test
    void otherCompanyEmployeesAreNotFoundAndRolesEnforced() throws Exception {
        long id = create("NV002", "binh@anphat.vn");
        String other = bearer(companyAccount("an@hoaphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        as(other, put(BASE + "/{id}", id).contentType(MediaType.APPLICATION_JSON).content("""
                {"employeeCode":"NV9","fullName":"X","departmentName":"Y","phone":"0901234567"}"""))
                .andExpect(status().isNotFound());
        as(other, post(BASE + "/{id}/disable", id)).andExpect(status().isNotFound());
        as(other, post(BASE + "/{id}/role", id).contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"COMPANY_ADMIN\"}"))
                .andExpect(status().isNotFound());
        as(other, post(BASE + "/{id}/resend-setup", id)).andExpect(status().isNotFound());
        as(other, get(BASE)).andExpect(jsonPath("$[*].employeeCode").value(contains("NV001")));

        mvc.perform(get(BASE)).andExpect(status().isUnauthorized());
        String employee = bearer(companyAccount("nv@anphat.vn", "EMPLOYEE", "ACTIVE", "ACTIVE"));
        as(employee, get(BASE)).andExpect(status().isForbidden());
        as(bearer(supplierAccount("tam@phucloc.vn")), get(BASE)).andExpect(status().isForbidden());
    }
}
