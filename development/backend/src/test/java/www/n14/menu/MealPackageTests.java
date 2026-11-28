package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import tools.jackson.databind.json.JsonMapper;
import www.n14.support.IntegrationTest;

/** UC-28: gói suất mẫu (bước 3 đến 12, 3a, 3b, 3c, 12.1 đến 12.4, BR-28.3), danh mục cơ cấu món (8a, BR-28.9). */
class MealPackageTests extends IntegrationTest {

    private static final String PACKAGES = "/api/menu/packages";
    private static final String ITEMS = "/api/menu/structure-items";
    private static final String ONE_MAIN = "Mỗi phần cần đúng một nhóm Món chính.";
    private static final String ITEMS_REQUIRED =
            "Mỗi nhóm món cần ít nhất một cơ cấu món; nhóm món và cơ cấu món không được lặp lại.";
    private static final String QUANTITY_RANGE = "Số lượng chọn phải từ 1 tới số cơ cấu món của nhóm.";
    private static final String ITEM_IN_USE =
            "Cơ cấu món đã được dùng trong gói suất nên không xóa được. Bạn có thể chọn Ngừng dùng.";

    @Autowired JsonMapper json;

    long supplierId;
    String supplier;
    long savory, rice, soup, veg;                 // nhóm Món mặn, Cơm, Canh, Món chay
    long savory1, savory2, rice1, soup1, veg1;    // cơ cấu món

    @BeforeEach
    void setUp() throws Exception {
        long account = supplierAccount("tam@phucloc.vn");
        supplier = bearer(account);
        supplierId = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class, account);
        savory = category(supplierId, "Món mặn");
        rice = category(supplierId, "Cơm");
        soup = category(supplierId, "Canh");
        veg = category(supplierId, "Món chay");
        savory1 = item(savory, "Món mặn 1");
        savory2 = item(savory, "Món mặn 2");
        rice1 = item(rice, "Cơm 1");
        soup1 = item(soup, "Canh 1");
        veg1 = item(veg, "Món chay 1");
    }

    private long category(long supplier, String name) {
        return jdbc.queryForObject("insert into dish_category (name, status, supplier_id) values "
                + "(?, 'ACTIVE', ?) returning id", Long.class, name, supplier);
    }

    private long item(long categoryId, String name) throws Exception {
        return id(send(supplier, post(ITEMS), Map.of("dishCategoryId", categoryId, "displayName", name))
                .andExpect(status().isCreated()));
    }

    private ResultActions as(String token, AbstractMockHttpServletRequestBuilder<?> request) throws Exception {
        return mvc.perform(request.header(HttpHeaders.AUTHORIZATION, token));
    }

    private ResultActions send(String token, AbstractMockHttpServletRequestBuilder<?> request, Object body)
            throws Exception {
        return as(token, request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)));
    }

    private static long id(ResultActions r) throws Exception {
        return ((Number) JsonPath.read(r.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }

    private static Map<String, Object> group(long category, String role, int n, Long... items) {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("dishCategoryId", category);
        g.put("role", role);
        g.put("selectionQuantity", n);
        g.put("structureItemIds", List.of(items));
        return g;
    }

    private static Map<String, Object> portion(String name, Object... groups) {
        return Map.of("name", name, "groups", List.of(groups));
    }

    private static Map<String, Object> pkg(String name, Object... portions) {
        return Map.of("name", name, "portions", List.of(portions));
    }

    /** G01 theo ví dụ hướng dẫn: Phần mặn (Món mặn chính chọn 1 trong 2, Cơm, Canh), Phần chay (Món chay chính). */
    private Map<String, Object> g01() {
        return pkg("Suất thường",
                portion("Phần mặn", group(savory, "MAIN", 1, savory2, savory1), group(rice, "SIDE", 1, rice1),
                        group(soup, "SIDE", 1, soup1)),
                portion("Phần chay", group(veg, "MAIN", 1, veg1)));
    }

    // ---- luồng chính, 3a ----

    @Test
    void supplierSavesG01WithTwoPortionsAndReadsItBack() throws Exception {
        long id = id(send(supplier, post(PACKAGES), g01()).andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("G00001")).andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.usedInPriceList").value(false))
                .andExpect(jsonPath("$.samplePrice").isEmpty())
                .andExpect(jsonPath("$.portions[*].name").value(contains("Phần mặn", "Phần chay")))
                .andExpect(jsonPath("$.portions[0].groups[*].categoryName").value(contains("Món mặn", "Cơm", "Canh")))
                .andExpect(jsonPath("$.portions[0].groups[0].role").value("MAIN"))
                .andExpect(jsonPath("$.portions[0].groups[0].items[*].displayName")
                        .value(contains("Món mặn 1", "Món mặn 2"))));

        as(supplier, get(PACKAGES + "/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.portions[0].groups[0].items[*].displayName").value(contains("Món mặn 1", "Món mặn 2")))
                .andExpect(jsonPath("$.portions[1].groups[0].categoryStatus").value("ACTIVE"));
        as(supplier, get(PACKAGES)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("G00001"))
                .andExpect(jsonPath("$[0].portions[0].groups[0].itemCount").value(2))
                .andExpect(jsonPath("$[0].portions[0].groups[0].items").doesNotExist());
        assertThat(jdbc.queryForObject("select count(*) from portion_item", Integer.class)).isEqualTo(5);
    }

    @Test
    void editingReplacesTheWholeStructure() throws Exception {
        long id = id(send(supplier, post(PACKAGES), g01()).andExpect(status().isCreated()));
        send(supplier, put(PACKAGES + "/{id}", id), pkg("Suất thường mới",
                portion("Phần mặn", group(savory, "MAIN", 2, savory1, savory2))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value("G00001"))
                .andExpect(jsonPath("$.name").value("Suất thường mới"))
                .andExpect(jsonPath("$.portions.length()").value(1))
                .andExpect(jsonPath("$.portions[0].groups[0].selectionQuantity").value(2));
        assertThat(jdbc.queryForObject("select count(*) from portion", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from portion_dish_group", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from portion_item", Integer.class)).isEqualTo(2);
    }

    // ---- ngoại lệ ----

    @Test
    void structureErrorsComeWithSpecMessagesAndPaths() throws Exception {
        // 12.1
        send(supplier, post(PACKAGES), pkg("S", portion("Phần mặn", group(rice, "SIDE", 1, rice1))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(ONE_MAIN))
                .andExpect(jsonPath("$.errors['portions[0]']").value(ONE_MAIN));
        // 12.2: nhóm không có cơ cấu món; cơ cấu món lặp ở hai phần.
        send(supplier, post(PACKAGES), pkg("S", portion("Phần mặn", group(savory, "MAIN", 1))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(ITEMS_REQUIRED))
                .andExpect(jsonPath("$.errors['portions[0].groups[0]']").value(ITEMS_REQUIRED));
        send(supplier, post(PACKAGES), pkg("S", portion("A", group(savory, "MAIN", 1, savory1)),
                portion("B", group(savory, "MAIN", 1, savory1))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors['portions[1].groups[0]']").value(ITEMS_REQUIRED));
        // 12.3
        send(supplier, post(PACKAGES), pkg("S", portion("Phần mặn", group(savory, "MAIN", 3, savory1, savory2))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(QUANTITY_RANGE))
                .andExpect(jsonPath("$.errors['portions[0].groups[0].selectionQuantity']").value(QUANTITY_RANGE));
        // BR-28.3
        send(supplier, post(PACKAGES), pkg("S", portion("Phần mặn", group(savory, "MAIN", 1, soup1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Cơ cấu món Canh 1 không thuộc nhóm món Món mặn."));
        // Thiếu phần; ô bắt buộc.
        send(supplier, post(PACKAGES), pkg("S")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Gói cần ít nhất một phần."))
                .andExpect(jsonPath("$.errors.portions").value("Gói cần ít nhất một phần."));
        Map<String, Object> noCategory = group(savory, "MAIN", 1, savory1);
        noCategory.remove("dishCategoryId");
        send(supplier, post(PACKAGES), pkg("", portion("", noCategory))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Vui lòng nhập tên gói."))
                .andExpect(jsonPath("$.errors['portions[0].name']").value("Vui lòng nhập tên phần."))
                .andExpect(jsonPath("$.errors['portions[0].groups[0].dishCategoryId']").value("Vui lòng chọn nhóm món."));
        // Quá 500 cơ cấu món: 400 trước khi tra cơ sở dữ liệu (giới hạn tham số của câu IN).
        Object[] groups = new Object[11];
        for (int g = 0; g < groups.length; g++) {
            Long[] ids = new Long[50];
            for (int i = 0; i < ids.length; i++) {
                ids[i] = 1_000_000L + g * 50 + i;
            }
            groups[g] = group(savory, "MAIN", 1, ids);
        }
        send(supplier, post(PACKAGES), pkg("S", portion("Phần mặn", groups))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Một gói tối đa 500 cơ cấu món."));
        assertThat(jdbc.queryForObject("select count(*) from meal_package", Integer.class)).isZero();
    }

    @Test
    void codeIsIssuedInSequenceAndNotReusedAfterDeletion() throws Exception {
        Map<String, Object> withCode = new LinkedHashMap<>(g01());
        withCode.put("code", "ZZ");   // mã gửi kèm bị bỏ qua (BR-28.7, Q-91)
        long id = id(send(supplier, post(PACKAGES), withCode).andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("G00001")));

        as(supplier, delete(PACKAGES + "/{id}", id)).andExpect(status().isNoContent());
        as(supplier, get(PACKAGES + "/{id}", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Không tìm thấy gói suất."));
        send(supplier, put(PACKAGES + "/{id}", id), g01()).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Không tìm thấy gói suất."));
        as(supplier, post(PACKAGES + "/{id}/deactivate", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Không tìm thấy gói suất."));
        as(supplier, post(PACKAGES + "/{id}/activate", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Không tìm thấy gói suất."));
        as(supplier, get(PACKAGES)).andExpect(jsonPath("$.length()").value(0));
        assertThat(jdbc.queryForObject("select count(*) from portion", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from portion_item", Integer.class)).isZero();
        // Cơ cấu món chỉ dùng trong gói đã xóa thì xóa được.
        as(supplier, delete(ITEMS + "/{id}", veg1)).andExpect(status().isNoContent());
        // Gói đã xóa giữ số của nó.
        send(supplier, post(PACKAGES), pkg("Suất mặn", portion("Phần mặn", group(savory, "MAIN", 1, savory1))))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.code").value("G00002"));
    }

    @Test
    void packageInPriceListCannotBeDeletedAndKeepsItsCode() throws Exception {
        long id = id(send(supplier, post(PACKAGES), g01()).andExpect(status().isCreated()));
        jdbc.update("insert into template_price_item (sample_price, supplier_id, meal_package_id) values (35000, ?, ?)",
                supplierId, id);
        as(supplier, get(PACKAGES + "/{id}", id)).andExpect(jsonPath("$.usedInPriceList").value(true))
                .andExpect(jsonPath("$.samplePrice").value(35000));
        as(supplier, delete(PACKAGES + "/{id}", id)).andExpect(status().isConflict()).andExpect(jsonPath("$.detail")
                .value("Gói đã được dùng trong bảng giá nên không xóa được. Bạn có thể chọn Ngừng dùng."));
        Map<String, Object> recoded = new LinkedHashMap<>(g01());
        recoded.put("code", "G09");
        recoded.put("name", "Suất thường 2");
        send(supplier, put(PACKAGES + "/{id}", id), recoded).andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("G00001")).andExpect(jsonPath("$.name").value("Suất thường 2"));
    }

    @Test
    void deactivateActivateAndInactiveCatalogEntriesOnlyKept() throws Exception {
        long id = id(send(supplier, post(PACKAGES), g01()).andExpect(status().isCreated()));
        as(supplier, post(PACKAGES + "/{id}/deactivate", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));
        as(supplier, get(PACKAGES).param("status", "ACTIVE")).andExpect(jsonPath("$.length()").value(0));
        as(supplier, post(PACKAGES + "/{id}/activate", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        // Nhóm Món chay và cơ cấu món Món mặn 1 ngừng dùng: gói G01 đã có nên giữ được, gói mới thì không.
        as(supplier, post("/api/menu/dish-categories/{id}/deactivate", veg)).andExpect(status().isOk());
        as(supplier, post(ITEMS + "/{id}/deactivate", savory1)).andExpect(status().isOk());
        send(supplier, put(PACKAGES + "/{id}", id), g01()).andExpect(status().isOk())
                .andExpect(jsonPath("$.portions[1].groups[0].categoryStatus").value("INACTIVE"))
                .andExpect(jsonPath("$.portions[0].groups[0].items[0].status").value("INACTIVE"));
        send(supplier, post(PACKAGES), pkg("S", portion("Phần chay", group(veg, "MAIN", 1, veg1))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Nhóm món Món chay đã ngừng dùng."))
                .andExpect(jsonPath("$.errors['portions[0].groups[0]']").value("Nhóm món Món chay đã ngừng dùng."));
        send(supplier, post(PACKAGES), pkg("S", portion("Phần mặn", group(savory, "MAIN", 1, savory1))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Cơ cấu món Món mặn 1 đã ngừng dùng."));
    }

    // ---- danh mục cơ cấu món ----

    @Test
    void structureItemCatalog() throws Exception {
        as(supplier, get(ITEMS)).andExpect(status().isOk()).andExpect(jsonPath("$[*].displayName")
                .value(contains("Món mặn 1", "Món mặn 2", "Cơm 1", "Canh 1", "Món chay 1")));   // theo thứ tự tạo nhóm
        as(supplier, get(ITEMS).param("categoryId", String.valueOf(savory))).andExpect(jsonPath("$.length()").value(2));
        send(supplier, post(ITEMS), Map.of("dishCategoryId", savory, "displayName", " món mặn 1 "))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.errors.displayName")
                        .value("Tên cơ cấu món đã tồn tại trong nhóm."));
        send(supplier, post(ITEMS), Map.of("dishCategoryId", savory, "displayName", " ")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.displayName").value("Vui lòng nhập tên cơ cấu món."));
        long savory3 = id(send(supplier, post(ITEMS), Map.of("dishCategoryId", savory, "displayName", "Món mặn 3"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.categoryName").value("Món mặn"))
                .andExpect(jsonPath("$.status").value("ACTIVE")));
        send(supplier, put(ITEMS + "/{id}", savory3), Map.of("displayName", "Món mặn 2")).andExpect(status().isConflict());
        send(supplier, put(ITEMS + "/{id}", savory3), Map.of("displayName", "Món mặn ba")).andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Món mặn ba"));
        as(supplier, post(ITEMS + "/{id}/deactivate", savory3)).andExpect(jsonPath("$.status").value("INACTIVE"));
        send(supplier, put(ITEMS + "/{id}", savory3), Map.of("displayName", "X")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Cơ cấu món Món mặn ba đã ngừng dùng."));
        as(supplier, post(ITEMS + "/{id}/activate", savory3)).andExpect(jsonPath("$.status").value("ACTIVE"));
        as(supplier, delete(ITEMS + "/{id}", savory3)).andExpect(status().isNoContent());

        as(supplier, post("/api/menu/dish-categories/{id}/deactivate", rice)).andExpect(status().isOk());
        send(supplier, post(ITEMS), Map.of("dishCategoryId", rice, "displayName", "Cơm 2"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Nhóm món Cơm đã ngừng dùng."));

        // Đang dùng trong gói: chặn xóa.
        send(supplier, post(PACKAGES), pkg("S", portion("P", group(savory, "MAIN", 1, savory1))))
                .andExpect(status().isCreated());
        as(supplier, delete(ITEMS + "/{id}", savory1)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(ITEM_IN_USE));
        // Dùng trong thực đơn tuần (menu_cell) cũng chặn: chèn thẳng bằng SQL.
        long ward = ward("Phường Tân Thuận", "TP. Hồ Chí Minh");
        long company = jdbc.queryForObject("insert into company (legal_name, tax_code, status, address_id) values "
                + "('Công ty An Phát', '0399999999', 'ACTIVE', ?) returning id", Long.class, address("1 Lê Lợi", ward));
        long partnership = jdbc.queryForObject("insert into partnership (status, company_id, supplier_id) values "
                + "('ACTIVE', ?, ?) returning id", Long.class, company, supplierId);
        long template = jdbc.queryForObject("insert into contract_template (name) values ('Mẫu chuẩn') returning id",
                Long.class);
        long kitchen = jdbc.queryForObject("insert into kitchen (code, name, supplier_id, address_id) "
                + "values ('B01', 'Bếp 1', ?, ?) returning id", Long.class, supplierId, address("2 Lê Lợi", ward));
        long contract = jdbc.queryForObject("insert into contract (contract_no, status, partnership_id, "
                + "contract_template_id, kitchen_id, created_at) values ('HD-01', 'ACTIVE', ?, ?, ?, now()) returning id",
                Long.class, partnership, template, kitchen);
        long lunch = jdbc.queryForObject("insert into meal_type (name) values ('Trưa') returning id", Long.class);
        long shift = jdbc.queryForObject("insert into meal_shift (contract_id, meal_type_id, open_day_offset, open_time, "
                + "close_day_offset, close_time, delivery_time) values (?, ?, -1, '14:00', 0, '09:00', '11:15') returning id",
                Long.class, contract, lunch);
        long menu = jdbc.queryForObject("insert into weekly_menu (week_start_date, status, contract_id, created_at) "
                + "values (current_date, 'DRAFT', ?, now()) returning id", Long.class, contract);
        long day = jdbc.queryForObject("insert into shift_day (service_date, weekly_menu_id, meal_shift_id, open_at, close_at, "
                + "delivery_at) values (current_date, ?, ?, now(), now(), now()) returning id", Long.class, menu, shift);
        long servingMenu = jdbc.queryForObject("insert into serving_menu (name, package_code, applicable_weekdays, "
                + "meal_shift_id) values ('Suất thường', 'G01', 'MON', ?) returning id", Long.class, shift);
        jdbc.update("insert into menu_cell (package_code, hidden, shift_day_id, serving_menu_id, dish_structure_item_id) "
                + "values ('G01', false, ?, ?, ?)", day, servingMenu, savory2);
        as(supplier, delete(ITEMS + "/{id}", savory2)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(ITEM_IN_USE));
    }

    // ---- phân quyền, tổ chức khác ----

    @Test
    void otherSupplierGets404AndOtherRolesAreRejected() throws Exception {
        long id = id(send(supplier, post(PACKAGES), g01()).andExpect(status().isCreated()));
        String other = bearer(supplierAccount("lan@anlanh.vn"));
        long otherSupplier = jdbc.queryForObject("select supplier_id from user_account where email = 'lan@anlanh.vn'",
                Long.class);
        long otherCategory = category(otherSupplier, "Món mặn");

        as(other, get(PACKAGES)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        as(other, get(PACKAGES + "/{id}", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Không tìm thấy gói suất."));
        send(other, put(PACKAGES + "/{id}", id), g01()).andExpect(status().isNotFound());
        as(other, delete(PACKAGES + "/{id}", id)).andExpect(status().isNotFound());
        as(other, post(PACKAGES + "/{id}/deactivate", id)).andExpect(status().isNotFound());
        // Dùng nhóm, cơ cấu món của nhà cung cấp khác.
        send(other, post(PACKAGES), g01()).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Không tìm thấy nhóm món."));
        send(other, post(PACKAGES), pkg("S", portion("P", group(otherCategory, "MAIN", 1, savory1))))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").value("Không tìm thấy cơ cấu món."));
        as(other, get(ITEMS)).andExpect(jsonPath("$.length()").value(0));
        as(other, get(ITEMS).param("categoryId", String.valueOf(savory))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Không tìm thấy nhóm món."));
        send(other, post(ITEMS), Map.of("dishCategoryId", savory, "displayName", "X")).andExpect(status().isNotFound());
        send(other, put(ITEMS + "/{id}", savory1), Map.of("displayName", "X")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Không tìm thấy cơ cấu món."));
        as(other, delete(ITEMS + "/{id}", savory1)).andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("select deleted_at is null from meal_package where id = ?", Boolean.class, id)).isTrue();

        mvc.perform(get(PACKAGES)).andExpect(status().isUnauthorized());
        mvc.perform(get(ITEMS)).andExpect(status().isUnauthorized());
        String companyAdmin = bearer(companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        as(companyAdmin, get(PACKAGES)).andExpect(status().isForbidden());
        as(companyAdmin, get(ITEMS)).andExpect(status().isForbidden());
        as(bearer(platformAdmin("admin@n14.vn")), get(PACKAGES)).andExpect(status().isForbidden());
    }
}
