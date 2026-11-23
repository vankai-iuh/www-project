package www.n14.account;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import www.n14.repository.account.UserAccountRepository;
import www.n14.support.IntegrationTest;

/**
 * UC-04 ngoại lệ 3b.2.1, 3c.2.1: người gọi luôn là Admin đang hoạt động nên chỉ gặp khi một thao tác khác vừa làm
 * giảm số Admin; spy trả 1 Admin để kiểm câu thông báo và việc không ghi gì.
 */
class EmployeeLastAdminTests extends IntegrationTest {

    static final String LAST_ADMIN = "Doanh nghiệp phải còn ít nhất một Admin đang hoạt động.";

    @MockitoSpyBean UserAccountRepository accounts;

    @Test
    void lastActiveAdminCannotBeDemotedOrDisabled() throws Exception {
        long first = companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        String admin = bearer(first);
        long other = companyAccount("binh@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        // Hai tài khoản test thuộc hai doanh nghiệp; chuyển người thứ hai sang doanh nghiệp của người thứ nhất.
        jdbc.update("update employee e set employee_code = 'NV002', company_id = f.company_id, "
                + "department_id = f.department_id from employee f where f.id = (select employee_id from user_account "
                + "where id = ?) and e.id = (select employee_id from user_account where id = ?)", first, other);
        long employeeId = jdbc.queryForObject("select employee_id from user_account where id = ?", Long.class, other);
        doReturn(1L).when(accounts).countActiveAdmins(anyLong());

        mvc.perform(post("/api/company/employees/{id}/role", employeeId).header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"EMPLOYEE\"}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(LAST_ADMIN));
        mvc.perform(post("/api/company/employees/{id}/disable", employeeId).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(LAST_ADMIN));
    }
}
