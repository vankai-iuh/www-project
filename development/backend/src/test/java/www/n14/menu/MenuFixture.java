package www.n14.menu;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import tools.jackson.databind.json.JsonMapper;
import www.n14.support.IntegrationTest;

/**
 * Dữ liệu chung của đợt 6: hợp đồng ACTIVE (Trưa Thứ Hai đến Thứ Bảy), bảng giá phiên bản 1 đang áp dụng có gói P01
 * (Phần mặn: Món mặn chính chọn 1 gồm Món mặn 1, Món mặn 2; Canh phụ đi kèm Canh 1), phiên bản 2 đã xác nhận hiệu lực
 * sau 30 ngày có thêm gói P02. Món M01, M02 (ngừng) thuộc Món mặn; C01 thuộc Canh.
 */
abstract class MenuFixture extends IntegrationTest {

    @Autowired JsonMapper json;

    long supplierAccount, supplierId, companyId, partnershipId, contractId, lunch, dinner;
    long catMain, catSoup, itemMain1, itemMain2, itemSoup1, dishM01, dishM02, dishC01, v1, v2;
    String supplier, company, otherSupplier;

    @BeforeEach
    void menuFixture() {
        supplierAccount = supplierAccount("tam@phucloc.vn");
        supplier = bearer(supplierAccount);
        supplierId = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class, supplierAccount);
        long companyAccount = companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        company = bearer(companyAccount);
        companyId = jdbc.queryForObject("select e.company_id from user_account u join employee e on e.id = u.employee_id "
                + "where u.id = ?", Long.class, companyAccount);
        otherSupplier = bearer(supplierAccount("an@hongphat.vn"));
        long ward = ward("Phường Tân Hưng", "TP. Hồ Chí Minh");
        long kitchen = id("insert into kitchen (code, name, supplier_id, address_id) values ('B01', 'Bếp Quận 7', ?, ?)",
                supplierId, address("45 Huỳnh Tấn Phát", ward));
        lunch = id("insert into meal_type (name, default_open_time, default_close_time, default_delivery_time) "
                + "values ('Trưa', '14:00', '09:00', '11:15')");
        dinner = id("insert into meal_type (name) values ('Tối')");
        partnershipId = id("insert into partnership (started_at, status, company_id, supplier_id) values (now(), 'ACTIVE', ?, ?)",
                companyId, supplierId);
        long template = jdbc.queryForObject("select min(id) from contract_template", Long.class);
        contractId = id("insert into contract (contract_no, status, partnership_id, contract_template_id, kitchen_id, "
                + "created_at, start_date, end_date) values ('HĐ-2026-0001', 'ACTIVE', ?, ?, ?, now(), ?, ?)",
                partnershipId, template, kitchen, today().minusDays(30), today().plusYears(1));
        jdbc.update("insert into contract_scope (serving_weekdays, contract_id, meal_type_id) values "
                + "('MON,TUE,WED,THU,FRI,SAT', ?, ?)", contractId, lunch);

        catMain = id("insert into dish_category (code, name, status, supplier_id) values ('MM', 'Món mặn', 'ACTIVE', ?)", supplierId);
        catSoup = id("insert into dish_category (code, name, status, supplier_id) values ('MCANH', 'Canh', 'ACTIVE', ?)", supplierId);
        itemMain1 = item(catMain, "Món mặn 1");
        itemMain2 = item(catMain, "Món mặn 2");
        itemSoup1 = item(catSoup, "Canh 1");
        dishM01 = dish("M01", "Gà kho gừng", "ACTIVE", catMain);
        dishM02 = dish("M02", "Cá kho tộ", "INACTIVE", catMain);
        dishC01 = dish("C01", "Canh bí đỏ", "ACTIVE", catSoup);

        v1 = version(1, today().minusDays(30), "ACTIVE");
        copy(v1, "P01", "Suất thường", 35000, itemMain1, itemMain2);
        v2 = version(2, today().plusDays(30), "CONFIRMED");
        copy(v2, "P01", "Suất thường", 36000, itemMain1, itemMain2);
        copy(v2, "P02", "Suất đặc biệt", 45000, itemMain1);
    }

    LocalDate today() {
        return LocalDate.now(clock);
    }

    long id(String sql, Object... args) {
        return jdbc.queryForObject(sql + " returning id", Long.class, args);
    }

    long item(long category, String name) {
        return id("insert into dish_structure_item (display_name, status, dish_category_id) values (?, 'ACTIVE', ?)",
                name, category);
    }

    long dish(String code, String name, String status, long category) {
        long d = id("insert into dish (code, name, status, supplier_id) values (?, ?, ?, ?)", code, name, status, supplierId);
        jdbc.update("insert into dish_dish_category (dish_id, dish_category_id) values (?, ?)", d, category);
        return d;
    }

    long version(int no, LocalDate effective, String status) {
        return id("insert into price_list_version (version_no, effective_date, status, partnership_id, created_at) "
                + "values (?, ?, ?, ?, now())", no, effective, status, partnershipId);
    }

    /** Bản chép gói trong phiên bản: Phần mặn gồm nhóm Món mặn (chính, chọn 1, các cơ cấu món cho trước), Canh 1 đi kèm. */
    long copy(long version, String code, String name, int price, long... mainItems) {
        long item = id("insert into price_list_package (unit_price, price_list_version_id) values (?, ?)", price, version);
        long pkg = id("insert into meal_package (code, name, status, price_list_package_id) values (?, ?, 'ACTIVE', ?)",
                code, name, item);
        long portion = id("insert into portion (name, meal_package_id) values ('Phần mặn', ?)", pkg);
        long main = id("insert into portion_dish_group (role, selection_quantity, portion_id, dish_category_id) "
                + "values ('MAIN', 1, ?, ?)", portion, catMain);
        for (long i : mainItems) {
            jdbc.update("insert into portion_item (portion_dish_group_id, dish_structure_item_id) values (?, ?)", main, i);
        }
        long soup = id("insert into portion_dish_group (role, selection_quantity, portion_id, dish_category_id) "
                + "values ('SIDE', 1, ?, ?)", portion, catSoup);
        jdbc.update("insert into portion_item (portion_dish_group_id, dish_structure_item_id) values (?, ?)", soup, itemSoup1);
        return pkg;
    }

    ResultActions as(String token, AbstractMockHttpServletRequestBuilder<?> request) throws Exception {
        return mvc.perform(request.header(HttpHeaders.AUTHORIZATION, token));
    }

    ResultActions send(String token, AbstractMockHttpServletRequestBuilder<?> request, Object body) throws Exception {
        return as(token, request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)));
    }

    static long id(ResultActions r, String path) throws Exception {
        return ((Number) JsonPath.read(r.andReturn().getResponse().getContentAsString(), path)).longValue();
    }

    Map<String, Object> lunchTimes() {
        return Map.of("mealTypeId", lunch, "openDayOffset", -1, "openTime", "14:00", "closeDayOffset", 0,
                "closeTime", "09:00", "deliveryTime", "11:15");
    }

    long lunchShift() throws Exception {
        return id(send(supplier, post("/api/supplier/contracts/{c}/shifts", contractId), lunchTimes()), "$.shift.id");
    }
}
