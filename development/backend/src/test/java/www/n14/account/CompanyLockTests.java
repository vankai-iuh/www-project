package www.n14.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import www.n14.support.IntegrationTest;

/** UC-42 Khóa và mở khóa doanh nghiệp: ma trận T9-50 đến T9-58, T9-72 (design/ui/dot-9-ket-thuc-hop-dong-khoa-dn.md). */
class CompanyLockTests extends IntegrationTest {

    private static final String BASE = "/api/admin/companies";
    private static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";
    private static final String ORG_LOCKED = "Tài khoản của tổ chức đã bị khóa. Vui lòng liên hệ quản trị nền tảng.";

    long adminId;
    String admin;
    long lanId;       // Admin doanh nghiệp An Phát, mã số thuế 0312345678
    long companyId;
    long supplierId;

    @BeforeEach
    void setUp() {
        adminId = platformAdmin("admin@nentang.vn");
        admin = bearer(adminId);
        lanId = companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        companyId = companyOf(lanId);
        long supplierAccount = supplierAccount("tam@phucloc.vn");
        supplierId = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class, supplierAccount);
    }

    long companyOf(long accountId) {
        return jdbc.queryForObject("select e.company_id from user_account u join employee e on e.id = u.employee_id "
                + "where u.id = ?", Long.class, accountId);
    }

    /** Thêm tài khoản vào doanh nghiệp An Phát. */
    long member(String email, String role, String status) {
        long employee = jdbc.queryForObject("insert into employee (employee_code, full_name, company_id, department_id) "
                + "select ?, 'Lê Văn Bình', company_id, department_id from employee where company_id = ? limit 1 returning id",
                Long.class, email, companyId);
        return jdbc.queryForObject("insert into user_account (account_type, email, password_hash, full_name, status, role, "
                + "employee_id) values ('COMPANY', ?, ?, 'Lê Văn Bình', ?, ?, ?) returning id", Long.class,
                email, passwordEncoder.encode(PASSWORD), status, role, employee);
    }

    /** Mỗi lời mời gửi tới một nhà cung cấp riêng (mỗi cặp chỉ một lời mời đang chờ). */
    long invitation(String status) {
        long supplier = jdbc.queryForObject("insert into supplier (legal_name, display_name, status) values "
                + "('Công ty Suất ăn', 'Suất ăn', 'VERIFIED') returning id", Long.class);
        return jdbc.queryForObject("insert into invitation (contact_name, contact_phone, contact_email, status, company_id, "
                + "supplier_id, created_at) values ('Nguyễn Thị Lan', '0901234567', 'lan@anphat.vn', ?, ?, ?, now()) returning id",
                Long.class, status, companyId, supplier);
    }

    Long partnership;
    Long kitchen;

    void contract(String no, String status) {
        if (partnership == null) {
            partnership = jdbc.queryForObject("insert into partnership (started_at, status, company_id, supplier_id) "
                + "values (now(), 'ACTIVE', ?, ?) returning id", Long.class, companyId, supplierId);
            kitchen = jdbc.queryForObject("insert into kitchen (code, name, supplier_id, address_id) values "
                + "('B01', 'Bếp Quận 7', ?, ?) returning id", Long.class, supplierId,
                address("45 Huỳnh Tấn Phát", ward("Phường Tân Hưng", "TP. Hồ Chí Minh")));
        }
        long template = jdbc.queryForObject("select min(id) from contract_template", Long.class);
        jdbc.update("insert into contract (contract_no, status, partnership_id, contract_template_id, kitchen_id, created_at, "
                + "start_date, end_date) values (?, ?, ?, ?, ?, now(), current_date, current_date + 365)",
                no, status, partnership, template, kitchen);
    }

    void refreshToken(long accountId) {
        jdbc.update("insert into refresh_token (token_hash, expires_at, last_used_at, user_account_id) values "
                + "(md5(random()::text), now() + interval '7 days', now(), ?)", accountId);
    }

    ResultActions as(String token, MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(token == null ? request : request.header(HttpHeaders.AUTHORIZATION, token));
    }

    ResultActions action(String token, long id, String action, String reason) throws Exception {
        String body = reason == null ? "{}" : "{\"reason\":\"" + reason + "\"}";
        return as(token, post(BASE + "/{id}/" + action, id).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    ResultActions login(String email) throws Exception {
        return mvc.perform(post("/api/account/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"));
    }

    String companyStatus() {
        return jdbc.queryForObject("select status from company where id = ?", String.class, companyId);
    }

    @Test
    @DisplayName("T9-50 danh sách, tìm theo tên, theo mã số thuế, lọc trạng thái")
    void listAndSearch() throws Exception {
        long other = companyOf(companyAccount("an@hoabinh.vn", "COMPANY_ADMIN", "ACTIVE", "DISABLED"));   // 0312345679
        jdbc.update("update company set legal_name = 'Công ty Hòa Bình_1' where id = ?", other);
        jdbc.update("update company set activated_at = ? where id = ?", java.sql.Timestamp.from(Instant.parse(
                "2026-11-01T02:00:00Z")), companyId);
        as(admin, get(BASE)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].legalName").value("Công ty An Phát"))
                .andExpect(jsonPath("$[0].taxCode").value("0312345678"))
                .andExpect(jsonPath("$[0].activatedAt").value("2026-11-01T02:00:00Z"))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
        as(admin, get(BASE).param("q", "an phát")).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(companyId));
        as(admin, get(BASE).param("q", "345679")).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(other));
        as(admin, get(BASE).param("q", "_")).andExpect(jsonPath("$.length()").value(1))   // ký tự đại diện so như chữ
                .andExpect(jsonPath("$[0].id").value(other));
        as(admin, get(BASE).param("status", "DISABLED")).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(other));
        as(admin, get(BASE).param("q", "không có")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("T9-51 khóa: DISABLED, thu hồi phiên, hủy lời mời đang chờ, lịch sử, email cho Admin đang hoạt động")
    void lock() throws Exception {
        long employee = member("binh@anphat.vn", "EMPLOYEE", "ACTIVE");
        long disabledAdmin = member("cu@anphat.vn", "COMPANY_ADMIN", "DISABLED");
        refreshToken(lanId);
        refreshToken(employee);
        long sent = invitation("SENT");
        long viewed = invitation("VIEWED");
        long accepted = invitation("ACCEPTED");
        contract("HĐ-2026-0001", "TERMINATED");   // đã kết thúc thì không chặn

        action(admin, companyId, "lock", "Đăng ký giả mạo").andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã khóa doanh nghiệp Công ty An Phát."))
                .andExpect(jsonPath("$.detail.company.status").value("DISABLED"))
                .andExpect(jsonPath("$.detail.lockLog[0].newStatus").value("DISABLED"))
                .andExpect(jsonPath("$.detail.lockLog[0].performedBy").value("Quản trị nền tảng"))
                .andExpect(jsonPath("$.detail.lockLog[0].reason").value("Đăng ký giả mạo"));

        assertThat(companyStatus()).isEqualTo("DISABLED");
        assertThat(jdbc.queryForObject("select count(*) from refresh_token where revoked_at is null", Integer.class))
                .isZero();
        assertThat(jdbc.queryForList("select status from invitation where id in (?, ?, ?) order by id", String.class,
                sent, viewed, accepted)).containsExactly("CANCELLED", "CANCELLED", "ACCEPTED");
        assertThat(jdbc.queryForObject("select user_account_id from company_lock_log where company_id = ?", Long.class,
                companyId)).isEqualTo(adminId);
        List<Long> to = jdbc.queryForList("select user_account_id from notification_outbox where event_type = "
                + "'COMPANY_LOCKED' and not in_app", Long.class);
        assertThat(to).containsExactly(lanId);
        assertThat(to).doesNotContain(disabledAdmin, employee);
        assertThat(jdbc.queryForObject("select body from notification_outbox where event_type = 'COMPANY_LOCKED'",
                String.class)).contains("Lý do: Đăng ký giả mạo");
        assertThat(jdbc.queryForObject("select status from user_account where id = ?", String.class, lanId)).isEqualTo("ACTIVE");   // BR-42.6: tài khoản không đổi
    }

    @Test
    @DisplayName("T9-52 khóa thiếu lý do; lý do quá 1000 ký tự")
    void lockReasonRequired() throws Exception {
        action(admin, companyId, "lock", null).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng nhập lý do khóa."));
        action(admin, companyId, "lock", "   ").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng nhập lý do khóa."));
        action(admin, companyId, "lock", "a".repeat(1001)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.reason").value("Lý do tối đa 1000 ký tự."));
        action(admin, companyId, "lock", "a".repeat(1000)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("T9-53 khóa khi còn hợp đồng chưa kết thúc, kể cả bản nháp")
    void lockBlockedByOpenContracts() throws Exception {
        contract("HĐ-2026-0001", "DRAFT");
        contract("HĐ-2026-0002", "TERMINATING");
        contract("HĐ-2026-0003", "EXPIRED");
        action(admin, companyId, "lock", "Đăng ký giả mạo").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Doanh nghiệp còn 2 hợp đồng chưa kết thúc (HĐ-2026-0001, "
                        + "HĐ-2026-0002). Giai đoạn 1 chỉ khóa được doanh nghiệp không có hợp đồng chưa kết thúc."));
        assertThat(companyStatus()).isEqualTo("ACTIVE");
        as(admin, get(BASE + "/{id}", companyId)).andExpect(jsonPath("$.openContracts.length()").value(2))
                .andExpect(jsonPath("$.openContracts[0].contractNo").value("HĐ-2026-0001"))
                .andExpect(jsonPath("$.openContracts[0].supplierName").value("Phúc Lộc"))
                .andExpect(jsonPath("$.openContracts[0].status").value("DRAFT"));
    }

    @Test
    @DisplayName("T9-54 doanh nghiệp bị khóa: đăng nhập 403 ORG_LOCKED, access token còn hạn bị 401")
    void lockedCompanyCannotSignIn() throws Exception {
        String token = bearer(lanId);
        as(token, get("/api/account/me")).andExpect(status().isOk());
        action(admin, companyId, "lock", "Đăng ký giả mạo").andExpect(status().isOk());
        as(token, get("/api/account/me")).andExpect(status().isUnauthorized());
        login("lan@anphat.vn").andExpect(status().isForbidden()).andExpect(jsonPath("$.detail").value(ORG_LOCKED));
    }

    @Test
    @DisplayName("T9-55 mở khóa: ACTIVE, tài khoản trở về như trước, lời mời không khôi phục")
    void unlock() throws Exception {
        member("cu@anphat.vn", "EMPLOYEE", "DISABLED");
        long viewed = invitation("VIEWED");
        action(admin, companyId, "lock", "Đăng ký giả mạo").andExpect(status().isOk());
        action(admin, companyId, "unlock", "Đã xác minh lại").andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã mở khóa doanh nghiệp Công ty An Phát."))
                .andExpect(jsonPath("$.detail.company.status").value("ACTIVE"))
                .andExpect(jsonPath("$.detail.lockLog.length()").value(2))
                .andExpect(jsonPath("$.detail.lockLog[0].newStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.detail.lockLog[0].reason").value("Đã xác minh lại"));
        assertThat(companyStatus()).isEqualTo("ACTIVE");
        login("lan@anphat.vn").andExpect(status().isOk());
        login("cu@anphat.vn").andExpect(status().isForbidden()).andExpect(jsonPath("$.detail")
                .value("Tài khoản đã bị vô hiệu hóa. Vui lòng liên hệ quản trị của tổ chức."));
        assertThat(jdbc.queryForObject("select status from invitation where id = ?", String.class, viewed))
                .isEqualTo("CANCELLED");
        assertThat(jdbc.queryForObject("select count(*) from notification_outbox where event_type = 'COMPANY_UNLOCKED' "
                + "and user_account_id = ?", Integer.class, lanId)).isOne();
    }

    @Test
    @DisplayName("T9-56 mở khóa thiếu lý do; mã số thuế đã thuộc doanh nghiệp khác đang hoạt động")
    void unlockChecks() throws Exception {
        action(admin, companyId, "lock", "Đăng ký giả mạo").andExpect(status().isOk());
        action(admin, companyId, "unlock", " ").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng nhập lý do mở khóa."));
        long other = companyOf(companyAccount("an@hoabinh.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        jdbc.update("update company set tax_code = '0312345678' where id = ?", other);   // T9-57: bên đúng đăng ký lại
        action(admin, companyId, "unlock", "Đã xác minh lại").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Mã số thuế đã được doanh nghiệp khác sử dụng nên không mở khóa được."));
        assertThat(companyStatus()).isEqualTo("DISABLED");
    }

    @Test
    @DisplayName("T9-58 khóa doanh nghiệp đã khóa; mở khóa doanh nghiệp đang hoạt động")
    void stateChanged() throws Exception {
        action(admin, companyId, "unlock", "Lý do").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        action(admin, companyId, "lock", "Lý do").andExpect(status().isOk());
        action(admin, companyId, "lock", "Lý do").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        assertThat(jdbc.queryForObject("select count(*) from company_lock_log", Integer.class)).isOne();
    }

    @Test
    @DisplayName("T9-72 phân quyền: không token 401, Admin doanh nghiệp và nhà cung cấp 403, id không tồn tại 404")
    void access() throws Exception {
        String company = bearer(lanId);
        String supplier = bearer(supplierAccount("an@hongphat.vn"));
        for (String token : new String[] {null, company, supplier}) {
            int expected = token == null ? 401 : 403;
            as(token, get(BASE)).andExpect(status().is(expected));
            as(token, get(BASE + "/{id}", companyId)).andExpect(status().is(expected));
            action(token, companyId, "lock", "Lý do").andExpect(status().is(expected));
            action(token, companyId, "unlock", "Lý do").andExpect(status().is(expected));
        }
        assertThat(companyStatus()).isEqualTo("ACTIVE");
        as(admin, get(BASE + "/{id}", 999_999)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Không tìm thấy doanh nghiệp."));
        action(admin, 999_999, "lock", "Lý do").andExpect(status().isNotFound());
        action(admin, 999_999, "unlock", "Lý do").andExpect(status().isNotFound());
    }
}
