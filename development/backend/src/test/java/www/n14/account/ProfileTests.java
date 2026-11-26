package www.n14.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;
import www.n14.entity.account.UserAccount;
import www.n14.repository.account.UserAccountRepository;
import www.n14.service.notification.EmailService;
import www.n14.support.IntegrationTest;

/** Đợt 9 UC-41: tài khoản cá nhân, đổi, quên, đặt lại mật khẩu, thông báo (design/ui/dot-9-tai-khoan-thong-bao.md mục 7). */
class ProfileTests extends IntegrationTest {

    private static final String EMAIL = "lan@anphat.vn";
    private static final String NEW_PASSWORD = "MatKhauMoi@456";
    private static final String WEAK = "Mật khẩu mới chưa đạt yêu cầu hoặc hai lần nhập không khớp.";
    private static final String PROFILE_INVALID = "Vui lòng kiểm tra lại họ tên và số điện thoại.";
    private static final String RESET_INVALID = "Link đặt lại mật khẩu không còn hiệu lực. Vui lòng yêu cầu lại.";

    @Autowired JsonMapper json;
    @Autowired EmailService email;
    @Autowired TransactionTemplate tx;
    @Autowired UserAccountRepository accounts;

    long account;
    String token;

    @BeforeEach
    void admin() {
        account = companyAccount(EMAIL, "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        token = bearer(account);
    }

    private ResultActions send(String bearer, org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder req,
            Object body) throws Exception {
        if (bearer != null) {
            req.header(HttpHeaders.AUTHORIZATION, bearer);
        }
        return mvc.perform(req.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)));
    }

    private MvcResult login(String password) throws Exception {
        return send(null, post("/api/account/auth/login"), Map.of("email", EMAIL, "password", password)).andReturn();
    }

    private static Cookie cookie(MvcResult r) {
        return r.getResponse().getCookie("refresh_token");
    }

    private ResultActions refresh(Cookie c) throws Exception {
        return mvc.perform(post("/api/account/auth/refresh").cookie(c));
    }

    private ResultActions changePassword(Cookie c, String current, String next, String confirm) throws Exception {
        var req = post("/api/account/auth/change-password");
        if (c != null) {
            req.cookie(c);
        }
        return send(token, req, Map.of("currentPassword", current, "newPassword", next, "confirmPassword", confirm));
    }

    private ResultActions forgot(String mail) throws Exception {
        return send(null, post("/api/public/password/forgot"), Map.of("email", mail));
    }

    private ResultActions reset(String raw, String password, String confirm) throws Exception {
        return send(null, post("/api/public/password/reset"), Map.of("token", raw, "password", password,
                "confirmPassword", confirm));
    }

    private List<String> resetTokens() {
        Pattern p = Pattern.compile("token=([A-Za-z0-9_-]+)");
        return jdbc.queryForList("select body from notification_outbox where event_type = 'PASSWORD_RESET' order by id",
                String.class).stream().map(b -> { Matcher m = p.matcher(b); m.find(); return m.group(1); }).toList();
    }

    @Test
    @DisplayName("T9-01 T9-02 xem và sửa thông tin cá nhân; số điện thoại lưu dạng chỉ chữ số; hồ sơ nhân viên cập nhật theo (T9-04)")
    void profile() throws Exception {
        mvc.perform(get("/api/account/me").header(HttpHeaders.AUTHORIZATION, token)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL)).andExpect(jsonPath("$.fullName").value("Nguyễn Thị Lan"))
                .andExpect(jsonPath("$.organizationName").value("Công ty An Phát"));
        send(token, put("/api/account/me"), Map.of("fullName", " Nguyễn Thị Lan Anh ", "phone", "0901.234 567"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã cập nhật thông tin cá nhân."))
                .andExpect(jsonPath("$.me.fullName").value("Nguyễn Thị Lan Anh"))
                .andExpect(jsonPath("$.me.phone").value("0901234567"));
        assertThat(jdbc.queryForMap("select e.full_name, e.phone from employee e join user_account u on u.employee_id = e.id "
                + "where u.id = ?", account)).containsEntry("full_name", "Nguyễn Thị Lan Anh").containsEntry("phone", "0901234567");
    }

    @Test
    @DisplayName("T9-03 T9-04 họ tên trống, số điện thoại sai định dạng, tài khoản nhân viên xóa số điện thoại: 400")
    void profileInvalid() throws Exception {
        for (Map<String, Object> body : List.<Map<String, Object>>of(Map.of("fullName", "  ", "phone", "0901234567"),
                Map.of("fullName", "Lan", "phone", "12345"), Map.of("fullName", "Lan", "phone", ""))) {
            send(token, put("/api/account/me"), body).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value(PROFILE_INVALID));
        }
        String supplier = bearer(supplierAccount("tam@phucloc.vn"));
        send(supplier, put("/api/account/me"), Map.of("fullName", "Trần Văn Tâm", "phone", "")).andExpect(status().isOk())
                .andExpect(jsonPath("$.me.phone").isEmpty());
    }

    @Test
    @DisplayName("T9-05 đổi mật khẩu đúng: phiên khác bị thu hồi, phiên hiện tại vẫn làm mới được")
    void changePasswordKeepsCurrentSession() throws Exception {
        Cookie current = cookie(login(PASSWORD));
        Cookie other = cookie(login(PASSWORD));
        changePassword(current, PASSWORD, NEW_PASSWORD, NEW_PASSWORD).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã đổi mật khẩu."));
        refresh(other).andExpect(status().isUnauthorized());
        refresh(current).andExpect(status().isOk());
        assertThat(login(NEW_PASSWORD).getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    @DisplayName("T9-06 T9-07 mật khẩu hiện tại sai; mật khẩu mới yếu hoặc không khớp: 400")
    void changePasswordInvalid() throws Exception {
        changePassword(null, "Sai@12345", NEW_PASSWORD, NEW_PASSWORD).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Mật khẩu hiện tại không đúng."));
        changePassword(null, PASSWORD, "ngan1", "ngan1").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(WEAK));
        changePassword(null, PASSWORD, "chiconchu", "chiconchu").andExpect(status().isBadRequest());
        changePassword(null, PASSWORD, NEW_PASSWORD, NEW_PASSWORD + "x").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(WEAK));
    }

    @Test
    @DisplayName("T9-08 quên mật khẩu: cùng câu cho mọi email; chỉ tài khoản ACTIVE nhận link; gửi lại thì link cũ hết hiệu lực")
    void forgotPassword() throws Exception {
        String msg = "Nếu email có tài khoản, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu.";
        companyAccount("tat@anphat.vn", "EMPLOYEE", "DISABLED", "ACTIVE");
        for (String mail : List.of(EMAIL, "khong-co@anphat.vn", "tat@anphat.vn")) {
            forgot(mail).andExpect(status().isOk()).andExpect(jsonPath("$.message").value(msg));
        }
        assertThat(jdbc.queryForList("select recipient_email from notification_outbox where event_type = 'PASSWORD_RESET'",
                String.class)).containsExactly(EMAIL);
        forgot(EMAIL.toUpperCase()).andExpect(status().isOk());
        List<String> raws = resetTokens();
        assertThat(raws).hasSize(2);
        reset(raws.get(0), NEW_PASSWORD, NEW_PASSWORD).andExpect(status().isGone())
                .andExpect(jsonPath("$.detail").value(RESET_INVALID));
        reset(raws.get(1), NEW_PASSWORD, NEW_PASSWORD).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Backlog đợt 9: mỗi email nhận tối đa 3 link đặt lại mỗi giờ, quá thì vẫn trả cùng câu")
    void forgotPasswordLimit() throws Exception {
        for (int i = 0; i < 4; i++) {
            forgot(EMAIL).andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Nếu email có tài khoản, chúng tôi đã gửi hướng dẫn đặt lại mật khẩu."));
        }
        assertThat(resetTokens()).hasSize(3);
        clock.advance(Duration.ofHours(1).plusSeconds(1));
        forgot(EMAIL).andExpect(status().isOk());
        assertThat(resetTokens()).hasSize(4);
    }

    @Test
    @DisplayName("T9-09 đặt lại mật khẩu đúng: đăng nhập bằng mật khẩu mới, mọi phiên cũ bị thu hồi, mở khóa đăng nhập")
    void resetPassword() throws Exception {
        Cookie old = cookie(login(PASSWORD));
        jdbc.update("update user_account set failed_login_count = 5, locked_until = now() + interval '10 minutes' where id = ?",
                account);
        forgot(EMAIL).andExpect(status().isOk());
        reset(resetTokens().get(0), NEW_PASSWORD, NEW_PASSWORD).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đặt lại mật khẩu thành công."));
        refresh(old).andExpect(status().isUnauthorized());
        assertThat(login(NEW_PASSWORD).getResponse().getStatus()).isEqualTo(200);
    }

    @Test
    @DisplayName("T9-10 T9-11 link quá 24 giờ, link đã dùng: 410; mật khẩu yếu hoặc không khớp: 400")
    void resetInvalid() throws Exception {
        forgot(EMAIL).andExpect(status().isOk());
        String raw = resetTokens().get(0);
        reset(raw, "yeu", "yeu").andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(WEAK));
        reset(raw, NEW_PASSWORD, NEW_PASSWORD).andExpect(status().isOk());
        reset(raw, NEW_PASSWORD, NEW_PASSWORD).andExpect(status().isGone()).andExpect(jsonPath("$.detail").value(RESET_INVALID));
        forgot(EMAIL).andExpect(status().isOk());
        clock.advance(Duration.ofHours(24).plusSeconds(1));
        reset(resetTokens().get(1), NEW_PASSWORD, NEW_PASSWORD).andExpect(status().isGone());
        reset("khong-co", NEW_PASSWORD, NEW_PASSWORD).andExpect(status().isGone());
    }

    private void notify(long to, String event, String link, String key) {
        tx.executeWithoutResult(s -> {
            UserAccount u = accounts.findById(to).orElseThrow();
            email.enqueue(event, u, event + " " + key, "menu-notice", Map.of("message", "x", "lines", List.of(),
                    "link", link), event + ":" + key);
        });
    }

    @Test
    @DisplayName("T9-12 T9-13 email có liên kết trang thành thông báo, email có token thì không; mới nhất ở trên, số chưa đọc")
    void notifications() throws Exception {
        notify(account, "STATEMENT_SENT", email.page("/company/statements/7"), "1");
        notify(account, "ACCOUNT_ACTIVATION", email.link("/activate", "abc"), "2");
        notify(account, "PAYMENT_RECORDED", email.page("/company/statements/8"), "3");
        long other = supplierAccount("tam@phucloc.vn");
        notify(other, "PAYMENT_CREATED", email.page("/supplier/statements/8"), "4");
        mvc.perform(get("/api/account/notifications").header(HttpHeaders.AUTHORIZATION, token)).andExpect(status().isOk())
                .andExpect(jsonPath("$.unread").value(2))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].title").value("PAYMENT_RECORDED 3"))
                .andExpect(jsonPath("$.items[0].link").value("/company/statements/8"))
                .andExpect(jsonPath("$.items[0].read").value(false))
                .andExpect(jsonPath("$.items[1].link").value("/company/statements/7"));
    }

    @Test
    @DisplayName("T9-14 T9-15 T9-16 đọc một thông báo, đọc tất cả; thông báo của người khác: 404")
    void readNotifications() throws Exception {
        notify(account, "STATEMENT_SENT", email.page("/company/statements/7"), "1");
        notify(account, "PAYMENT_RECORDED", email.page("/company/statements/8"), "2");
        long otherAccount = supplierAccount("tam@phucloc.vn");
        notify(otherAccount, "PAYMENT_CREATED", email.page("/supplier/statements/8"), "3");
        String list = mvc.perform(get("/api/account/notifications").header(HttpHeaders.AUTHORIZATION, token))
                .andReturn().getResponse().getContentAsString();
        long first = ((Number) JsonPath.read(list, "$.items[0].id")).longValue();
        mvc.perform(post("/api/account/notifications/{id}/read", first).header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.unread").value(1));
        long foreign = jdbc.queryForObject("select id from notification_outbox where user_account_id = ?", Long.class,
                otherAccount);
        mvc.perform(post("/api/account/notifications/{id}/read", foreign).header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/account/notifications/read-all").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.unread").value(0));
        mvc.perform(get("/api/account/notifications").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(jsonPath("$.unread").value(0)).andExpect(jsonPath("$.items[1].read").value(true));
        assertThat(jdbc.queryForObject("select read_at from notification_outbox where user_account_id = ?", Object.class,
                otherAccount)).isNull();
    }

    @Test
    @DisplayName("T9-70 không có token: 401 ở thông tin cá nhân, thông báo, đổi mật khẩu")
    void unauthenticated() throws Exception {
        mvc.perform(get("/api/account/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/account/notifications")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/account/notifications/read-all")).andExpect(status().isUnauthorized());
        send(null, post("/api/account/auth/change-password"), Map.of("currentPassword", PASSWORD,
                "newPassword", NEW_PASSWORD, "confirmPassword", NEW_PASSWORD)).andExpect(status().isUnauthorized());
        send(null, put("/api/account/me"), Map.of("fullName", "X", "phone", "")).andExpect(status().isUnauthorized());
    }
}
