package www.n14;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import www.n14.entity.menu.MealType;
import www.n14.repository.menu.MealTypeRepository;
import www.n14.security.JwtService;

/** Kiểm các bước 0.3 đến 0.5: JWT, phân quyền theo đường dẫn, ProblemDetail, OpenAPI. Chạy trên PostgreSQL thật (profile test). */
@SpringBootTest
@ActiveProfiles("test")
class ApiFoundationTests {

    private static final String VALID_BODY = """
            {"name":"Trưa","defaultOpenTime":"14:00:00","defaultCloseTime":"09:00:00","defaultDeliveryTime":"11:15:00"}
            """;

    @Autowired WebApplicationContext context;
    @Autowired JwtService jwtService;
    @Autowired MealTypeRepository mealTypes;
    @Autowired JdbcTemplate jdbc;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        mealTypes.deleteAll();
    }

    @AfterEach
    void tearDown() {
        mealTypes.deleteAll();
    }

    private String bearer(String accountType) {
        return "Bearer " + jwtService.issueAccessToken(7L, accountType);
    }

    @Test
    void protectedApiWithoutTokenReturns401() throws Exception {
        mvc.perform(get("/api/account/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void validTokenIdentifiesCurrentUser() throws Exception {
        mvc.perform(get("/api/account/me").header("Authorization", bearer("SUPPLIER_ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(7))
                .andExpect(jsonPath("$.accountType").value("SUPPLIER_ADMIN"));
    }

    @Test
    void tamperedTokenReturns401() throws Exception {
        mvc.perform(get("/api/account/me").header("Authorization", bearer("SUPPLIER_ADMIN") + "x"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminApiRejectsOtherRoles() throws Exception {
        mvc.perform(post("/api/admin/meal-types").header("Authorization", bearer("COMPANY_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCreatesMealTypeAndPublicListShowsIt() throws Exception {
        mvc.perform(post("/api/admin/meal-types").header("Authorization", bearer("PLATFORM_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Trưa"));
        mvc.perform(get("/api/public/meal-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].defaultCloseTime").value("09:00:00"));
    }

    @Test
    void missingFieldReturnsProblemDetailWithMessageFromSpec() throws Exception {
        mvc.perform(post("/api/admin/meal-types").header("Authorization", bearer("PLATFORM_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \",\"defaultOpenTime\":\"14:00:00\",\"defaultCloseTime\":\"09:00:00\",\"defaultDeliveryTime\":\"11:15:00\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Vui lòng nhập tên loại bữa."));
    }

    @Test
    void duplicateNameReturnsBusinessError() throws Exception {
        for (int expected : new int[] {201, 409}) {
            mvc.perform(post("/api/admin/meal-types").header("Authorization", bearer("PLATFORM_ADMIN"))
                            .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                    .andExpect(status().is(expected));
        }
    }

    /** Giờ lưu trong bảng đúng như người dùng nhập; đọc giá trị thô bằng SQL vì ứng dụng tự đọc lại thì lệch hai chiều triệt tiêu nhau. */
    @Test
    void timeColumnsStoreExactLocalTime() throws Exception {
        mvc.perform(post("/api/admin/meal-types").header("Authorization", bearer("PLATFORM_ADMIN"))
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
