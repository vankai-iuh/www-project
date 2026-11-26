package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import tools.jackson.databind.json.JsonMapper;
import www.n14.config.StorageProperties;
import www.n14.dto.menu.DishUsage;
import www.n14.service.menu.DishService;
import www.n14.support.IntegrationTest;

/** UC-25: nhóm món (3e), món (bước 3 đến 5, 3a đến 3d, 4a), chỗ đang dùng (BR-25.5, BR-25.7), ảnh, phân quyền. */
class DishBankTests extends IntegrationTest {

    private static final String DISHES = "/api/menu/dishes";
    private static final String CATEGORIES = "/api/menu/dish-categories";
    private static final String INVALID_FIELDS = "Vui lòng kiểm tra lại các trường được đánh dấu.";
    private static final String DUPLICATE_CATEGORY = "Tên nhóm món đã tồn tại.";
    private static final String DISH_NOT_FOUND = "Không tìm thấy món.";
    private static final String CATEGORY_NOT_FOUND = "Không tìm thấy nhóm món.";
    private static final String NO_CATEGORY = "Món chưa thuộc nhóm món nào nên sẽ không chọn được khi điền thực đơn.";
    private static final String USED_IN_WEEKLY_MENU =
            "Món đã được dùng trong thực đơn tuần nên không xóa được. Bạn có thể chọn Ngừng sử dụng.";
    private static final String USED_AS_DEFAULT =
            "Món đang là món mặc định của thực đơn phục vụ nên không xóa được. Bạn có thể chọn Ngừng sử dụng.";
    private static final String IMAGE_INVALID = "Chỉ chấp nhận ảnh JPG, PNG, tối đa 5 MB.";
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};
    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16};
    private static final byte[] PDF = "%PDF-1.4\n".getBytes();

    @Autowired StorageProperties storage;
    @Autowired JsonMapper json;
    @Autowired DishService dishService;

    long supplierId;
    String supplier;
    long savory;      // MM Món mặn
    long vegetarian;  // MCHAY Món chay
    long stirFry;     // MX Xào
    long company;
    long mealShift;
    long weeklyMenu;

    @BeforeEach
    void setUp() {
        long account = supplierAccount("tam@phucloc.vn");
        supplier = bearer(account);
        supplierId = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class, account);
        savory = category(supplierId, "Món mặn");
        vegetarian = category(supplierId, "Món chay");
        stirFry = category(supplierId, "Xào");
        menuContext();
    }

    // ---- dữ liệu của UC-27, UC-29 chèn thẳng bằng SQL (bảng còn trống ở giai đoạn này) ----

    private long id(String sql, Object... args) {
        return jdbc.queryForObject(sql + " returning id", Long.class, args);
    }

    private long category(long supplier, String name) {
        return id("insert into dish_category (name, status, supplier_id) values (?, 'ACTIVE', ?)",
                name, supplier);
    }

    /** Hợp đồng của nhà cung cấp với một doanh nghiệp, ca Trưa và thực đơn tuần để gắn ô và món mặc định. */
    private void menuContext() {
        long ward = ward("Phường Tân Thuận", "TP. Hồ Chí Minh");
        company = id("insert into company (legal_name, tax_code, status, address_id) values "
                + "('Công ty An Phát', '0399999999', 'ACTIVE', ?)", address("1 Lê Lợi", ward));
        long partnership = id("insert into partnership (status, company_id, supplier_id) values ('ACTIVE', ?, ?)",
                company, supplierId);
        long template = id("insert into contract_template (name) values ('Mẫu chuẩn')");
        long kitchen = id("insert into kitchen (code, name, supplier_id, address_id) values ('B01', 'Bếp 1', ?, ?)",
                supplierId, address("2 Lê Lợi", ward));
        long contract = id("insert into contract (contract_no, status, partnership_id, contract_template_id, kitchen_id, created_at) "
                + "values ('HD-01', 'ACTIVE', ?, ?, ?, now())", partnership, template, kitchen);
        long lunch = id("insert into meal_type (name) values ('Trưa')");
        mealShift = id("insert into meal_shift (contract_id, meal_type_id, open_day_offset, open_time, close_day_offset, "
                + "close_time, delivery_time) values (?, ?, -1, '14:00', 0, '09:00', '11:15')", contract, lunch);
        weeklyMenu = id("insert into weekly_menu (week_start_date, status, contract_id, created_at) "
                + "values (current_date, 'DRAFT', ?, now())", contract);
    }

    /** Ô thực đơn tuần ngày date, dòng "Món mặn 1" thuộc nhóm categoryId, chứa món dishId. */
    private long cell(long dishId, long categoryId, LocalDate date) {
        long shiftDay = shiftDay(date);
        long item = structureItem(categoryId);
        return id("insert into menu_cell (package_code, hidden, shift_day_id, serving_menu_id, dish_structure_item_id, dish_id) "
                + "values ('STD', false, ?, ?, ?, ?)", shiftDay, servingMenu(), item, dishId);
    }

    /** Ngày của ca (V15: một dòng cho mỗi ca và ngày, ba mốc giờ bắt buộc); dùng chung khi đã có. */
    private long shiftDay(LocalDate date) {
        return id("insert into shift_day (service_date, weekly_menu_id, meal_shift_id, open_at, close_at, delivery_at) "
                + "values (?, ?, ?, now(), now(), now()) on conflict (meal_shift_id, service_date) "
                + "do update set service_date = excluded.service_date", date, weeklyMenu, mealShift);
    }

    /** Thực đơn phục vụ STD của ca (V15: mỗi gói một thực đơn phục vụ trong ca); dùng chung khi đã có. */
    private long servingMenu() {
        return id("insert into serving_menu (name, package_code, applicable_weekdays, meal_shift_id) "
                + "values ('Suất thường', 'STD', 'MON', ?) on conflict (meal_shift_id, package_code) where deleted_at is null "
                + "do update set name = excluded.name", mealShift);
    }

    private void defaultDish(long dishId, long categoryId) {
        long menu = servingMenu();
        long item = structureItem(categoryId);
        id("insert into default_dish (serving_menu_id, dish_structure_item_id, dish_id) values (?, ?, ?)",
                menu, item, dishId);
    }

    /** Cơ cấu món "Món mặn 1" của nhóm, dùng chung khi đã có (tên duy nhất trong nhóm, V10). */
    private long structureItem(long categoryId) {
        return id("insert into dish_structure_item (display_name, status, dish_category_id) values ('Món mặn 1', 'ACTIVE', ?) "
                + "on conflict (dish_category_id, lower(display_name)) do update set status = excluded.status", categoryId);
    }

    /** Nhân viên đã chọn món dishId khi đặt món (UC-32): dòng meal_registration_dish. */
    private void registration(long dishId) {
        long department = id("insert into department (name, company_id) values ('Chưa phân loại', ?)", company);
        long employee = id("insert into employee (employee_code, full_name, company_id, department_id) values "
                + "('NV009', 'Lê Văn Bình', ?, ?)", company, department);
        long shiftDay = shiftDay(today().minusDays(7));
        long menu = servingMenu();
        long mealPackage = id("insert into meal_package (code, name, status, supplier_id) values "
                + "('STD', 'Suất thường', 'ACTIVE', ?)", supplierId);
        long portion = id("insert into portion (name, meal_package_id) values ('Phần mặn', ?)", mealPackage);
        long reg = id("insert into meal_registration (status, placed_at, service_date, meal_type_id, employee_id, "
                + "shift_day_id, serving_menu_id, portion_id) select 'PLACED', now(), sd.service_date, ms.meal_type_id, ?, "
                + "sd.id, ?, ? from shift_day sd join meal_shift ms on ms.id = sd.meal_shift_id where sd.id = ?",
                employee, menu, portion, shiftDay);
        jdbc.update("insert into meal_registration_dish (meal_registration_id, dish_id) values (?, ?)", reg, dishId);
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    // ---- gọi API ----

    private ResultActions as(String token, AbstractMockHttpServletRequestBuilder<?> request) throws Exception {
        return mvc.perform(request.header(HttpHeaders.AUTHORIZATION, token));
    }

    private Map<String, Object> dish(String name, List<Long> categoryIds) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("description", "Gà ta kho gừng");
        body.put("categoryIds", categoryIds);
        return body;
    }

    private ResultActions send(String token, AbstractMockHttpServletRequestBuilder<?> request, Object body)
            throws Exception {
        return as(token, request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)));
    }

    private long createDish(String label, List<Long> categoryIds) throws Exception {
        MvcResult r = send(supplier, post(DISHES), dish("Món " + label, categoryIds))
                .andExpect(status().isCreated()).andReturn();
        return ((Number) JsonPath.read(r.getResponse().getContentAsString(), "$.id")).longValue();
    }

    private ResultActions upload(String token, long dishId, String name, byte[] bytes) throws Exception {
        return as(token, multipart(DISHES + "/{id}/image", dishId)
                .file(new MockMultipartFile("file", name, "application/octet-stream", bytes)));
    }

    private Path stored(String key) {
        return storage.root().resolve(key);
    }

    // ---- nhóm món (luồng 3e) ----

    @Test
    void categoriesAreListedInCreationOrderAndNamesAreUnique() throws Exception {
        as(supplier, get(CATEGORIES)).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name").value(org.hamcrest.Matchers.contains("Món mặn", "Món chay", "Xào")))
                .andExpect(jsonPath("$[0].code").doesNotExist());

        send(supplier, post(CATEGORIES), Map.of("name", " Canh ngọt ")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Canh ngọt")).andExpect(jsonPath("$.status").value("ACTIVE"));
        // 3e.2.1: so trùng không phân biệt hoa thường; mã gửi kèm bị bỏ qua (Q-91).
        send(supplier, post(CATEGORIES), Map.of("code", "MM2", "name", "món MẶN")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(DUPLICATE_CATEGORY))
                .andExpect(jsonPath("$.errors.name").value(DUPLICATE_CATEGORY));
        send(supplier, post(CATEGORIES), Map.of("name", " ")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                .andExpect(jsonPath("$.errors.name").value("Vui lòng nhập tên nhóm món."));
        send(supplier, post(CATEGORIES), Map.of("name", "a".repeat(256))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        // Sửa tên: trùng tên nhóm khác thì chặn; đổi hoa thường tên của chính nhóm đó thì được.
        send(supplier, put(CATEGORIES + "/{id}", stirFry), Map.of("name", "Món chay")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.name").value(DUPLICATE_CATEGORY));
        send(supplier, put(CATEGORIES + "/{id}", stirFry), Map.of("name", "XÀO")).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("XÀO"));
        send(supplier, put(CATEGORIES + "/{id}", stirFry), Map.of("name", "")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Vui lòng nhập tên nhóm món."));

        as(supplier, post(CATEGORIES + "/{id}/deactivate", stirFry)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));
        as(supplier, post(CATEGORIES + "/{id}/activate", stirFry)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        as(supplier, post(CATEGORIES + "/{id}/activate", 999_999)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(CATEGORY_NOT_FOUND));
    }

    // ---- món: luồng chính, 4.1, 4a ----

    @Test
    void dishCodeIsIssuedInSequenceAndNeverReused() throws Exception {
        Map<String, Object> body = dish(" Gà kho gừng ", List.of(savory, stirFry));
        body.put("code", "ZZ");   // mã gửi kèm bị bỏ qua (BR-25.1, Q-91)
        send(supplier, post(DISHES), body).andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("M00001")).andExpect(jsonPath("$.name").value("Gà kho gừng"))
                .andExpect(jsonPath("$.status").value("ACTIVE")).andExpect(jsonPath("$.hasImage").value(false))
                .andExpect(jsonPath("$.imageFileKey").doesNotExist())
                .andExpect(jsonPath("$.categories[*].name").value(org.hamcrest.Matchers.contains("Món mặn", "Xào")));
        long second = createDish("Gà chiên", List.of(savory));
        // Món bị xóa giữ số của nó; lưu thất bại không tiêu số.
        as(supplier, delete(DISHES + "/{id}", second)).andExpect(status().isNoContent());
        send(supplier, post(DISHES), dish("Cá kho", List.of())).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(NO_CATEGORY));
        send(supplier, post(DISHES), dish("Cá kho", List.of(savory))).andExpect(jsonPath("$.code").value("M00003"));
        // Mỗi nhà cung cấp một dãy riêng.
        long otherAccount = supplierAccount("lan@baominh.vn");
        long otherSupplier = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class,
                otherAccount);
        send(bearer(otherAccount), post(DISHES), dish("Gà kho", List.of(category(otherSupplier, "Món mặn"))))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.code").value("M00001"));

        send(supplier, post(DISHES), dish("", List.of(savory))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Vui lòng nhập tên món."));
        Map<String, Object> longDescription = dish("Gà", List.of(savory));
        longDescription.put("description", "a".repeat(1001));
        send(supplier, post(DISHES), longDescription).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.description").exists());
        send(supplier, post(DISHES), dish("a".repeat(256), List.of(savory))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
        List<Long> tooMany = new java.util.ArrayList<>(List.of(savory));
        for (long i = 1; i <= 100; i++) {
            tooMany.add(100_000 + i);
        }
        send(supplier, post(DISHES), dish("Gà", tooMany)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.categoryIds").exists());
        assertThat(jdbc.queryForObject("select count(*) from dish where supplier_id = ?", Integer.class, supplierId))
                .isEqualTo(2);
    }

    @Test
    void dishWithoutCategoryNeedsConfirmation() throws Exception {
        send(supplier, post(DISHES), dish("Gà kho", List.of())).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(NO_CATEGORY));
        Map<String, Object> body = dish("Gà kho", null);
        send(supplier, post(DISHES), body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(NO_CATEGORY));
        body.put("confirmNoCategory", true);
        send(supplier, post(DISHES), body).andExpect(status().isCreated())
                .andExpect(jsonPath("$.categories.length()").value(0));
        long id = jdbc.queryForObject("select id from dish where code = 'M00001'", Long.class);
        // 3a: sửa bỏ hết nhóm cũng phải xác nhận.
        send(supplier, put(DISHES + "/{id}", id), dish("Gà kho tộ", List.of(savory))).andExpect(status().isOk());
        send(supplier, put(DISHES + "/{id}", id), dish("Gà kho tộ", List.of())).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(NO_CATEGORY));
    }

    @Test
    void updateIgnoresCodeAndChecksCategoriesBelongToTheSupplier() throws Exception {
        long id = createDish("M01", List.of(savory));
        Map<String, Object> body = dish("Gà kho tộ", List.of(vegetarian));
        body.remove("code");
        send(supplier, put(DISHES + "/{id}", id), body).andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("M00001")).andExpect(jsonPath("$.name").value("Gà kho tộ"))
                .andExpect(jsonPath("$.categories[*].name").value(org.hamcrest.Matchers.contains("Món chay")));
        send(supplier, put(DISHES + "/{id}", id), dish("Gà", List.of(savory))).andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("M00001"));
        send(supplier, put(DISHES + "/{id}", id), dish("Gà", List.of(savory, 999_999L)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").value(CATEGORY_NOT_FOUND));
        send(supplier, put(DISHES + "/{id}", 999_999), dish("Gà", List.of(savory)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").value(DISH_NOT_FOUND));
    }

    // ---- nhóm ngừng dùng (BR-25.6) ----

    @Test
    void inactiveCategoryCannotBeAddedButIsKeptOnExistingDishes() throws Exception {
        long old = createDish("M01", List.of(savory, stirFry));
        long other = createDish("M02", List.of(savory));
        as(supplier, post(CATEGORIES + "/{id}/deactivate", stirFry)).andExpect(status().isOk());

        send(supplier, post(DISHES), dish("Rau xào", List.of(stirFry))).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Nhóm món Xào đã ngừng dùng."));
        send(supplier, put(DISHES + "/{id}", other), dish("Món", List.of(savory, stirFry)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Nhóm món Xào đã ngừng dùng."));
        send(supplier, put(DISHES + "/{id}", old), dish("Gà xào", List.of(savory, stirFry)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categories[1].status").value("INACTIVE"));
        // Bỏ nhóm ngừng dùng thì không thêm lại được.
        send(supplier, put(DISHES + "/{id}", old), dish("Gà xào", List.of(savory))).andExpect(status().isOk());
        send(supplier, put(DISHES + "/{id}", old), dish("Gà xào", List.of(savory, stirFry)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listIsSortedByCodeAndFilteredByCategoryAndStatus() throws Exception {
        long first = createDish("Gà kho", List.of(savory));
        createDish("Cá kho", List.of(savory, vegetarian));
        createDish("Đậu hũ", List.of(vegetarian));
        as(supplier, post(DISHES + "/{id}/deactivate", first)).andExpect(status().isOk());

        as(supplier, get(DISHES)).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code").value(org.hamcrest.Matchers.contains("M00001", "M00002", "M00003")))
                .andExpect(jsonPath("$[1].categories.length()").value(2));
        as(supplier, get(DISHES).param("categoryId", String.valueOf(savory)))
                .andExpect(jsonPath("$[*].code").value(org.hamcrest.Matchers.contains("M00001", "M00002")));
        as(supplier, get(DISHES).param("categoryId", String.valueOf(savory)).param("status", "ACTIVE"))
                .andExpect(jsonPath("$[*].code").value(org.hamcrest.Matchers.contains("M00002")));
        as(supplier, get(DISHES).param("status", "INACTIVE"))
                .andExpect(jsonPath("$[*].code").value(org.hamcrest.Matchers.contains("M00001")));
        as(supplier, get(DISHES).param("categoryId", String.valueOf(stirFry))).andExpect(jsonPath("$.length()").value(0));
        as(supplier, get(DISHES).param("status", "KHAC")).andExpect(status().isBadRequest());
    }

    // ---- bỏ nhóm khi món đang được dùng (3a.2.1, BR-25.7) ----

    @Test
    void removingCategoryUsedFromTodayIsBlockedWithUsage() throws Exception {
        long id = createDish("M01", List.of(savory, stirFry));
        LocalDate tomorrow = today().plusDays(1);
        cell(id, savory, tomorrow);
        cell(id, savory, today());
        cell(id, stirFry, tomorrow);   // ô thuộc nhóm khác không tính cho nhóm Món mặn
        defaultDish(id, savory);

        send(supplier, put(DISHES + "/{id}", id), dish("Gà kho", List.of(stirFry)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Món đang được dùng ở 2 ô và 1 món mặc định thuộc nhóm Món mặn. "
                        + "Vui lòng đổi món ở các chỗ này trước."))
                .andExpect(jsonPath("$.usage.cells.length()").value(2))
                .andExpect(jsonPath("$.usage.cells[0].serviceDate").value(today().toString()))
                .andExpect(jsonPath("$.usage.cells[1].serviceDate").value(tomorrow.toString()))
                .andExpect(jsonPath("$.usage.cells[0].mealTypeName").value("Trưa"))
                .andExpect(jsonPath("$.usage.cells[0].packageCode").value("STD"))
                .andExpect(jsonPath("$.usage.cells[0].structureItemName").value("Món mặn 1"))
                .andExpect(jsonPath("$.usage.defaults[0].servingMenuName").value("Suất thường"))
                .andExpect(jsonPath("$.usage.defaults[0].packageCode").value("STD"))
                .andExpect(jsonPath("$.usage.defaults[0].structureItemName").value("Món mặn 1"));
        assertThat(jdbc.queryForObject("select name from dish where id = ?", String.class, id)).isEqualTo("Món M01");
        // Bỏ nhóm Xào: chỉ đếm ô thuộc nhóm Xào.
        send(supplier, put(DISHES + "/{id}", id), dish("Gà kho", List.of(savory)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Món đang được dùng ở 1 ô và 0 món mặc định thuộc nhóm Xào. "
                        + "Vui lòng đổi món ở các chỗ này trước."));
        // Thêm nhóm luôn được.
        send(supplier, put(DISHES + "/{id}", id), dish("Gà kho", List.of(savory, stirFry, vegetarian)))
                .andExpect(status().isOk());
    }

    @Test
    void cellsOfPastDaysDoNotBlockRemovingCategory() throws Exception {
        long id = createDish("M01", List.of(savory, stirFry));
        cell(id, savory, today().minusDays(1));
        send(supplier, put(DISHES + "/{id}", id), dish("Gà kho", List.of(stirFry))).andExpect(status().isOk())
                .andExpect(jsonPath("$.categories[*].name").value(org.hamcrest.Matchers.contains("Xào")));
    }

    // ---- ngừng sử dụng, dùng lại (3b, 3c) ----

    @Test
    void deactivatingKeepsCellsAndListsUsageFromToday() throws Exception {
        long id = createDish("M01", List.of(savory, stirFry));
        long past = cell(id, savory, today().minusDays(1));
        cell(id, stirFry, today().plusDays(2));
        defaultDish(id, savory);

        as(supplier, post(DISHES + "/{id}/deactivate", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.dish.status").value("INACTIVE"))
                .andExpect(jsonPath("$.usage.cells.length()").value(1))
                .andExpect(jsonPath("$.usage.cells[0].serviceDate").value(today().plusDays(2).toString()))
                .andExpect(jsonPath("$.usage.defaults.length()").value(1));
        assertThat(jdbc.queryForObject("select count(*) from menu_cell where dish_id = ?", Integer.class, id))
                .isEqualTo(2);
        assertThat(jdbc.queryForObject("select dish_id from menu_cell where id = ?", Long.class, past)).isEqualTo(id);

        long unused = createDish("M02", List.of(savory));
        as(supplier, post(DISHES + "/{id}/deactivate", unused)).andExpect(status().isOk())
                .andExpect(jsonPath("$.usage.cells.length()").value(0))
                .andExpect(jsonPath("$.usage.defaults.length()").value(0));

        as(supplier, post(DISHES + "/{id}/activate", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    // ---- xóa (3d, 3d.2.1) ----

    @Test
    void dishUsedInWeeklyMenuOrAsDefaultCannotBeDeleted() throws Exception {
        long inMenu = createDish("M01", List.of(savory));
        cell(inMenu, savory, today().minusDays(30));
        as(supplier, delete(DISHES + "/{id}", inMenu)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(USED_IN_WEEKLY_MENU));

        long asDefault = createDish("M02", List.of(savory));
        defaultDish(asDefault, savory);
        as(supplier, delete(DISHES + "/{id}", asDefault)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(USED_AS_DEFAULT));
        // Món đã được nhân viên chọn khi đặt món (meal_registration_dish) cũng tính là đã dùng.
        long ordered = createDish("M03", List.of(savory));
        registration(ordered);
        as(supplier, delete(DISHES + "/{id}", ordered)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(USED_IN_WEEKLY_MENU));
        assertThat(jdbc.queryForObject("select count(*) from dish", Integer.class)).isEqualTo(3);
    }

    @Test
    void unusedDishIsDeletedWithItsCategoriesAndImage() throws Exception {
        long id = createDish("M01", List.of(savory, stirFry));
        upload(supplier, id, "ga.png", PNG).andExpect(status().isOk());
        String key = jdbc.queryForObject("select image_file_key from dish where id = ?", String.class, id);
        assertThat(Files.exists(stored(key))).isTrue();

        as(supplier, delete(DISHES + "/{id}", id)).andExpect(status().isNoContent());
        assertThat(jdbc.queryForObject("select count(*) from dish", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from dish_dish_category", Integer.class)).isZero();
        assertThat(Files.exists(stored(key))).isFalse();
        as(supplier, delete(DISHES + "/{id}", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(DISH_NOT_FOUND));
        // Mã đã xóa dùng lại được.
        createDish("M01", List.of(savory));
    }

    // ---- ảnh món ----

    @Test
    void imageAcceptsOnlyJpgPngAndReplacesTheOldFile() throws Exception {
        long id = createDish("M01", List.of(savory));
        as(supplier, get(DISHES + "/{id}/image", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Không tìm thấy file."));
        upload(supplier, id, "anh.pdf", PDF).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(IMAGE_INVALID))
                .andExpect(jsonPath("$.errors.file").value(IMAGE_INVALID));
        as(supplier, multipart(DISHES + "/{id}/image", id)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(IMAGE_INVALID));
        upload(supplier, id, "lon.png", Arrays.copyOf(PNG, 5 * 1024 * 1024 + 1)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(IMAGE_INVALID));

        upload(supplier, id, "ga.png", PNG).andExpect(status().isOk()).andExpect(jsonPath("$.hasImage").value(true));
        String first = jdbc.queryForObject("select image_file_key from dish where id = ?", String.class, id);
        MvcResult image = as(supplier, get(DISHES + "/{id}/image", id)).andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/png"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Content-Security-Policy", "default-src 'none'; sandbox")).andReturn();
        assertThat(image.getResponse().getContentAsByteArray()).isEqualTo(PNG);
        assertThat(ContentDisposition.parse(image.getResponse().getHeader(HttpHeaders.CONTENT_DISPOSITION)).isInline())
                .isTrue();

        upload(supplier, id, "ga.jpg", JPG).andExpect(status().isOk());
        assertThat(Files.exists(stored(first))).isFalse();
        as(supplier, get(DISHES + "/{id}/image", id)).andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/jpeg"));
    }

    // ---- tổ chức khác (NFR-10), phân quyền ----

    @Test
    void anotherSupplierCannotSeeOrChangeDishesAndCategories() throws Exception {
        long dishOfF = createDish("M01", List.of(savory));
        upload(supplier, dishOfF, "ga.png", PNG).andExpect(status().isOk());
        long accountG = supplierAccount("lan@bepxanh.vn");
        String g = bearer(accountG);
        long supplierG = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class, accountG);
        long categoryOfG = category(supplierG, "Món mặn");

        as(g, get(DISHES)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        as(g, get(CATEGORIES)).andExpect(jsonPath("$[*].id").value(org.hamcrest.Matchers.contains((int) categoryOfG)));
        send(g, put(DISHES + "/{id}", dishOfF), dish("Đổi tên", List.of(categoryOfG)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").value(DISH_NOT_FOUND));
        as(g, delete(DISHES + "/{id}", dishOfF)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(DISH_NOT_FOUND));
        as(g, get(DISHES + "/{id}/image", dishOfF)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(DISH_NOT_FOUND));
        String keyOfF = jdbc.queryForObject("select image_file_key from dish where id = ?", String.class, dishOfF);
        upload(g, dishOfF, "khac.png", PNG).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(DISH_NOT_FOUND));
        assertThat(jdbc.queryForObject("select image_file_key from dish where id = ?", String.class, dishOfF))
                .isEqualTo(keyOfF);
        as(g, get(DISHES).param("categoryId", String.valueOf(savory))).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        // F gắn nhóm của G cho món của mình: 404, nhóm của món giữ nguyên.
        send(supplier, put(DISHES + "/{id}", dishOfF), dish("Gà", List.of(savory, categoryOfG)))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").value(CATEGORY_NOT_FOUND));
        assertThat(jdbc.queryForList("select dish_category_id from dish_dish_category where dish_id = ?", Long.class,
                dishOfF)).containsExactly(savory);
        as(g, post(DISHES + "/{id}/deactivate", dishOfF)).andExpect(status().isNotFound());
        as(g, post(DISHES + "/{id}/activate", dishOfF)).andExpect(status().isNotFound());
        // Nhóm món của F không gắn được cho món của G, không sửa được.
        send(g, post(DISHES), dish("Gà", List.of(savory))).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(CATEGORY_NOT_FOUND));
        send(g, put(CATEGORIES + "/{id}", savory), Map.of("name", "Đổi")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(CATEGORY_NOT_FOUND));
        as(g, post(CATEGORIES + "/{id}/deactivate", savory)).andExpect(status().isNotFound());
        // Mã món, mã nhóm duy nhất trong từng nhà cung cấp, không trên toàn nền tảng.
        send(g, post(DISHES), dish("Gà", List.of(categoryOfG))).andExpect(status().isCreated());

        assertThat(jdbc.queryForObject("select name from dish where id = ?", String.class, dishOfF)).isEqualTo("Món M01");
        assertThat(jdbc.queryForObject("select status from dish_category where id = ?", String.class, savory))
                .isEqualTo("ACTIVE");
        // Nhóm ngừng dùng của F: G không dùng lại được.
        as(supplier, post(CATEGORIES + "/{id}/deactivate", stirFry)).andExpect(status().isOk());
        as(g, post(CATEGORIES + "/{id}/activate", stirFry)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(CATEGORY_NOT_FOUND));
        assertThat(jdbc.queryForObject("select status from dish_category where id = ?", String.class, stirFry))
                .isEqualTo("INACTIVE");
    }

    /** usageFrom lọc theo nhà cung cấp sở hữu món: gọi với nhà cung cấp khác thì không thấy ô, món mặc định nào. */
    @Test
    void usageIsScopedToTheOwningSupplier() throws Exception {
        long dishOfF = createDish("M01", List.of(savory));
        cell(dishOfF, savory, today().plusDays(1));
        defaultDish(dishOfF, savory);
        long accountG = supplierAccount("lan@bepxanh.vn");
        long supplierG = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class, accountG);

        DishUsage own = dishService.usageFrom(supplierId, dishOfF, null, today());
        assertThat(own.cells()).hasSize(1);
        assertThat(own.defaults()).hasSize(1);
        DishUsage other = dishService.usageFrom(supplierG, dishOfF, null, today());
        assertThat(other.cells()).isEmpty();
        assertThat(other.defaults()).isEmpty();
        assertThat(dishService.usageFrom(supplierG, dishOfF, savory, today()).cells()).isEmpty();
    }

    @Test
    void onlySupplierAdminCanUseDishBankApis() throws Exception {
        List<Supplier<AbstractMockHttpServletRequestBuilder<?>>> requests = List.of(
                () -> get(CATEGORIES),
                () -> post(CATEGORIES).contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"A\",\"name\":\"A\"}"),
                () -> put(CATEGORIES + "/1").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"A\"}"),
                () -> post(CATEGORIES + "/1/deactivate"),
                () -> post(CATEGORIES + "/1/activate"),
                () -> get(DISHES),
                () -> post(DISHES).contentType(MediaType.APPLICATION_JSON).content("{}"),
                () -> put(DISHES + "/1").contentType(MediaType.APPLICATION_JSON).content("{}"),
                () -> post(DISHES + "/1/deactivate"),
                () -> post(DISHES + "/1/activate"),
                () -> delete(DISHES + "/1"),
                () -> multipart(DISHES + "/1/image").file(new MockMultipartFile("file", "a.png", "image/png", PNG)),
                () -> get(DISHES + "/1/image"));
        String company = bearer(companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        String employee = bearer(companyAccount("binh@anphat.vn", "EMPLOYEE", "ACTIVE", "ACTIVE"));
        String admin = bearer(platformAdmin("admin@nentang.vn"));
        for (Supplier<AbstractMockHttpServletRequestBuilder<?>> request : requests) {
            mvc.perform(request.get()).andExpect(status().isUnauthorized());
            as(company, request.get()).andExpect(status().isForbidden());
            as(employee, request.get()).andExpect(status().isForbidden());
            as(admin, request.get()).andExpect(status().isForbidden());
        }
        assertThat(jdbc.queryForObject("select count(*) from dish_category", Integer.class)).isEqualTo(3);
    }
}
