package www.n14.supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import www.n14.repository.supplier.InvitationRepository;
import www.n14.support.IntegrationTest;

/**
 * BR-13.2, NFR-07: hai lời mời gửi gần như cùng lúc đều qua bước kiểm của service (spy trả rỗng, giả lập lời mời
 * kia commit ngay sau đó) nên chỉ mục ux_invitation_pending chặn; phải trả đúng câu 2.1.
 */
class InvitationRaceTests extends IntegrationTest {

    @MockitoSpyBean InvitationRepository invitations;

    @Test
    void pendingIndexBlocksSecondInvitation() throws Exception {
        String company = bearer(companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        long supplierId = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class,
                supplierAccount("tam@phucloc.vn"));
        long ward = ward("Phường Bến Thành", "TP. Hồ Chí Minh");
        long meal = jdbc.queryForObject("insert into meal_type (name) values ('Trưa') returning id", Long.class);
        jdbc.update("update supplier set min_capacity = 10, max_capacity = 500 where id = ?", supplierId);
        jdbc.update("insert into supplier_ward (supplier_id, ward_id) values (?, ?)", supplierId, ward);
        jdbc.update("insert into supplier_meal_type (supplier_id, meal_type_id) values (?, ?)", supplierId, meal);
        doReturn(Optional.empty()).when(invitations).findFirstByCompanyIdAndSupplierIdAndStatusIn(anyLong(), anyLong(), any());
        String body = """
                {"supplierId":%d,"contactName":"Nguyễn Thị Lan","contactPhone":"0901234567",
                 "contactEmail":"lan@anphat.vn"}""".formatted(supplierId);

        mvc.perform(post("/api/company/invitations").header(HttpHeaders.AUTHORIZATION, company)
                .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated());
        mvc.perform(post("/api/company/invitations").header(HttpHeaders.AUTHORIZATION, company)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Đã có lời mời đang chờ giữa hai bên."));
        assertThat(jdbc.queryForObject("select count(*) from invitation", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from notification_outbox", Integer.class)).isEqualTo(1);
    }
}
