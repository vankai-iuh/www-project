package www.n14.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import www.n14.config.StorageProperties;
import www.n14.exception.GlobalExceptionHandler;
import www.n14.service.account.RegistrationService;
import www.n14.support.IntegrationTest;

/** UC-02: các trường hợp ở mục 6 của hướng dẫn uc-02 và các ngoại lệ 4.1 đến 4.6, 7.2, luồng 6a, 6b. */
class SupplierRegistrationTests extends IntegrationTest {

    private static final Pattern LINK = Pattern.compile("/activate\\?token=([A-Za-z0-9_-]+)");
    private static final String TAX_CODE = "0301234567";
    private static final String TAX_CODE_TAKEN =
            "Mã số thuế đã được đăng ký. Vui lòng liên hệ quản trị nền tảng để xác minh quyền sở hữu.";
    private static final String FILE_INVALID = "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB.";
    private static final String INVALID_FIELDS = "Vui lòng kiểm tra lại các trường được đánh dấu.";
    private static final byte[] PDF = "%PDF-1.4\n%giay chung nhan\n".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};

    @Autowired RegistrationService registrationService;
    @Autowired StorageProperties storage;
    @Autowired GlobalExceptionHandler exceptionHandler;

    long wardId;

    @BeforeEach
    void setUpCatalog() {
        wardId = ward("Phường Bình Tây", "TP. Hồ Chí Minh");
    }

    private Map<String, String> fields(String taxCode, String email) {
        var f = new LinkedHashMap<String, String>();
        f.put("legalName", "Công ty TNHH Suất ăn Phúc Lộc");
        f.put("taxCode", taxCode);
        f.put("address", "45 Hậu Giang");
        f.put("wardId", String.valueOf(wardId));
        f.put("contactName", "Trần Văn Tâm");
        f.put("email", email);
        f.put("phone", "0908 765 432");
        f.put("password", "MatKhau123");
        return f;
    }

    private static MockMultipartFile file(String field, String name, byte[] content) {
        return new MockMultipartFile(field, name, MediaType.APPLICATION_PDF_VALUE, content);
    }

    private static MockMultipartFile license() {
        return file("businessLicense", "giay-phep.pdf", PDF);
    }

    private ResultActions register(Map<String, String> fields, MockMultipartFile... files) throws Exception {
        MockMultipartHttpServletRequestBuilder request = multipart("/api/public/registrations/supplier");
        Arrays.stream(files).forEach(request::file);
        fields.forEach(request::param);
        return mvc.perform(request);
    }

    private ResultActions register(String taxCode, String email) throws Exception {
        return register(fields(taxCode, email), license());
    }

    private ResultActions activate(String token) throws Exception {
        return mvc.perform(post("/api/public/registrations/activate").contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + token + "\"}"));
    }

    private String latestToken() {
        String body = jdbc.queryForObject("select body from notification_outbox where event_type = 'ACCOUNT_ACTIVATION' "
                + "order by id desc limit 1", String.class);
        Matcher m = LINK.matcher(body);
        assertThat(m.find()).isTrue();
        return m.group(1);
    }

    private List<Path> storedFiles() {
        return jdbc.queryForList("select f.value ->> 'key' from pending_registration p, "
                        + "jsonb_each(p.form_data) f where f.key in ('businessLicense', 'foodSafetyCert') "
                        + "and jsonb_typeof(f.value) = 'object'", String.class)
                .stream().map(k -> storage.root().resolve(k)).toList();
    }

    private long registrationFileCount() throws Exception {
        Path dir = storage.root().resolve("registration");
        if (!Files.isDirectory(dir)) {
            return 0;
        }
        try (var paths = Files.list(dir)) {
            return paths.count();
        }
    }

    private ResultActions login(String email) throws Exception {
        return mvc.perform(post("/api/account/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"MatKhau123\"}"));
    }

    @Test
    void registerThenActivateCreatesSupplierAwaitingVerificationAndNotifiesPlatformAdmins() throws Exception {
        long admin = platformAdmin("admin@nentang.vn");
        var f = fields("0301 234 567", "tam@phucloc.vn");
        f.put("foodSafetyIssuedOn", "2026-01-15");
        f.put("foodSafetyExpiresOn", "2029-01-15");
        register(f, license(), file("foodSafetyCert", "../../attp.pdf", PNG)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Vui lòng kiểm tra email để kích hoạt tài khoản."))
                .andExpect(jsonPath("$.registrationId").isNumber());
        assertThat(jdbc.queryForObject("select subject from notification_outbox", String.class))
                .isEqualTo("Kích hoạt tài khoản nhà cung cấp");
        assertThat(jdbc.queryForObject("select count(*) from supplier", Integer.class)).isZero();

        // File lưu dưới thư mục gốc, tên UUID, đuôi theo loại nhận diện (ảnh PNG đặt tên .pdf thành .png);
        // tên gốc chứa ../ chỉ giữ phần tên file.
        Path root = storage.root().toAbsolutePath().normalize();
        List<Path> stored = storedFiles();
        assertThat(stored).hasSize(2).allSatisfy(p -> {
            assertThat(p.toAbsolutePath().normalize()).startsWith(root.resolve("registration"));
            assertThat(p).exists();
        });
        String licenseKey = jdbc.queryForObject(
                "select form_data -> 'businessLicense' ->> 'key' from pending_registration", String.class);
        String certKey = jdbc.queryForObject(
                "select form_data -> 'foodSafetyCert' ->> 'key' from pending_registration", String.class);
        assertThat(licenseKey).endsWith(".pdf");
        assertThat(certKey).endsWith(".png");

        activate(latestToken()).andExpect(status().isOk()).andExpect(jsonPath("$.message").value(
                "Tài khoản đang chờ xác minh. Bạn có thể chuẩn bị hồ sơ, ngân hàng món và gói suất trong lúc chờ."));

        Map<String, Object> supplier = jdbc.queryForMap("select * from supplier");
        assertThat(supplier).containsEntry("legal_name", "Công ty TNHH Suất ăn Phúc Lộc")
                .containsEntry("tax_code", TAX_CODE).containsEntry("status", "PENDING_VERIFICATION")
                .containsEntry("food_safety_cert_file_key", certKey)
                .containsEntry("food_safety_cert_file_name", "attp.pdf");
        assertThat(supplier.get("food_safety_cert_issued_on").toString()).isEqualTo("2026-01-15");
        assertThat(supplier.get("food_safety_cert_expiry").toString()).isEqualTo("2029-01-15");
        assertThat(jdbc.queryForMap("select k.code, k.name, a.street, a.ward_id from kitchen k "
                        + "join address a on a.id = k.address_id"))
                .containsEntry("code", "B01").containsEntry("name", null)
                .containsEntry("street", "45 Hậu Giang").containsEntry("ward_id", wardId);
        assertThat(jdbc.queryForList("select name from dish_category where status = 'ACTIVE' order by id", String.class))
                .containsExactly("Món mặn", "Món chay", "Cơm", "Canh", "Canh chay", "Xào", "Xào chay", "Tráng miệng");
        long accountId = jdbc.queryForObject("select id from user_account where email = 'tam@phucloc.vn'", Long.class);
        assertThat(jdbc.queryForMap("select status, business_license_file_key, business_license_file_name, "
                        + "user_account_id, submitted_at is not null as submitted from verification_submission"))
                .containsEntry("status", "SUBMITTED").containsEntry("business_license_file_key", licenseKey)
                .containsEntry("business_license_file_name", "giay-phep.pdf")
                .containsEntry("user_account_id", null).containsEntry("submitted", true);   // người xử lý, UC-06
        assertThat(jdbc.queryForMap("select status, supplier_id is not null as linked from user_account where id = ?",
                accountId)).containsEntry("status", "ACTIVE").containsEntry("linked", true);
        assertThat(jdbc.queryForObject("select status from pending_registration", String.class)).isEqualTo("ACTIVATED");
        assertThat(stored).allSatisfy(p -> assertThat(p).exists());

        // BR-02.11: email báo quản trị nền tảng.
        Map<String, Object> notice = jdbc.queryForMap(
                "select subject, body from notification_outbox where user_account_id = ?", admin);
        assertThat(notice).containsEntry("subject", "Yêu cầu xác minh nhà cung cấp mới");
        assertThat((String) notice.get("body")).contains("Công ty TNHH Suất ăn Phúc Lộc").contains(TAX_CODE);

        // BR-02.4: đăng nhập được khi đang chờ xác minh, vai trò Admin NCC.
        MvcResult login = login("tam@phucloc.vn").andExpect(status().isOk()).andReturn();
        String token = JsonPath.read(login.getResponse().getContentAsString(), "$.accessToken");
        mvc.perform(get("/api/account/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles.length()").value(1))
                .andExpect(jsonPath("$.roles[0]").value("SUPPLIER_ADMIN"))
                .andExpect(jsonPath("$.organizationName").value("Công ty TNHH Suất ăn Phúc Lộc"));
        // Admin NCC không vào được API của quản trị nền tảng.
        mvc.perform(post("/api/admin/meal-types").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Bữa khuya\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void pendingSupplierAccountCannotLogIn() throws Exception {
        register(TAX_CODE, "tam@phucloc.vn").andExpect(status().isCreated());
        login("tam@phucloc.vn").andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Tài khoản chưa được kích hoạt. Vui lòng kiểm tra email."));
    }

    @Test
    void jpgIsAcceptedAndStoredWithJpgExtension() throws Exception {
        byte[] jpg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16, 'J', 'F', 'I', 'F'};
        register(fields(TAX_CODE, "tam@phucloc.vn"), file("businessLicense", "giay-phep.jpeg", jpg))
                .andExpect(status().isCreated());
        assertThat(jdbc.queryForObject("select form_data -> 'businessLicense' ->> 'key' from pending_registration",
                String.class)).endsWith(".jpg");
    }

    @Test
    void conversionErrorsUseVietnameseMessages() throws Exception {
        var f = fields(TAX_CODE, "tam@phucloc.vn");
        f.put("wardId", "abc");
        f.put("foodSafetyIssuedOn", "15/01/2026");
        f.put("foodSafetyExpiresOn", "15/01/2029");
        String body = register(f, license(), file("foodSafetyCert", "attp.pdf", PDF))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                .andExpect(jsonPath("$.errors.wardId").value("Vui lòng chọn Phường/Xã."))
                .andExpect(jsonPath("$.errors.foodSafetyIssuedOn").value("Ngày không đúng định dạng."))
                .andExpect(jsonPath("$.errors.foodSafetyExpiresOn").value("Ngày không đúng định dạng."))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(body).doesNotContain("java.");
    }

    @Test
    void originalFileNameIsCleanedOfControlCharactersBackslashAndQuote() throws Exception {
        register(fields(TAX_CODE, "tam@phucloc.vn"), file("businessLicense", "a\\\"b\u0000c\r\n.pdf", PDF))
                .andExpect(status().isCreated());
        assertThat(jdbc.queryForObject("select form_data -> 'businessLicense' ->> 'originalName' "
                + "from pending_registration", String.class)).isEqualTo("abc.pdf");
        activate(latestToken()).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select business_license_file_name from verification_submission", String.class))
                .isEqualTo("abc.pdf");
    }

    @Test
    void missingBusinessLicenseIsMarkedOnItsField() throws Exception {
        register(fields(TAX_CODE, "tam@phucloc.vn"), file("businessLicense", "", new byte[0]))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                .andExpect(jsonPath("$.errors.businessLicense")
                        .value("Vui lòng đính kèm giấy chứng nhận đăng ký kinh doanh."));
        register(fields(TAX_CODE, "tam@phucloc.vn")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.businessLicense").exists());
    }

    @Test
    void executableRenamedToPdfIsRejected() throws Exception {
        byte[] exe = {'M', 'Z', (byte) 0x90, 0, 3, 0, 0, 0};
        register(fields(TAX_CODE, "tam@phucloc.vn"), file("businessLicense", "virus.pdf", exe))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(FILE_INVALID))
                .andExpect(jsonPath("$.errors.businessLicense").value(FILE_INVALID));
        assertThat(jdbc.queryForObject("select count(*) from pending_registration", Integer.class)).isZero();
    }

    @Test
    void fileLargerThan5MbIsRejected() throws Exception {
        byte[] big = Arrays.copyOf(PDF, 5 * 1024 * 1024 + 1);
        var f = fields(TAX_CODE, "tam@phucloc.vn");
        f.put("foodSafetyIssuedOn", "2026-01-15");
        f.put("foodSafetyExpiresOn", "2029-01-15");
        register(f, license(), file("foodSafetyCert", "attp.pdf", big))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(FILE_INVALID))
                .andExpect(jsonPath("$.errors.foodSafetyCert").value(FILE_INVALID))
                .andExpect(jsonPath("$.errors.businessLicense").doesNotExist());
    }

    @Test
    void foodSafetyGroupNeedsFileAndBothDates() throws Exception {
        register(fields(TAX_CODE, "tam@phucloc.vn"), license(), file("foodSafetyCert", "attp.pdf", PDF))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                .andExpect(jsonPath("$.errors.foodSafetyIssuedOn").value("Vui lòng nhập ngày cấp."))
                .andExpect(jsonPath("$.errors.foodSafetyExpiresOn").value("Vui lòng nhập ngày hết hạn."));

        var datesOnly = fields(TAX_CODE, "tam@phucloc.vn");
        datesOnly.put("foodSafetyIssuedOn", "2026-01-15");
        register(datesOnly, license()).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.foodSafetyCert")
                        .value("Vui lòng đính kèm giấy chứng nhận an toàn thực phẩm."));
    }

    @Test
    void expiryMustBeAfterIssueDate() throws Exception {
        for (String expires : List.of("2026-01-14", "2026-01-15")) {
            var f = fields(TAX_CODE, "tam@phucloc.vn");
            f.put("foodSafetyIssuedOn", "2026-01-15");
            f.put("foodSafetyExpiresOn", expires);
            register(f, license(), file("foodSafetyCert", "attp.pdf", PDF))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value("Ngày hết hạn phải sau ngày cấp."))
                    .andExpect(jsonPath("$.errors.foodSafetyExpiresOn").value("Ngày hết hạn phải sau ngày cấp."));
        }
    }

    @Test
    void taxCodeOfCompanyOrPendingCompanyDoesNotBlockSupplier() throws Exception {
        companyAccount("admin@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");   // mã 0312345678
        register("0312345678", "tam@phucloc.vn").andExpect(status().isCreated());

        mvc.perform(post("/api/public/registrations/company").contentType(MediaType.APPLICATION_JSON).content("""
                {"legalName":"Công ty B","taxCode":"%s","address":"1 Lê Lợi","wardId":%d,"workforceSize":50,
                 "contactName":"Lê B","email":"b@congtyb.vn","phone":"0901111111","password":"MatKhau123"}"""
                .formatted(TAX_CODE, wardId))).andExpect(status().isCreated());
        register(TAX_CODE, "nhan@phucloc.vn").andExpect(status().isCreated());
    }

    @Test
    void taxCodeOfActivatedSupplierIsRejected() throws Exception {
        jdbc.update("insert into supplier (legal_name, tax_code, status) values ('Phúc Lộc', ?, 'VERIFIED')", TAX_CODE);
        long files = registrationFileCount();
        register(TAX_CODE, "tam@phucloc.vn").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(TAX_CODE_TAKEN));
        assertThat(registrationFileCount()).isEqualTo(files);
    }

    @Test
    void pendingSupplierTaxCodeShowsMaskedEmailAndResendUsesSupplierSubject() throws Exception {
        register(TAX_CODE, "tam@phucloc.vn");
        long id = jdbc.queryForObject("select id from pending_registration", Long.class);
        long files = registrationFileCount();
        register(TAX_CODE, "khac@phucloc.vn").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Mã số thuế đang chờ kích hoạt. Link kích hoạt đã gửi tới t***@phucloc.vn."))
                .andExpect(jsonPath("$.registrationId").value(id));
        assertThat(registrationFileCount()).isEqualTo(files);

        String first = latestToken();
        clock.advance(Duration.ofMinutes(1));
        mvc.perform(post("/api/public/registrations/{id}/resend", id)).andExpect(status().isNoContent());
        assertThat(jdbc.queryForList("select subject from notification_outbox", String.class))
                .hasSize(2).containsOnly("Kích hoạt tài khoản nhà cung cấp");
        activate(first).andExpect(status().isGone());
        activate(latestToken()).andExpect(status().isOk());
    }

    /** 72 ký tự nhưng 143 byte UTF-8: vượt giới hạn 72 byte của BCrypt. */
    @Test
    void passwordLongerThan72BytesIsMarked() throws Exception {
        var f = fields(TAX_CODE, "tam@phucloc.vn");
        f.put("password", "1" + "Đ".repeat(71));
        register(f, license()).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                .andExpect(jsonPath("$.errors.password").value("Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số."));
    }

    @Test
    void usedEmailIsRejected() throws Exception {
        companyAccount("tam@phucloc.vn", "EMPLOYEE", "ACTIVE", "ACTIVE");
        long files = registrationFileCount();
        register(TAX_CODE, "TAM@phucloc.vn").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Email đã được sử dụng."));
        assertThat(registrationFileCount()).isEqualTo(files);
    }

    @Test
    void activationFailsWhenAnotherSupplierTookTheTaxCodeAndRegistrationIsCancelledWithItsFiles() throws Exception {
        register(TAX_CODE, "tam@phucloc.vn");
        String token = latestToken();
        List<Path> stored = storedFiles();
        jdbc.update("insert into supplier (legal_name, tax_code, status) values ('Phúc Lộc', ?, 'PENDING_VERIFICATION')",
                TAX_CODE);   // nhà cung cấp khác kích hoạt trước
        activate(token).andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(TAX_CODE_TAKEN));
        assertThat(jdbc.queryForObject("select count(*) from pending_registration", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from user_account", Integer.class)).isZero();
        assertThat(stored).hasSize(1).allSatisfy(p -> assertThat(p).doesNotExist());
    }

    @Test
    void registrationsOlderThan7DaysAreCancelledWithTheirFiles() throws Exception {
        register(TAX_CODE, "tam@phucloc.vn");
        List<Path> stored = storedFiles();
        assertThat(stored).hasSize(1).allSatisfy(p -> assertThat(p).exists());
        clock.advance(Duration.ofDays(7).plusMinutes(1));
        assertThat(registrationService.cancelExpired()).isEqualTo(1);
        assertThat(stored).allSatisfy(p -> assertThat(p).doesNotExist());
        register(TAX_CODE, "tam@phucloc.vn").andExpect(status().isCreated());
    }

    /** Request vượt giới hạn multipart bị Spring chặn trước controller; MockMvc không áp giới hạn nên gọi thẳng bộ xử lý. */
    @Test
    void multipartLimitExceededReturnsFileMessage() throws Exception {
        ResponseEntity<Object> response = exceptionHandler.handleException(new MaxUploadSizeExceededException(
                5L * 1024 * 1024), new ServletWebRequest(new MockHttpServletRequest()));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(((ProblemDetail) response.getBody()).getDetail()).isEqualTo(FILE_INVALID);
    }

    @Test
    void openApiDescribesFlatMultipartForm() throws Exception {
        String docs = mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat((String) JsonPath.read(docs, "$.paths['/api/public/registrations/supplier']"
                + ".post.requestBody.content['multipart/form-data'].schema['$ref']"))
                .isEqualTo("#/components/schemas/SupplierRegistrationRequest");
        Map<String, Map<String, Object>> props = JsonPath.read(docs,
                "$.components.schemas.SupplierRegistrationRequest.properties");
        assertThat(props).containsKeys("legalName", "taxCode", "wardId", "businessLicense", "foodSafetyCert",
                "foodSafetyIssuedOn", "foodSafetyExpiresOn");
        assertThat(props.get("foodSafetyIssuedOn")).containsEntry("format", "date");
        assertThat(props.get("businessLicense")).containsEntry("format", "binary");
    }
}
