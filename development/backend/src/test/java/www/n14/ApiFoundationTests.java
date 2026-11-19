package www.n14;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import www.n14.entity.menu.MealType;
import org.springframework.beans.factory.annotation.Autowired;
import www.n14.repository.menu.MealTypeRepository;
import www.n14.support.IntegrationTest;

/** Kiểm các bước 0.3 đến 0.5: JWT, phân quyền theo đường dẫn, ProblemDetail, OpenAPI. Chạy trên PostgreSQL thật (profile test). */
class ApiFoundationTests extends IntegrationTest {

    private static final String VALID_BODY = """
            {"name":"Trưa","defaultOpenTime":"14:00:00","defaultCloseTime":"09:00:00","defaultDeliveryTime":"11:15:00"}
            """;

    @Autowired MealTypeRepository mealTypes;

    private String adminToken;

    /** Một tài khoản quản trị cho mỗi test (dữ liệu được dọn trước mỗi test). */
    private String admin() {
        if (adminToken == null) {
            adminToken = bearer(platformAdmin("admin@ecatering.local"));
        }
        return adminToken;
    }

    private String companyAdmin() {
        return bearer(companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
    }

    @Test
    void protectedApiWithoutTokenReturns401() throws Exception {
        mvc.perform(get("/api/account/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void validTokenIdentifiesCurrentUser() throws Exception {
        long id = supplierAccount("tam@phucloc.vn");
        mvc.perform(get("/api/account/me").header("Authorization", bearer(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.roles[0]").value("SUPPLIER_ADMIN"))
                .andExpect(jsonPath("$.organizationName").value("Phúc Lộc"));
    }

    @Test
    void tamperedTokenReturns401() throws Exception {
        mvc.perform(get("/api/account/me").header("Authorization", bearer(supplierAccount("tam@phucloc.vn")) + "x"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminApiRejectsOtherRoles() throws Exception {
        mvc.perform(post("/api/admin/meal-types").header("Authorization", companyAdmin())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCreatesMealTypeAndPublicListShowsIt() throws Exception {
        mvc.perform(post("/api/admin/meal-types").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Trưa"));
        mvc.perform(get("/api/public/meal-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].defaultCloseTime").value("09:00:00"));
    }

    @Test
    void missingFieldReturnsProblemDetailWithMessageFromSpec() throws Exception {
        mvc.perform(post("/api/admin/meal-types").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \",\"defaultOpenTime\":\"14:00:00\",\"defaultCloseTime\":\"09:00:00\",\"defaultDeliveryTime\":\"11:15:00\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Vui lòng nhập tên loại bữa."));
    }

    @Test
    void duplicateNameReturnsBusinessError() throws Exception {
        for (int expected : new int[] {201, 409}) {
            mvc.perform(post("/api/admin/meal-types").header("Authorization", admin())
                            .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                    .andExpect(status().is(expected));
        }
    }

    /** Giờ lưu trong bảng đúng như người dùng nhập; đọc giá trị thô bằng SQL vì ứng dụng tự đọc lại thì lệch hai chiều triệt tiêu nhau. */
    @Test
    void timeColumnsStoreExactLocalTime() throws Exception {
        mvc.perform(post("/api/admin/meal-types").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated());
        String stored = jdbc.queryForObject(
                "select default_open_time || ' ' || default_close_time || ' ' || default_delivery_time from meal_type",
                String.class);
        assertThat(stored).isEqualTo("14:00:00 09:00:00 11:15:00");
    }

    /** Ràng buộc duy nhất là chốt chặn khi kiểm ở service bị vượt qua (hai yêu cầu cùng lúc). */
    @Test
    void databaseRejectsDuplicateNameIgnoringCase() {
        mealTypes.saveAndFlush(new MealType("Trưa", null, null, null));
        assertThatThrownBy(() -> mealTypes.saveAndFlush(new MealType("TRƯA", null, null, null)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void openApiIsPublishedForFrontendTypes() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/public/meal-types']").exists());
    }
}
