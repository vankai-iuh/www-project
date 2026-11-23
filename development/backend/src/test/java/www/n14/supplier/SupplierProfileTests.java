package www.n14.supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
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
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import tools.jackson.databind.json.JsonMapper;
import www.n14.config.StorageProperties;
import www.n14.support.IntegrationTest;

/** UC-11: đọc, lưu hồ sơ (6.1, 6.2), luồng 3a, ảnh đại diện, ảnh thực đơn mẫu, luồng 1a, phân quyền. */
class SupplierProfileTests extends IntegrationTest {

    private static final String PROFILE = "/api/supplier/profile";
    private static final String RESUBMIT = "/api/supplier/verification/resubmit";
    private static final String ADMIN_BASE = "/api/admin/supplier-verifications";
    private static final Pattern LINK = Pattern.compile("/activate\\?token=([A-Za-z0-9_-]+)");
    private static final String INVALID_FIELDS = "Vui lòng kiểm tra lại các trường được đánh dấu.";
    private static final String INVALID = "Giá trị không hợp lệ.";
    private static final String REQUIRED_MISSING = "Vui lòng nhập đủ các thông tin bắt buộc của thẻ kết quả.";
    private static final String IMAGE_INVALID = "Chỉ chấp nhận ảnh JPG, PNG, tối đa 5 MB.";
    private static final String FILE_INVALID = "Chỉ chấp nhận file PDF, JPG, PNG, tối đa 5 MB.";
    private static final String FILE_NOT_FOUND = "Không tìm thấy file.";
    private static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";
    private static final byte[] PDF = "%PDF-1.4\n%giay\n".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};
    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16};

    @Autowired StorageProperties storage;
    @Autowired JsonMapper json;

    String admin;
    long wardId;
    long otherWardId;
    long lunch;
    long dinner;
    long supplierId;
    String supplier;

    @BeforeEach
    void setUp() throws Exception {
        admin = bearer(platformAdmin("admin@nentang.vn"));
        wardId = ward("Phường Bình Tây", "TP. Hồ Chí Minh");
        otherWardId = ward("Phường An Đông", "TP. Hồ Chí Minh");
        lunch = jdbc.queryForObject("insert into meal_type (name) values ('Trưa') returning id", Long.class);
        dinner = jdbc.queryForObject("insert into meal_type (name) values ('Tối') returning id", Long.class);
        supplierId = registeredSupplier("0301234567", "tam@phucloc.vn");
        supplier = bearer(accountOf("tam@phucloc.vn"));
    }

    /** Nhà cung cấp qua API đăng ký và kích hoạt (UC-02): có bếp B01, lần gửi SUBMITTED, file thật trên đĩa. */
    private long registeredSupplier(String taxCode, String email) throws Exception {
        mvc.perform(multipart("/api/public/registrations/supplier")
                .file(new MockMultipartFile("businessLicense", "giay-phep.pdf", "application/pdf", PDF))
                .param("legalName", "Công ty Suất ăn " + taxCode).param("taxCode", taxCode)
                .param("address", "45 Hậu Giang").param("wardId", String.valueOf(wardId))
                .param("contactName", "Trần Văn Tâm").param("email", email).param("phone", "0908765432")
                .param("password", "MatKhau123")).andExpect(status().isCreated());
        String body = jdbc.queryForObject("select body from notification_outbox where event_type = 'ACCOUNT_ACTIVATION' "
                + "order by id desc limit 1", String.class);
        Matcher m = LINK.matcher(body);
        assertThat(m.find()).isTrue();
        mvc.perform(post("/api/public/registrations/activate").contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + m.group(1) + "\"}")).andExpect(status().isOk());
        return jdbc.queryForObject("select id from supplier where tax_code = ?", Long.class, taxCode);
    }

    private long accountOf(String email) {
        return jdbc.queryForObject("select id from user_account where email = ?", Long.class, email);
    }

    private long latestSubmission(long id) {
        return jdbc.queryForObject("select id from verification_submission where supplier_id = ? "
                + "order by submitted_at desc, id desc limit 1", Long.class, id);
    }

    private void rejectLatest(long id) throws Exception {
        as(admin, post(ADMIN_BASE + "/{s}/submissions/{v}/reject", id, latestSubmission(id))
                .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"Ảnh giấy phép bị mờ\"}"))
                .andExpect(status().isOk());
    }

    private ResultActions as(String token, AbstractMockHttpServletRequestBuilder<?> request) throws Exception {
        return mvc.perform(request.header(HttpHeaders.AUTHORIZATION, token));
    }

    /** Hồ sơ đủ bốn trường bắt buộc; mỗi test sửa bản sao. */
    private Map<String, Object> validProfile() {
        Map<String, Object> kitchen = new LinkedHashMap<>();
        kitchen.put("name", "Bếp Bình Tây");
        kitchen.put("address", "12 Tân Hòa Đông");
        kitchen.put("wardId", otherWardId);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("displayName", "  Phúc Lộc  ");
        body.put("businessContact", "Anh Tâm 0908 765 432");
        body.put("minCapacity", 100);
        body.put("maxCapacity", 1500);
        body.put("servesSavory", true);
        body.put("servesVegetarian", true);
        body.put("dailyOutput", 3000);
        body.put("preparationLeadTimeHours", 24);
        body.put("deliveryWardIds", List.of(wardId, otherWardId));
        body.put("mealTypeIds", List.of(lunch, dinner));
        body.put("kitchen", kitchen);
        return body;
    }

    private ResultActions saveProfile(Map<String, Object> body) throws Exception {
        return as(supplier, put(PROFILE).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)));
    }

    private ResultActions upload(String token, String path, String name, byte[] bytes) throws Exception {
        return as(token, multipart(path).file(new MockMultipartFile("file", name, "application/octet-stream", bytes)));
    }

    private MockMultipartHttpServletRequestBuilder cert(byte[] bytes, String issuedOn, String expiresOn) {
        MockMultipartHttpServletRequestBuilder r = multipart(PROFILE + "/food-safety-cert");
        if (bytes != null) {
            r.file(new MockMultipartFile("file", "attp.pdf", "application/pdf", bytes));
        }
        if (issuedOn != null) {
            r.param("issuedOn", issuedOn);
        }
        if (expiresOn != null) {
            r.param("expiresOn", expiresOn);
        }
        return r;
    }

    private MockMultipartHttpServletRequestBuilder resubmit(String legalName, String taxCode, byte[] license) {
        MockMultipartHttpServletRequestBuilder r = multipart(RESUBMIT);
        if (license != null) {
            r.file(new MockMultipartFile("businessLicense", "giay-phep-moi.pdf", "application/pdf", license));
        }
        r.param("legalName", legalName).param("taxCode", taxCode);
        return r;
    }

    private Path stored(String key) {
        return storage.root().resolve(key);
    }

    @Test
    void newSupplierProfileListsAllMissingFieldsAndRegistrationData() throws Exception {
        as(supplier, get(PROFILE)).andExpect(status().isOk())
                .andExpect(jsonPath("$.supplierId").value(supplierId))
                .andExpect(jsonPath("$.legalName").value("Công ty Suất ăn 0301234567"))
                .andExpect(jsonPath("$.taxCode").value("0301234567"))
                .andExpect(jsonPath("$.status").value("PENDING_VERIFICATION"))
                .andExpect(jsonPath("$.verifiedAt").doesNotExist())
                .andExpect(jsonPath("$.displayName").doesNotExist())
                .andExpect(jsonPath("$.avatarFileName").doesNotExist())
                .andExpect(jsonPath("$.servesSavory").value(false))
                .andExpect(jsonPath("$.servesVegetarian").value(false))
                .andExpect(jsonPath("$.deliveryWards.length()").value(0))
                .andExpect(jsonPath("$.mealTypes.length()").value(0))
                .andExpect(jsonPath("$.kitchen.code").value("B01"))
                .andExpect(jsonPath("$.kitchen.address").value("45 Hậu Giang"))
                .andExpect(jsonPath("$.kitchen.wardId").value(wardId))
                .andExpect(jsonPath("$.kitchen.wardName").value("Phường Bình Tây"))
                .andExpect(jsonPath("$.kitchen.provinceId").value(provinceId()))
                .andExpect(jsonPath("$.kitchen.provinceName").value("TP. Hồ Chí Minh"))
                .andExpect(jsonPath("$.foodSafetyCert").doesNotExist())
                .andExpect(jsonPath("$.menuPhotos.length()").value(0))
                .andExpect(jsonPath("$.missingFields").value(
                        contains("Tên hiển thị", "Khu vực giao", "Năng lực", "Ca phục vụ")))
                .andExpect(jsonPath("$.latestSubmission.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.latestSubmission.submittedAt").isNotEmpty())
                .andExpect(jsonPath("$.latestSubmission.reason").doesNotExist())
                .andExpect(jsonPath("$.priceRange").doesNotExist())
                .andExpect(jsonPath("$.samplePackages.length()").value(0));
    }

    @Test
    void savedProfileIsCompleteAndListsAreReplaced() throws Exception {
        saveProfile(validProfile()).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã cập nhật hồ sơ công khai."));

        as(supplier, get(PROFILE)).andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Phúc Lộc"))
                .andExpect(jsonPath("$.businessContact").value("Anh Tâm 0908 765 432"))
                .andExpect(jsonPath("$.minCapacity").value(100))
                .andExpect(jsonPath("$.maxCapacity").value(1500))
                .andExpect(jsonPath("$.servesSavory").value(true))
                .andExpect(jsonPath("$.servesVegetarian").value(true))
                .andExpect(jsonPath("$.dailyOutput").value(3000))
                .andExpect(jsonPath("$.preparationLeadTimeHours").value(24))
                .andExpect(jsonPath("$.deliveryWards.length()").value(2))
                .andExpect(jsonPath("$.deliveryWards[0].name").value("Phường An Đông"))
                .andExpect(jsonPath("$.deliveryWards[0].provinceId").value(provinceId()))
                .andExpect(jsonPath("$.deliveryWards[0].provinceName").value("TP. Hồ Chí Minh"))
                .andExpect(jsonPath("$.deliveryWards[1].id").value(wardId))
                .andExpect(jsonPath("$.mealTypes[0].id").value(lunch))
                .andExpect(jsonPath("$.mealTypes[0].name").value("Trưa"))
                .andExpect(jsonPath("$.mealTypes[1].name").value("Tối"))
                .andExpect(jsonPath("$.kitchen.code").value("B01"))
                .andExpect(jsonPath("$.kitchen.name").value("Bếp Bình Tây"))
                .andExpect(jsonPath("$.kitchen.address").value("12 Tân Hòa Đông"))
                .andExpect(jsonPath("$.kitchen.wardId").value(otherWardId))
                .andExpect(jsonPath("$.kitchen.wardName").value("Phường An Đông"))
                .andExpect(jsonPath("$.missingFields.length()").value(0))
                // Không đổi thông tin pháp lý (BR-11.7).
                .andExpect(jsonPath("$.legalName").value("Công ty Suất ăn 0301234567"))
                .andExpect(jsonPath("$.taxCode").value("0301234567"));

        Map<String, Object> body = validProfile();
        body.put("deliveryWardIds", List.of(wardId, wardId));
        body.put("mealTypeIds", List.of(dinner));
        body.put("legalName", "Đổi tên");    // trường lạ bị bỏ qua
        body.put("taxCode", "0399999999");
        saveProfile(body).andExpect(status().isOk());
        assertThat(jdbc.queryForList("select ward_id from supplier_ward where supplier_id = ?", Long.class, supplierId))
                .containsExactly(wardId);
        assertThat(jdbc.queryForList("select meal_type_id from supplier_meal_type where supplier_id = ?", Long.class,
                supplierId)).containsExactly(dinner);
        assertThat(jdbc.queryForMap("select legal_name, tax_code from supplier where id = ?", supplierId))
                .containsEntry("legal_name", "Công ty Suất ăn 0301234567").containsEntry("tax_code", "0301234567");
    }

    @Test
    void missingRequiredFieldGivesException61() throws Exception {
        Map<String, Consumer<Map<String, Object>>> cases = new LinkedHashMap<>();
        cases.put("displayName", b -> b.put("displayName", "   "));
        cases.put("deliveryWardIds", b -> b.put("deliveryWardIds", List.of()));
        cases.put("minCapacity", b -> b.remove("minCapacity"));
        cases.put("maxCapacity", b -> b.put("maxCapacity", null));
        cases.put("mealTypeIds", b -> b.remove("mealTypeIds"));
        Map<String, String> messages = Map.of("displayName", "Vui lòng nhập tên hiển thị.",
                "deliveryWardIds", "Vui lòng chọn khu vực giao.", "minCapacity", "Vui lòng nhập năng lực.",
                "maxCapacity", "Vui lòng nhập năng lực.", "mealTypeIds", "Vui lòng chọn ít nhất một ca phục vụ.");
        for (var c : cases.entrySet()) {
            Map<String, Object> body = validProfile();
            c.getValue().accept(body);
            saveProfile(body).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value(REQUIRED_MISSING))
                    .andExpect(jsonPath("$.errors." + c.getKey()).value(messages.get(c.getKey())));
        }
        // Thiếu trường bắt buộc kèm lỗi khác: vẫn câu 6.1, đủ errors.
        Map<String, Object> body = validProfile();
        body.put("displayName", null);
        body.put("dailyOutput", 0);
        saveProfile(body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(REQUIRED_MISSING))
                .andExpect(jsonPath("$.errors.displayName").value("Vui lòng nhập tên hiển thị."))
                .andExpect(jsonPath("$.errors.dailyOutput").value(INVALID));
        assertThat(jdbc.queryForObject("select display_name from supplier where id = ?", String.class, supplierId))
                .isNull();
    }

    @Test
    void minCapacityAboveMaxGivesException62() throws Exception {
        Map<String, Object> body = validProfile();
        body.put("minCapacity", 500);
        body.put("maxCapacity", 100);
        saveProfile(body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Năng lực tối thiểu không được lớn hơn năng lực tối đa."))
                .andExpect(jsonPath("$.errors.minCapacity")
                        .value("Năng lực tối thiểu không được lớn hơn năng lực tối đa."));
        body.put("minCapacity", 100);
        saveProfile(body).andExpect(status().isOk());   // bằng nhau được
    }

    @Test
    void invalidValuesAreMarkedPerField() throws Exception {
        Map<String, Object> body = validProfile();
        body.put("minCapacity", 0);
        body.put("maxCapacity", -5);
        body.put("dailyOutput", 0);
        body.put("preparationLeadTimeHours", -1);
        body.put("displayName", "a".repeat(256));
        body.put("businessContact", "b".repeat(256));
        saveProfile(body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                .andExpect(jsonPath("$.errors.minCapacity").value("Năng lực phải lớn hơn 0."))
                .andExpect(jsonPath("$.errors.maxCapacity").value("Năng lực phải lớn hơn 0."))
                .andExpect(jsonPath("$.errors.dailyOutput").value(INVALID))
                .andExpect(jsonPath("$.errors.preparationLeadTimeHours").value(INVALID))
                .andExpect(jsonPath("$.errors.displayName").value(INVALID))
                .andExpect(jsonPath("$.errors.businessContact").value(INVALID));

        body = validProfile();
        body.put("kitchen", Map.of("address", " "));
        saveProfile(body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                .andExpect(jsonPath("$.errors['kitchen.address']").value("Vui lòng nhập số nhà và đường."))
                .andExpect(jsonPath("$.errors['kitchen.wardId']").value("Vui lòng chọn Phường/Xã."));
        body.remove("kitchen");
        saveProfile(body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['kitchen.address']").value("Vui lòng nhập số nhà và đường."));
    }

    @Test
    void unknownWardOrMealTypeIsRejected() throws Exception {
        Map<String, Object> body = validProfile();
        body.put("deliveryWardIds", List.of(wardId, 999_999));
        body.put("mealTypeIds", List.of(999_999));
        ((Map<String, Object>) body.get("kitchen")).put("wardId", 999_999);
        saveProfile(body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                .andExpect(jsonPath("$.errors.deliveryWardIds").value(INVALID))
                .andExpect(jsonPath("$.errors.mealTypeIds").value(INVALID))
                .andExpect(jsonPath("$.errors['kitchen.wardId']").value("Vui lòng chọn Phường/Xã."));
        body = validProfile();
        body.put("deliveryWardIds", Arrays.asList(wardId, null));
        saveProfile(body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.deliveryWardIds").value(INVALID));
        assertThat(jdbc.queryForObject("select count(*) from supplier_ward", Integer.class)).isZero();
    }

    /** Danh sách id quá dài bị chặn ở kiểm dữ liệu (400), không tới câu IN vượt giới hạn tham số (500). */
    @Test
    void oversizedIdListsAreRejected() throws Exception {
        Map<String, Object> body = validProfile();
        List<Long> manyWards = new ArrayList<>();
        for (long i = 1; i <= 3501; i++) {
            manyWards.add(i);
        }
        List<Long> manyMealTypes = new ArrayList<>(manyWards.subList(0, 21));
        body.put("deliveryWardIds", manyWards);
        body.put("mealTypeIds", manyMealTypes);
        saveProfile(body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                .andExpect(jsonPath("$.errors.deliveryWardIds").value(INVALID))
                .andExpect(jsonPath("$.errors.mealTypeIds").value(INVALID));
        // 60.000 id: vẫn 400, không phải 500.
        for (long i = 3502; i <= 60_000; i++) {
            manyWards.add(i);
        }
        body.put("mealTypeIds", List.of(lunch));
        saveProfile(body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.deliveryWardIds").value(INVALID));
    }

    @Test
    void foodSafetyLabelIsValidThroughTheExpiryDate() throws Exception {
        LocalDate today = LocalDate.now(clock);
        as(supplier, cert(PDF, today.minusYears(1).toString(), today.toString())).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã cập nhật giấy chứng nhận an toàn thực phẩm."));
        as(supplier, get(PROFILE)).andExpect(jsonPath("$.foodSafetyCert.fileName").value("attp.pdf"))
                .andExpect(jsonPath("$.foodSafetyCert.issuedOn").value(today.minusYears(1).toString()))
                .andExpect(jsonPath("$.foodSafetyCert.expiresOn").value(today.toString()))
                .andExpect(jsonPath("$.foodSafetyCert.valid").value(true));
        clock.advance(Duration.ofDays(1));   // ngày hết hạn thành hôm qua
        as(supplier, get(PROFILE)).andExpect(jsonPath("$.foodSafetyCert.valid").value(false));
    }

    @Test
    void foodSafetyCertIsCheckedThenReplaced() throws Exception {
        as(supplier, cert(null, null, null)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                .andExpect(jsonPath("$.errors.file").value("Vui lòng đính kèm giấy chứng nhận an toàn thực phẩm."))
                .andExpect(jsonPath("$.errors.issuedOn").value("Vui lòng nhập ngày cấp."))
                .andExpect(jsonPath("$.errors.expiresOn").value("Vui lòng nhập ngày hết hạn."));
        as(supplier, cert(PDF, "15/01/2026", "2029-01-15")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.issuedOn").value("Ngày không đúng định dạng."));
        as(supplier, cert("hello".getBytes(StandardCharsets.US_ASCII), "2026-01-15", "2029-01-15"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(FILE_INVALID))
                .andExpect(jsonPath("$.errors.file").value(FILE_INVALID));
        as(supplier, cert(PDF, "2026-01-15", "2026-01-15")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Ngày hết hạn phải sau ngày cấp."))
                .andExpect(jsonPath("$.errors.expiresOn").value("Ngày hết hạn phải sau ngày cấp."));
        assertThat(jdbc.queryForObject("select food_safety_cert_file_key from supplier where id = ?", String.class,
                supplierId)).isNull();
        as(supplier, get(PROFILE + "/food-safety-cert")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(FILE_NOT_FOUND));

        as(supplier, cert(PDF, "2026-01-15", "2029-01-15")).andExpect(status().isOk());
        String first = jdbc.queryForObject("select food_safety_cert_file_key from supplier where id = ?", String.class,
                supplierId);
        as(supplier, cert(PNG, "2026-02-01", "2029-02-01")).andExpect(status().isOk());
        String second = jdbc.queryForObject("select food_safety_cert_file_key from supplier where id = ?", String.class,
                supplierId);
        assertThat(Files.exists(stored(first))).isFalse();
        MvcResult file = as(supplier, get(PROFILE + "/food-safety-cert")).andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/png"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff")).andReturn();
        assertThat(file.getResponse().getContentAsByteArray()).isEqualTo(PNG);
        assertThat(ContentDisposition.parse(file.getResponse().getHeader(HttpHeaders.CONTENT_DISPOSITION))
                .isAttachment()).isTrue();
        assertThat(Files.exists(stored(second))).isTrue();
    }

    @Test
    void avatarAcceptsOnlyImagesAndReplacesTheOldFile() throws Exception {
        as(supplier, get(PROFILE + "/avatar")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(FILE_NOT_FOUND));
        upload(supplier, PROFILE + "/avatar", "giay.pdf", PDF).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(IMAGE_INVALID))
                .andExpect(jsonPath("$.errors.file").value(IMAGE_INVALID));
        as(supplier, multipart(PROFILE + "/avatar")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(IMAGE_INVALID));
        byte[] tooBig = Arrays.copyOf(PNG, 5 * 1024 * 1024 + 1);
        upload(supplier, PROFILE + "/avatar", "lon.png", tooBig).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(IMAGE_INVALID));

        upload(supplier, PROFILE + "/avatar", "logo \"cu\".png", PNG).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã cập nhật ảnh đại diện."));
        String first = jdbc.queryForObject("select avatar_file_key from supplier where id = ?", String.class, supplierId);
        as(supplier, get(PROFILE)).andExpect(jsonPath("$.avatarFileName").value("logo cu.png"));
        MvcResult image = as(supplier, get(PROFILE + "/avatar")).andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/png"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff")).andReturn();
        assertThat(image.getResponse().getContentAsByteArray()).isEqualTo(PNG);
        ContentDisposition disposition = ContentDisposition.parse(
                image.getResponse().getHeader(HttpHeaders.CONTENT_DISPOSITION));
        assertThat(disposition.isInline()).isTrue();
        assertThat(disposition.getFilename()).isEqualTo("logo cu.png");

        upload(supplier, PROFILE + "/avatar", "logo.jpg", JPG).andExpect(status().isOk());
        assertThat(Files.exists(stored(first))).isFalse();
        as(supplier, get(PROFILE + "/avatar")).andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/jpeg"));
    }

    @Test
    void menuPhotosAreLimitedToTenAndDeletable() throws Exception {
        List<Long> ids = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            MvcResult r = upload(supplier, PROFILE + "/menu-photos", "thuc-don-" + i + ".png", PNG)
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.fileName").value("thuc-don-" + i + ".png")).andReturn();
            ids.add(((Number) JsonPath.read(r.getResponse().getContentAsString(), "$.id"))
                    .longValue());
        }
        upload(supplier, PROFILE + "/menu-photos", "thua.png", PNG).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Tối đa 10 ảnh thực đơn mẫu."));
        upload(supplier, PROFILE + "/menu-photos", "giay.pdf", PDF).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(IMAGE_INVALID))
                .andExpect(jsonPath("$.errors.file").value(IMAGE_INVALID));
        as(supplier, get(PROFILE)).andExpect(jsonPath("$.menuPhotos.length()").value(10))
                .andExpect(jsonPath("$.menuPhotos[0].id").value(ids.get(0)))
                .andExpect(jsonPath("$.menuPhotos[0].fileName").value("thuc-don-1.png"));

        long first = ids.get(0);
        MvcResult photo = as(supplier, get(PROFILE + "/menu-photos/{id}", first)).andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/png")).andReturn();
        assertThat(ContentDisposition.parse(photo.getResponse().getHeader(HttpHeaders.CONTENT_DISPOSITION))
                .isInline()).isTrue();
        String key = jdbc.queryForObject("select file_key from supplier_menu_photo where id = ?", String.class, first);
        as(supplier, delete(PROFILE + "/menu-photos/{id}", first)).andExpect(status().isNoContent());
        assertThat(Files.exists(stored(key))).isFalse();
        as(supplier, get(PROFILE + "/menu-photos/{id}", first)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(FILE_NOT_FOUND));
        as(supplier, delete(PROFILE + "/menu-photos/{id}", first)).andExpect(status().isNotFound());
        upload(supplier, PROFILE + "/menu-photos", "moi.jpg", JPG).andExpect(status().isCreated());
    }

    /** Đã có 9 ảnh, hai lần tải song song: khóa dòng nhà cung cấp cho đúng một 201 và một 400, tổng 10 ảnh. */
    @Test
    void concurrentMenuPhotoUploadsStopAtTen() throws Exception {
        for (int i = 0; i < 9; i++) {
            jdbc.update("insert into supplier_menu_photo (supplier_id, file_key, file_name, sort_order, created_at) "
                    + "values (?, 'supplier-profile/x.png', 'x.png', ?, now())", supplierId, i);
        }
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<MvcResult>> results = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    return upload(supplier, PROFILE + "/menu-photos", "song-song.png", PNG).andReturn();
                }));
            }
            start.countDown();
            List<Integer> codes = new ArrayList<>();
            for (Future<MvcResult> f : results) {
                MvcResult r = f.get(30, TimeUnit.SECONDS);
                codes.add(r.getResponse().getStatus());
                if (r.getResponse().getStatus() == 400) {
                    assertThat(r.getResponse().getContentAsString(StandardCharsets.UTF_8))
                            .contains("Tối đa 10 ảnh thực đơn mẫu.");
                }
            }
            assertThat(codes).containsExactlyInAnyOrder(201, 400);
        } finally {
            pool.shutdownNow();
        }
        assertThat(jdbc.queryForObject("select count(*) from supplier_menu_photo where supplier_id = ?", Integer.class,
                supplierId)).isEqualTo(10);
    }

    /** Nhà cung cấp A không đọc, không xóa được ảnh của B qua id ảnh, cũng không đọc được hồ sơ của B. */
    @Test
    void photosOfAnotherSupplierAreNotAccessible() throws Exception {
        long otherId = registeredSupplier("0307654321", "lan@bepxanh.vn");
        String other = bearer(accountOf("lan@bepxanh.vn"));
        MvcResult r = upload(other, PROFILE + "/menu-photos", "bep-xanh.png", PNG).andExpect(status().isCreated())
                .andReturn();
        long photoId = ((Number) JsonPath.read(r.getResponse().getContentAsString(), "$.id"))
                .longValue();
        as(supplier, get(PROFILE + "/menu-photos/{id}", photoId)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(FILE_NOT_FOUND));
        as(supplier, delete(PROFILE + "/menu-photos/{id}", photoId)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(FILE_NOT_FOUND));
        assertThat(jdbc.queryForObject("select count(*) from supplier_menu_photo where supplier_id = ?", Integer.class,
                otherId)).isEqualTo(1);
        as(supplier, get(PROFILE)).andExpect(jsonPath("$.supplierId").value(supplierId))
                .andExpect(jsonPath("$.menuPhotos.length()").value(0));
    }

    @Test
    void resubmitIsOnlyAllowedAfterNeedsInfo() throws Exception {
        as(supplier, resubmit("Công ty Phúc Lộc", "0301234567", null)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        as(admin, post(ADMIN_BASE + "/{s}/submissions/{v}/verify", supplierId, latestSubmission(supplierId)))
                .andExpect(status().isOk());
        as(supplier, resubmit("Công ty Phúc Lộc", "0301234567", null)).andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("select count(*) from verification_submission", Integer.class)).isEqualTo(1);
    }

    @Test
    void resubmitWithoutFileReusesLicenseAndReachesAdminQueue() throws Exception {
        long rejected = latestSubmission(supplierId);
        rejectLatest(supplierId);
        as(supplier, get(PROFILE)).andExpect(jsonPath("$.latestSubmission.status").value("NEEDS_INFO"))
                .andExpect(jsonPath("$.latestSubmission.reason").value("Ảnh giấy phép bị mờ"));
        jdbc.update("delete from notification_outbox");

        as(supplier, resubmit("  Công ty Phúc Lộc  ", "0301 234.568", null)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã gửi lại hồ sơ xác minh."));

        assertThat(jdbc.queryForMap("select legal_name, tax_code, status from supplier where id = ?", supplierId))
                .containsEntry("legal_name", "Công ty Phúc Lộc").containsEntry("tax_code", "0301234568")
                .containsEntry("status", "PENDING_VERIFICATION");
        long next = latestSubmission(supplierId);
        Map<String, Object> s = jdbc.queryForMap("select status, user_account_id, reviewed_at, reason, "
                + "business_license_file_key, business_license_file_name from verification_submission where id = ?", next);
        Map<String, Object> old = jdbc.queryForMap("select status, business_license_file_key, "
                + "business_license_file_name from verification_submission where id = ?", rejected);
        assertThat(s).containsEntry("status", "RESUBMITTED").containsEntry("user_account_id", null)
                .containsEntry("reviewed_at", null).containsEntry("reason", null)
                .containsEntry("business_license_file_key", old.get("business_license_file_key"))
                .containsEntry("business_license_file_name", "giay-phep.pdf");
        assertThat(old).containsEntry("status", "NEEDS_INFO");
        assertThat(Files.exists(stored((String) old.get("business_license_file_key")))).isTrue();

        as(admin, get(ADMIN_BASE)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].submissionId").value(next))
                .andExpect(jsonPath("$[0].status").value("RESUBMITTED"))
                .andExpect(jsonPath("$[0].taxCode").value("0301234568"));
        Map<String, Object> mail = jdbc.queryForMap("select subject, body from notification_outbox "
                + "where event_type = 'SUPPLIER_VERIFICATION_REQUEST'");
        assertThat(mail).containsEntry("subject", "Yêu cầu xác minh nhà cung cấp mới");
        assertThat((String) mail.get("body")).contains("Công ty Phúc Lộc").contains("0301234568")
                .contains("vừa bổ sung và gửi lại hồ sơ xác minh.");
        as(supplier, get(PROFILE)).andExpect(jsonPath("$.latestSubmission.status").value("RESUBMITTED"))
                .andExpect(jsonPath("$.latestSubmission.reason").doesNotExist());

        as(supplier, resubmit("Công ty Phúc Lộc", "0301234568", null)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        as(admin, post(ADMIN_BASE + "/{s}/submissions/{v}/verify", supplierId, next)).andExpect(status().isOk());
    }

    @Test
    void resubmitWithNewLicenseStoresTheNewFile() throws Exception {
        rejectLatest(supplierId);
        as(supplier, resubmit("Công ty Suất ăn 0301234567", "0301234567", PNG)).andExpect(status().isOk());
        Map<String, Object> s = jdbc.queryForMap("select status, business_license_file_key as key, "
                + "business_license_file_name as name from verification_submission where id = ?",
                latestSubmission(supplierId));
        assertThat(s).containsEntry("status", "RESUBMITTED").containsEntry("name", "giay-phep-moi.pdf");
        assertThat(Files.readAllBytes(stored((String) s.get("key")))).isEqualTo(PNG);
        assertThat(jdbc.queryForObject("select count(*) from verification_submission", Integer.class)).isEqualTo(2);
    }

    @Test
    void resubmitChecksFieldsLikeRegistration() throws Exception {
        registeredSupplier("0307654321", "lan@bepxanh.vn");
        rejectLatest(supplierId);
        as(supplier, resubmit("Công ty Phúc Lộc", "0307654321", null)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                .andExpect(jsonPath("$.errors.taxCode").value("Mã số thuế đã được đăng ký."));
        as(supplier, resubmit(" ", "123", null)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                .andExpect(jsonPath("$.errors.legalName").value("Vui lòng nhập tên pháp lý."))
                .andExpect(jsonPath("$.errors.taxCode")
                        .value("Mã số thuế gồm 10 chữ số, hoặc 10 chữ số kèm 3 chữ số chi nhánh."));
        as(supplier, resubmit("Công ty Phúc Lộc", "", null)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.taxCode").value("Vui lòng nhập mã số thuế."));
        as(supplier, resubmit("Công ty Phúc Lộc", "0301234567", "hello".getBytes(StandardCharsets.US_ASCII)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_FIELDS))
                .andExpect(jsonPath("$.errors.businessLicense").value(FILE_INVALID));
        as(supplier, resubmit("Công ty Phúc Lộc", "0301234567", Arrays.copyOf(PDF, 5 * 1024 * 1024 + 1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.businessLicense").value(FILE_INVALID));
        assertThat(jdbc.queryForObject("select count(*) from verification_submission where supplier_id = ?",
                Integer.class, supplierId)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select legal_name from supplier where id = ?", String.class, supplierId))
                .isEqualTo("Công ty Suất ăn 0301234567");
    }

    /** Hai lần gửi lại cùng lúc chỉ tạo một lần gửi mới; lần kia nhận 409 (NFR-14). */
    @Test
    void concurrentResubmitCreatesOnlyOneSubmission() throws Exception {
        rejectLatest(supplierId);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<MvcResult>> results = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    return as(supplier, resubmit("Công ty Phúc Lộc", "0301234567", null)).andReturn();
                }));
            }
            start.countDown();
            List<Integer> codes = new ArrayList<>();
            for (Future<MvcResult> f : results) {
                codes.add(f.get(30, TimeUnit.SECONDS).getResponse().getStatus());
            }
            assertThat(codes).containsExactlyInAnyOrder(200, 409);
        } finally {
            pool.shutdownNow();
        }
        assertThat(jdbc.queryForObject("select count(*) from verification_submission where status = 'RESUBMITTED'",
                Integer.class)).isEqualTo(1);
    }

    @Test
    void onlySupplierAdminCanUseProfileApis() throws Exception {
        List<Supplier<AbstractMockHttpServletRequestBuilder<?>>> requests = List.of(
                () -> get(PROFILE),
                () -> put(PROFILE).contentType(MediaType.APPLICATION_JSON).content("{}"),
                () -> multipart(PROFILE + "/avatar").file(new MockMultipartFile("file", "a.png", "image/png", PNG)),
                () -> get(PROFILE + "/avatar"),
                () -> multipart(PROFILE + "/menu-photos").file(new MockMultipartFile("file", "a.png", "image/png", PNG)),
                () -> get(PROFILE + "/menu-photos/1"),
                () -> delete(PROFILE + "/menu-photos/1"),
                () -> cert(PDF, "2026-01-15", "2029-01-15"),
                () -> get(PROFILE + "/food-safety-cert"),
                () -> resubmit("Công ty", "0301234567", null));
        String company = bearer(companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        for (Supplier<AbstractMockHttpServletRequestBuilder<?>> request : requests) {
            mvc.perform(request.get()).andExpect(status().isUnauthorized());
            as(company, request.get()).andExpect(status().isForbidden());
            as(admin, request.get()).andExpect(status().isForbidden());
        }
        assertThat(jdbc.queryForObject("select count(*) from supplier_menu_photo", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("select avatar_file_key from supplier where id = ?", String.class, supplierId))
                .isNull();
        as(supplier, get(PROFILE)).andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith(
                MediaType.APPLICATION_JSON));
    }

    private long provinceId() {
        return jdbc.queryForObject("select id from province where name = 'TP. Hồ Chí Minh'", Long.class);
    }
}
