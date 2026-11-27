package www.n14.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.json.JsonMapper;
import www.n14.support.IntegrationTest;

/** Trang giới thiệu cho khách (design/ui/cong-thong-tin-khach.md mục 10): đọc công khai, quản trị sửa, chống ghi đè. */
class PortalContentTests extends IntegrationTest {

    private static final String ADMIN_URL = "/api/admin/portal-content";
    private static final String PUBLIC_URL = "/api/public/portal-content";

    @Autowired JsonMapper json;

    String admin;
    String seeded;   // nội dung V26; bảng không nằm trong danh sách truncate nên trả lại sau mỗi test

    @BeforeEach
    void setUp() {
        admin = bearer(platformAdmin("admin@nentang.vn"));
        seeded = jdbc.queryForObject("select content::text from portal_content where id = 1", String.class);
    }

    @AfterEach
    void restore() {
        jdbc.update("update portal_content set content = ?::jsonb, updated_by_name = null where id = 1", seeded);
    }

    private ResultActions save(String token, Object content, long version) throws Exception {
        return mvc.perform(put(ADMIN_URL).header(HttpHeaders.AUTHORIZATION, token).contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("content", content, "version", version))));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> current() throws Exception {
        String body = mvc.perform(get(ADMIN_URL).header(HttpHeaders.AUTHORIZATION, admin)).andReturn().getResponse()
                .getContentAsString();
        return json.readValue(body, Map.class);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> home(Map<String, Object> content) {
        return (Map<String, Object>) content.get("home");
    }

    @Test
    @DisplayName("Khách đọc nội dung mặc định của V26 không cần đăng nhập")
    void guestReadsSeededContent() throws Exception {
        mvc.perform(get(PUBLIC_URL)).andExpect(status().isOk())
                .andExpect(jsonPath("$.home.heroTitle").value("Kết nối doanh nghiệp với nhà cung cấp suất ăn công nghiệp"))
                .andExpect(jsonPath("$.home.steps.length()").value(6))
                .andExpect(jsonPath("$.home.faq.length()").value(5))
                .andExpect(jsonPath("$.forCompanies.steps.length()").value(7))
                .andExpect(jsonPath("$.footer.bottomNote").value("Đồ án môn Lập trình WWW Java, Nhóm 14."))
                .andExpect(jsonPath("$.version").doesNotExist());
    }

    @Test
    @DisplayName("Quản trị sửa tiêu đề và câu hỏi: khách thấy ngay, phiên bản tăng, ghi người sửa")
    @SuppressWarnings("unchecked")
    void adminSavesAndGuestSeesIt() throws Exception {
        Map<String, Object> view = current();
        long version = ((Number) view.get("version")).longValue();
        Map<String, Object> content = (Map<String, Object>) view.get("content");
        home(content).put("heroTitle", "Suất ăn cho doanh nghiệp của bạn");
        List<Object> faq = new ArrayList<>((List<Object>) home(content).get("faq"));
        faq.add(Map.of("question", "Nền tảng có ứng dụng điện thoại không?", "answer", "Trang web dùng được trên điện thoại."));
        home(content).put("faq", faq);

        save(admin, content, version).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã lưu nội dung trang giới thiệu."))
                .andExpect(jsonPath("$.portal.version").value(version + 1))
                .andExpect(jsonPath("$.portal.updatedByName").value("Quản trị nền tảng"));
        mvc.perform(get(PUBLIC_URL)).andExpect(jsonPath("$.home.heroTitle").value("Suất ăn cho doanh nghiệp của bạn"))
                .andExpect(jsonPath("$.home.faq.length()").value(6));

        // Lưu lại với phiên bản cũ (người khác vừa lưu): 409, nội dung giữ bản mới.
        home(content).put("heroTitle", "Bản cũ");
        save(admin, content, version).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Nội dung vừa được người khác cập nhật. Vui lòng tải lại để xem bản mới nhất."));
        mvc.perform(get(PUBLIC_URL)).andExpect(jsonPath("$.home.heroTitle").value("Suất ăn cho doanh nghiệp của bạn"));
    }

    @Test
    @DisplayName("Ô trống, quá dài, danh sách rỗng hoặc quá nhiều mục: 400 kèm lỗi theo đường dẫn, không lưu")
    @SuppressWarnings("unchecked")
    void validation() throws Exception {
        Map<String, Object> view = current();
        long version = ((Number) view.get("version")).longValue();
        Map<String, Object> content = (Map<String, Object>) view.get("content");
        home(content).put("heroTitle", "  ");
        home(content).put("heroLead", "x".repeat(501));
        home(content).put("steps", List.of());
        Map<String, Object> company = new java.util.HashMap<>((Map<String, Object>) home(content).get("company"));
        company.put("points", List.of("Ý một", ""));
        home(content).put("company", company);
        ((Map<String, Object>) content.get("forSuppliers")).put("steps", java.util.Collections.nCopies(13, "Bước"));

        save(admin, content, version).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['content.home.heroTitle']").value("Vui lòng nhập nội dung."))
                .andExpect(jsonPath("$.errors['content.home.heroLead']").value("Tối đa 500 ký tự."))
                .andExpect(jsonPath("$.errors['content.home.steps']").value("Cần từ 1 đến 9 mục."))
                .andExpect(jsonPath("$.errors['content.home.company.points[1]']").value("Vui lòng nhập nội dung."))
                .andExpect(jsonPath("$.errors['content.forSuppliers.steps']").value("Cần từ 1 đến 12 mục."));
        assertThat(current().get("version")).isEqualTo(view.get("version"));
    }

    @Test
    @DisplayName("Chỉ quản trị nền tảng được xem bản quản trị và lưu")
    void onlyPlatformAdmin() throws Exception {
        String companyAdmin = bearer(companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        String supplier = bearer(supplierAccount("tam@phucloc.vn"));
        mvc.perform(get(ADMIN_URL)).andExpect(status().isUnauthorized());
        mvc.perform(get(ADMIN_URL).header(HttpHeaders.AUTHORIZATION, companyAdmin)).andExpect(status().isForbidden());
        Map<String, Object> view = current();
        save(supplier, view.get("content"), ((Number) view.get("version")).longValue()).andExpect(status().isForbidden());
        String body = mvc.perform(get(PUBLIC_URL).header(HttpHeaders.AUTHORIZATION, companyAdmin)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat((String) JsonPath.read(body, "$.home.heroTitle")).isNotBlank();
    }
}
