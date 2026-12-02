package www.n14.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import www.n14.support.IntegrationTest;

/** UC-04: các yêu cầu cùng lúc tới cùng doanh nghiệp không làm lỗi 500, không để lại hai link đặt mật khẩu dùng được. */
class EmployeeConcurrencyTests extends IntegrationTest {

    static final String BASE = "/api/company/employees";
    static final int PARALLEL = 6;

    String admin;

    @BeforeEach
    void setUp() {
        admin = bearer(companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
    }

    MvcResult as(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.header(HttpHeaders.AUTHORIZATION, admin)).andReturn();
    }

    MockHttpServletRequestBuilder add(String code, String department, String email) {
        return post(BASE).contentType(MediaType.APPLICATION_JSON).content("""
                {"employeeCode":"%s","fullName":"Trần Văn Bình","departmentName":"%s","email":"%s","phone":"0912 345 678"}"""
                .formatted(code, department, email));
    }

    long create(String code, String email) throws Exception {
        mvc.perform(add(code, "Kế toán", email).header(HttpHeaders.AUTHORIZATION, admin)).andExpect(status().isCreated());
        return jdbc.queryForObject("select id from employee where employee_code = ?", Long.class, code);
    }

    /** Các yêu cầu chờ cùng một hiệu lệnh rồi chạy song song để tranh nhau đúng đoạn kiểm rồi ghi. */
    List<Integer> parallel(List<Callable<MvcResult>> calls) throws Exception {
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(calls.size());
        try {
            List<Future<MvcResult>> futures = new ArrayList<>();
            for (Callable<MvcResult> c : calls) {
                futures.add(pool.submit(() -> {
                    go.await();
                    return c.call();
                }));
            }
            go.countDown();
            List<Integer> codes = new ArrayList<>();
            for (Future<MvcResult> f : futures) {
                codes.add(f.get().getResponse().getStatus());
            }
            return codes;
        } finally {
            pool.shutdownNow();
        }
    }

    int usableLinks(long employeeId) {
        return jdbc.queryForObject("select count(*) from account_token t join user_account a on a.id = t.user_account_id "
                + "where a.employee_id = ? and t.purpose = 'SET_PASSWORD' and t.used_at is null and t.expires_at > now()",
                Integer.class, employeeId);
    }

    @Test
    void addingEmployeesWithTheSameNewDepartmentAtOnceCreatesOneDepartment() throws Exception {
        List<Callable<MvcResult>> calls = IntStream.range(0, PARALLEL).<Callable<MvcResult>>mapToObj(i ->
                () -> as(add("NV1" + i, i % 2 == 0 ? "Kho Lạnh" : "kho lạnh", "kho" + i + "@anphat.vn"))).toList();

        assertThat(parallel(calls)).containsOnly(201);
        assertThat(jdbc.queryForObject("select count(*) from department where lower(name) = lower('Kho Lạnh')", Integer.class))
                .isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(distinct department_id) from employee where employee_code like 'NV1%'",
                Integer.class)).isEqualTo(1);
    }

    @Test
    void resendingAtOnceLeavesOneUsableLink() throws Exception {
        long id = create("NV002", "binh@anphat.vn");
        List<Callable<MvcResult>> calls = IntStream.range(0, PARALLEL).<Callable<MvcResult>>mapToObj(i ->
                () -> as(post(BASE + "/{id}/resend-setup", id))).toList();

        assertThat(parallel(calls)).containsOnly(204);
        assertThat(usableLinks(id)).isEqualTo(1);
    }

    @Test
    void enablingAtOnceSucceedsOnceAndLeavesOneUsableLink() throws Exception {
        long id = create("NV002", "binh@anphat.vn");
        mvc.perform(post(BASE + "/{id}/disable", id).header(HttpHeaders.AUTHORIZATION, admin)).andExpect(status().isOk());
        List<Callable<MvcResult>> calls = IntStream.range(0, PARALLEL).<Callable<MvcResult>>mapToObj(i ->
                () -> as(post(BASE + "/{id}/enable", id))).toList();

        List<Integer> codes = parallel(calls);
        assertThat(codes).containsOnlyOnce(200);
        assertThat(codes.stream().filter(c -> c != 200)).containsOnly(409);
        assertThat(usableLinks(id)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from notification_outbox where event_type = 'EMPLOYEE_SET_PASSWORD' "
                + "and recipient_email = 'binh@anphat.vn'", Integer.class)).isEqualTo(2);   // thư khi thêm và một thư khi kích hoạt lại
    }
}
