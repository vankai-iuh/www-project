package www.n14.account;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import www.n14.support.IntegrationTest;

/** V11 (DS-02): dữ liệu địa chỉ sẵn có của công ty, bếp, điểm giao chép đúng sang bảng address. */
class AddressMigrationTests extends IntegrationTest {

    private static final String SCHEMA = "v11_check";

    @Autowired DataSource dataSource;

    @AfterEach
    void dropSchema() {
        jdbc.execute("drop schema if exists " + SCHEMA + " cascade");
    }

    private Flyway flyway(String target) {
        return Flyway.configure().dataSource(dataSource).schemas(SCHEMA).target(target).load();
    }

    @Test
    void v11CopiesExistingAddressesAndKeysWardsByProvince() {
        flyway("10").migrate();
        String s = SCHEMA + ".";
        // Mã Phường/Xã lấy từ dữ liệu V5: 31150 Phường An Bình, Thành phố Cần Thơ.
        long company = jdbc.queryForObject("insert into " + s + "company (legal_name, tax_code, status, address, ward_id) "
                + "values ('Công ty An Phát', '0312345678', 'ACTIVE', '12 Tân Thuận Đông', 31150) returning id", Long.class);
        long supplier = jdbc.queryForObject("insert into " + s + "supplier (legal_name, status) "
                + "values ('Phúc Lộc', 'VERIFIED') returning id", Long.class);
        long kitchen = jdbc.queryForObject("insert into " + s + "kitchen (code, address, ward_id, supplier_id) "
                + "values ('B01', '45 Hậu Giang', 31168, ?) returning id", Long.class, supplier);

        flyway("latest").migrate();

        assertThat(jdbc.queryForObject("select count(*) from " + s + "province", Integer.class)).isEqualTo(34);
        assertThat(jdbc.queryForMap("select a.street, w.id as ward_id, p.name as province from " + s + "company c "
                        + "join " + s + "address a on a.id = c.address_id join " + s + "ward w on w.id = a.ward_id "
                        + "join " + s + "province p on p.id = w.province_id where c.id = ?", company))
                .containsEntry("street", "12 Tân Thuận Đông").containsEntry("ward_id", 31150L)
                .containsEntry("province", "Thành phố Cần Thơ");
        assertThat(jdbc.queryForMap("select a.street, a.ward_id from " + s + "kitchen k join " + s + "address a "
                        + "on a.id = k.address_id where k.id = ?", kitchen))
                .containsEntry("street", "45 Hậu Giang").containsEntry("ward_id", 31168L);
        // Mỗi chủ một dòng address riêng; bộ đếm identity đã qua các id cấp trong migration.
        assertThat(jdbc.queryForObject("select count(*) from " + s + "address", Integer.class)).isEqualTo(2);
        long next = jdbc.queryForObject("insert into " + s + "address (street, ward_id) values ('x', 31150) returning id",
                Long.class);
        assertThat(next).isEqualTo(3);
    }

    /** Bếp do mã đăng ký bản cũ tạo (ward_id null): V11 lấy Phường/Xã từ bản đăng ký SUPPLIER đã kích hoạt mới nhất. */
    @Test
    void v11FillsMissingKitchenWardFromActivatedSupplierRegistration() {
        flyway("10").migrate();
        String s = SCHEMA + ".";
        long supplier = jdbc.queryForObject("insert into " + s + "supplier (legal_name, tax_code, status) "
                + "values ('Phúc Lộc', '0709228016', 'PENDING_VERIFICATION') returning id", Long.class);
        long account = jdbc.queryForObject("insert into " + s + "user_account (account_type, email, password_hash, "
                + "full_name, status, supplier_id) values ('SUPPLIER', 'tam@phucloc.vn', 'x', 'Trần Văn Tâm', 'ACTIVE', ?) "
                + "returning id", Long.class, supplier);
        String insertRegistration = "insert into " + s + "pending_registration (organization_type, tax_code, form_data, "
                + "status, created_at, user_account_id) values (?, '0709228016', cast(? as jsonb), ?, cast(? as timestamptz), ?)";
        jdbc.update(insertRegistration, "SUPPLIER", "{\"address\":\"45 Hậu Giang\",\"wardId\":31150}", "CANCELLED",
                "2026-11-01T00:00:00Z", account);
        jdbc.update(insertRegistration, "SUPPLIER", "{\"address\":\"45 Hậu Giang\",\"wardId\":31168}", "ACTIVATED",
                "2026-11-02T00:00:00Z", account);
        jdbc.update(insertRegistration, "SUPPLIER", "{\"address\":\"45 Hậu Giang\",\"wardId\":31120}", "ACTIVATED",
                "2026-11-03T00:00:00Z", account);
        long kitchen = jdbc.queryForObject("insert into " + s + "kitchen (code, address, supplier_id) "
                + "values ('B01', '45 Hậu Giang', ?) returning id", Long.class, supplier);

        flyway("latest").migrate();

        assertThat(jdbc.queryForMap("select a.street, a.ward_id from " + s + "kitchen k join " + s + "address a "
                        + "on a.id = k.address_id where k.id = ?", kitchen))
                .containsEntry("street", "45 Hậu Giang").containsEntry("ward_id", 31120L);
    }
}
