package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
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
import www.n14.repository.menu.MealPackageRepository;
import www.n14.support.IntegrationTest;

/** UC-28 ngoại lệ 12.4 khi hai yêu cầu cùng mã đến gần như cùng lúc: chỉ mục ux_meal_package_supplier_code chặn. */
class MealPackageCodeRaceTests extends IntegrationTest {

    @MockitoSpyBean MealPackageRepository packages;

    @Test
    void duplicatePackageCodeAtCommitGivesFieldError() throws Exception {
        long account = supplierAccount("tam@phucloc.vn");
        long supplierId = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class, account);
        long savory = jdbc.queryForObject("insert into dish_category (code, name, status, supplier_id) values "
                + "('MM', 'Món mặn', 'ACTIVE', ?) returning id", Long.class, supplierId);
        long item = jdbc.queryForObject("insert into dish_structure_item (display_name, status, dish_category_id) "
                + "values ('Món mặn 1', 'ACTIVE', ?) returning id", Long.class, savory);
        // Gói đã xóa vẫn giữ mã.
        jdbc.update("insert into meal_package (code, name, status, supplier_id, deleted_at) values "
                + "('G01', 'Suất thường', 'ACTIVE', ?, now())", supplierId);
        doReturn(false).when(packages).existsBySupplierIdAndCode(anyLong(), anyString());

        mvc.perform(post("/api/menu/packages").header(HttpHeaders.AUTHORIZATION, bearer(account))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"G01\",\"name\":\"Suất mới\",\"portions\":[{\"name\":\"Phần mặn\",\"groups\":"
                                + "[{\"dishCategoryId\":" + savory + ",\"role\":\"MAIN\",\"selectionQuantity\":1,"
                                + "\"structureItemIds\":[" + item + "]}]}]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Mã gói đã tồn tại."))
                .andExpect(jsonPath("$.errors.code").value("Mã gói đã tồn tại."));
        assertThat(jdbc.queryForObject("select count(*) from meal_package", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from portion", Integer.class)).isZero();
    }
}
