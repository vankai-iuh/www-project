package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import www.n14.repository.menu.DishCategoryRepository;
import www.n14.repository.menu.DishRepository;
import www.n14.support.IntegrationTest;

/**
 * UC-25 ngoại lệ 4.1, 3e.2.1 khi hai yêu cầu cùng mã đến gần như cùng lúc: bước kiểm của service đã qua (spy trả false,
 * giả lập yêu cầu kia commit ngay sau đó) nên chỉ mục duy nhất chặn ở CSDL. Phải trả đúng câu kèm errors.code.
 */
class DishCodeRaceTests extends IntegrationTest {

    @MockitoSpyBean DishRepository dishes;
    @MockitoSpyBean DishCategoryRepository categories;

    String supplier;
    long savory;

    @BeforeEach
    void setUp() {
        long account = supplierAccount("tam@phucloc.vn");
        supplier = bearer(account);
        long supplierId = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class, account);
        savory = jdbc.queryForObject("insert into dish_category (code, name, status, supplier_id) values "
                + "('MM', 'Món mặn', 'ACTIVE', ?) returning id", Long.class, supplierId);
        jdbc.update("insert into dish (code, name, status, supplier_id) values ('M01', 'Gà kho', 'ACTIVE', ?)", supplierId);
        doReturn(false).when(dishes).existsBySupplierIdAndCode(anyLong(), anyString());
        doReturn(false).when(categories).existsBySupplierIdAndCode(anyLong(), anyString());
    }

    @Test
    void duplicateDishCodeAtCommitGivesFieldError() throws Exception {
        mvc.perform(post("/api/menu/dishes").header(HttpHeaders.AUTHORIZATION, supplier)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"M01\",\"name\":\"Gà chiên\",\"categoryIds\":[" + savory + "]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Mã món đã tồn tại."))
                .andExpect(jsonPath("$.errors.code").value("Mã món đã tồn tại."));
        assertThat(jdbc.queryForObject("select count(*) from dish", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from dish_dish_category", Integer.class)).isZero();
    }

    @Test
    void duplicateCategoryCodeAtCommitGivesFieldError() throws Exception {
        mvc.perform(post("/api/menu/dish-categories").header(HttpHeaders.AUTHORIZATION, supplier)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"MM\",\"name\":\"Món mặn 2\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Mã nhóm món đã tồn tại."))
                .andExpect(jsonPath("$.errors.code").value("Mã nhóm món đã tồn tại."));
        assertThat(jdbc.queryForObject("select count(*) from dish_category", Integer.class)).isEqualTo(1);
    }
}
