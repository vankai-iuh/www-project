package www.n14.supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import www.n14.entity.supplier.Supplier;
import www.n14.service.supplier.SupplierSearchService;
import www.n14.support.IntegrationTest;

/** UC-12: điều kiện hiển thị, bộ lọc, khu vực mặc định, tìm không dấu, sắp NULLS LAST, hồ sơ, ảnh công khai. */
class SupplierSearchTests extends IntegrationTest {

    static final String SEARCH = "/api/public/suppliers";
    static final String NOT_PUBLIC = "Nhà cung cấp hiện không công khai.";

    @Autowired SupplierSearchService searchService;

    long lunch;
    long dinner;
    long otherWard;
    long companyWard;
    String company;

    @BeforeEach
    void setUp() {
        lunch = jdbc.queryForObject("insert into meal_type (name) values ('Trưa') returning id", Long.class);
        dinner = jdbc.queryForObject("insert into meal_type (name) values ('Tối') returning id", Long.class);
        long account = companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        company = bearer(account);
        companyWard = jdbc.queryForObject("select a.ward_id from user_account u join employee e on e.id = u.employee_id "
                + "join company c on c.id = e.company_id join address a on a.id = c.address_id where u.id = ?",
                Long.class, account);
        otherWard = ward("Phường Bến Thành", "TP. Hồ Chí Minh");
    }

    /** Nhà cung cấp đủ điều kiện hiển thị (BR-12.1), search_text tính như Java. */
    long supplier(String displayName, String legalName, long ward, int maxCapacity, boolean vegetarian, long mealType) {
        long id = jdbc.queryForObject("insert into supplier (legal_name, display_name, status, min_capacity, max_capacity, "
                + "serves_savory, serves_vegetarian, search_text) values (?, ?, 'VERIFIED', 10, ?, true, ?, ?) returning id",
                Long.class, legalName, displayName, maxCapacity, vegetarian,
                Supplier.searchKey(displayName) + " " + Supplier.searchKey(legalName));
        jdbc.update("insert into supplier_ward (supplier_id, ward_id) values (?, ?)", id, ward);
        jdbc.update("insert into supplier_meal_type (supplier_id, meal_type_id) values (?, ?)", id, mealType);
        return id;
    }

    void price(long supplierId, String code, int samplePrice) {
        long pkg = jdbc.queryForObject("insert into meal_package (code, name, status, supplier_id) values "
                + "(?, ?, 'ACTIVE', ?) returning id", Long.class, code, "Gói " + code, supplierId);
        jdbc.update("insert into template_price_item (sample_price, supplier_id, meal_package_id) values (?, ?, ?)",
                samplePrice, supplierId, pkg);
    }

    @Test
    void guestSeesOnlyVisibleSuppliersSortedByPriceWithNullsLast() throws Exception {
        long cheap = supplier("Bếp Sạch", "Công ty Bếp Sạch", otherWard, 500, false, lunch);
        long dear = supplier("An Lành", "Công ty An Lành", otherWard, 500, false, lunch);
        long noPrice = supplier("Cơm Nhà", "Công ty Cơm Nhà", otherWard, 500, false, lunch);
        price(cheap, "G01", 30000);
        price(cheap, "G02", 45000);
        price(dear, "G01", 40000);
        long hidden = supplier("Chờ Xác Minh", "Công ty Chờ", otherWard, 500, false, lunch);
        jdbc.update("update supplier set status = 'PENDING_VERIFICATION' where id = ?", hidden);
        long incomplete = supplier("Thiếu Năng Lực", "Công ty Thiếu", otherWard, 500, false, lunch);
        jdbc.update("update supplier set min_capacity = null where id = ?", incomplete);

        mvc.perform(get(SEARCH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id").value(contains((int) cheap, (int) dear, (int) noPrice)))
                .andExpect(jsonPath("$.items[0].minPrice").value(30000))
                .andExpect(jsonPath("$.items[0].maxPrice").value(45000))
                .andExpect(jsonPath("$.items[0].verified").value(true))
                .andExpect(jsonPath("$.items[0].deliveryWards[0]").value("Phường Bến Thành"))
                .andExpect(jsonPath("$.items[0].mealTypes[0]").value("Trưa"))
                .andExpect(jsonPath("$.items[2].minPrice").value(nullValue()))
                .andExpect(jsonPath("$.totalItems").value(3))
                .andExpect(jsonPath("$.defaultWard").value(nullValue()));
        mvc.perform(get(SEARCH).param("sort", "price_desc"))
                .andExpect(jsonPath("$.items[*].id").value(contains((int) dear, (int) cheap, (int) noPrice)));
        mvc.perform(get(SEARCH).param("sort", "cheapest")).andExpect(status().isBadRequest());
    }

    @Test
    void expiredTokenOnPublicApiIs401ButInactiveAccountIsGuest() throws Exception {
        long account = companyAccount("hai@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        clock.advance(Duration.ofHours(-1));          // token cấp cách đây 1 giờ, hạn 15 phút
        String expired = bearer(account);
        clock.reset();
        mvc.perform(get(SEARCH).header(HttpHeaders.AUTHORIZATION, expired)).andExpect(status().isUnauthorized());

        String valid = bearer(account);
        jdbc.update("update user_account set status = 'DISABLED' where id = ?", account);
        mvc.perform(get(SEARCH).header(HttpHeaders.AUTHORIZATION, valid)).andExpect(status().isOk());
    }

    @Test
    void filtersCapacityVegetarianMealTypeAndPrice() throws Exception {
        long big = supplier("Lớn", "Công ty Lớn", otherWard, 800, true, dinner);
        long small = supplier("Nhỏ", "Công ty Nhỏ", otherWard, 100, false, lunch);
        price(big, "G01", 50000);
        price(small, "G01", 30000);

        mvc.perform(get(SEARCH).param("minCapacity", "200")).andExpect(jsonPath("$.items[*].id").value(contains((int) big)));
        mvc.perform(get(SEARCH).param("vegetarian", "true")).andExpect(jsonPath("$.items[*].id").value(contains((int) big)));
        mvc.perform(get(SEARCH).param("mealTypeId", String.valueOf(lunch)))
                .andExpect(jsonPath("$.items[*].id").value(contains((int) small)));
        mvc.perform(get(SEARCH).param("maxPrice", "40000")).andExpect(jsonPath("$.items[*].id").value(contains((int) small)));
        mvc.perform(get(SEARCH).param("wardId", String.valueOf(companyWard)))
                .andExpect(jsonPath("$.items").isEmpty());
        mvc.perform(get(SEARCH).param("minCapacity", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Giá trị không hợp lệ."));
    }

    @Test
    void provinceWithoutWardKeepsOnlySuppliersDeliveringInThatProvince() throws Exception {
        supplier("Bếp Sài Gòn", "Công ty Bếp Sài Gòn", otherWard, 500, false, lunch);
        long anGiangWard = ward("Phường Long Xuyên", "An Giang");
        long anGiang = jdbc.queryForObject("select province_id from ward where id = ?", Long.class, anGiangWard);
        long emptyProvince = jdbc.queryForObject("select province_id from ward where id = ?", Long.class,
                ward("Phường Rạch Giá", "Kiên Giang"));
        long ag = supplier("Bếp An Giang", "Công ty Bếp An Giang", anGiangWard, 500, false, lunch);

        mvc.perform(get(SEARCH).param("wardId", "").param("provinceId", String.valueOf(anGiang)))
                .andExpect(jsonPath("$.items[*].id").value(contains((int) ag)));
        mvc.perform(get(SEARCH).param("wardId", "").param("provinceId", String.valueOf(emptyProvince)))
                .andExpect(jsonPath("$.items").isEmpty());
        mvc.perform(get(SEARCH).param("wardId", "")).andExpect(jsonPath("$.totalItems").value(2));
    }

    @Test
    void softDeletedPackagePriceIsIgnored() throws Exception {
        long withDeleted = supplier("Có Gói Xóa", "Công ty Có Gói Xóa", otherWard, 500, false, lunch);
        long plain = supplier("Bình Thường", "Công ty Bình Thường", otherWard, 500, false, lunch);
        price(withDeleted, "G01", 20000);
        price(withDeleted, "G02", 50000);
        price(plain, "G01", 30000);
        jdbc.update("update meal_package set deleted_at = now() where supplier_id = ? and code = 'G01'", withDeleted);

        mvc.perform(get(SEARCH))
                .andExpect(jsonPath("$.items[*].id").value(contains((int) plain, (int) withDeleted)))
                .andExpect(jsonPath("$.items[1].minPrice").value(50000))
                .andExpect(jsonPath("$.items[1].maxPrice").value(50000));
        mvc.perform(get(SEARCH).param("maxPrice", "25000")).andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void tooLongKeywordIsRejected() throws Exception {
        mvc.perform(get(SEARCH).param("q", "a".repeat(256)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Giá trị không hợp lệ."));
    }

    @Test
    void supplierWithoutSamplePriceDoesNotMatchPriceFilter() throws Exception {
        supplier("Chưa Giá", "Công ty Chưa Giá", otherWard, 500, false, lunch);
        mvc.perform(get(SEARCH).param("maxPrice", "1000000")).andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void companyAdminGetsDefaultWardUnlessKeywordOrExplicitEmptyWard() throws Exception {
        long near = supplier("Gần Nhà", "Công ty Gần", companyWard, 500, false, lunch);
        long far = supplier("Xa Nhà", "Công ty Xa", otherWard, 500, false, lunch);

        mvc.perform(get(SEARCH).header(HttpHeaders.AUTHORIZATION, company))
                .andExpect(jsonPath("$.defaultWard.id").value(companyWard))
                .andExpect(jsonPath("$.defaultWard.provinceName").value("TP. Hồ Chí Minh"))
                .andExpect(jsonPath("$.items[*].id").value(contains((int) near)));
        mvc.perform(get(SEARCH).header(HttpHeaders.AUTHORIZATION, company).param("wardId", ""))
                .andExpect(jsonPath("$.totalItems").value(2));
        mvc.perform(get(SEARCH).header(HttpHeaders.AUTHORIZATION, company).param("q", "xa"))
                .andExpect(jsonPath("$.items[*].id").value(contains((int) far)));
    }

    @Test
    void keywordMatchesWithoutAccentsAndCaseOnDisplayOrLegalName() throws Exception {
        long phucLoc = supplier("Phúc Lộc", "Công ty TNHH Suất ăn Đông Á", otherWard, 500, false, lunch);
        supplier("An Lành", "Công ty An Lành", otherWard, 500, false, lunch);

        mvc.perform(get(SEARCH).param("q", "phuc loc")).andExpect(jsonPath("$.items[*].id").value(contains((int) phucLoc)));
        mvc.perform(get(SEARCH).param("q", "PHÚC")).andExpect(jsonPath("$.items[*].id").value(contains((int) phucLoc)));
        mvc.perform(get(SEARCH).param("q", "dong a")).andExpect(jsonPath("$.items[*].id").value(contains((int) phucLoc)));
        mvc.perform(get(SEARCH).param("q", "%")).andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void searchTextIsFilledForOldRowsAndRefreshedWhenProfileIsSaved() throws Exception {
        long account = supplierAccount("tam@phucloc.vn");
        long id = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class, account);
        searchService.fillMissingSearchText();
        assertThat(jdbc.queryForObject("select search_text from supplier where id = ?", String.class, id))
                .isEqualTo("phuc loc cong ty suat an phuc loc");

        jdbc.update("insert into kitchen (code, supplier_id, address_id) values ('B01', ?, ?)", id,
                address("45 Hậu Giang", otherWard));
        String body = """
                {"displayName":"Bếp Hồng Đức","minCapacity":10,"maxCapacity":500,"servesSavory":true,
                 "servesVegetarian":false,"deliveryWardIds":[%d],"mealTypeIds":[%d],
                 "kitchen":{"name":"Bếp chính","address":"45 Hậu Giang","wardId":%d}}"""
                .formatted(otherWard, lunch, otherWard);
        mvc.perform(put("/api/supplier/profile").header(HttpHeaders.AUTHORIZATION, bearer(account))
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk());
        mvc.perform(get(SEARCH).param("q", "hong duc")).andExpect(jsonPath("$.items[*].id").value(contains((int) id)));
    }

    @Test
    void profileHidesInternalDataAndShowsSamplePackages() throws Exception {
        long id = supplier("Phúc Lộc", "Công ty Phúc Lộc", otherWard, 500, true, lunch);
        jdbc.update("update supplier set tax_code = '0301234567', verified_at = now() where id = ?", id);
        price(id, "G01", 35000);

        mvc.perform(get(SEARCH + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Phúc Lộc"))
                .andExpect(jsonPath("$.relation").value("GUEST"))
                .andExpect(jsonPath("$.samplePackages[0].code").value("G01"))
                .andExpect(jsonPath("$.samplePackages[0].samplePrice").value(35000))
                .andExpect(jsonPath("$.minPrice").value(35000))
                .andExpect(jsonPath("$.deliveryWards[0].name").value("Phường Bến Thành"))
                .andExpect(content().string(not(containsString("0301234567"))))
                .andExpect(content().string(not(containsString("Công ty Phúc Lộc"))));
        mvc.perform(get(SEARCH + "/{id}", id).header(HttpHeaders.AUTHORIZATION, company))
                .andExpect(jsonPath("$.relation").value("NONE"));
        // Token sai hoặc hết hạn trên API công khai: 401 để frontend làm mới token (khách không gửi token).
        mvc.perform(get(SEARCH + "/{id}", id).header(HttpHeaders.AUTHORIZATION, "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void hiddenProfileIsNotFoundExceptForActivePartner() throws Exception {
        long id = supplier("Phúc Lộc", "Công ty Phúc Lộc", otherWard, 500, false, lunch);
        jdbc.update("delete from supplier_meal_type where supplier_id = ?", id);
        long companyId = jdbc.queryForObject("select id from company", Long.class);

        for (MockHttpServletRequestBuilder r : List.of(get(SEARCH + "/{id}", id),
                get(SEARCH + "/{id}", id).header(HttpHeaders.AUTHORIZATION, company),
                get(SEARCH + "/{id}/avatar", id), get(SEARCH + "/{id}/menu-photos/{p}", id, 1))) {
            mvc.perform(r).andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").value(NOT_PUBLIC));
        }
        mvc.perform(get(SEARCH + "/{id}", 999999)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(NOT_PUBLIC));

        jdbc.update("insert into partnership (company_id, supplier_id, status, started_at) values (?, ?, 'ACTIVE', now())",
                companyId, id);
        mvc.perform(get(SEARCH + "/{id}", id).header(HttpHeaders.AUTHORIZATION, company))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.relation").value("PARTNER"));
        mvc.perform(get(SEARCH + "/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void pagesHoldTwentyCards() throws Exception {
        for (int i = 0; i < 21; i++) {
            supplier("NCC " + (100 + i), "Công ty " + i, otherWard, 500, false, lunch);
        }
        mvc.perform(get(SEARCH)).andExpect(jsonPath("$.items.length()").value(20))
                .andExpect(jsonPath("$.totalPages").value(2)).andExpect(jsonPath("$.totalItems").value(21));
        mvc.perform(get(SEARCH).param("page", "1")).andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.page").value(1));
    }
}
