package www.n14.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Đợt 8 lượt 8a: UC-22 luồng 5b phương thức thanh toán (ma trận mục 10.1, BR-22.12). */
class PaymentMethodTests extends MenuFixture {

    private static final String SAVED = "Đã lưu phương thức thanh toán.";
    private static final String MISSING = "Vui lòng nhập ngân hàng, số tài khoản và chủ tài khoản.";
    private static final String USED = "Phương thức đã dùng cho lần thu, không sửa hay xóa được. "
            + "Hãy thêm phương thức mới và ngưng dùng phương thức này.";

    long vcb, bidv;

    @BeforeEach
    void banks() {
        vcb = jdbc.queryForObject("select id from bank where bin = '970436'", Long.class);
        bidv = jdbc.queryForObject("select id from bank where bin = '970418'", Long.class);
    }

    private Map<String, Object> transfer(Long bank, String accountNo, String holder) {
        Map<String, Object> m = new HashMap<>();
        m.put("type", "BANK_TRANSFER");
        m.put("bankId", bank);
        m.put("accountNo", accountNo);
        m.put("accountHolder", holder);
        return m;
    }

    private ResultActions create(Object body) throws Exception {
        return send(supplier, post("/api/supplier/payment-methods"), body);
    }

    private long created(Object body) throws Exception {
        return id(create(body).andExpect(status().isCreated()), "$.method.id");
    }

    @Test
    @DisplayName("T8-01 danh mục ngân hàng sau V20: đủ ngân hàng, BIN 6 chữ số, không trùng")
    void bankCatalog() throws Exception {
        assertThat(jdbc.queryForObject("select count(*) from bank", Integer.class)).isGreaterThanOrEqualTo(30);
        assertThat(jdbc.queryForObject("select count(*) from bank where bin !~ '^[0-9]{6}$'", Integer.class)).isZero();
        as(supplier, get("/api/supplier/banks")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.bin == '970436')].shortName").value("Vietcombank"));
    }

    @Test
    @DisplayName("T8-02 thêm Chuyển khoản đủ trường và Tiền mặt: 201, ACTIVE, chủ tài khoản viết hoa không dấu")
    void createMethods() throws Exception {
        create(transfer(vcb, "0123456789", "Công ty Phúc Lộc  Đông")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value(SAVED))
                .andExpect(jsonPath("$.method.status").value("ACTIVE"))
                .andExpect(jsonPath("$.method.bank.bin").value("970436"))
                .andExpect(jsonPath("$.method.accountHolder").value("CONG TY PHUC LOC DONG"))
                .andExpect(jsonPath("$.method.used").value(false));
        create(Map.of("type", "CASH")).andExpect(status().isCreated()).andExpect(jsonPath("$.method.bank").isEmpty());
        as(supplier, get("/api/supplier/payment-methods")).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("T8-03 Chuyển khoản thiếu ngân hàng, số tài khoản hoặc chủ tài khoản: 400; số tài khoản sai dạng: 400")
    void missingFields() throws Exception {
        create(transfer(null, "0123456789", "A")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(MISSING));
        create(transfer(vcb, " ", "A")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(MISSING));
        create(transfer(vcb, "0123456789", "")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(MISSING));
        create(transfer(vcb, "12ab", "A")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Số tài khoản chỉ gồm 6 đến 19 chữ số."));
    }

    @Test
    @DisplayName("T8-04 thêm Tiền mặt thứ hai, trùng ngân hàng và số tài khoản: 409")
    void duplicates() throws Exception {
        created(Map.of("type", "CASH"));
        create(Map.of("type", "CASH")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Nhà cung cấp đã có phương thức Tiền mặt."));
        created(transfer(vcb, "0123456789", "A"));
        create(transfer(vcb, "0123456789", "B")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Tài khoản này đã được khai."));
        create(transfer(bidv, "0123456789", "B")).andExpect(status().isCreated());
    }

    @Test
    @DisplayName("T8-05 sửa, xóa phương thức chưa dùng: 200, 204")
    void editAndDelete() throws Exception {
        long m = created(transfer(vcb, "0123456789", "A"));
        send(supplier, put("/api/supplier/payment-methods/{id}", m), transfer(bidv, "9999999999", "B"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.method.bank.bin").value("970418"))
                .andExpect(jsonPath("$.method.accountNo").value("9999999999"));
        as(supplier, delete("/api/supplier/payment-methods/{id}", m)).andExpect(status().isNoContent());
        assertThat(jdbc.queryForObject("select count(*) from payment_method", Integer.class)).isZero();
    }

    @Test
    @DisplayName("T8-06 phương thức đã có phiếu: sửa, xóa 409; ngưng dùng, dùng lại được")
    void usedMethod() throws Exception {
        long m = created(transfer(vcb, "0123456789", "A"));
        long st = id("insert into statement (supplier_id, contract_id, period_start, period_end, total_amount, due_date, "
                + "status, created_at) values (?, ?, current_date, current_date, 100000, current_date, 'UNPAID', now())",
                supplierId, contractId);
        jdbc.update("insert into payment (code, requested_amount, status, statement_id, payment_method_id, created_at) "
                + "values ('PM-2026-00001', 100000, 'PENDING', ?, ?, now())", st, m);
        as(supplier, get("/api/supplier/payment-methods")).andExpect(jsonPath("$[0].used").value(true));
        send(supplier, put("/api/supplier/payment-methods/{id}", m), transfer(vcb, "1111111111", "A"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value(USED));
        as(supplier, delete("/api/supplier/payment-methods/{id}", m)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(USED));
        as(supplier, post("/api/supplier/payment-methods/{id}/deactivate", m)).andExpect(status().isOk())
                .andExpect(jsonPath("$.method.status").value("INACTIVE"));
        as(supplier, post("/api/supplier/payment-methods/{id}/activate", m)).andExpect(status().isOk())
                .andExpect(jsonPath("$.method.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("T8-70, T8-71, T8-72 phương thức thanh toán: không token 401, doanh nghiệp 403, nhà cung cấp khác 404")
    void access() throws Exception {
        long m = created(Map.of("type", "CASH"));
        mvc.perform(get("/api/supplier/payment-methods")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/supplier/banks")).andExpect(status().isUnauthorized());
        as(company, get("/api/supplier/payment-methods")).andExpect(status().isForbidden());
        send(otherSupplier, put("/api/supplier/payment-methods/{id}", m), Map.of("type", "CASH"))
                .andExpect(status().isNotFound());
        as(otherSupplier, post("/api/supplier/payment-methods/{id}/deactivate", m)).andExpect(status().isNotFound());
        as(otherSupplier, delete("/api/supplier/payment-methods/{id}", m)).andExpect(status().isNotFound());
        as(otherSupplier, get("/api/supplier/payment-methods")).andExpect(jsonPath("$.length()").value(0));
    }
}
