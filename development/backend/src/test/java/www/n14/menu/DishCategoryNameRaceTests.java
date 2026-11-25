package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import www.n14.repository.menu.DishCategoryRepository;
import www.n14.support.IntegrationTest;

/**
 * UC-25 ngoại lệ 3e.2.1 khi hai yêu cầu cùng tên nhóm đến gần như cùng lúc: bước kiểm của service đã qua (spy trả false)
 * nên chỉ mục ux_dish_category_supplier_name chặn ở CSDL. Phải trả đúng câu kèm errors.name (Q-91).
 */
class DishCategoryNameRaceTests extends IntegrationTest {

    @MockitoSpyBean DishCategoryRepository categories;

    @Test
    void duplicateCategoryNameAtCommitGivesFieldError() throws Exception {
        long account = supplierAccount("tam@phucloc.vn");
        long supplierId = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class, account);
        jdbc.update("insert into dish_category (name, status, supplier_id) values ('Món mặn', 'ACTIVE', ?)", supplierId);
        doReturn(false).when(categories).nameTaken(anyLong(), anyString(), any());

        mvc.perform(post("/api/menu/dish-categories").header(HttpHeaders.AUTHORIZATION, bearer(account))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"MÓN MẶN\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Tên nhóm món đã tồn tại."))
                .andExpect(jsonPath("$.errors.name").value("Tên nhóm món đã tồn tại."));
        assertThat(jdbc.queryForObject("select count(*) from dish_category", Integer.class)).isEqualTo(1);
    }
}
