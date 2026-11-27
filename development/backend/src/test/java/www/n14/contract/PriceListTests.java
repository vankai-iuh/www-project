package www.n14.contract;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import tools.jackson.databind.json.JsonMapper;
import www.n14.service.contract.PriceListService;
import www.n14.service.contract.PriceLookup;
import www.n14.support.IntegrationTest;

/** UC-16 Lập và gửi bảng giá, UC-17 Xác nhận bảng giá (thiết kế đợt 5 mục 9.2 đến 9.5, 9.8). */
class PriceListTests extends IntegrationTest {

    private static final DateTimeFormatter VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String NOT_PENDING = "Bảng giá không còn chờ xác nhận.";
    private static final String STATE_CHANGED = "Trạng thái đã thay đổi, vui lòng tải lại.";

    @Autowired JsonMapper json;
    @Autowired PriceLookup priceLookup;
    @Autowired PriceListService priceListService;

    long supplierId, companyId, partnershipId, g01;
    String supplier, company;
    long savory, rice, savory1, savory2, rice1;

    @BeforeEach
    void setUp() throws Exception {
        long supplierAccount = supplierAccount("tam@phucloc.vn");
        supplier = bearer(supplierAccount);
        supplierId = jdbc.queryForObject("select supplier_id from user_account where id = ?", Long.class, supplierAccount);
        long companyAccount = companyAccount("lan@anphat.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE");
        company = bearer(companyAccount);
        companyId = companyOf(companyAccount);
        partnershipId = partnership(companyId, supplierId);
        savory = category("Món mặn");
        rice = category("Cơm");
        savory1 = item(savory, "Món mặn 1");
        savory2 = item(savory, "Món mặn 2");
        rice1 = item(rice, "Cơm 1");
        g01 = id(send(supplier, post("/api/menu/packages"), pkg("G01", 1, savory1, savory2))
                .andExpect(status().isCreated()), "$.id");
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

    private long category(String name) {
        return jdbc.queryForObject("insert into dish_category (name, status, supplier_id) values "
                + "(?, 'ACTIVE', ?) returning id", Long.class, name, supplierId);
    }

    private long item(long categoryId, String name) throws Exception {
        return id(send(supplier, post("/api/menu/structure-items"), Map.of("dishCategoryId", categoryId,
                "displayName", name)).andExpect(status().isCreated()), "$.id");
    }

    /** Một phần: Món mặn (Món chính, chọn n trong các cơ cấu món đưa vào), Cơm (Món phụ). */
    private Map<String, Object> pkg(String name, int n, Long... savoryItems) {
        Map<String, Object> main = new LinkedHashMap<>();
        main.put("dishCategoryId", savory);
        main.put("role", "MAIN");
        main.put("selectionQuantity", n);
        main.put("structureItemIds", List.of(savoryItems));
        Map<String, Object> side = Map.of("dishCategoryId", rice, "role", "SIDE", "selectionQuantity", 1,
                "structureItemIds", List.of(rice1));
        return Map.of("name", "Suất " + name, "portions",
                List.of(Map.of("name", "Phần mặn", "groups", List.of(main, side))));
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

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private void templatePrice(long packageId, int price) throws Exception {
        send(supplier, put("/api/supplier/template-prices"),
                Map.of("items", List.of(Map.of("packageId", packageId, "samplePrice", price))))
                .andExpect(status().isOk());
    }

    private long createVersion() throws Exception {
        return id(as(supplier, post("/api/supplier/partners/{p}/price-lists", partnershipId))
                .andExpect(status().isCreated()), "$.id");
    }

    private void saveDraft(long id, LocalDate date, String reason) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("proposedEffectiveDate", date == null ? null : date.toString());
        body.put("note", "Giá đã gồm vận chuyển trong khu vực, chưa gồm VAT");
        body.put("adjustmentReason", reason);
        send(supplier, put("/api/supplier/price-lists/{id}", id), body).andExpect(status().isOk());
    }

    private ResultActions sendVersion(long id) throws Exception {
        return send(supplier, post("/api/supplier/price-lists/{id}/send", id), Map.of("confirmDroppedPackages", false));
    }

    /** Phiên bản 1 đã gửi (PENDING) với G01 giá mẫu 35.000, ngày đề xuất sau hôm nay 3 ngày. */
    private long sentVersion1() throws Exception {
        templatePrice(g01, 35000);
        long id = createVersion();
        saveDraft(id, today().plusDays(3), null);
        sendVersion(id).andExpect(status().isOk());
        return id;
    }

    private int outbox(String event) {
        return jdbc.queryForObject("select count(*) from notification_outbox where event_type = ?", Integer.class, event);
    }

    // ---- luồng 1a bảng giá mẫu ----

    @Test
    void supplierSavesTemplatePricesAndRejectsInvalidPrice() throws Exception {
        as(supplier, get("/api/supplier/template-prices")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("G00001")).andExpect(jsonPath("$[0].included").value(false))
                .andExpect(jsonPath("$[0].portions[0].groups[0].itemCount").value(2));
        for (Object bad : new Object[] {0, -1, 10_000_001}) {
            send(supplier, put("/api/supplier/template-prices"),
                    Map.of("items", List.of(Map.of("packageId", g01, "samplePrice", bad))))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Giá mẫu phải lớn hơn 0."))
                    .andExpect(jsonPath("$.errors['items[0].samplePrice']").value("Giá mẫu phải lớn hơn 0."));
        }
        send(supplier, put("/api/supplier/template-prices"), Map.of("items", List.of(Map.of("packageId", g01))))
                .andExpect(status().isBadRequest());
        templatePrice(g01, 35000);
        as(supplier, get("/api/supplier/template-prices")).andExpect(jsonPath("$[0].included").value(true))
                .andExpect(jsonPath("$[0].samplePrice").value(35000));
        // gói không gửi thì bỏ khỏi bảng giá mẫu
        send(supplier, put("/api/supplier/template-prices"), Map.of("items", List.of()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Đã lưu bảng giá mẫu."))
                .andExpect(jsonPath("$.rows[0].included").value(false));
        assertThat(jdbc.queryForObject("select count(*) from template_price_item", Integer.class)).isZero();
    }

    @Test
    void templatePriceRejectsInactiveNewPackageForeignPackageAndWrongRole() throws Exception {
        as(supplier, post("/api/menu/packages/{id}/deactivate", g01)).andExpect(status().isOk());
        send(supplier, put("/api/supplier/template-prices"),
                Map.of("items", List.of(Map.of("packageId", g01, "samplePrice", 35000))))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Gói G00001 đang ngừng dùng."));
        String other = bearer(supplierAccount("khac@bep.vn"));
        send(other, put("/api/supplier/template-prices"),
                Map.of("items", List.of(Map.of("packageId", g01, "samplePrice", 35000))))
                .andExpect(status().isNotFound());
        as(company, get("/api/supplier/template-prices")).andExpect(status().isForbidden());
        mvc.perform(get("/api/supplier/template-prices")).andExpect(status().isUnauthorized());
    }

    // ---- UC-16 luồng chính, UC-17 xác nhận ----

    @Test
    void supplierSendsVersion1AndCompanyConfirms() throws Exception {
        templatePrice(g01, 35000);
        as(supplier, get("/api/supplier/partners")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].partnerName").value("Công ty An Phát"))
                .andExpect(jsonPath("$[0].latestPriceList").isEmpty())
                .andExpect(jsonPath("$[0].latestContract").isEmpty());
        long id = createVersion();
        as(supplier, get("/api/supplier/price-lists/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRAFT")).andExpect(jsonPath("$.versionNo").isEmpty())
                .andExpect(jsonPath("$.packages[0].code").value("G00001"))
                .andExpect(jsonPath("$.packages[0].unitPrice").value(35000))
                .andExpect(jsonPath("$.requiresReason").value(false)).andExpect(jsonPath("$.diff").isEmpty());
        // luồng 3b: đã có bản nháp thì mở lại
        as(supplier, post("/api/supplier/partners/{p}/price-lists", partnershipId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
        // doanh nghiệp không thấy bản nháp
        as(company, get("/api/company/price-lists/{id}", id)).andExpect(status().isNotFound());
        as(company, get("/api/company/partners/{p}", partnershipId)).andExpect(jsonPath("$.priceLists").isEmpty());
        // bản nháp chưa gửi: thao tác cũng 404, không dò được bản nháp tồn tại
        as(company, post("/api/company/price-lists/{id}/confirm", id)).andExpect(status().isNotFound());
        as(company, post("/api/company/price-lists/{id}/activate", id)).andExpect(status().isNotFound());
        send(company, post("/api/company/price-lists/{id}/reject", id), Map.of("reason", "x")).andExpect(status().isNotFound());

        LocalDate proposed = today().plusDays(3);
        saveDraft(id, proposed, null);
        sendVersion(id).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã gửi bảng giá phiên bản 1 cho Công ty An Phát."))
                .andExpect(jsonPath("$.priceList.status").value("PENDING"))
                .andExpect(jsonPath("$.priceList.versionNo").value(1));
        assertThat(outbox("PRICE_LIST_SENT")).isEqualTo(1);
        as(company, get("/api/company/dashboard")).andExpect(jsonPath("$.pendingPriceLists").value(1));
        as(company, get("/api/company/partners")).andExpect(jsonPath("$[0].partnerName").value("Phúc Lộc"))
                .andExpect(jsonPath("$[0].latestPriceList.versionNo").value(1));

        as(company, post("/api/company/price-lists/{id}/confirm", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Bảng giá phiên bản 1 có hiệu lực từ " + VN.format(proposed) + "."))
                .andExpect(jsonPath("$.priceList.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.priceList.effectiveDate").value(proposed.toString()))
                .andExpect(jsonPath("$.priceList.confirmedByName").value("Nguyễn Thị Lan"));
        assertThat(outbox("PRICE_LIST_CONFIRMED")).isEqualTo(1);
        assertThat(priceLookup.versionFor(partnershipId, proposed.minusDays(1))).isEmpty();
        assertThat(priceLookup.versionFor(partnershipId, proposed)).get()
                .extracting(v -> v.getId()).isEqualTo(id);
        as(company, get("/api/company/price-lists").param("status", "CONFIRMED")).andExpect(jsonPath("$[0].id").value(id));
    }

    @Test
    void sendChecksPricesDateReasonAndPendingConfirmedInOrder() throws Exception {
        templatePrice(g01, 35000);
        long id = createVersion();
        long itemId = id(as(supplier, get("/api/supplier/price-lists/{id}", id)), "$.packages[0].itemId");
        send(supplier, put("/api/supplier/price-lists/{id}", id),
                Map.of("prices", List.of(Map.of("itemId", itemId, "unitPrice", -1)))).andExpect(status().isBadRequest());
        Map<String, Object> clear = new HashMap<>();
        clear.put("itemId", itemId);
        clear.put("unitPrice", null);
        send(supplier, put("/api/supplier/price-lists/{id}", id), Map.of("prices", List.of(clear)))
                .andExpect(status().isOk());
        sendVersion(id).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Vui lòng kiểm tra giá và cơ cấu của các gói được đánh dấu."))
                .andExpect(jsonPath("$.errors['packages." + itemId + "']").value("Vui lòng nhập đơn giá lớn hơn 0."));
        send(supplier, put("/api/supplier/price-lists/{id}", id),
                Map.of("prices", List.of(Map.of("itemId", itemId, "unitPrice", 36000)))).andExpect(status().isOk());
        sendVersion(id).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.proposedEffectiveDate").value("Vui lòng nhập ngày áp dụng."));
        saveDraft(id, today().minusDays(1), null);
        sendVersion(id).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Ngày áp dụng không được ở quá khứ."));
        saveDraft(id, today(), null);
        sendVersion(id).andExpect(status().isOk());
        // 3.1: đã có phiên bản chờ xác nhận
        as(supplier, post("/api/supplier/partners/{p}/price-lists", partnershipId)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Đã có phiên bản 1 đang chờ xác nhận. Vui lòng thu hồi phiên bản đó để sửa."))
                .andExpect(jsonPath("$.priceListId").value(id));
        as(company, post("/api/company/price-lists/{id}/confirm", id)).andExpect(status().isOk());

        // phiên bản 2: chép từ CONFIRMED, bắt buộc lý do, chờ phiên bản 1 có hiệu lực (6.4)
        long v2 = createVersion();
        as(supplier, get("/api/supplier/price-lists/{id}", v2)).andExpect(jsonPath("$.packages[0].unitPrice").value(36000))
                .andExpect(jsonPath("$.requiresReason").value(true))
                .andExpect(jsonPath("$.diff.baseVersionNo").value(1))
                .andExpect(jsonPath("$.diff.structureChanged").value(false));
        saveDraft(v2, today().plusDays(5), null);
        sendVersion(v2).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.adjustmentReason").value("Vui lòng nhập lý do điều chỉnh."));
        saveDraft(v2, today().plusDays(5), "Tăng giá nguyên liệu");
        sendVersion(v2).andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(
                "Phiên bản 1 đã được xác nhận và có hiệu lực từ " + VN.format(today().plusDays(1))
                        + ". Bạn gửi được phiên bản mới từ ngày đó."));
        assertThat(jdbc.queryForObject("select adjustment_reason from price_list_version where id = ?", String.class, v2))
                .isEqualTo("Tăng giá nguyên liệu");
    }

    @Test
    void createFromEmptyTemplateAndInactivePartnershipAreBlocked() throws Exception {
        as(supplier, post("/api/supplier/partners/{p}/price-lists", partnershipId)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Bảng giá mẫu chưa có gói nào. Vui lòng lập bảng giá mẫu trước."));
        templatePrice(g01, 35000);
        long id = createVersion();
        saveDraft(id, today().plusDays(2), null);
        jdbc.update("update partnership set status = 'ENDED' where id = ?", partnershipId);
        sendVersion(id).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Chưa có quan hệ hợp tác đang hoạt động với doanh nghiệp này."));
    }

    @Test
    void withdrawKeepsNumberAndConfirmAfterWithdrawIs409() throws Exception {
        long id = sentVersion1();
        as(supplier, post("/api/supplier/price-lists/{id}/withdraw", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã thu hồi phiên bản 1 về nháp."))
                .andExpect(jsonPath("$.priceList.status").value("DRAFT"))
                .andExpect(jsonPath("$.priceList.versionNo").value(1));
        assertThat(outbox("PRICE_LIST_WITHDRAWN")).isEqualTo(1);
        as(company, post("/api/company/price-lists/{id}/confirm", id)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(NOT_PENDING));
        as(company, get("/api/company/price-lists/{id}", id)).andExpect(status().isNotFound());
        as(supplier, post("/api/supplier/price-lists/{id}/withdraw", id)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        // gửi lại không cần lý do (vẫn là phiên bản 1) và tạo được email mới
        sendVersion(id).andExpect(status().isOk()).andExpect(jsonPath("$.priceList.versionNo").value(1));
        assertThat(outbox("PRICE_LIST_SENT")).isEqualTo(2);
    }

    @Test
    void rejectNeedsReasonThenNewVersionCopiesRejectedOne() throws Exception {
        long id = sentVersion1();
        send(company, post("/api/company/price-lists/{id}/reject", id), Map.of("reason", "  "))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Vui lòng nhập lý do từ chối."));
        send(company, post("/api/company/price-lists/{id}/reject", id), Map.of("reason", "Suất thường đề nghị 33.000đ"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Đã từ chối bảng giá phiên bản 1."))
                .andExpect(jsonPath("$.priceList.rejectReason").value("Suất thường đề nghị 33.000đ"));
        assertThat(outbox("PRICE_LIST_REJECTED")).isEqualTo(1);
        as(supplier, get("/api/supplier/dashboard")).andExpect(jsonPath("$.rejectedPriceLists").value(1))
                .andExpect(jsonPath("$.sentContracts").value(0));
        send(company, post("/api/company/price-lists/{id}/reject", id), Map.of("reason", "lần hai"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(NOT_PENDING));
        long v2 = createVersion();
        as(supplier, get("/api/supplier/price-lists/{id}", v2))
                .andExpect(jsonPath("$.previousRejectReason").value("Suất thường đề nghị 33.000đ"))
                .andExpect(jsonPath("$.packages[0].unitPrice").value(35000))
                .andExpect(jsonPath("$.requiresReason").value(true));
        as(supplier, get("/api/supplier/partners/{p}", partnershipId))
                .andExpect(jsonPath("$.priceLists[*].status").value(contains("DRAFT", "REJECTED")))
                .andExpect(jsonPath("$.contracts").isEmpty());
    }

    @Test
    void draftPackagesCanBeEditedAddedAndRemovedKeepingCode() throws Exception {
        long g02 = id(send(supplier, post("/api/menu/packages"), pkg("G02", 1, savory1))
                .andExpect(status().isCreated()), "$.id");
        long id = sentVersion1();
        as(company, post("/api/company/price-lists/{id}/confirm", id)).andExpect(status().isOk());
        clock.advance(Duration.ofDays(4));
        long v2 = createVersion();
        long itemId = id(as(supplier, get("/api/supplier/price-lists/{id}", v2)), "$.packages[0].itemId");

        as(supplier, get("/api/supplier/price-lists/{id}/packages/{item}", v2, itemId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.usedInPriceList").value(true));
        send(supplier, put("/api/supplier/price-lists/{id}/packages/{item}", v2, itemId), pkg("G01", 3, savory1, savory2))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Số lượng chọn phải từ 1 tới số cơ cấu món của nhóm."));
        send(supplier, put("/api/supplier/price-lists/{id}/packages/{item}", v2, itemId), pkg("G01", 1, savory1))
                .andExpect(status().isOk()).andExpect(jsonPath("$.portions[0].groups[0].items.length()").value(1));
        // gói mẫu giữ nguyên cơ cấu (bản chép tách biệt)
        as(supplier, get("/api/menu/packages/{id}", g01))
                .andExpect(jsonPath("$.portions[0].groups[0].items.length()").value(2));

        send(supplier, post("/api/supplier/price-lists/{id}/packages", v2), Map.of("templatePackageId", g02))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.packages[*].code").value(contains("G00001", "G00002")))
                .andExpect(jsonPath("$.packages[1].unitPrice").isEmpty())
                .andExpect(jsonPath("$.diff.structureChanged").value(true));
        send(supplier, post("/api/supplier/price-lists/{id}/packages", v2), Map.of("templatePackageId", g02))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value("Gói G00002 đã có trong phiên bản."));
        long g02Item = id(as(supplier, get("/api/supplier/price-lists/{id}", v2)), "$.packages[1].itemId");
        as(supplier, delete("/api/supplier/price-lists/{id}/packages/{item}", v2, g02Item)).andExpect(status().isOk())
                .andExpect(jsonPath("$.packages.length()").value(1));

        saveDraft(v2, today().plusDays(1), "Bỏ bớt cơ cấu món");
        sendVersion(v2).andExpect(status().isOk()).andExpect(jsonPath("$.priceList.versionNo").value(2));
        as(company, get("/api/company/price-lists/{id}", v2)).andExpect(status().isOk())
                .andExpect(jsonPath("$.diff.structureChanged").value(true))
                .andExpect(jsonPath("$.diff.packages[0].change").value("CHANGED"))
                .andExpect(jsonPath("$.diff.packages[0].groups[0].removedItems[0]").value("Món mặn 2"));
        // phiên bản không còn nháp thì không sửa được
        send(supplier, put("/api/supplier/price-lists/{id}/packages/{item}", v2, itemId), pkg("G01", 1, savory1))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        as(company, post("/api/company/price-lists/{id}/confirm", v2)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select structure_changed from price_list_version where id = ?", Boolean.class, v2))
                .isTrue();
    }

    @Test
    void activateWaitsForEffectiveDateAndSupersedesPreviousActive() throws Exception {
        long v1 = sentVersion1();
        as(company, post("/api/company/price-lists/{id}/confirm", v1)).andExpect(status().isOk());
        LocalDate effective = today().plusDays(3);
        as(company, post("/api/company/price-lists/{id}/activate", v1)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Chưa tới ngày hiệu lực " + VN.format(effective) + "."));
        clock.advance(Duration.ofDays(3));
        as(company, post("/api/company/price-lists/{id}/activate", v1)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Bảng giá phiên bản 1 đang được áp dụng."))
                .andExpect(jsonPath("$.priceList.status").value("ACTIVE"));
        as(company, post("/api/company/price-lists/{id}/activate", v1)).andExpect(status().isOk());

        long v2 = createVersion();
        saveDraft(v2, today(), "Điều chỉnh giá");
        sendVersion(v2).andExpect(status().isOk());
        as(company, post("/api/company/price-lists/{id}/activate", v2)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(STATE_CHANGED));
        as(company, post("/api/company/price-lists/{id}/confirm", v2)).andExpect(status().isOk())
                .andExpect(jsonPath("$.priceList.effectiveDate").value(today().plusDays(1).toString()));
        clock.advance(Duration.ofDays(1));
        as(company, post("/api/company/price-lists/{id}/activate", v2)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select status from price_list_version where id = ?", String.class, v1))
                .isEqualTo("SUPERSEDED");
        assertThat(priceLookup.versionFor(partnershipId, today().minusDays(1))).get()
                .extracting(v -> v.getId()).isEqualTo(v1);
    }

    @Test
    void cancelPendingByPartnershipCancelsOnlyPending() throws Exception {
        long id = sentVersion1();
        assertThat(priceListService.cancelPendingByPartnership(partnershipId)).isEqualTo(1);
        as(company, post("/api/company/price-lists/{id}/confirm", id)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(NOT_PENDING));
    }

    // ---- tách dữ liệu giữa tổ chức, vai trò ----

    @Test
    void otherOrganizationsGet404AndWrongRoleGets403() throws Exception {
        long id = sentVersion1();
        String otherSupplier = bearer(supplierAccount("khac@bep.vn"));
        as(otherSupplier, get("/api/supplier/price-lists/{id}", id)).andExpect(status().isNotFound());
        as(otherSupplier, post("/api/supplier/price-lists/{id}/withdraw", id)).andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/partners/{p}", partnershipId)).andExpect(status().isNotFound());
        as(otherSupplier, post("/api/supplier/partners/{p}/price-lists", partnershipId)).andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/price-lists")).andExpect(jsonPath("$").isEmpty());
        String otherCompany = bearer(companyAccount("binh@khac.vn", "COMPANY_ADMIN", "ACTIVE", "ACTIVE"));
        as(otherCompany, get("/api/company/price-lists/{id}", id)).andExpect(status().isNotFound());
        as(otherCompany, post("/api/company/price-lists/{id}/confirm", id)).andExpect(status().isNotFound());
        as(otherCompany, get("/api/company/partners/{p}", partnershipId)).andExpect(status().isNotFound());
        as(otherCompany, get("/api/company/price-lists")).andExpect(jsonPath("$").isEmpty());

        as(company, get("/api/supplier/price-lists")).andExpect(status().isForbidden());
        as(supplier, post("/api/company/price-lists/{id}/confirm", id)).andExpect(status().isForbidden());
        String employee = bearer(companyAccount("nv@anphat.vn", "EMPLOYEE", "ACTIVE", "ACTIVE"));
        as(employee, get("/api/company/price-lists")).andExpect(status().isForbidden());
        mvc.perform(post("/api/company/price-lists/{id}/confirm", id)).andExpect(status().isUnauthorized());
        as(supplier, get("/api/supplier/price-lists").param("status", "ABC")).andExpect(status().isBadRequest());
    }

    // ---- NFR-14: hai Admin xác nhận cùng lúc ----

    @Test
    void concurrentConfirmationsLetOnlyOneThrough() throws Exception {
        long id = sentVersion1();
        long employee = jdbc.queryForObject("insert into employee (employee_code, full_name, company_id, department_id) "
                + "select 'NV002', 'Lê Thị Hoa', company_id, department_id from employee where company_id = ? "
                + "returning id", Long.class, companyId);
        long secondAdmin = jdbc.queryForObject("insert into user_account (account_type, email, password_hash, full_name, "
                + "status, role, employee_id) values ('COMPANY', 'hoa@anphat.vn', 'x', 'Lê Thị Hoa', 'ACTIVE', "
                + "'COMPANY_ADMIN', ?) returning id", Long.class, employee);
        List<String> tokens = List.of(company, bearer(secondAdmin));
        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<Future<Integer>> results = new ArrayList<>();
        for (String token : tokens) {
            Callable<Integer> call = () -> mvc.perform(post("/api/company/price-lists/{id}/confirm", id)
                    .header(HttpHeaders.AUTHORIZATION, token)).andReturn().getResponse().getStatus();
            results.add(pool.submit(call));
        }
        List<Integer> statuses = new ArrayList<>();
        for (Future<Integer> f : results) {
            statuses.add(f.get());
        }
        pool.shutdown();
        assertThat(statuses).containsExactlyInAnyOrder(200, 409);
        assertThat(outbox("PRICE_LIST_CONFIRMED")).isEqualTo(1);
    }
}
