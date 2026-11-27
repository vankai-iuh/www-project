package www.n14.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import www.n14.exception.BusinessException;
import www.n14.service.account.AuthService;
import www.n14.support.IntegrationTest;

/** UC-03 và hướng dẫn 0.4: các trường hợp ở mục Kiểm thử của hai hướng dẫn. */
class AuthTests extends IntegrationTest {

    private static final String EMAIL = "lan@anphat.vn";

    @Autowired AuthService authService;

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/api/account/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"));
    }

    private ResultActions refresh(Cookie cookie) throws Exception {
        var req = post("/api/account/auth/refresh");
        return mvc.perform(cookie == null ? req : req.cookie(cookie));
    }

    private static String accessToken(MvcResult r) throws Exception {
        return JsonPath.read(r.getResponse().getContentAsString(), "$.accessToken");
    }

    @Test
    void loginIssuesAccessTokenAndHttpOnlyCookieThenMeReturnsRoles() throws Exception {
        companyAccount(EMAIL, "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        MvcResult r = login("LAN@anphat.vn", PASSWORD)
                .andExpect(status().isOk())
                .andExpect(cookie().httpOnly("refresh_token", true))
                .andExpect(cookie().path("refresh_token", "/api/account/auth"))
                .andReturn();
        assertThat(r.getResponse().getHeader("Set-Cookie")).contains("SameSite=Strict");
        mvc.perform(get("/api/account/me").header("Authorization", "Bearer " + accessToken(r)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles[0]").value("COMPANY_ADMIN"))
                .andExpect(jsonPath("$.roles[1]").value("EMPLOYEE"))
                .andExpect(jsonPath("$.organizationName").value("Công ty An Phát"));
    }

    @Test
    void unknownEmailAndWrongPasswordGiveTheSameMessage() throws Exception {
        companyAccount(EMAIL, "EMPLOYEE", "ACTIVE", "ACTIVE");
        login("khong-co@anphat.vn", PASSWORD).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email hoặc mật khẩu không đúng."));
        login(EMAIL, "sai").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email hoặc mật khẩu không đúng."));
    }

    @Test
    void fiveWrongPasswordsLockFor15MinutesEvenWithCorrectPassword() throws Exception {
        long id = companyAccount(EMAIL, "EMPLOYEE", "ACTIVE", "ACTIVE");
        for (int i = 0; i < 5; i++) {
            login(EMAIL, "sai").andExpect(status().isUnauthorized());
        }
        login(EMAIL, PASSWORD).andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.detail").value("Bạn đã nhập sai quá số lần cho phép. Vui lòng thử lại sau 15 phút."));
        clock.advance(Duration.ofMinutes(15).plusSeconds(1));
        login(EMAIL, PASSWORD).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select failed_login_count from user_account where id = ?", Integer.class, id))
                .isZero();
    }

    /** BR-03.5: gửi song song không vượt được giới hạn 5 lần, vì login khóa dòng tài khoản lúc đọc. */
    @Test
    void concurrentWrongPasswordsStillLockAfterFive() throws Exception {
        long id = companyAccount(EMAIL, "EMPLOYEE", "ACTIVE", "ACTIVE");
        int n = 10;
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(n);
        try {
            List<Future<Integer>> results = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    try {
                        authService.login(EMAIL, "sai");
                        return 200;
                    } catch (BusinessException e) {
                        return e.getStatus().value();
                    }
                }));
            }
            start.countDown();
            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> f : results) {
                statuses.add(f.get());
            }
            assertThat(statuses).filteredOn(s -> s == 401).hasSize(5);
            assertThat(statuses).filteredOn(s -> s == 429).hasSize(5);
        } finally {
            pool.shutdownNow();
        }
        assertThat(jdbc.queryForObject("select locked_until from user_account where id = ?", Instant.class, id))
                .isNotNull();
    }

    @Test
    void correctPasswordResetsCounterSoFailuresMustBeConsecutive() throws Exception {
        companyAccount(EMAIL, "EMPLOYEE", "ACTIVE", "ACTIVE");
        for (int i = 0; i < 4; i++) {
            login(EMAIL, "sai");
        }
        login(EMAIL, PASSWORD).andExpect(status().isOk());
        login(EMAIL, "sai").andExpect(status().isUnauthorized());
        login(EMAIL, PASSWORD).andExpect(status().isOk());
    }

    @Test
    void pendingDisabledAndLockedCompanyAreRejectedWithTheirMessages() throws Exception {
        companyAccount("cho@anphat.vn", "EMPLOYEE", "PENDING_ACTIVATION", "ACTIVE");
        companyAccount("nghi@anphat.vn", "EMPLOYEE", "DISABLED", "ACTIVE");
        companyAccount("khoa@anphat.vn", "EMPLOYEE", "ACTIVE", "DISABLED");
        login("cho@anphat.vn", PASSWORD).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Tài khoản chưa được kích hoạt. Vui lòng kiểm tra email."));
        login("nghi@anphat.vn", PASSWORD).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Tài khoản đã bị vô hiệu hóa. Vui lòng liên hệ quản trị của tổ chức."));
        login("khoa@anphat.vn", PASSWORD).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Tài khoản của tổ chức đã bị khóa. Vui lòng liên hệ quản trị nền tảng."));
    }

    @Test
    void refreshRotatesTokenAndOldTokenIsRejected() throws Exception {
        companyAccount(EMAIL, "EMPLOYEE", "ACTIVE", "ACTIVE");
        Cookie first = login(EMAIL, PASSWORD).andReturn().getResponse().getCookie("refresh_token");
        MvcResult r = refresh(first).andExpect(status().isOk()).andReturn();
        assertThat(accessToken(r)).isNotBlank();
        assertThat(r.getResponse().getCookie("refresh_token").getValue()).isNotEqualTo(first.getValue());
        clock.advance(Duration.ofSeconds(11));
        refresh(first).andExpect(status().isUnauthorized());
        refresh(null).andExpect(status().isUnauthorized());
    }

    @Test
    void justRotatedTokenWorksAgainWithin10SecondsUnlessTheSessionWasLoggedOut() throws Exception {
        companyAccount(EMAIL, "EMPLOYEE", "ACTIVE", "ACTIVE");
        Cookie first = login(EMAIL, PASSWORD).andReturn().getResponse().getCookie("refresh_token");
        Cookie second = refresh(first).andExpect(status().isOk()).andReturn().getResponse().getCookie("refresh_token");
        clock.advance(Duration.ofSeconds(9));
        Cookie again = refresh(first).andExpect(status().isOk()).andReturn().getResponse().getCookie("refresh_token");
        assertThat(again.getValue()).isNotEqualTo(second.getValue());
        refresh(second).andExpect(status().isOk());          // phiên nối tiếp vẫn dùng được

        Cookie a = login(EMAIL, PASSWORD).andReturn().getResponse().getCookie("refresh_token");
        Cookie b = refresh(a).andExpect(status().isOk()).andReturn().getResponse().getCookie("refresh_token");
        mvc.perform(post("/api/account/auth/logout").cookie(b)).andExpect(status().isNoContent());
        refresh(a).andExpect(status().isUnauthorized());     // đăng xuất rồi thì token cũ không mở lại phiên
    }

    @Test
    void logoutRevokesRefreshTokenAndClearsCookie() throws Exception {
        companyAccount(EMAIL, "EMPLOYEE", "ACTIVE", "ACTIVE");
        Cookie c = login(EMAIL, PASSWORD).andReturn().getResponse().getCookie("refresh_token");
        mvc.perform(post("/api/account/auth/logout").cookie(c))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("refresh_token", 0));
        refresh(c).andExpect(status().isUnauthorized());
    }

    @Test
    void idleOver30MinutesEndsSession() throws Exception {
        companyAccount(EMAIL, "EMPLOYEE", "ACTIVE", "ACTIVE");
        Cookie c = login(EMAIL, PASSWORD).andReturn().getResponse().getCookie("refresh_token");
        clock.advance(Duration.ofMinutes(31));
        refresh(c).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Phiên làm việc đã hết hạn. Vui lòng đăng nhập lại."));
    }

    @Test
    void disablingAccountOrLockingCompanyTakesEffectOnNextRequest() throws Exception {
        long id = companyAccount(EMAIL, "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        MvcResult r = login(EMAIL, PASSWORD).andReturn();
        String token = "Bearer " + accessToken(r);
        Cookie c = r.getResponse().getCookie("refresh_token");
        mvc.perform(get("/api/account/me").header("Authorization", token)).andExpect(status().isOk());

        jdbc.update("update company set status = 'DISABLED'");
        mvc.perform(get("/api/account/me").header("Authorization", token)).andExpect(status().isUnauthorized());
        refresh(c).andExpect(status().isUnauthorized());

        jdbc.update("update company set status = 'ACTIVE'");
        jdbc.update("update user_account set status = 'DISABLED' where id = ?", id);
        mvc.perform(get("/api/account/me").header("Authorization", token)).andExpect(status().isUnauthorized());
    }

    @Test
    void demotedAdminLosesAdminRoleOnNextRequest() throws Exception {
        long id = companyAccount(EMAIL, "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        String token = bearer(id);
        mvc.perform(get("/api/account/me").header("Authorization", token)).andExpect(jsonPath("$.roles.length()").value(2));
        jdbc.update("update user_account set role = 'EMPLOYEE' where id = ?", id);
        mvc.perform(get("/api/account/me").header("Authorization", token))
                .andExpect(jsonPath("$.roles.length()").value(1))
                .andExpect(jsonPath("$.roles[0]").value("EMPLOYEE"));
    }

    @Test
    void platformAdminCanUseAdminApiButCompanyAdminCannot() throws Exception {
        platformAdmin("admin@ecatering.local");
        companyAccount(EMAIL, "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        String body = "{\"name\":\"Trưa\",\"defaultOpenTime\":\"14:00\",\"defaultCloseTime\":\"09:00\",\"defaultDeliveryTime\":\"11:15\"}";
        String admin = "Bearer " + accessToken(login("admin@ecatering.local", PASSWORD).andReturn());
        String company = "Bearer " + accessToken(login(EMAIL, PASSWORD).andReturn());
        mvc.perform(post("/api/admin/meal-types").header("Authorization", company)
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/meal-types").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated());
    }
}
