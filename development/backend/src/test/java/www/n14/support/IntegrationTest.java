package www.n14.support;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import www.n14.security.JwtService;

/**
 * Lớp nền cho kiểm thử tích hợp trên PostgreSQL thật (profile test): dọn dữ liệu trước mỗi test,
 * tạo tài khoản bằng SQL, đồng hồ tua được.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(IntegrationTest.Support.class)
public abstract class IntegrationTest {

    protected static final String PASSWORD = "MatKhau@123";

    @TestConfiguration
    static class Support {
        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock();
        }
    }

    @Autowired protected WebApplicationContext context;
    @Autowired protected JdbcTemplate jdbc;
    @Autowired protected PasswordEncoder passwordEncoder;
    @Autowired protected JwtService jwtService;
    @Autowired protected MutableClock clock;

    protected MockMvc mvc;

    /** Mỗi doanh nghiệp tạo trong test có mã số thuế riêng (chỉ mục ux_company_tax_code_active). */
    private int taxCodeSeq = 0;

    @BeforeEach
    void resetState() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        clock.reset();
        jdbc.execute("truncate notification_outbox, account_token, pending_registration, refresh_token, user_account, "
                + "employee, department, company, supplier, address, ward, province, meal_type "
                + "restart identity cascade");
    }

    /** Tài khoản doanh nghiệp: tạo phường, doanh nghiệp, phòng ban, nhân viên, tài khoản. Trả id tài khoản. */
    protected long companyAccount(String email, String role, String status, String companyStatus) {
        long ward = ward("Phường Tân Thuận", "TP. Hồ Chí Minh");
        String taxCode = "03123456" + String.format("%02d", 78 + taxCodeSeq++);   // lần đầu 0312345678
        long company = insert("insert into company (legal_name, tax_code, status, address_id) values "
                + "('Công ty An Phát', ?, ?, ?)", taxCode, companyStatus, address("12 Nguyễn Văn Linh", ward));
        long department = insert("insert into department (name, company_id) values ('Chưa phân loại', ?)", company);
        long employee = insert("insert into employee (employee_code, full_name, company_id, department_id) values "
                + "('NV001', 'Nguyễn Thị Lan', ?, ?)", company, department);
        return insert("insert into user_account (account_type, email, password_hash, full_name, status, role, employee_id) "
                + "values ('COMPANY', ?, ?, 'Nguyễn Thị Lan', ?, ?, ?)",
                email, passwordEncoder.encode(PASSWORD), status, role, employee);
    }

    /** Phường/Xã thuộc tỉnh theo tên; tỉnh chưa có thì tạo. */
    protected long ward(String name, String province) {
        long provinceId = insert("insert into province (name) values (?) "
                + "on conflict (name) do update set name = excluded.name", province);
        return insert("insert into ward (name, province_id) values (?, ?)", name, provinceId);
    }

    protected long address(String street, long wardId) {
        return insert("insert into address (street, ward_id) values (?, ?)", street, wardId);
    }

    protected long supplierAccount(String email) {
        long supplier = insert("insert into supplier (legal_name, display_name, status) values "
                + "('Công ty Suất ăn Phúc Lộc', 'Phúc Lộc', 'VERIFIED')");
        return insert("insert into user_account (account_type, email, password_hash, full_name, status, supplier_id) "
                + "values ('SUPPLIER', ?, ?, 'Trần Văn Tâm', 'ACTIVE', ?)", email, passwordEncoder.encode(PASSWORD), supplier);
    }

    protected long platformAdmin(String email) {
        return insert("insert into user_account (account_type, email, password_hash, full_name, status) "
                + "values ('PLATFORM_ADMIN', ?, ?, 'Quản trị nền tảng', 'ACTIVE')", email, passwordEncoder.encode(PASSWORD));
    }

    protected String bearer(long accountId) {
        return "Bearer " + jwtService.issueAccessToken(accountId);
    }

    private long insert(String sql, Object... args) {
        return jdbc.queryForObject(sql + " returning id", Long.class, args);
    }
}
