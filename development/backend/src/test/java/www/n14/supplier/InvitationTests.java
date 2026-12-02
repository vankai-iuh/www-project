package www.n14.supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import www.n14.scheduler.OutboxSender;
import www.n14.service.supplier.InvitationService;
import www.n14.support.IntegrationTest;

/** UC-13, UC-14: gửi, hủy, xem, chấp nhận, từ chối; ngoại lệ, tách tenant, phân quyền, hủy và chấp nhận cùng lúc. */
class InvitationTests extends IntegrationTest {

    static final String COMPANY = "/api/company/invitations";
    static final String SUPPLIER = "/api/supplier/invitations";
    static final String PENDING_EXISTS = "Đã có lời mời đang chờ giữa hai bên.";
    static final String ALREADY_PARTNER = "Doanh nghiệp đang hợp tác với nhà cung cấp này.";
    static final String CONTACT_REQUIRED = "Vui lòng nhập họ tên, số điện thoại và email người liên hệ.";
    static final String CANCELLED = "Lời mời đã bị hủy.";
    static final String NOT_PENDING = "Lời mời không còn ở trạng thái chờ phản hồi.";

    @Autowired InvitationService invitationService;
    @Autowired OutboxSender outboxSender;
    @MockitoBean JavaMailSender mailSender;

    String company;
    long companyId;
    String supplier;
    long supplierId;

    @BeforeEach
    void setUp() {
        long companyAccount = companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        company = bearer(companyAccount);
        companyId = companyOf(companyAccount);
        long supplierAccount = supplierAccount("tam@phucloc.vn");
        supplier = bearer(supplierAccount);
        supplierId = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class, supplierAccount);
        makeVisible(supplierId);
    }

    long companyOf(long account) {
        return jdbc.queryForObject("select e.company_id from user_account u join employee e on e.id = u.employee_id "
                + "where u.id = ?", Long.class, account);
    }

    void makeVisible(long id) {
        long ward = ward("Phường Bến Thành", "TP. Hồ Chí Minh");
        long meal = jdbc.queryForObject("insert into meal_type (name) values ('Trưa') returning id", Long.class);
        jdbc.update("update supplier set min_capacity = 10, max_capacity = 500 where id = ?", id);
        jdbc.update("insert into supplier_ward (supplier_id, ward_id) values (?, ?)", id, ward);
        jdbc.update("insert into supplier_meal_type (supplier_id, meal_type_id) values (?, ?)", id, meal);
    }

    String body(long supplierId) {
        return """
                {"supplierId":%d,"contactName":"Nguyễn Thị Lan","contactPhone":"0901 234 567",
                 "contactEmail":"lan@anphat.vn","requestSampleMenu":true,"requestPriceList":false,
                 "message":"Cần 300 suất trưa"}""".formatted(supplierId);
    }

    ResultActions as(String token, MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.header(HttpHeaders.AUTHORIZATION, token));
    }

    long send() throws Exception {
        MvcResult r = as(company, post(COMPANY).contentType(MediaType.APPLICATION_JSON).content(body(supplierId)))
                .andExpect(status().isCreated()).andReturn();
        return ((Number) JsonPath.read(r.getResponse().getContentAsString(), "$.id")).longValue();
    }

    @Test
    @org.junit.jupiter.api.DisplayName("T9-45 quan hệ hợp tác đã ENDED thì doanh nghiệp gửi lời mời mới được (BR-13.3)")
    void reinviteAfterPartnershipEnded() throws Exception {
        jdbc.update("insert into partnership (started_at, status, company_id, supplier_id) values (now(), 'ENDED', ?, ?)",
                companyId, supplierId);
        send();
    }

    @Test
    void companySendsInvitationAndSupplierIsEmailed() throws Exception {
        as(company, get(COMPANY + "/prefill").param("supplierId", String.valueOf(supplierId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supplier.displayName").value("Phúc Lộc"))
                .andExpect(jsonPath("$.company.legalName").value("Công ty An Phát"))
                .andExpect(jsonPath("$.company.address").value("12 Nguyễn Văn Linh, Phường Tân Thuận, TP. Hồ Chí Minh"))
                .andExpect(jsonPath("$.contact.email").value("lan@anphat.vn"));
        as(company, post(COMPANY).contentType(MediaType.APPLICATION_JSON).content(body(supplierId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Đã gửi lời mời hợp tác tới Phúc Lộc."));
        assertThat(jdbc.queryForObject("select contact_phone || status from invitation", String.class))
                .isEqualTo("0901234567SENT");
        assertThat(jdbc.queryForObject("select subject from notification_outbox where event_type = 'INVITATION_RECEIVED'",
                String.class)).isEqualTo("Lời mời hợp tác mới từ Công ty An Phát");
        as(company, get(COMPANY)).andExpect(jsonPath("$[0].status").value("SENT"))
                .andExpect(jsonPath("$[0].supplierName").value("Phúc Lộc"));
        as(company, get("/api/company/dashboard")).andExpect(jsonPath("$.pendingInvitations").value(1));
    }

    @Test
    @org.junit.jupiter.api.DisplayName("Email lời mời và phản hồi gửi thay tổ chức: tên hiển thị qua nền tảng, Reply-To là email liên hệ hoặc tài khoản NCC")
    void invitationEmailIsSentOnBehalfOfCompany() throws Exception {
        when(mailSender.createMimeMessage()).thenAnswer(i -> new JavaMailSenderImpl().createMimeMessage());
        send();
        outboxSender.sendPending();
        ArgumentCaptor<MimeMessage> mail = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(mail.capture());
        InternetAddress from = (InternetAddress) mail.getValue().getFrom()[0];
        assertThat(from.getPersonal()).isEqualTo("Công ty An Phát qua E-Catering");
        assertThat(from.getAddress()).isEqualTo("no-reply@ecatering.local");
        assertThat(((InternetAddress) mail.getValue().getReplyTo()[0]).getAddress()).isEqualTo("lan@anphat.vn");

        org.mockito.Mockito.clearInvocations(mailSender);
        as(supplier, post(SUPPLIER + "/{id}/accept", jdbc.queryForObject("select id from invitation", Long.class)))
                .andExpect(status().isOk());
        outboxSender.sendPending();
        verify(mailSender).send(mail.capture());
        assertThat(((InternetAddress) mail.getValue().getFrom()[0]).getPersonal()).isEqualTo("Phúc Lộc qua E-Catering");
        assertThat(((InternetAddress) mail.getValue().getReplyTo()[0]).getAddress()).isEqualTo("tam@phucloc.vn");
    }

    @Test
    void secondInvitationAndPartnerAreRejected() throws Exception {
        long id = send();
        as(company, get(COMPANY + "/prefill").param("supplierId", String.valueOf(supplierId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(PENDING_EXISTS))
                .andExpect(jsonPath("$.invitationId").value(id));
        as(company, post(COMPANY).contentType(MediaType.APPLICATION_JSON).content(body(supplierId)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(PENDING_EXISTS));

        as(supplier, post(SUPPLIER + "/{id}/accept", id)).andExpect(status().isOk());
        as(company, get(COMPANY + "/prefill").param("supplierId", String.valueOf(supplierId)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(ALREADY_PARTNER));
        mvc.perform(get("/api/public/suppliers/{id}", supplierId).header(HttpHeaders.AUTHORIZATION, company))
                .andExpect(jsonPath("$.relation").value("PARTNER"));
    }

    @Test
    void invalidRequestsAreRejected() throws Exception {
        as(company, post(COMPANY).contentType(MediaType.APPLICATION_JSON)
                .content("{\"supplierId\":" + supplierId + ",\"contactName\":\" \",\"contactPhone\":\"0901234567\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(CONTACT_REQUIRED))
                .andExpect(jsonPath("$.errors.contactName").value(CONTACT_REQUIRED))
                .andExpect(jsonPath("$.errors.contactEmail").value(CONTACT_REQUIRED));
        String longMessage = body(supplierId).replace("Cần 300 suất trưa", "a".repeat(1001));
        as(company, post(COMPANY).contentType(MediaType.APPLICATION_JSON).content(longMessage))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Lời nhắn tối đa 1000 ký tự."));
        jdbc.update("update supplier set status = 'PENDING_VERIFICATION' where id = ?", supplierId);
        as(company, post(COMPANY).contentType(MediaType.APPLICATION_JSON).content(body(supplierId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Nhà cung cấp hiện không công khai."));
        assertThat(jdbc.queryForObject("select count(*) from invitation", Integer.class)).isZero();
    }

    @Test
    void supplierViewsAcceptsAndCompanyIsNotified() throws Exception {
        long id = send();
        as(supplier, get(SUPPLIER + "/new-count")).andExpect(jsonPath("$.count").value(1));
        as(supplier, get(SUPPLIER)).andExpect(jsonPath("$[0].companyName").value("Công ty An Phát"))
                .andExpect(jsonPath("$[0].status").value("SENT"));
        as(supplier, get(SUPPLIER + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VIEWED"))
                .andExpect(jsonPath("$.company.taxCode").value("0312345678"))
                .andExpect(jsonPath("$.contact.phone").value("0901234567"))
                .andExpect(jsonPath("$.requestSampleMenu").value(true));
        as(supplier, get(SUPPLIER + "/new-count")).andExpect(jsonPath("$.count").value(0));

        as(supplier, post(SUPPLIER + "/{id}/accept", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.partnershipId").isNumber());
        assertThat(jdbc.queryForObject("select status from partnership", String.class)).isEqualTo("ACTIVE");
        assertThat(jdbc.queryForObject("select subject from notification_outbox where event_type = 'INVITATION_ACCEPTED'",
                String.class)).isEqualTo("Phúc Lộc đã chấp nhận lời mời hợp tác");
        as(supplier, post(SUPPLIER + "/{id}/decline", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"Hết năng lực\"}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value("Lời mời đã được phản hồi."));
    }

    @Test
    void declineNeedsReason() throws Exception {
        long id = send();
        as(supplier, post(SUPPLIER + "/{id}/decline", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng nhập lý do từ chối."))
                .andExpect(jsonPath("$.errors.reason").value("Vui lòng nhập lý do từ chối."));
        as(supplier, post(SUPPLIER + "/{id}/decline", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"Không giao tới khu vực này\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DECLINED"));
        as(company, get(COMPANY).param("status", "DECLINED"))
                .andExpect(jsonPath("$[0].declineReason").value("Không giao tới khu vực này"))
                .andExpect(jsonPath("$[0].respondedAt").isNotEmpty());
        as(company, get(COMPANY).param("status", "PENDING")).andExpect(jsonPath("$").isEmpty());
        assertThat(jdbc.queryForObject("select count(*) from partnership", Integer.class)).isZero();
        // Bị từ chối thì gửi lại được.
        send();
    }

    @Test
    void cancelledInvitationCannotBeAnswered() throws Exception {
        long id = send();
        as(company, post(COMPANY + "/{id}/cancel", id))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
        assertThat(jdbc.queryForObject("select count(*) from notification_outbox where event_type = 'INVITATION_CANCELLED'",
                Integer.class)).isEqualTo(1);
        as(supplier, post(SUPPLIER + "/{id}/accept", id))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(CANCELLED));
        as(company, post(COMPANY + "/{id}/cancel", id))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(NOT_PENDING));
    }

    @Test
    void cancelAndAcceptAtTheSameTimeLeaveOneWinner() throws Exception {
        long id = send();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Callable<MvcResult> cancel = () -> as(company, post(COMPANY + "/{id}/cancel", id)).andReturn();
            Callable<MvcResult> accept = () -> as(supplier, post(SUPPLIER + "/{id}/accept", id)).andReturn();
            List<Future<MvcResult>> results = pool.invokeAll(List.of(cancel, accept));
            MvcResult c = results.get(0).get();
            MvcResult a = results.get(1).get();
            String state = jdbc.queryForObject("select status from invitation where id = ?", String.class, id);
            int partnerships = jdbc.queryForObject("select count(*) from partnership", Integer.class);
            if (state.equals("CANCELLED")) {
                assertThat(c.getResponse().getStatus()).isEqualTo(200);
                assertThat(a.getResponse().getStatus()).isEqualTo(409);
                assertThat(a.getResponse().getContentAsString()).contains(CANCELLED);
                assertThat(partnerships).isZero();
            } else {
                assertThat(state).isEqualTo("ACCEPTED");
                assertThat(a.getResponse().getStatus()).isEqualTo(200);
                assertThat(c.getResponse().getStatus()).isEqualTo(409);
                assertThat(c.getResponse().getContentAsString()).contains(NOT_PENDING);
                assertThat(partnerships).isEqualTo(1);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void otherOrganizationsGetNotFound() throws Exception {
        long id = send();
        String otherCompany = bearer(companyAccount("binh@hoaphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        long otherSupplierAccount = jdbc.queryForObject("insert into supplier (legal_name, display_name, status) "
                + "values ('Công ty Khác', 'Khác', 'VERIFIED') returning id", Long.class);
        String otherSupplier = bearer(jdbc.queryForObject("insert into user_account (account_type, email, password_hash, "
                + "full_name, status, supplier_id) values ('SUPPLIER', 'khac@ncc.vn', 'x', 'Khác', 'ACTIVE', ?) "
                + "returning id", Long.class, otherSupplierAccount));

        as(otherCompany, post(COMPANY + "/{id}/cancel", id)).andExpect(status().isNotFound());
        as(otherCompany, get(COMPANY)).andExpect(jsonPath("$").isEmpty());
        as(otherSupplier, get(SUPPLIER + "/{id}", id)).andExpect(status().isNotFound());
        as(otherSupplier, post(SUPPLIER + "/{id}/accept", id)).andExpect(status().isNotFound());
        as(otherSupplier, get(SUPPLIER)).andExpect(jsonPath("$").isEmpty());
        assertThat(jdbc.queryForObject("select status from invitation", String.class)).isEqualTo("SENT");
    }

    @Test
    void rolesAreEnforced() throws Exception {
        mvc.perform(get(COMPANY)).andExpect(status().isUnauthorized());
        as(supplier, get(COMPANY)).andExpect(status().isForbidden());
        as(company, get(SUPPLIER)).andExpect(status().isForbidden());
        String employee = bearer(companyAccount("nv@anphat.vn", "EMPLOYEE", "ACTIVE", "ACTIVE"));
        as(employee, post(COMPANY).contentType(MediaType.APPLICATION_JSON).content(body(supplierId)))
                .andExpect(status().isForbidden());
    }

    @Test
    void lockingCompanyCancelsPendingInvitations() throws Exception {
        long id = send();
        assertThat(jdbc.queryForObject("select count(*) from invitation where status = 'SENT'", Integer.class)).isEqualTo(1);
        assertThat(invitationService.cancelPendingByCompany(companyId)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select status from invitation where id = ?", String.class, id))
                .isEqualTo("CANCELLED");
        as(company, get(COMPANY).param("status", "CANCELLED")).andExpect(jsonPath("$[*].id").value(contains((int) id)));
    }
}
