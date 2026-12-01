package www.n14.supplier;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import www.n14.support.IntegrationTest;

/** Tìm kiếm ngữ nghĩa, bước 8: cấu hình mặc định tắt Spring AI, API quản trị báo rõ thay vì lỗi 500. */
class SupplierSemanticSearchDisabledTests extends IntegrationTest {

    @Test
    void adminApiReportsDisabled() throws Exception {
        String admin = bearer(platformAdmin("admin@n14.vn"));

        mvc.perform(get("/api/admin/supplier-embeddings").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false));
        mvc.perform(post("/api/admin/supplier-embeddings/sync").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Tìm kiếm ngữ nghĩa đang tắt."));
    }
}
