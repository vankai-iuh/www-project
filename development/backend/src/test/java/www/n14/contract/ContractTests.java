package www.n14.contract;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import tools.jackson.databind.json.JsonMapper;
import www.n14.config.StorageProperties;
import www.n14.entity.contract.ContractStatus;
import www.n14.repository.contract.ContractRepository;
import www.n14.scheduler.OutboxSender;
import www.n14.service.contract.ContractRules;
import www.n14.support.IntegrationTest;

/** UC-18 Tạo và gửi hợp đồng, UC-19 Xác nhận hợp đồng (thiết kế đợt 5 mục 9.6 đến 9.8). */
class ContractTests extends IntegrationTest {

    private static final DateTimeFormatter VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";
    private static final String NOT_ELIGIBLE = "Cần có quan hệ hợp tác đang hoạt động và bảng giá đã được doanh "
            + "nghiệp xác nhận trước khi tạo hợp đồng.";
    private static final String NOT_SENT = "Hợp đồng không còn chờ xác nhận.";
    private static final String TEMPLATE = "Hợp đồng cung cấp suất ăn công nghiệp (mẫu chuẩn)";
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0};

    @Autowired JsonMapper json;
    @Autowired ContractRepository contractRepository;
    @Autowired OutboxSender outboxSender;
    @Autowired StorageProperties storage;
    @MockitoBean JavaMailSender mailSender;

    long supplierId, companyId, partnershipId, lunch, dinner, breakfast, companyWard, otherWard, templateId;
    String supplier, company;

    @BeforeEach
    void setUp() {
        long supplierAccount = supplierAccount("tam@phucloc.vn");
        supplier = bearer(supplierAccount);
        supplierId = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class, supplierAccount);
        long companyAccount = companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        company = bearer(companyAccount);
        companyId = companyOf(companyAccount);
        companyWard = jdbc.queryForObject("select a.ward_id from company c join address a on a.id = c.address_id "
                + "where c.id = ?", Long.class, companyId);
        otherWard = ward("Phường Bến Nghé", "TP. Hồ Chí Minh");
        jdbc.update("insert into kitchen (code, name, supplier_id, address_id) values ('B01', 'Bếp Quận 7', ?, ?)",
                supplierId, address("45 Huỳnh Tấn Phát", companyWard));
        jdbc.update("insert into supplier_ward (supplier_id, ward_id) values (?, ?)", supplierId, companyWard);
        lunch = mealType("Trưa");
        dinner = mealType("Tối");
        breakfast = mealType("Sáng");   // nhà cung cấp không phục vụ bữa sáng
        jdbc.update("insert into supplier_meal_type (supplier_id, meal_type_id) values (?, ?), (?, ?)",
                supplierId, lunch, supplierId, dinner);
        partnershipId = partnership(companyId, supplierId);
        // mẫu gieo trong V13; test khác chèn thêm mẫu rỗng và không dọn
        templateId = jdbc.queryForObject("select min(id) from contract_template where name = ?", Long.class, TEMPLATE);
        when(mailSender.createMimeMessage()).thenAnswer(i -> new JavaMailSenderImpl().createMimeMessage());
    }

    // ---- hỗ trợ ----

    private long companyOf(long account) {
        return jdbc.queryForObject("select e.company_id from user_account u join employee e on e.id = u.employee_id "
                + "where u.id = ?", Long.class, account);
    }

    private long partnership(long company, long supplier) {
        return jdbc.queryForObject("insert into partnership (started_at, status, company_id, supplier_id) "
                + "values (now(), 'ACTIVE', ?, ?) returning id", Long.class, company, supplier);
    }

    private long mealType(String name) {
        return jdbc.queryForObject("insert into meal_type (name) values (?) returning id", Long.class, name);
    }

    /** Bảng giá phiên bản 1 đã xác nhận, hiệu lực từ ngày cho trước (UC-17 đã kiểm ở PriceListTests). */
    private void confirmedPriceList(long partnership, LocalDate effective) {
        jdbc.update("insert into price_list_version (version_no, effective_date, status, partnership_id, created_at) "
                + "values (1, ?, 'CONFIRMED', ?, now())", effective, partnership);
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private ResultActions as(String token, AbstractMockHttpServletRequestBuilder<?> request) throws Exception {
        return mvc.perform(request.header(HttpHeaders.AUTHORIZATION, token));
    }

    private ResultActions send(String token, AbstractMockHttpServletRequestBuilder<?> request, Object body)
            throws Exception {
        return as(token, request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)));
    }

    private static long id(ResultActions r, String path) throws Exception {
        return ((Number) JsonPath.read(r.andReturn().getResponse().getContentAsString(), path)).longValue();
    }

    private static String str(ResultActions r, String path) throws Exception {
        return JsonPath.read(r.andReturn().getResponse().getContentAsString(), path);
    }

    private ResultActions createContract() throws Exception {
        return send(supplier, post("/api/supplier/partners/{p}/contracts", partnershipId), Map.of("templateId", templateId));
    }

    private Map<String, Object> body(LocalDate start, LocalDate end, long wardId) {
        Map<String, Object> delivery = new HashMap<>();
        delivery.put("pointName", "Nhà máy An Phát");
        delivery.put("street", "12 Nguyễn Văn Linh");
        delivery.put("wardId", wardId);
        delivery.put("receiverName", "Phạm Văn Bình");
        delivery.put("receiverPhone", "0903 123 456");
        delivery.put("note", null);
        Map<String, Object> b = new HashMap<>();
        b.put("representativeA", "Nguyễn Thị Lan");
        b.put("representativeATitle", "Giám đốc");
        b.put("representativeB", "Trần Văn Tâm");
        b.put("representativeBTitle", "Giám đốc");
        b.put("servingTarget", "Toàn bộ nhân viên khối văn phòng");
        b.put("scopes", List.of(
                Map.of("mealTypeId", lunch, "weekdays", List.of("TUE", "MON", "WED", "THU", "FRI", "SAT"),
                        "expectedMin", 100, "expectedMax", 120),
                Map.of("mealTypeId", dinner, "weekdays", List.of("MON"), "expectedMin", 10, "expectedMax", 10)));
        b.put("delivery", delivery);
        b.put("startDate", start.toString());
        b.put("endDate", end.toString());
        b.put("billingCycle", "MONTH");
        b.put("paymentDueDays", 15);
        b.put("noticeDays", 30);
        b.put("partBText", "Điều 1. Đối tượng hợp đồng.\nĐiều 2. Thực đơn.");
        return b;
    }

    private ResultActions save(long id, Map<String, Object> body) throws Exception {
        return send(supplier, put("/api/supplier/contracts/{id}", id), body);
    }

    /** Hợp đồng đã gửi (SENT) với thời hạn cho trước. */
    private long sentContract(LocalDate start, LocalDate end) throws Exception {
        long id = id(createContract().andExpect(status().isCreated()), "$.contract.id");
        save(id, body(start, end, companyWard)).andExpect(status().isOk());
        as(supplier, post("/api/supplier/contracts/{id}/send", id)).andExpect(status().isOk());
        return id;
    }

    private int outbox(String event) {
        return jdbc.queryForObject("select count(*) from notification_outbox where event_type = ?", Integer.class, event);
    }

    // ---- UC-18 luồng chính, UC-19 xác nhận ----

    @Test
    void supplierCreatesSavesSendsAndCompanyConfirmsThenActivates() throws Exception {
        String year = String.valueOf(today().getYear());
        String no = "HĐ-" + year + "-0001";
        // 2.1: chưa có bảng giá đã xác nhận
        as(supplier, get("/api/supplier/partners/{p}/contract-eligibility", partnershipId))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(NOT_ELIGIBLE));
        createContract().andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(NOT_ELIGIBLE));
        LocalDate priceFrom = today().plusDays(10);
        confirmedPriceList(partnershipId, priceFrom);
        as(supplier, get("/api/supplier/partners/{p}/contract-eligibility", partnershipId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.templates[*].name", hasItem(TEMPLATE)));

        ResultActions created = createContract().andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Đã tạo hợp đồng " + no + "."))
                .andExpect(jsonPath("$.contract.status").value("DRAFT"))
                .andExpect(jsonPath("$.contract.partyA.legalName").value("Công ty An Phát"))
                .andExpect(jsonPath("$.contract.partyB.kitchen.code").value("B01"))
                .andExpect(jsonPath("$.contract.delivery.pointName").value("Công ty An Phát"))
                .andExpect(jsonPath("$.contract.delivery.street").value("12 Nguyễn Văn Linh"))
                .andExpect(jsonPath("$.contract.delivery.wardId").value(companyWard))
                .andExpect(jsonPath("$.contract.startDate").isEmpty())
                .andExpect(jsonPath("$.contract.priceClause").value(
                        "Đơn giá áp dụng theo bảng giá đã được hai bên xác nhận trên hệ thống tại ngày phục vụ."))
                .andExpect(jsonPath("$.contract.supplierMealTypes.length()").value(2));
        long id = id(created, "$.contract.id");
        assertThat(str(created, "$.contract.partBText")).startsWith("Điều 1. Đối tượng hợp đồng.");
        // 2.2: đã có hợp đồng đang soạn
        createContract().andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Đã có hợp đồng đang soạn hoặc chờ xác nhận với doanh nghiệp này."))
                .andExpect(jsonPath("$.contractId").value(id));
        // doanh nghiệp không thấy hợp đồng chưa từng gửi
        as(company, get("/api/company/contracts/{id}", id)).andExpect(status().isNotFound());
        as(company, get("/api/company/contracts")).andExpect(jsonPath("$").isEmpty());
        as(company, get("/api/company/partners/{p}", partnershipId)).andExpect(jsonPath("$.contracts").isEmpty());
        // gửi bản nháp còn thiếu trường: 6.1
        as(supplier, post("/api/supplier/contracts/{id}/send", id)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng kiểm tra lại các trường được đánh dấu."))
                .andExpect(jsonPath("$.errors.startDate").exists());

        // lưu đủ, ngày bắt đầu trước ngày hiệu lực bảng giá, Phường/Xã ngoài khu vực giao: hai cảnh báo
        LocalDate start = today().plusDays(7);
        save(id, body(start, start.plusMonths(6), otherWard)).andExpect(status().isOk())
                .andExpect(jsonPath("$.warnings[0]").value("Địa chỉ giao nằm ngoài khu vực giao đã khai báo."))
                .andExpect(jsonPath("$.warnings[1]").value(
                        "Bảng giá có hiệu lực từ " + VN.format(priceFrom) + ", sau ngày bắt đầu hợp đồng."))
                .andExpect(jsonPath("$.contract.scopes[0].weekdays[0]").value("MON"))
                .andExpect(jsonPath("$.contract.scopes[0].weekdays[1]").value("TUE"))
                .andExpect(jsonPath("$.contract.delivery.receiverPhone").value("0903123456"));
        // lưu lại cùng loại bữa (thay cả tập dòng phạm vi), địa chỉ trong khu vực, chu kỳ Ngày bỏ hạn thanh toán
        Map<String, Object> daily = body(start, start.plusMonths(6), companyWard);
        daily.put("billingCycle", "DAY");
        save(id, daily).andExpect(status().isOk()).andExpect(jsonPath("$.warnings.length()").value(1))
                .andExpect(jsonPath("$.contract.paymentDueDays").isEmpty())
                .andExpect(jsonPath("$.contract.scopes.length()").value(2));

        as(supplier, get("/api/supplier/contracts/{id}/pdf", id)).andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(result -> assertThat(new String(result.getResponse().getContentAsByteArray(), 0, 5))
                        .isEqualTo("%PDF-"));

        as(supplier, post("/api/supplier/contracts/{id}/send", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã gửi hợp đồng " + no + "."))
                .andExpect(jsonPath("$.contract.status").value("SENT"))
                .andExpect(jsonPath("$.contract.hasSentPdf").value(true));
        assertThat(outbox("CONTRACT_SENT")).isEqualTo(1);
        String key = jdbc.queryForObject("select attachment_file_key from notification_outbox "
                + "where event_type = 'CONTRACT_SENT'", String.class);
        assertThat(jdbc.queryForObject("select sent_pdf_key from contract where id = ?", String.class, id)).isEqualTo(key);
        assertThat(Files.isRegularFile(storage.root().resolve(key))).isTrue();
        outboxSender.sendPending();
        ArgumentCaptor<MimeMessage> mail = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(mail.capture());
        assertThat(mail.getValue().getSubject()).isEqualTo("Hợp đồng " + no + " từ Phúc Lộc");
        assertThat(((MimeMultipart) mail.getValue().getContent()).getCount()).isEqualTo(2);   // nội dung, file PDF

        as(supplier, get("/api/supplier/dashboard")).andExpect(jsonPath("$.sentContracts").value(1));
        as(company, get("/api/company/dashboard")).andExpect(jsonPath("$.pendingContracts").value(1));
        as(supplier, get("/api/supplier/partners")).andExpect(jsonPath("$[0].latestContract.contractNo").value(no));
        as(company, get("/api/company/partners/{p}", partnershipId))
                .andExpect(jsonPath("$.contracts[0].status").value("SENT"))
                .andExpect(jsonPath("$.contracts[0].sentEver").value(true));
        as(company, get("/api/company/contracts").param("status", "SENT")).andExpect(jsonPath("$[0].id").value(id));
        as(company, get("/api/company/contracts/{id}/sent-pdf", id)).andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
        as(company, get("/api/company/contracts/{id}/scan", id)).andExpect(status().isNotFound());

        // UC-19: xác nhận kèm bản scan, ngày bắt đầu ở tương lai thành CONFIRMED
        as(company, multipart("/api/company/contracts/{id}/confirm", id)
                .file(new MockMultipartFile("scan", "ban-ky.png", "image/png", PNG))).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(
                        "Hợp đồng " + no + " đã được xác nhận, hiệu lực từ " + VN.format(start) + "."))
                .andExpect(jsonPath("$.contract.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.contract.confirmedByName").value("Nguyễn Thị Lan"))
                .andExpect(jsonPath("$.contract.scanFileName").value("ban-ky.png"));
        assertThat(outbox("CONTRACT_CONFIRMED")).isEqualTo(1);
        as(supplier, get("/api/supplier/contracts/{id}/scan", id)).andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
        assertThat(ContractRules.isSetupOpen(contractRepository.findById(id).orElseThrow())).isTrue();

        // chuyển hiệu lực thủ công (thay tác vụ 00:00)
        as(company, post("/api/company/contracts/{id}/activate", id)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Chưa tới ngày bắt đầu " + VN.format(start) + "."));
        clock.advance(Duration.ofDays(7));
        as(company, post("/api/company/contracts/{id}/activate", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hợp đồng " + no + " đã có hiệu lực."))
                .andExpect(jsonPath("$.contract.status").value("ACTIVE"));
        assertThat(outbox("CONTRACT_ACTIVATED")).isEqualTo(2);   // Admin doanh nghiệp và Admin nhà cung cấp
        as(company, post("/api/company/contracts/{id}/activate", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.contract.status").value("ACTIVE"));
        assertThat(outbox("CONTRACT_ACTIVATED")).isEqualTo(2);
    }

    @Test
    void confirmOnStartDateActivatesImmediately() throws Exception {
        confirmedPriceList(partnershipId, today());
        long id = sentContract(today(), today().plusMonths(1));
        as(company, multipart("/api/company/contracts/{id}/confirm", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hợp đồng HĐ-" + today().getYear() + "-0001 đã có hiệu lực."))
                .andExpect(jsonPath("$.contract.status").value("ACTIVE"))
                .andExpect(jsonPath("$.contract.hasScan").value(false));
        assertThat(outbox("CONTRACT_ACTIVATED")).isEqualTo(2);
    }

    // ---- luồng thay thế 1a, 1b, 1c; UC-19 3a ----

    @Test
    void withdrawRejectResendAndCancel() throws Exception {
        confirmedPriceList(partnershipId, today());
        long id = sentContract(today().plusDays(7), today().plusMonths(6));
        String no = "HĐ-" + today().getYear() + "-0001";
        as(supplier, post("/api/supplier/contracts/{id}/withdraw", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã thu hồi hợp đồng " + no + " về nháp."))
                .andExpect(jsonPath("$.contract.status").value("DRAFT"))
                .andExpect(jsonPath("$.contract.hasSentPdf").value(false));
        assertThat(outbox("CONTRACT_WITHDRAWN")).isEqualTo(1);
        as(supplier, post("/api/supplier/contracts/{id}/withdraw", id)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        // đã từng gửi nên doanh nghiệp vẫn thấy, nhưng không xác nhận được (3.1)
        as(company, get("/api/company/contracts/{id}", id)).andExpect(jsonPath("$.status").value("DRAFT"));
        as(company, multipart("/api/company/contracts/{id}/confirm", id)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(NOT_SENT));
        as(company, get("/api/company/contracts/{id}/sent-pdf", id)).andExpect(status().isNotFound());

        as(supplier, post("/api/supplier/contracts/{id}/send", id)).andExpect(status().isOk());
        assertThat(outbox("CONTRACT_SENT")).isEqualTo(2);
        send(company, post("/api/company/contracts/{id}/reject", id), Map.of("reason", "  "))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Vui lòng nhập lý do từ chối."));
        send(company, post("/api/company/contracts/{id}/reject", id), Map.of("reason", "Sai địa chỉ giao hàng"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Đã từ chối hợp đồng " + no + "."));
        assertThat(outbox("CONTRACT_REJECTED")).isEqualTo(1);
        send(company, post("/api/company/contracts/{id}/reject", id), Map.of("reason", "Lần nữa"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(NOT_SENT));
        // luồng 1a: sửa bản bị từ chối rồi gửi lại
        as(supplier, get("/api/supplier/contracts/{id}", id)).andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.rejectReason").value("Sai địa chỉ giao hàng"));
        save(id, body(today().plusDays(8), today().plusMonths(6), companyWard)).andExpect(status().isOk());
        as(supplier, post("/api/supplier/contracts/{id}/send", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.contract.status").value("SENT"));
        // hủy: chỉ DRAFT, REJECTED; lý do bắt buộc
        send(supplier, post("/api/supplier/contracts/{id}/cancel", id), Map.of("reason", "Lập lại"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        send(company, post("/api/company/contracts/{id}/reject", id), Map.of("reason", "Đổi thời hạn"))
                .andExpect(status().isOk());
        send(supplier, post("/api/supplier/contracts/{id}/cancel", id), Map.of())
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Vui lòng nhập lý do hủy."));
        send(supplier, post("/api/supplier/contracts/{id}/cancel", id), Map.of("reason", "Lập lại theo thời hạn mới"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Đã hủy hợp đồng " + no + "."))
                .andExpect(jsonPath("$.contract.cancelReason").value("Lập lại theo thời hạn mới"));
        assertThat(outbox("CONTRACT_CANCELLED")).isEqualTo(1);
        // số không tái sử dụng; người đại diện điền sẵn từ hợp đồng gần nhất
        createContract().andExpect(status().isCreated())
                .andExpect(jsonPath("$.contract.contractNo").value("HĐ-" + today().getYear() + "-0002"))
                .andExpect(jsonPath("$.contract.partyA.representative").value("Nguyễn Thị Lan"))
                .andExpect(jsonPath("$.contract.partyB.representativeTitle").value("Giám đốc"));
    }

    @Test
    void numbersRunPerSupplier() throws Exception {
        confirmedPriceList(partnershipId, today());
        String first = "HĐ-" + today().getYear() + "-0001";
        createContract().andExpect(status().isCreated()).andExpect(jsonPath("$.contract.contractNo").value(first));
        long otherAccount = supplierAccount("an@bepxanh.vn");
        long otherSupplier = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class,
                otherAccount);
        jdbc.update("insert into kitchen (code, supplier_id, address_id) values ('B01', ?, ?)", otherSupplier,
                address("9 Lê Văn Lương", companyWard));
        long otherPair = partnership(companyId, otherSupplier);
        confirmedPriceList(otherPair, today());
        send(bearer(otherAccount), post("/api/supplier/partners/{p}/contracts", otherPair),
                Map.of("templateId", templateId)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.contract.contractNo").value(first));
    }

    // ---- ngoại lệ ----

    @Test
    void lockedCompanyCannotGetANewContract() throws Exception {   // BR-42.2, UC-42 cùng khóa dòng company
        confirmedPriceList(partnershipId, today());
        jdbc.update("update company set status = 'DISABLED' where id = ?", companyId);
        createContract().andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("select count(*) from contract where partnership_id = ?", Integer.class,
                partnershipId)).isZero();
    }

    @Test
    void saveValidatesFieldsByPath() throws Exception {
        confirmedPriceList(partnershipId, today());
        long id = id(createContract(), "$.contract.id");
        Map<String, Object> bad = body(today().plusDays(7), today().plusDays(7), companyWard);
        bad.put("scopes", List.of(
                Map.of("mealTypeId", breakfast, "weekdays", List.of(), "expectedMin", 5, "expectedMax", 2),
                Map.of("mealTypeId", lunch, "weekdays", List.of("XYZ"), "expectedMin", 0, "expectedMax", 100_001),
                Map.of("mealTypeId", lunch, "weekdays", List.of("MON"), "expectedMin", 1, "expectedMax", 1)));
        @SuppressWarnings("unchecked")
        Map<String, Object> delivery = (Map<String, Object>) bad.get("delivery");
        delivery.put("receiverPhone", "12345");
        bad.put("paymentDueDays", 0);
        bad.put("representativeA", " ");
        bad.put("servingTarget", "Nhà máy\007A");   // ký tự điều khiển làm hỏng bản PDF
        save(id, bad).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng kiểm tra lại các trường được đánh dấu."))
                .andExpect(jsonPath("$.errors.representativeA").value("Vui lòng nhập thông tin này."))
                .andExpect(jsonPath("$.errors.servingTarget").value("Nội dung chứa ký tự không hợp lệ."))
                .andExpect(jsonPath("$.errors['scopes[0].mealTypeId']")
                        .value("Loại bữa không có trong ca phục vụ của nhà cung cấp."))
                .andExpect(jsonPath("$.errors['scopes[0].weekdays']").value("Vui lòng chọn ít nhất một ngày phục vụ."))
                .andExpect(jsonPath("$.errors['scopes[0].expectedMax']")
                        .value("Số suất tối đa không được nhỏ hơn số suất tối thiểu."))
                .andExpect(jsonPath("$.errors['scopes[1].weekdays']").exists())
                .andExpect(jsonPath("$.errors['scopes[1].expectedMin']").value("Số suất dự kiến từ 1 đến 100.000."))
                .andExpect(jsonPath("$.errors['scopes[1].expectedMax']").value("Số suất dự kiến từ 1 đến 100.000."))
                .andExpect(jsonPath("$.errors['scopes[2].mealTypeId']").value("Loại bữa bị trùng."))
                .andExpect(jsonPath("$.errors['delivery.receiverPhone']")
                        .value("Số điện thoại gồm 10 chữ số, bắt đầu bằng 0."))
                .andExpect(jsonPath("$.errors.endDate").value("Ngày kết thúc phải sau ngày bắt đầu."))
                .andExpect(jsonPath("$.errors.paymentDueDays").value("Hạn thanh toán từ 1 đến 90 ngày."));
        assertThat(jdbc.queryForObject("select start_date from contract where id = ?", LocalDate.class, id)).isNull();
    }

    @Test
    void overlappingTermPastStartAndExpiredContract() throws Exception {
        confirmedPriceList(partnershipId, today());
        int year = today().getYear();
        LocalDate start1 = today().plusDays(1);
        LocalDate end1 = today().plusDays(30);
        long first = sentContract(start1, end1);
        as(company, multipart("/api/company/contracts/{id}/confirm", first)).andExpect(status().isOk());
        // hợp đồng kế tiếp khi hợp đồng cũ đã xác nhận (Q-67): thời hạn không được giao
        long second = id(createContract().andExpect(status().isCreated()), "$.contract.id");
        String overlap = "Thời hạn giao với HĐ-" + year + "-0001 (từ " + VN.format(start1) + " đến " + VN.format(end1)
                + "). Ngày bắt đầu phải sau " + VN.format(end1) + ".";
        save(second, body(today().plusDays(20), today().plusDays(60), companyWard)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(overlap)).andExpect(jsonPath("$.errors.startDate").value(overlap));
        save(second, body(end1, today().plusDays(60), companyWard)).andExpect(status().isConflict());
        save(second, body(end1.plusDays(1), today().plusDays(60), companyWard)).andExpect(status().isOk());
        as(supplier, post("/api/supplier/contracts/{id}/send", second)).andExpect(status().isOk());

        // UC-19 4.2: quá ngày kết thúc
        clock.advance(Duration.ofDays(70));
        as(company, multipart("/api/company/contracts/{id}/confirm", second)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Hợp đồng đã quá ngày kết thúc. Vui lòng đề nghị nhà cung cấp lập lại."));
        // UC-18 10.1: ngày bắt đầu ở quá khứ khi gửi
        as(supplier, post("/api/supplier/contracts/{id}/withdraw", second)).andExpect(status().isOk());
        as(supplier, post("/api/supplier/contracts/{id}/send", second)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.startDate").value("Ngày bắt đầu không được ở quá khứ."));
        // quan hệ hợp tác đã kết thúc: 2.1
        jdbc.update("update partnership set status = 'ENDED' where id = ?", partnershipId);
        save(second, body(today().plusDays(1), today().plusDays(60), companyWard)).andExpect(status().isOk());
        as(supplier, post("/api/supplier/contracts/{id}/send", second)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(NOT_ELIGIBLE));
    }

    @Test
    void confirmRejectsInvalidScan() throws Exception {
        confirmedPriceList(partnershipId, today());
        long id = sentContract(today().plusDays(7), today().plusMonths(6));
        as(company, multipart("/api/company/contracts/{id}/confirm", id)
                .file(new MockMultipartFile("scan", "scan.png", "image/png", "not an image".getBytes())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB."))
                .andExpect(jsonPath("$.errors.scan").exists());
        assertThat(contractRepository.findById(id).orElseThrow().getStatus()).isEqualTo(ContractStatus.SENT);
    }

    // ---- phân quyền, tổ chức khác ----

    @Test
    void rolesAndOtherOrganizations() throws Exception {
        confirmedPriceList(partnershipId, today());
        long id = sentContract(today().plusDays(7), today().plusMonths(6));
        mvc.perform(get("/api/supplier/contracts")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/company/contracts")).andExpect(status().isUnauthorized());
        as(company, get("/api/supplier/contracts/{id}", id)).andExpect(status().isForbidden());
        as(supplier, get("/api/company/contracts/{id}", id)).andExpect(status().isForbidden());

        String otherSupplier = bearer(supplierAccount("khac@bep.vn"));
        as(otherSupplier, get("/api/supplier/contracts/{id}", id)).andExpect(status().isNotFound());
        save(id, body(today().plusDays(7), today().plusMonths(6), companyWard)).andExpect(status().isConflict());
        send(otherSupplier, put("/api/supplier/contracts/{id}", id), body(today(), today().plusDays(9), companyWard))
                .andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/contracts/{id}/pdf", id)).andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/contracts/{id}/sent-pdf", id)).andExpect(status().isNotFound());
        as(otherSupplier, post("/api/supplier/contracts/{id}/withdraw", id)).andExpect(status().isNotFound());
        send(otherSupplier, post("/api/supplier/partners/{p}/contracts", partnershipId), Map.of("templateId", templateId))
                .andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/contracts")).andExpect(jsonPath("$").isEmpty());

        String otherCompany = bearer(companyAccount("hoa@binhminh.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        as(otherCompany, get("/api/company/contracts/{id}", id)).andExpect(status().isNotFound());
        as(otherCompany, multipart("/api/company/contracts/{id}/confirm", id)).andExpect(status().isNotFound());
        send(otherCompany, post("/api/company/contracts/{id}/reject", id), Map.of("reason", "x"))
                .andExpect(status().isNotFound());
        as(otherCompany, get("/api/company/contracts")).andExpect(jsonPath("$").isEmpty());
        assertThat(contractRepository.findById(id).orElseThrow().getStatus()).isEqualTo(ContractStatus.SENT);
    }

    // ---- đồng thời (NFR-14) ----

    @Test
    void concurrentConfirmAndWithdrawLetOnlyOneThrough() throws Exception {
        confirmedPriceList(partnershipId, today());
        long id = sentContract(today().plusDays(7), today().plusMonths(6));
        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<Callable<Integer>> calls = List.of(
                () -> mvc.perform(post("/api/company/contracts/{id}/confirm", id)
                        .header(HttpHeaders.AUTHORIZATION, company)).andReturn().getResponse().getStatus(),
                () -> mvc.perform(post("/api/supplier/contracts/{id}/withdraw", id)
                        .header(HttpHeaders.AUTHORIZATION, supplier)).andReturn().getResponse().getStatus());
        List<Future<Integer>> results = new ArrayList<>();
        for (Callable<Integer> call : calls) {
            results.add(pool.submit(call));
        }
        List<Integer> statuses = new ArrayList<>();
        for (Future<Integer> f : results) {
            statuses.add(f.get());
        }
        pool.shutdown();
        assertThat(statuses).containsExactlyInAnyOrder(200, 409);
        assertThat(outbox("CONTRACT_CONFIRMED") + outbox("CONTRACT_WITHDRAWN")).isEqualTo(1);
    }

    @Test
    void contractsCreatedAtOnceGetDistinctConsecutiveNumbers() throws Exception {   // BR-18.9
        int n = 5;
        List<Long> pairs = new ArrayList<>(List.of(partnershipId));
        for (int i = 1; i < n; i++) {
            long other = companyOf(companyAccount("admin" + i + "@congty" + i + ".vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
            pairs.add(partnership(other, supplierId));
        }
        pairs.forEach(p -> confirmedPriceList(p, today()));
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(n);
        List<Future<MvcResult>> results = new ArrayList<>();
        for (long pair : pairs) {
            results.add(pool.submit(() -> {
                go.await();
                return send(supplier, post("/api/supplier/partners/{p}/contracts", pair), Map.of("templateId", templateId))
                        .andReturn();
            }));
        }
        go.countDown();
        List<String> numbers = new ArrayList<>();
        for (Future<MvcResult> f : results) {
            MvcResult r = f.get();
            assertThat(r.getResponse().getStatus()).isEqualTo(201);
            numbers.add(JsonPath.read(r.getResponse().getContentAsString(), "$.contract.contractNo"));
        }
        pool.shutdown();
        int year = today().getYear();
        assertThat(numbers).containsExactlyInAnyOrder(
                java.util.stream.IntStream.rangeClosed(1, n).mapToObj(i -> "HĐ-%d-%04d".formatted(year, i)).toArray(String[]::new));
    }
}
