package www.n14.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.mail.internet.MimeMessage;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;
import www.n14.scheduler.OutboxSender;
import www.n14.service.account.RegistrationService;
import www.n14.support.IntegrationTest;

/** UC-01: các trường hợp ở mục 6 của hướng dẫn uc-01. */
class RegistrationTests extends IntegrationTest {

    private static final Pattern LINK = Pattern.compile("/activate\\?token=([A-Za-z0-9_-]+)");

    @MockitoBean JavaMailSender mailSender;
    @Autowired OutboxSender outboxSender;
    @Autowired RegistrationService registrationService;
    @Autowired ObjectMapper json;

    long wardId;

    @BeforeEach
    void setUpCatalog() {
        wardId = ward("Phường Tân Thuận", "TP. Hồ Chí Minh");
        stubMimeMessage();
    }

    private void stubMimeMessage() {
        when(mailSender.createMimeMessage()).thenAnswer(i -> new JavaMailSenderImpl().createMimeMessage());
    }

    private Map<String, Object> form(String taxCode, String email) {
        return Map.of("legalName", "Công ty TNHH An Phát", "taxCode", taxCode, "address", "12 Tân Thuận Đông",
                "wardId", wardId, "workforceSize", 120, "contactName", "Nguyễn Thị Lan", "email", email,
                "phone", "0909 123 456", "password", "MatKhau123");
    }

    private ResultActions register(Map<String, Object> body) throws Exception {
        return mvc.perform(post("/api/public/registrations/company").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(body)));
    }

    private ResultActions activate(String token) throws Exception {
        return mvc.perform(post("/api/public/registrations/activate").contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + token + "\"}"));
    }

    /** Token lấy từ email mới nhất trong hàng đợi, như người dùng bấm link trong email. */
    private String latestToken() {
        String body = jdbc.queryForObject("select body from notification_outbox order by id desc limit 1", String.class);
        Matcher m = LINK.matcher(body);
        assertThat(m.find()).isTrue();
        return m.group(1);
    }

    private long pendingId() {
        return jdbc.queryForObject("select id from pending_registration", Long.class);
    }

    @Test
    void registerCreatesPendingAccountAndActivationEmailButNoCompany() throws Exception {
        register(form("0312 345 678", "lan@anphat.vn")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Vui lòng kiểm tra email để kích hoạt tài khoản."))
                .andExpect(jsonPath("$.registrationId").isNumber());
        assertThat(jdbc.queryForObject("select status from user_account", String.class)).isEqualTo("PENDING_ACTIVATION");
        assertThat(jdbc.queryForObject("select tax_code from pending_registration", String.class)).isEqualTo("0312345678");
        assertThat(jdbc.queryForObject("select phone from user_account", String.class)).isEqualTo("0909123456");
        assertThat(jdbc.queryForObject("select count(*) from company", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("select recipient_email from notification_outbox", String.class))
                .isEqualTo("lan@anphat.vn");
        login("lan@anphat.vn").andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Tài khoản chưa được kích hoạt. Vui lòng kiểm tra email."))
                .andExpect(jsonPath("$.registrationId").value(pendingId()));
    }

    @Test
    void resendWithinOneMinuteOfLastLinkIsRejected() throws Exception {
        register(form("0312345678", "lan@anphat.vn"));
        clock.advance(Duration.ofSeconds(15));
        mvc.perform(post("/api/public/registrations/{id}/resend", pendingId())).andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.detail").value("Vui lòng đợi 45 giây rồi gửi lại."))
                .andExpect(jsonPath("$.retryAfterSeconds").value(45));

        clock.advance(Duration.ofSeconds(45));
        mvc.perform(post("/api/public/registrations/{id}/resend", pendingId())).andExpect(status().isNoContent());
        mvc.perform(post("/api/public/registrations/{id}/resend", pendingId())).andExpect(status().isTooManyRequests());
        assertThat(jdbc.queryForObject("select count(*) from notification_outbox", Integer.class)).isEqualTo(2);
    }

    @Test
    void activationCreatesCompanyDepartmentTempEmployeeAndAdminWhoCanLogIn() throws Exception {
        register(form("0312345678", "lan@anphat.vn"));
        activate(latestToken()).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Kích hoạt tài khoản thành công."));
        assertThat(jdbc.queryForMap("select legal_name, tax_code, status, workforce_size from company"))
                .containsEntry("legal_name", "Công ty TNHH An Phát").containsEntry("status", "ACTIVE")
                .containsEntry("workforce_size", 120);
        assertThat(jdbc.queryForMap("select a.street, a.ward_id from company c join address a on a.id = c.address_id"))
                .containsEntry("street", "12 Tân Thuận Đông").containsEntry("ward_id", wardId);
        assertThat(jdbc.queryForObject("select name from department", String.class)).isEqualTo("Chưa phân loại");
        assertThat(jdbc.queryForObject("select employee_code from employee", String.class)).isEqualTo("ADMIN-01");
        assertThat(jdbc.queryForObject("select status from pending_registration", String.class)).isEqualTo("ACTIVATED");
        login("lan@anphat.vn").andExpect(status().isOk());
        activate(latestToken()).andExpect(status().isGone())
                .andExpect(jsonPath("$.detail").value("Link kích hoạt không còn hiệu lực."));
    }

    @Test
    void invalidFieldsAreMarkedWithTheGeneralMessage() throws Exception {
        var body = new HashMap<>(form("031234567", "lan@anphat.vn"));
        body.put("password", "chiconchu");
        body.put("phone", "12345");
        register(body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng kiểm tra lại các trường được đánh dấu."))
                .andExpect(jsonPath("$.errors.taxCode").exists())
                .andExpect(jsonPath("$.errors.password").value("Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số."))
                .andExpect(jsonPath("$.errors.phone").value("Số điện thoại gồm 10 chữ số, bắt đầu bằng 0."));
    }

    /** 72 ký tự nhưng 143 byte UTF-8: BCrypt ném lỗi nếu không chặn trước (UC-02 dùng chung quy tắc). */
    @Test
    void passwordLongerThan72BytesIsMarked() throws Exception {
        var body = new HashMap<>(form("0312345678", "lan@anphat.vn"));
        body.put("password", "1" + "Đ".repeat(71));
        register(body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").value("Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số."));
    }

    @Test
    @DisplayName("T9-57 mã số thuế của doanh nghiệp đang hoạt động bị chặn, của doanh nghiệp DISABLED thì đăng ký được")
    void taxCodeOfActiveCompanyIsRejectedButLockedCompanyIsNot() throws Exception {
        companyAccount("admin@khac.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");   // mã 0312345678
        register(form("0312345678", "lan@anphat.vn")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu."));
        jdbc.update("update company set status = 'DISABLED'");
        register(form("0312345678", "lan@anphat.vn")).andExpect(status().isCreated());   // Q-75
    }

    @Test
    void pendingTaxCodeShowsMaskedEmailAndRegistrationIdForResend() throws Exception {
        register(form("0312345678", "lan@anphat.vn"));
        register(form("0312345678", "khac@anphat.vn")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Mã số thuế đang chờ kích hoạt. Link kích hoạt đã gửi tới l***@anphat.vn."))
                .andExpect(jsonPath("$.registrationId").value(pendingId()));
    }

    @Test
    void usedEmailIsRejectedEvenWhenAccountIsDisabled() throws Exception {
        companyAccount("lan@anphat.vn", "EMPLOYEE", "DISABLED", "ACTIVE");
        register(form("0399999999", "LAN@anphat.vn")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Email đã được sử dụng."));
    }

    @Test
    void expiredLinkAndOldLinkAfterResendAreRejected() throws Exception {
        register(form("0312345678", "lan@anphat.vn"));
        String first = latestToken();
        clock.advance(Duration.ofHours(24).plusSeconds(1));
        activate(first).andExpect(status().isGone())
                .andExpect(jsonPath("$.registrationId").value(pendingId()));

        mvc.perform(post("/api/public/registrations/{id}/resend", pendingId())).andExpect(status().isNoContent());
        String second = latestToken();
        assertThat(second).isNotEqualTo(first);
        activate(first).andExpect(status().isGone());
        activate(second).andExpect(status().isOk());
    }

    @Test
    void activationFailsWhenTaxCodeWasTakenMeanwhileAndRegistrationIsCancelled() throws Exception {
        register(form("0312345678", "lan@anphat.vn"));
        String token = latestToken();
        companyAccount("admin@khac.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");   // doanh nghiệp khác kích hoạt trước
        activate(token).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu."));
        assertThat(jdbc.queryForObject("select count(*) from pending_registration", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from user_account where email = 'lan@anphat.vn'", Integer.class))
                .isZero();
    }

    @Test
    void registrationsOlderThan7DaysAreCancelledAndCanRegisterAgain() throws Exception {
        register(form("0312345678", "lan@anphat.vn"));
        clock.advance(Duration.ofDays(7).plusMinutes(1));
        assertThat(registrationService.cancelExpired()).isEqualTo(1);
        register(form("0312345678", "lan@anphat.vn")).andExpect(status().isCreated());
    }

    @Test
    void outboxSenderSendsOnceAndRetriesOnFailureWithBackoff() throws Exception {
        register(form("0312345678", "lan@anphat.vn"));
        doThrow(new MailSendException("SMTP down")).when(mailSender).send(any(MimeMessage.class));
        outboxSender.sendPending();
        assertThat(jdbc.queryForMap("select attempts, sent_at, last_error from notification_outbox"))
                .containsEntry("attempts", 1).containsEntry("sent_at", null);
        clock.advance(Duration.ofSeconds(30));
        outboxSender.sendPending();                         // lần lỗi thứ hai: chờ tiếp 1 phút
        clock.advance(Duration.ofSeconds(59));
        outboxSender.sendPending();                         // chưa tới giờ thử lại
        assertThat(jdbc.queryForObject("select attempts from notification_outbox", Integer.class)).isEqualTo(2);

        reset(mailSender);
        stubMimeMessage();
        outboxSender.sendPending();
        verify(mailSender, never()).send(any(MimeMessage.class));
        clock.advance(Duration.ofSeconds(1));
        outboxSender.sendPending();
        assertThat(jdbc.queryForObject("select sent_at is not null from notification_outbox", Boolean.class)).isTrue();
        clearInvocations(mailSender);
        outboxSender.sendPending();
        verify(mailSender, never()).send(any(MimeMessage.class));
    }

    @Test
    void wardCatalogIsPublicAndKeyedByProvinceId() throws Exception {
        ward("Phường An Khánh", "TP. Hồ Chí Minh");
        long hanoiWard = ward("Phường Ba Đình", "Hà Nội");   // tên đứng trước theo mọi collation
        long hcm = jdbc.queryForObject("select id from province where name = 'TP. Hồ Chí Minh'", Long.class);
        long hanoi = jdbc.queryForObject("select id from province where name = 'Hà Nội'", Long.class);
        mvc.perform(get("/api/public/provinces")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(hanoi)).andExpect(jsonPath("$[0].name").value("Hà Nội"))
                .andExpect(jsonPath("$[1].id").value(hcm)).andExpect(jsonPath("$[1].name").value("TP. Hồ Chí Minh"));
        mvc.perform(get("/api/public/wards").param("provinceId", String.valueOf(hcm))).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Phường An Khánh"))
                .andExpect(jsonPath("$[1].id").value(wardId))
                .andExpect(jsonPath("$[1].name").value("Phường Tân Thuận"))
                .andExpect(jsonPath("$[1].provinceId").value(hcm))
                .andExpect(jsonPath("$[1].provinceName").value("TP. Hồ Chí Minh"));
        mvc.perform(get("/api/public/wards").param("provinceId", String.valueOf(hanoi)))
                .andExpect(jsonPath("$[0].id").value(hanoiWard));
        mvc.perform(get("/api/public/wards").param("provinceId", "999999"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    private ResultActions login(String email) throws Exception {
        return mvc.perform(post("/api/account/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"MatKhau123\"}"));
    }
}
