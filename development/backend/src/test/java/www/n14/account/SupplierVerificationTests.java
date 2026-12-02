package www.n14.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import www.n14.config.StorageProperties;
import www.n14.support.IntegrationTest;

/** UC-06: luồng chính, luồng 5a, ngoại lệ 5a.2.1, NFR-14, tải file, trang tổng quan quản trị, phân quyền. */
class SupplierVerificationTests extends IntegrationTest {

    private static final String BASE = "/api/admin/supplier-verifications";
    private static final Pattern LINK = Pattern.compile("/activate\\?token=([A-Za-z0-9_-]+)");
    private static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";
    private static final String INVALID_FIELDS = "Vui lòng kiểm tra lại các trường được đánh dấu.";
    private static final String FILE_NOT_FOUND = "Không tìm thấy file.";
    private static final byte[] PDF = "%PDF-1.4\n%giay chung nhan\n".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};

    @Autowired StorageProperties storage;

    long adminId;
    String admin;
    long wardId;

    @BeforeEach
    void setUp() {
        adminId = platformAdmin("admin@nentang.vn");
        admin = bearer(adminId);
        wardId = ward("Phường Bình Tây", "TP. Hồ Chí Minh");
    }

    /** Nhà cung cấp qua API đăng ký và kích hoạt (UC-02): có bếp, tài khoản, file thật trên đĩa. */
    private long registeredSupplier(String taxCode, String email, boolean withFoodSafetyCert) throws Exception {
        var request = multipart("/api/public/registrations/supplier")
                .file(new MockMultipartFile("businessLicense", "giấy \"phép\".pdf", "application/pdf", PDF))
                .param("legalName", "Công ty Suất ăn " + taxCode).param("taxCode", taxCode)
                .param("address", "45 Hậu Giang").param("wardId", String.valueOf(wardId))
                .param("contactName", "Trần Văn Tâm").param("email", email).param("phone", "0908765432")
                .param("password", "MatKhau123");
        if (withFoodSafetyCert) {
            request.file(new MockMultipartFile("foodSafetyCert", "attp.png", "image/png", PNG))
                    .param("foodSafetyIssuedOn", "2026-01-15").param("foodSafetyExpiresOn", "2029-01-15");
        }
        mvc.perform(request).andExpect(status().isCreated());
        String body = jdbc.queryForObject("select body from notification_outbox where event_type = 'ACCOUNT_ACTIVATION' "
                + "order by id desc limit 1", String.class);
        Matcher m = LINK.matcher(body);
        assertThat(m.find()).isTrue();
        mvc.perform(post("/api/public/registrations/activate").contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + m.group(1) + "\"}")).andExpect(status().isOk());
        return jdbc.queryForObject("select id from supplier where tax_code = ?", Long.class, taxCode);
    }

    private long pendingSupplier(String taxCode) {
        return jdbc.queryForObject("insert into supplier (legal_name, tax_code, status) values (?, ?, "
                + "'PENDING_VERIFICATION') returning id", Long.class, "Công ty " + taxCode, taxCode);
    }

    private long submission(long supplierId, String status, Instant submittedAt) {
        return jdbc.queryForObject("insert into verification_submission (supplier_id, status, submitted_at, "
                + "business_license_file_key, business_license_file_name) values (?, ?, ?, 'registration/x.pdf', "
                + "'gp.pdf') returning id", Long.class, supplierId, status, Timestamp.from(submittedAt));
    }

    private long latestSubmission(long supplierId) {
        return jdbc.queryForObject("select id from verification_submission where supplier_id = ? "
                + "order by submitted_at desc, id desc limit 1", Long.class, supplierId);
    }

    private ResultActions as(String token, MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.header(HttpHeaders.AUTHORIZATION, token));
    }

    private ResultActions verify(long supplierId, long submissionId) throws Exception {
        return as(admin, post(BASE + "/{s}/submissions/{v}/verify", supplierId, submissionId));
    }

    private ResultActions reject(long supplierId, long submissionId, String body) throws Exception {
        return as(admin, post(BASE + "/{s}/submissions/{v}/reject", supplierId, submissionId)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void listShowsOnlyLatestPendingSubmissionsOldestFirst() throws Exception {
        as(admin, get(BASE)).andExpect(status().isOk()).andExpect(content().json("[]"));   // ngoại lệ 2.1

        Instant now = clock.instant();
        long resubmitted = pendingSupplier("0300000001");
        submission(resubmitted, "NEEDS_INFO", now.minus(Duration.ofDays(5)));
        long latest = submission(resubmitted, "RESUBMITTED", now.minus(Duration.ofDays(1)));
        long first = pendingSupplier("0300000002");
        long firstSubmission = submission(first, "SUBMITTED", now.minus(Duration.ofDays(3)));
        long waitingForInfo = pendingSupplier("0300000003");
        submission(waitingForInfo, "SUBMITTED", now.minus(Duration.ofDays(9)));
        submission(waitingForInfo, "NEEDS_INFO", now.minus(Duration.ofDays(8)));
        long verified = jdbc.queryForObject("insert into supplier (legal_name, tax_code, status) values "
                + "('Đã xác minh', '0300000004', 'VERIFIED') returning id", Long.class);
        submission(verified, "SUBMITTED", now.minus(Duration.ofDays(10)));

        as(admin, get(BASE)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].supplierId").value(first))
                .andExpect(jsonPath("$[0].submissionId").value(firstSubmission))
                .andExpect(jsonPath("$[0].legalName").value("Công ty 0300000002"))
                .andExpect(jsonPath("$[0].taxCode").value("0300000002"))
                .andExpect(jsonPath("$[0].status").value("SUBMITTED"))
                .andExpect(jsonPath("$[0].submittedAt").isNotEmpty())
                .andExpect(jsonPath("$[1].supplierId").value(resubmitted))
                .andExpect(jsonPath("$[1].submissionId").value(latest))
                .andExpect(jsonPath("$[1].status").value("RESUBMITTED"));
    }

    @Test
    void detailShowsProfileContactCertificateAndHistoryNewestFirst() throws Exception {
        long supplier = registeredSupplier("0301234567", "tam@phucloc.vn", true);
        long rejected = latestSubmission(supplier);
        reject(supplier, rejected, "{\"reason\":\"  Thiếu trang 2  \"}").andExpect(status().isOk());
        long resubmitted = submission(supplier, "RESUBMITTED", clock.instant().plusSeconds(60));

        as(admin, get(BASE + "/{id}", supplier)).andExpect(status().isOk())
                .andExpect(jsonPath("$.supplierId").value(supplier))
                .andExpect(jsonPath("$.legalName").value("Công ty Suất ăn 0301234567"))
                .andExpect(jsonPath("$.taxCode").value("0301234567"))
                .andExpect(jsonPath("$.supplierStatus").value("PENDING_VERIFICATION"))
                .andExpect(jsonPath("$.kitchen.address").value("45 Hậu Giang"))
                .andExpect(jsonPath("$.kitchen.wardName").value("Phường Bình Tây"))
                .andExpect(jsonPath("$.kitchen.provinceName").value("TP. Hồ Chí Minh"))
                .andExpect(jsonPath("$.contact.fullName").value("Trần Văn Tâm"))
                .andExpect(jsonPath("$.contact.email").value("tam@phucloc.vn"))
                .andExpect(jsonPath("$.contact.phone").isNotEmpty())
                .andExpect(jsonPath("$.foodSafetyCert.fileName").value("attp.png"))
                .andExpect(jsonPath("$.foodSafetyCert.issuedOn").value("2026-01-15"))
                .andExpect(jsonPath("$.foodSafetyCert.expiresOn").value("2029-01-15"))
                .andExpect(jsonPath("$.submissions.length()").value(2))
                .andExpect(jsonPath("$.submissions[0].submissionId").value(resubmitted))
                .andExpect(jsonPath("$.submissions[0].status").value("RESUBMITTED"))
                .andExpect(jsonPath("$.submissions[0].reviewerName").doesNotExist())
                .andExpect(jsonPath("$.submissions[1].submissionId").value(rejected))
                .andExpect(jsonPath("$.submissions[1].status").value("NEEDS_INFO"))
                .andExpect(jsonPath("$.submissions[1].reason").value("Thiếu trang 2"))
                .andExpect(jsonPath("$.submissions[1].reviewerName").value("Quản trị nền tảng"))
                .andExpect(jsonPath("$.submissions[1].reviewedAt").isNotEmpty())
                .andExpect(jsonPath("$.submissions[1].businessLicenseFileName").value("giấy phép.pdf"));
        String body = as(admin, get(BASE + "/{id}", supplier)).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        assertThat(body).doesNotContain("registration/").doesNotContain("FileKey");

        as(admin, get(BASE + "/{id}", 999_999)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Không tìm thấy nhà cung cấp."));
    }

    @Test
    void adminSeesProfilePreviewAndImagesOfSupplierNotYetPublic() throws Exception {
        long supplier = registeredSupplier("0301234567", "tam@phucloc.vn", true);
        long other = registeredSupplier("0307654321", "lan@bepxanh.vn", false);
        mvc.perform(get("/api/public/suppliers/{id}", supplier)).andExpect(status().isNotFound());

        as(admin, get(BASE + "/{id}/profile", supplier)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(supplier))
                .andExpect(jsonPath("$.kitchen.address").value(org.hamcrest.Matchers.containsString("45 Hậu Giang")))
                .andExpect(jsonPath("$.servesSavory").isBoolean())
                .andExpect(jsonPath("$.foodSafetyCertValid").value(true))
                .andExpect(jsonPath("$.hasAvatar").value(false))
                .andExpect(jsonPath("$.relation").value("GUEST"));
        as(admin, get(BASE + "/{id}/profile", 999_999)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Không tìm thấy nhà cung cấp."));

        as(admin, get(BASE + "/{id}/avatar", supplier)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(FILE_NOT_FOUND));
        jdbc.update("update supplier set avatar_file_key = food_safety_cert_file_key, avatar_file_name = 'a.png' "
                + "where id = ?", supplier);
        as(admin, get(BASE + "/{id}/avatar", supplier)).andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/png"));

        long photo = jdbc.queryForObject("insert into supplier_menu_photo (supplier_id, file_key, file_name, sort_order, created_at) "
                + "select id, avatar_file_key, 'm.png', 0, now() from supplier where id = ? returning id", Long.class, supplier);
        as(admin, get(BASE + "/{s}/menu-photos/{p}", supplier, photo)).andExpect(status().isOk());
        // Ảnh của nhà cung cấp này không đọc được qua đường dẫn của nhà cung cấp khác.
        as(admin, get(BASE + "/{s}/menu-photos/{p}", other, photo)).andExpect(status().isNotFound());
    }

    @Test
    void supplierWithoutFoodSafetyCertHasNullCertAndNoFile() throws Exception {
        long supplier = registeredSupplier("0301234567", "tam@phucloc.vn", false);
        as(admin, get(BASE + "/{id}", supplier)).andExpect(status().isOk())
                .andExpect(jsonPath("$.foodSafetyCert").doesNotExist());
        as(admin, get(BASE + "/{id}/food-safety-cert", supplier)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(FILE_NOT_FOUND));
    }

    @Test
    void filesAreServedAsAttachmentsOnlyThroughTheirOwnSupplier() throws Exception {
        long supplier = registeredSupplier("0301234567", "tam@phucloc.vn", true);
        long other = registeredSupplier("0307654321", "lan@bepxanh.vn", false);
        long submissionId = latestSubmission(supplier);

        MvcResult license = as(admin, get(BASE + "/{s}/submissions/{v}/business-license", supplier, submissionId))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "application/pdf"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andReturn();
        assertThat(license.getResponse().getContentAsByteArray()).isEqualTo(PDF);
        ContentDisposition disposition = ContentDisposition.parse(
                license.getResponse().getHeader(HttpHeaders.CONTENT_DISPOSITION));
        assertThat(disposition.isAttachment()).isTrue();
        assertThat(disposition.getFilename()).isEqualTo("giấy phép.pdf");   // dấu " đã bỏ lúc lưu

        MvcResult cert = as(admin, get(BASE + "/{s}/food-safety-cert", supplier)).andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/png"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff")).andReturn();
        assertThat(ContentDisposition.parse(cert.getResponse().getHeader(HttpHeaders.CONTENT_DISPOSITION))
                .getFilename()).isEqualTo("attp.png");

        // Lần gửi của nhà cung cấp này không đọc được qua đường dẫn của nhà cung cấp khác.
        as(admin, get(BASE + "/{s}/submissions/{v}/business-license", other, submissionId))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").value(FILE_NOT_FOUND));

        // File mất trên đĩa.
        String key = jdbc.queryForObject("select business_license_file_key from verification_submission where id = ?",
                String.class, submissionId);
        Files.delete(storage.root().resolve(key));
        as(admin, get(BASE + "/{s}/submissions/{v}/business-license", supplier, submissionId))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.detail").value(FILE_NOT_FOUND));
    }

    @Test
    void verifyMarksSubmissionAndSupplierVerifiedAndEmailsSupplier() throws Exception {
        long supplier = registeredSupplier("0301234567", "tam@phucloc.vn", false);
        long submissionId = latestSubmission(supplier);
        long account = jdbc.queryForObject("select id from user_account where email = 'tam@phucloc.vn'", Long.class);

        verify(supplier, submissionId).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã xác minh nhà cung cấp."));

        Map<String, Object> s = jdbc.queryForMap("select status, reason, user_account_id, reviewed_at, version "
                + "from verification_submission where id = ?", submissionId);
        assertThat(s).containsEntry("status", "VERIFIED").containsEntry("reason", null)
                .containsEntry("user_account_id", adminId).containsEntry("version", 1L);
        assertThat(((Timestamp) s.get("reviewed_at")).toInstant()).isCloseTo(clock.instant(), within(1, ChronoUnit.MICROS));
        Map<String, Object> sup = jdbc.queryForMap("select status, verified_at from supplier where id = ?", supplier);
        assertThat(sup).containsEntry("status", "VERIFIED");
        assertThat(((Timestamp) sup.get("verified_at")).toInstant()).isCloseTo(clock.instant(), within(1, ChronoUnit.MICROS));

        Map<String, Object> mail = jdbc.queryForMap("select user_account_id, subject, body from notification_outbox "
                + "where event_type = 'SUPPLIER_VERIFIED'");
        assertThat(mail).containsEntry("user_account_id", account)
                .containsEntry("subject", "Tài khoản nhà cung cấp đã được xác minh");
        assertThat((String) mail.get("body")).contains("Tài khoản đã được xác minh và hiện trên trang tìm kiếm.");

        as(admin, get(BASE)).andExpect(content().json("[]"));
        verify(supplier, submissionId).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        reject(supplier, submissionId, "{\"reason\":\"Muộn\"}").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));
    }

    /** NFR-14: hai quản trị xử lý cùng lúc; dù ai đọc trước, đúng một người thành công, người kia nhận 409. */
    @Test
    void concurrentVerifyAndRejectLetOnlyOneWin() throws Exception {
        long supplier = pendingSupplier("0300000001");
        long submissionId = submission(supplier, "SUBMITTED", clock.instant());
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<MvcResult>> results = List.of(
                    pool.submit(() -> {
                        start.await();
                        return verify(supplier, submissionId).andReturn();
                    }),
                    pool.submit(() -> {
                        start.await();
                        return reject(supplier, submissionId, "{\"reason\":\"Thiếu\"}").andReturn();
                    }));
            start.countDown();
            List<Integer> codes = new ArrayList<>();
            for (Future<MvcResult> f : results) {
                MvcResult r = f.get(30, TimeUnit.SECONDS);
                codes.add(r.getResponse().getStatus());
                if (r.getResponse().getStatus() == 409) {
                    assertThat(r.getResponse().getContentAsString(StandardCharsets.UTF_8)).contains(STATE_CHANGED);
                }
            }
            assertThat(codes).containsExactlyInAnyOrder(200, 409);
        } finally {
            pool.shutdownNow();
        }
        assertThat(jdbc.queryForObject("select version from verification_submission", Long.class)).isEqualTo(1L);
    }

    @Test
    void rejectNeedsReasonOfAtMost1000Characters() throws Exception {
        long supplier = pendingSupplier("0300000001");
        long submissionId = submission(supplier, "SUBMITTED", clock.instant());
        for (String body : List.of("{}", "{\"reason\":\"   \"}")) {
            reject(supplier, submissionId, body).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                    .andExpect(jsonPath("$.errors.reason").value("Vui lòng nhập lý do từ chối."));
        }
        reject(supplier, submissionId, "{\"reason\":\"" + "a".repeat(1001) + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.reason").value("Lý do tối đa 1000 ký tự."));
        assertThat(jdbc.queryForObject("select status from verification_submission", String.class))
                .isEqualTo("SUBMITTED");
        reject(supplier, submissionId, "{\"reason\":\"" + "a".repeat(1000) + "\"}").andExpect(status().isOk());
    }

    @Test
    void rejectAsksForMoreInfoKeepsSupplierPendingAndEmailsReason() throws Exception {
        long supplier = registeredSupplier("0301234567", "tam@phucloc.vn", false);
        long submissionId = latestSubmission(supplier);
        long account = jdbc.queryForObject("select id from user_account where email = 'tam@phucloc.vn'", Long.class);

        reject(supplier, submissionId, "{\"reason\":\"Ảnh giấy phép bị mờ <b>\"}").andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã gửi yêu cầu bổ sung."));

        Map<String, Object> s = jdbc.queryForMap("select status, reason, user_account_id, reviewed_at is not null "
                + "as reviewed from verification_submission where id = ?", submissionId);
        assertThat(s).containsEntry("status", "NEEDS_INFO").containsEntry("reason", "Ảnh giấy phép bị mờ <b>")
                .containsEntry("user_account_id", adminId).containsEntry("reviewed", true);
        assertThat(jdbc.queryForMap("select status, verified_at from supplier where id = ?", supplier))
                .containsEntry("status", "PENDING_VERIFICATION").containsEntry("verified_at", null);
        Map<String, Object> mail = jdbc.queryForMap("select user_account_id, subject, body from notification_outbox "
                + "where event_type = 'SUPPLIER_NEEDS_INFO'");
        assertThat(mail).containsEntry("user_account_id", account)
                .containsEntry("subject", "Hồ sơ nhà cung cấp cần bổ sung");
        assertThat((String) mail.get("body")).contains("Hồ sơ cần bổ sung: Ảnh giấy phép bị mờ &lt;b&gt;.");

        as(admin, get(BASE)).andExpect(content().json("[]"));
        verify(supplier, submissionId).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));

        // Sau khi gửi lại (UC-11), lần gửi cũ không xét được nữa; lần gửi mới thì được.
        long resubmitted = submission(supplier, "RESUBMITTED", clock.instant().plusSeconds(60));
        jdbc.update("update verification_submission set status = 'SUBMITTED' where id = ?", submissionId);
        verify(supplier, submissionId).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        verify(supplier, resubmitted).andExpect(status().isOk());
    }

    /** Mẫu email tự thêm dấu chấm: lý do kết thúc bằng dấu câu không thành "..", lý do lưu nguyên văn. */
    @Test
    void rejectEmailDoesNotDoubleTheFinalPunctuation() throws Exception {
        long supplier = registeredSupplier("0301234567", "tam@phucloc.vn", false);
        long submissionId = latestSubmission(supplier);
        reject(supplier, submissionId, "{\"reason\":\"Thiếu trang 2!?. \"}").andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select reason from verification_submission where id = ?", String.class,
                submissionId)).isEqualTo("Thiếu trang 2!?.");
        String body = jdbc.queryForObject("select body from notification_outbox where event_type = "
                + "'SUPPLIER_NEEDS_INFO'", String.class);
        assertThat(body).contains("Hồ sơ cần bổ sung: Thiếu trang 2.<").doesNotContain("2..").doesNotContain("2!");
    }

    @Test
    void nonNumericIdInPathGivesVietnameseMessage() throws Exception {
        for (MockHttpServletRequestBuilder request : List.of(get(BASE + "/abc"),
                get(BASE + "/1/submissions/x/business-license"), post(BASE + "/abc/submissions/1/verify"))) {
            String body = as(admin, request).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value("Giá trị không hợp lệ."))
                    .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
            assertThat(body).doesNotContain("java.").doesNotContain("Failed to convert").doesNotContain("long");
        }
    }

    /** Tài khoản Admin NCC của chính nhà cung cấp đang chờ không tự xác minh được mình. */
    @Test
    void pendingSupplierCannotVerifyItself() throws Exception {
        long supplier = registeredSupplier("0301234567", "tam@phucloc.vn", false);
        long submissionId = latestSubmission(supplier);
        String own = bearer(jdbc.queryForObject("select id from user_account where email = 'tam@phucloc.vn'",
                Long.class));
        as(own, post(BASE + "/{s}/submissions/{v}/verify", supplier, submissionId)).andExpect(status().isForbidden());
        as(own, post(BASE + "/{s}/submissions/{v}/reject", supplier, submissionId)
                .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"x\"}"))
                .andExpect(status().isForbidden());
        assertThat(jdbc.queryForObject("select status from verification_submission where id = ?", String.class,
                submissionId)).isEqualTo("SUBMITTED");
        assertThat(jdbc.queryForObject("select status from supplier where id = ?", String.class, supplier))
                .isEqualTo("PENDING_VERIFICATION");
    }

    /** Lần gửi của nhà cung cấp B không xử lý được qua đường dẫn của nhà cung cấp A; không đổi trạng thái của ai. */
    @Test
    void submissionOfAnotherSupplierCannotBeReviewed() throws Exception {
        long a = pendingSupplier("0300000001");
        long aSubmission = submission(a, "SUBMITTED", clock.instant());
        long b = pendingSupplier("0300000002");
        long bSubmission = submission(b, "SUBMITTED", clock.instant());
        verify(a, bSubmission).andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        reject(a, bSubmission, "{\"reason\":\"x\"}").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        assertThat(jdbc.queryForList("select status from verification_submission where id in (?, ?)", String.class,
                aSubmission, bSubmission)).containsOnly("SUBMITTED");
        assertThat(jdbc.queryForList("select status from supplier where id in (?, ?)", String.class, a, b))
                .containsOnly("PENDING_VERIFICATION");
        assertThat(jdbc.queryForObject("select count(*) from notification_outbox where event_type like 'SUPPLIER_%' "
                + "and event_type <> 'SUPPLIER_VERIFICATION_REQUEST'", Integer.class)).isZero();
    }

    @Test
    void dashboardCountsAndShowsAtMostFiveOldestPending() throws Exception {
        as(admin, get("/api/admin/dashboard")).andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingVerifications").value(0))
                .andExpect(jsonPath("$.verificationQueue.length()").value(0))
                .andExpect(jsonPath("$.recentLockEvents.length()").value(0));

        Instant now = clock.instant();
        long oldest = 0;
        for (int i = 1; i <= 6; i++) {
            long s = pendingSupplier("030000000" + i);
            submission(s, i == 6 ? "RESUBMITTED" : "SUBMITTED", now.minus(Duration.ofDays(10 - i)));
            oldest = i == 1 ? s : oldest;
        }
        long needsInfo = pendingSupplier("0300000099");
        submission(needsInfo, "NEEDS_INFO", now);
        jdbc.update("insert into supplier (legal_name, tax_code, status) values ('A', '0300000077', 'VERIFIED')");
        companyAccount("a@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        companyAccount("b@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        companyAccount("c@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "DISABLED");

        as(admin, get("/api/admin/dashboard")).andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingVerifications").value(6))
                .andExpect(jsonPath("$.verifiedSuppliers").value(1))
                .andExpect(jsonPath("$.activeCompanies").value(2))
                .andExpect(jsonPath("$.disabledCompanies").value(1))
                .andExpect(jsonPath("$.verificationQueue.length()").value(5))
                .andExpect(jsonPath("$.verificationQueue[0].supplierId").value(oldest))
                .andExpect(jsonPath("$.verificationQueue[0].legalName").value("Công ty 0300000001"))
                .andExpect(jsonPath("$.recentLockEvents.length()").value(0));

        // Bảng company_lock_log do UC-42 ghi; ở đây chèn tay để kiểm thứ tự mới nhất trước.
        long company = jdbc.queryForObject("select id from company where status = 'DISABLED'", Long.class);
        jdbc.update("insert into company_lock_log (new_status, occurred_at, reason, company_id, user_account_id) "
                + "values ('DISABLED', ?, 'Vi phạm', ?, ?), ('ACTIVE', ?, null, ?, ?)",
                Timestamp.from(now.minus(Duration.ofDays(2))), company, adminId,
                Timestamp.from(now.minus(Duration.ofDays(1))), company, adminId);
        as(admin, get("/api/admin/dashboard")).andExpect(status().isOk())
                .andExpect(jsonPath("$.recentLockEvents.length()").value(2))
                .andExpect(jsonPath("$.recentLockEvents[0].companyId").value(company))
                .andExpect(jsonPath("$.recentLockEvents[0].companyName").value("Công ty An Phát"))
                .andExpect(jsonPath("$.recentLockEvents[0].newStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.recentLockEvents[0].occurredAt").isNotEmpty())
                .andExpect(jsonPath("$.recentLockEvents[1].newStatus").value("DISABLED"))
                .andExpect(jsonPath("$.recentLockEvents[1].reason").value("Vi phạm"));
    }

    @Test
    void supplierListSearchesByNameOrTaxCodeAndFiltersStatus() throws Exception {
        long pending = pendingSupplier("0300000001");
        long verified = pendingSupplier("0300000002");
        jdbc.update("update supplier set status = 'VERIFIED', verified_at = ?, legal_name = 'Công ty Phúc_Lộc' "
                + "where id = ?", Timestamp.from(Instant.parse("2026-11-01T02:00:00Z")), verified);
        as(admin, get("/api/admin/suppliers")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(pending))
                .andExpect(jsonPath("$[0].status").value("PENDING_VERIFICATION"))
                .andExpect(jsonPath("$[0].verifiedAt").doesNotExist())
                .andExpect(jsonPath("$[1].legalName").value("Công ty Phúc_Lộc"))
                .andExpect(jsonPath("$[1].taxCode").value("0300000002"))
                .andExpect(jsonPath("$[1].verifiedAt").value("2026-11-01T02:00:00Z"));
        as(admin, get("/api/admin/suppliers").param("q", "phúc")).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(verified));
        as(admin, get("/api/admin/suppliers").param("q", "000001")).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(pending));
        as(admin, get("/api/admin/suppliers").param("q", "_")).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(verified));   // ký tự đại diện so như chữ
        as(admin, get("/api/admin/suppliers").param("status", "VERIFIED")).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(verified));
    }

    @Test
    void onlyPlatformAdminCanUseVerificationAndDashboardApis() throws Exception {
        long supplier = pendingSupplier("0300000001");
        long submissionId = submission(supplier, "SUBMITTED", clock.instant());
        // Mỗi lần gọi tạo builder mới để header Authorization không cộng dồn.
        List<Supplier<MockHttpServletRequestBuilder>> requests = List.of(
                () -> get(BASE), () -> get(BASE + "/{s}", supplier),
                () -> get(BASE + "/{s}/submissions/{v}/business-license", supplier, submissionId),
                () -> get(BASE + "/{s}/food-safety-cert", supplier),
                () -> get(BASE + "/{s}/profile", supplier), () -> get(BASE + "/{s}/avatar", supplier),
                () -> get(BASE + "/{s}/menu-photos/{p}", supplier, 1),
                () -> post(BASE + "/{s}/submissions/{v}/verify", supplier, submissionId),
                () -> post(BASE + "/{s}/submissions/{v}/reject", supplier, submissionId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"x\"}"),
                () -> get("/api/admin/dashboard"), () -> get("/api/admin/suppliers"));
        String company = bearer(companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        String supplierAdmin = bearer(supplierAccount("tam@phucloc.vn"));
        for (Supplier<MockHttpServletRequestBuilder> request : requests) {
            mvc.perform(request.get()).andExpect(status().isUnauthorized());
            as(company, request.get()).andExpect(status().isForbidden());
            as(supplierAdmin, request.get()).andExpect(status().isForbidden());
        }
        assertThat(jdbc.queryForObject("select status from verification_submission", String.class))
                .isEqualTo("SUBMITTED");
    }
}
